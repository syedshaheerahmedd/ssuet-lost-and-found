package lostfound;

import java.time.LocalDate;

// All the rules of the system. The screens only call these methods.
public class LostFoundSystem {
    private MyLinkedList items = new MyLinkedList();   // all items
    private MyHashMap<Integer, Item> itemsById = new MyHashMap<>();   // search by ID
    private MyStack recent = new MyStack();            // recent items and undo
    private MyQueue claims = new MyQueue();            // claim requests

    private int nextItemId = 1001;
    private int nextClaimId = 1;
    private User user;   // who is logged in

    public Item reportItem(Status status, String name, String category, String description,
                           String location, LocalDate date, String reporterName, String reporterContact) {
        checkNotEmpty(name, "Item name");
        checkNotEmpty(location, "Location");
        checkNotEmpty(reporterName, "Your name");
        checkNotEmpty(reporterContact, "Contact");
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("The date cannot be in the future.");
        }

        Item item = new Item(nextItemId, status, name, category, description,
                location, date, reporterName, reporterContact);
        nextItemId++;

        // The same item goes into three structures
        items.add(item);
        itemsById.put(item.getId(), item);
        recent.push(item);
        return item;
    }

    // Returns null if there is no item with this ID
    public Item findItem(int id) {
        return itemsById.get(id);
    }

    public void markFound(int id) {
        checkStaff();
        Item item = findItem(id);
        if (item == null || item.getStatus() != Status.LOST) {
            throw new IllegalStateException("Only a lost item can be marked as found.");
        }
        item.setStatus(Status.FOUND);
    }

    // The name and roll number come from the account, so nobody can claim as another student
    public void submitClaim(int itemId, String contact, String proof) {
        if (user == null || user.isStaff()) {
            throw new IllegalStateException("Log in as a student to claim an item.");
        }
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
        if (claims.hasClaimFrom(rollNo, itemId)) {
            throw new IllegalStateException("This student is already in the queue for this item.");
        }

        claims.enqueue(new Claim(nextClaimId, itemId, name, rollNo, contact, proof));
        nextClaimId++;
    }

    // Takes the first claim out of the queue.
    // Returns true if the item was given to this student.
    public boolean processNextClaim(boolean approve) {
        checkStaff();
        Claim claim = claims.dequeue();
        if (claim == null) {
            throw new IllegalStateException("No pending claims.");
        }
        Item item = findItem(claim.getItemId());
        if (item.getStatus() == Status.RETURNED) {
            return false;   // someone else already got it
        }
        if (approve) {
            item.returnTo(claim);
        }
        return approve;
    }

    public Item undoLastReport() {
        checkStaff();
        Item last = recent.peek();
        if (last == null) {
            throw new IllegalStateException("Nothing to undo.");
        }
        if (last.getStatus() == Status.RETURNED) {
            throw new IllegalStateException("Cannot undo: item " + last.getId() + " has already been returned.");
        }
        if (claims.hasClaimFor(last.getId())) {
            throw new IllegalStateException("Cannot undo: item " + last.getId() + " has a pending claim.");
        }

        recent.pop();
        items.remove(last.getId());
        itemsById.remove(last.getId());
        return last;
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
    public MyStack getRecent() { return recent; }
    public MyQueue getClaims() { return claims; }
    public int getNextItemId() { return nextItemId; }

    private void checkStaff() {
        if (user == null || !user.isStaff()) {
            throw new IllegalStateException("Only staff can do this.");
        }
    }

    private void checkNotEmpty(String value, String fieldName) {
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
    }
}
