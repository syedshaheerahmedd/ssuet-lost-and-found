package lostfound;

import java.time.LocalDate;

// All the rules of the system. The screens only call these methods.
public class LostFoundSystem {
    private MyLinkedList items = new MyLinkedList();   // all items
    private MyHashMap<Integer, Item> itemsById = new MyHashMap<>();   // search by ID
    private MyStack recent = new MyStack();            // recent items and undo
    private MyHashMap<Integer, MyQueue> claims = new MyHashMap<>();   // each item has its own queue
    private MyQueue rejected = new MyQueue();          // so students can see what happened to their claim

    private int nextItemId = 1001;
    private int nextClaimId = 1;
    private User user;   // who is logged in
    private Runnable onChange = () -> { };   // runs after every change, to save it

    public Item reportItem(Status status, String name, String category, String description,
                           String location, LocalDate date, String reporterName, String reporterContact) {
        checkNotEmpty(name, "Item name");
        checkNotEmpty(location, "Location");
        checkNotEmpty(reporterName, "Your name");
        checkNotEmpty(reporterContact, "Contact");
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("The date cannot be in the future.");
        }

        String rollNo = user == null ? "" : user.getRollNo();   // the sample items are added before login
        Item item = new Item(nextItemId, status, name, category, description,
                location, date, reporterName, reporterContact, rollNo);
        if (status == Status.FOUND) {
            item.setFinder(reporterName, rollNo);
        }
        nextItemId++;
        addItem(item);
        onChange.run();
        return item;
    }

    // The same item goes into three structures, and gets an empty queue for its claims
    void addItem(Item item) {
        items.add(item);
        itemsById.put(item.getId(), item);
        recent.push(item);
        claims.put(item.getId(), new MyQueue());
    }

    // Returns null if there is no item with this ID
    public Item findItem(int id) {
        return itemsById.get(id);
    }

    public void markFound(int id) {
        checkLogin();
        Item item = findItem(id);
        if (item == null || item.getStatus() != Status.LOST) {
            throw new IllegalStateException("Only a lost item can be marked as found.");
        }
        if (item.getReporterRollNo().equals(user.getRollNo())) {
            // The owner found it, so nobody has to claim it
            item.returnTo(new Claim(nextClaimId, id, user.getName(), user.getRollNo(),
                    item.getReporterContact(), "Found by the owner"));
            nextClaimId++;
        } else {
            item.setStatus(Status.FOUND);
            item.setFinder(user.getName(), user.getRollNo());
        }
        onChange.run();
    }

    // The name and roll number come from the account, so nobody can claim as another student
    public void submitClaim(int itemId, String contact, String proof) {
        checkLogin();
        addClaim(itemId, user.getName(), user.getRollNo(), contact, proof);
    }

    void addClaim(int itemId, String name, String rollNo, String contact, String proof) {
        checkNotEmpty(name, "Your name");
        checkNotEmpty(rollNo, "Roll number");
        checkNotEmpty(contact, "Contact");
        checkNotEmpty(proof, "Proof of ownership");
        Item item = findItem(itemId);
        if (item == null || item.getStatus() != Status.FOUND) {
            throw new IllegalStateException("Only a found item can be claimed.");
        }
        if (rollNo.equalsIgnoreCase(item.getFinderRollNo())) {
            throw new IllegalStateException("The finder cannot claim the item.");
        }
        if (getClaims(itemId).getPlace(rollNo) > 0) {
            throw new IllegalStateException("This student is already in the queue for this item.");
        }

        getClaims(itemId).enqueue(new Claim(nextClaimId, itemId, name, rollNo, contact, proof));
        nextClaimId++;
        onChange.run();
    }

    // Takes the first claim out of the item's queue.
    // Returns true if the item was given to this student.
    public boolean processNextClaim(int itemId, boolean approve) {
        checkLogin();
        Item item = findItem(itemId);
        if (item == null || getClaims(itemId).size() == 0) {
            throw new IllegalStateException("No pending claims.");
        }
        if (!canDecide(item)) {
            throw new IllegalStateException("Only the student who found the item can decide its claims.");
        }
        Claim claim = getClaims(itemId).dequeue();
        // False if someone else already got it
        boolean given = approve && item.getStatus() != Status.RETURNED;
        if (given) {
            item.returnTo(claim);
        } else {
            addRejected(claim);
        }
        onChange.run();
        return given;
    }

    void addRejected(Claim claim) {
        claim.setStatus(ClaimStatus.REJECTED);
        rejected.enqueue(claim);
    }

    // True if the logged-in student has this item
    public boolean isFinder(Item item) {
        return item.getFinderRollNo().equals(user.getRollNo());
    }

    // The finder decides the claims. The finder of a sample item has no account,
    // so there any student can do it, but not for their own claim.
    private boolean canDecide(Item item) {
        if (item.getFinderRollNo().isEmpty()) {
            return !getClaims(item.getId()).peek().getRollNo().equalsIgnoreCase(user.getRollNo());
        }
        return isFinder(item);
    }

    // All the claims the logged-in student can decide, one item after another
    public MyQueue getClaimsToDecide() {
        MyQueue result = new MyQueue();
        for (Item item : items.toArray()) {
            MyQueue queue = getClaims(item.getId());
            if (queue.size() > 0 && canDecide(item)) {
                for (Claim claim : queue.toArray()) {
                    result.enqueue(claim);
                }
            }
        }
        return result;
    }

    // The report that undo would remove. Throws an error if this student cannot undo it.
    public Item getReportToUndo() {
        checkLogin();
        Item last = recent.peek();
        if (last == null) {
            throw new IllegalStateException("Nothing to undo.");
        }
        if (!last.getReporterRollNo().isEmpty() && !last.getReporterRollNo().equals(user.getRollNo())) {
            throw new IllegalStateException("Cannot undo: another student reported item " + last.getId() + ".");
        }
        if (last.getStatus() == Status.RETURNED) {
            throw new IllegalStateException("Cannot undo: item " + last.getId() + " has already been returned.");
        }
        if (getClaims(last.getId()).size() > 0) {
            throw new IllegalStateException("Cannot undo: item " + last.getId() + " has a pending claim.");
        }
        return last;
    }

    public Item undoLastReport() {
        Item last = getReportToUndo();
        recent.pop();
        items.remove(last.getId());
        itemsById.remove(last.getId());
        claims.remove(last.getId());
        onChange.run();
        return last;
    }

    // Newest first. The text can be an ID, or words from the name, category and place.
    // A null status or category means all of them.
    public Item[] search(String text, Status status, String category) {
        String[] words = text.trim().toLowerCase().split("\\s+");
        MyLinkedList result = new MyLinkedList();
        Item[] all = items.toArray();
        for (int i = all.length - 1; i >= 0; i--) {
            boolean fits = (status == null || all[i].getStatus() == status)
                    && (category == null || all[i].getCategory().equals(category));
            if (fits && hasWords(all[i], words)) {
                result.add(all[i]);
            }
        }
        return result.toArray();
    }

    private boolean hasWords(Item item, String[] words) {
        String text = item.getId() + " " + item.getName() + " " + item.getCategory() + " " + item.getLocation();
        if (item.getStatus() == Status.LOST) {
            // The description of a found item is secret, so searching must not find it either
            text += " " + item.getDescription();
        }
        text = text.toLowerCase();
        for (String word : words) {
            if (!text.contains(word)) {
                return false;
            }
        }
        return true;
    }

    // Compares a lost item with all the found ones, or a found item with all the lost ones
    public MyHeap findMatches(Item item) {
        MyHeap heap = new MyHeap();
        for (Item other : items.toArray()) {
            Match match = null;
            if (item.getStatus() == Status.LOST && other.getStatus() == Status.FOUND) {
                match = compare(item, other, other);
            } else if (item.getStatus() == Status.FOUND && other.getStatus() == Status.LOST) {
                match = compare(other, item, other);
            }
            // One thing in common, like the colour or the category, is not enough
            if (match != null && match.getScore() >= 50) {
                heap.add(match);
            }
        }
        return heap;
    }

    // Everything that looks like one of the reports of the logged-in student
    public MyHeap getMyMatches() {
        MyHeap result = new MyHeap();
        for (Item item : getMyReports()) {
            for (Match match : findMatches(item).toArray()) {
                result.add(match);
            }
        }
        return result;
    }

    // Gives points for everything that is similar. The result is about "other", which is one of the two items.
    // The description is not compared, because that would give away the secret of a found item.
    private Match compare(Item lost, Item found, Item other) {
        int score = 0;
        String reason = "";
        int sameWords = countSameWords(lost.getName(), found.getName());
        if (sameWords > 0) {
            score += sameWords == 1 ? 35 : 45;
            reason += "name ";
        }
        if (lost.getCategory().equals(found.getCategory())) {
            score += 25;
            reason += "category ";
        }
        if (countSameWords(lost.getLocation(), found.getLocation()) > 0) {
            score += 20;
            reason += "place ";
        }
        LocalDate lastDay = lost.getDate().plusDays(14);
        if (!found.getDate().isBefore(lost.getDate()) && !found.getDate().isAfter(lastDay)) {
            score += 10;
        }
        return new Match(other, score, reason.trim().replace(" ", ", "));
    }

    // "Key" and "keys" count as the same word. Short words like "of" do not count.
    private int countSameWords(String a, String b) {
        int count = 0;
        String[] others = splitWords(b);
        for (String word : splitWords(a)) {
            for (String other : others) {
                boolean same = word.startsWith(other) || other.startsWith(word);
                if (same && word.length() >= 3 && other.length() >= 3) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }

    private String[] splitWords(String text) {
        // These words are in many names and places, so they say nothing about the item
        text = text.toLowerCase().replaceAll("\\b(the|and|with|for|near|floor|room)\\b", " ");
        return text.split("[^\\p{L}\\p{Nd}]+");   // cuts at everything that is not a letter or a number
    }

    // Items the logged-in student reported, newest first
    public Item[] getMyReports() {
        MyLinkedList result = new MyLinkedList();
        for (Item item : search("", null, null)) {   // no words and no filters gives all the items
            if (item.getReporterRollNo().equals(user.getRollNo())) {
                result.add(item);
            }
        }
        return result.toArray();
    }

    // All the claims of the logged-in student: waiting, then approved, then rejected
    public MyQueue getMyClaims() {
        MyQueue result = new MyQueue();
        for (Item item : items.toArray()) {
            addMine(result, getClaims(item.getId()).toArray());
        }
        for (Item item : items.toArray()) {
            // An owner who found the item did not claim it
            if (item.getReturnedTo() != null && !item.getReporterRollNo().equals(item.getReturnedTo().getRollNo())) {
                addMine(result, item.getReturnedTo());
            }
        }
        addMine(result, rejected.toArray());
        return result;
    }

    private void addMine(MyQueue result, Claim... claims) {
        for (Claim claim : claims) {
            if (claim.getRollNo().equalsIgnoreCase(user.getRollNo())) {
                result.enqueue(claim);
            }
        }
    }

    // The phone or email this student used before, so it does not have to be typed again
    public String getMyContact() {
        Item[] reports = getMyReports();
        if (reports.length > 0) {
            return reports[0].getReporterContact();
        }
        Claim claim = getMyClaims().peek();
        return claim == null ? "" : claim.getContact();
    }

    public int countItems(Status status) {
        int count = 0;
        for (Item item : items.toArray()) {
            if (item.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    public void setUser(User user) { this.user = user; }
    public User getUser() { return user; }
    public MyLinkedList getItems() { return items; }
    public MyHashMap<Integer, Item> getItemsById() { return itemsById; }
    MyQueue getRejected() { return rejected; }
    public MyStack getRecent() { return recent; }
    public MyQueue getClaims(int itemId) { return claims.get(itemId); }
    public int getNextItemId() { return nextItemId; }
    int getNextClaimId() { return nextClaimId; }
    void setOnChange(Runnable onChange) { this.onChange = onChange; }

    void setNextIds(int nextItemId, int nextClaimId) {
        this.nextItemId = nextItemId;
        this.nextClaimId = nextClaimId;
    }

    private void checkLogin() {
        if (user == null) {
            throw new IllegalStateException("Log in first.");
        }
    }

    private void checkNotEmpty(String value, String fieldName) {
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
    }
}
