package lostfound;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;

// The test cases from the PRD. Number 11 here checks a blank name,
// because typing "abc" in the search box has to be tried in the app itself.
public class SelfTest {
    static int failed = 0;

    public static void main(String[] args) throws IOException {
        LostFoundSystem system = newSystem();
        Item first = report(system, Status.LOST);
        Item second = report(system, Status.FOUND);
        Item third = report(system, Status.LOST);

        check("1. Items are listed in report order", ids(system).equals("1001 1002 1003 "));
        check("2. Search finds the right item", system.findItem(1002) == second);
        check("3. Unknown ID is not found", system.findItem(9999) == null && system.findItem(-5) == null);

        // 1001 and 1012 both give index 0
        MyHashMap<Integer, Item> map = new MyHashMap<>();
        map.put(1001, first);
        map.put(1012, second);
        boolean bothFound = map.getChain(0).length == 2 && map.get(1001) == first && map.get(1012) == second;
        map.remove(1001);
        check("4. Two IDs with the same index", bothFound && map.get(1001) == null && map.get(1012) == second);

        String error = claim(system, 1001, "2024-SE-001");
        check("5. Lost item cannot be claimed", !error.isEmpty() && system.getClaims(1001).size() == 0);

        claim(system, 1002, "2024-SE-001");
        claim(system, 1002, "2024-SE-002");
        boolean firstApproved = system.processNextClaim(1002, true);
        boolean secondApproved = system.processNextClaim(1002, true);
        check("6. Only the first claim gets the item", firstApproved && !secondApproved);

        check("7. No claim to process", decide(system, 1002).equals("No pending claims."));

        system.undoLastReport();
        check("8. Undo removes the item everywhere", ids(system).equals("1001 1002 ")
                && system.findItem(third.getId()) == null && system.getRecent().peek() == second);

        report(system, Status.FOUND);
        claim(system, 1004, "2024-SE-001");
        check("9. No undo while a claim is pending", !undo(system).isEmpty() && system.findItem(1004) != null);

        LostFoundSystem small = newSystem();
        report(small, Status.LOST);
        undo(small);
        error = undo(small);
        report(small, Status.LOST);
        check("10. Undo until empty, then report again",
                error.equals("Nothing to undo.") && ids(small).equals("1002 "));

        error = "";
        try {
            system.reportItem(Status.LOST, "  ", "Other", "", "Gate", LocalDate.now(), "Ali", "0300");
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }
        check("11. Blank name is refused", error.equals("Item name cannot be blank."));

        LostFoundSystem other = newSystem();
        Item item = report(other, Status.FOUND);
        claim(other, 1001, "2024-SE-001");
        error = claim(other, 1001, "2024-se-001");
        claim(other, 1001, "2024-SE-002");
        check("12. Same student cannot claim twice", !error.isEmpty() && other.getClaims(1001).size() == 2);

        other.processNextClaim(1001, true);
        other.processNextClaim(1001, true);
        check("13. Item remembers who got it", item.getReturnedTo().getRollNo().equals("2024-SE-001"));

        testAccounts();
        testDataFile();
        testFinder();
        testSearch();
        testHistory();

        if (failed == 0) {
            System.out.println("All 38 test cases passed.");
        } else {
            System.out.println(failed + " test cases FAILED.");
            System.exit(1);
        }
    }

    static void testAccounts() throws IOException {
        File file = File.createTempFile("accounts", ".txt");
        file.deleteOnExit();
        Accounts accounts = new Accounts(file);
        User sara = accounts.signUp("2024-se-001", "Sara", "test-sara-1");

        Accounts reopened = new Accounts(file);
        String text = String.join("\n", Files.readAllLines(file.toPath()));
        check("14. Accounts are saved without the password", !text.contains("test-sara-1")
                && reopened.login("2024-SE-001", "test-sara-1") != null);
        check("15. Wrong password or roll number is refused", reopened.login("2024-SE-001", "test-other-1") == null
                && reopened.login("2024-SE-999", "test-sara-1") == null);
        check("16. Bad or repeated sign-ups are refused",
                !signUp(accounts, "2024-SE-001", "test-other-1").isEmpty()
                && !signUp(accounts, "2024-SE-002", "short").isEmpty()
                && !signUp(accounts, "no-digits", "test-other-1").isEmpty());

        LostFoundSystem system = newSystem();
        report(system, Status.FOUND);
        system.setUser(sara);
        system.submitClaim(1001, "0300", "My name is inside");
        check("17. A student cannot approve their own claim", !decide(system, 1001).isEmpty()
                && system.getClaims(1001).size() == 1 && system.findItem(1001).getStatus() == Status.FOUND);

        Claim claim = system.getClaims(1001).peek();
        system.setUser(student("2024-SE-000"));
        system.processNextClaim(1001, true);
        check("18. A claim uses the account, and the finder can approve it",
                claim.getName().equals("Sara") && claim.getRollNo().equals("2024-SE-001")
                && system.findItem(1001).getStatus() == Status.RETURNED);
    }

    static void testDataFile() throws IOException {
        File file = File.createTempFile("items", ".txt");
        file.deleteOnExit();
        DataFile dataFile = new DataFile(file);
        int[] saves = {0};

        LostFoundSystem system = newSystem();
        system.setOnChange(() -> saves[0]++);
        String oddText = "Line 1\nLine 2\twith C:\\new and \u0627\u0631\u062f\u0648";
        system.reportItem(Status.LOST, "Bag", "Bags", oddText, "Gate", LocalDate.now(), "Ali", "0300");
        system.setUser(student("2024-SE-009"));
        system.markFound(1001);
        report(system, Status.FOUND);
        report(system, Status.LOST);
        system.undoLastReport();
        claim(system, 1001, "2024-SE-001");
        claim(system, 1001, "2024-SE-002");
        claim(system, 1002, "2024-SE-003");
        system.processNextClaim(1001, true);
        system.processNextClaim(1001, true);   // the item is already returned, but the claim still leaves the queue
        check("19. Every change is saved", saves[0] == 10);

        dataFile.save(system);
        LostFoundSystem loaded = newSystem();
        dataFile.load(loaded);
        Item bag = loaded.findItem(1001);
        check("20. Items and claims are the same after loading", ids(loaded).equals("1001 1002 ")
                && bag.getDescription().equals(oddText) && bag.getStatus() == Status.RETURNED
                && bag.getReturnedTo().getRollNo().equals("2024-SE-001")
                && bag.getReporterRollNo().equals("2024-SE-000") && bag.getFinderRollNo().equals("2024-SE-009")
                && loaded.getClaims(1001).size() == 0 && loaded.getClaims(1002).size() == 1
                && loaded.getClaims(1002).peek().getRollNo().equals("2024-SE-003"));

        loaded.setUser(student("2024-SE-009"));
        loaded.processNextClaim(1002, false);
        check("21. Undo and new IDs still work after loading", loaded.undoLastReport().getId() == 1002
                && report(loaded, Status.LOST).getId() == 1004);

        boolean refused = false;
        Files.write(file.toPath(), new byte[0]);
        try {
            dataFile.load(newSystem());
        } catch (IOException e) {
            refused = true;
        }

        // A folder with the name of the second file makes saving fail
        dataFile.save(system);
        File folder = new File(file.getPath() + ".new");
        folder.mkdir();
        folder.deleteOnExit();
        String before = Files.readString(file.toPath());
        report(system, Status.LOST);
        boolean saveFailed = false;
        try {
            dataFile.save(system);
        } catch (IOException e) {
            saveFailed = true;
        }
        check("22. A damaged file is refused, and a save that fails keeps the old file",
                refused && saveFailed && Files.readString(file.toPath()).equals(before));

        // The first version of the file had no roll numbers for the reporter and the finder
        Files.writeString(file.toPath(), "item\t1001\tFOUND\tBag\tBags\t\tGate\t2026-12-01\tLibrary desk\tExt. 120\n"
                + "claim\t1\t1001\tSara\t2024-SE-001\t0300\tRed zip\nnext\t1002\t2");
        LostFoundSystem old = newSystem();
        dataFile.load(old);
        old.setUser(student("2024-SE-001"));
        refused = !decide(old, 1001).isEmpty();
        old.setUser(student("2024-SE-002"));
        check("23. An older file opens, and any other student can decide", refused && decide(old, 1001).isEmpty()
                && old.findItem(1001).getStatus() == Status.RETURNED);
    }

    static void testFinder() {
        LostFoundSystem system = newSystem();
        report(system, Status.FOUND);
        report(system, Status.LOST);
        check("24. The finder cannot claim the item", !claim(system, 1001, "2024-se-000").isEmpty());

        claim(system, 1001, "2024-SE-001");
        system.setUser(student("2024-SE-009"));
        system.markFound(1002);
        claim(system, 1002, "2024-SE-000");
        check("25. Only the finder sees and decides the claims", system.getClaimsToDecide().size() == 1
                && system.getClaimsToDecide().peek().getItemId() == 1002
                && !decide(system, 1001).isEmpty() && system.getClaims(1001).size() == 1);
        check("26. An older claim for another item does not block this one", decide(system, 1002).isEmpty()
                && system.findItem(1002).getReturnedTo().getRollNo().equals("2024-SE-000"));

        report(system, Status.LOST);
        system.setUser(student("2024-SE-000"));
        check("27. Only the reporter can undo a report", !undo(system).isEmpty() && system.findItem(1003) != null);

        system.setUser(student("2024-SE-009"));
        system.markFound(1003);
        check("28. An owner who finds the item gets it back without a claim",
                system.findItem(1003).getStatus() == Status.RETURNED
                && system.findItem(1003).getReturnedTo().getRollNo().equals("2024-SE-009"));
    }

    static void testSearch() {
        MyHashMap<Integer, Integer> map = new MyHashMap<>();
        for (int id = 1001; id <= 1100; id++) {
            map.put(id, id * 2);
        }
        map.remove(1050);
        boolean allThere = map.get(1050) == null && map.size() == 99;
        for (int id = 1001; id <= 1100; id++) {
            allThere = allThere && (id == 1050 || map.get(id) == id * 2);
        }
        check("29. The hash table grows and keeps every key", allThere && map.getTableLength() == 191);

        MyHeap heap = new MyHeap();
        Item item = report(newSystem(), Status.LOST);
        for (int score : new int[] {50, 90, 60, 100, 70, 55, 80, 65, 95}) {
            heap.add(new Match(item, score, ""));
        }
        String order = "";
        while (heap.size() > 0) {
            order += heap.removeBest().getScore() + " ";
        }
        check("30. The heap gives the best match first",
                order.equals("100 95 90 80 70 65 60 55 50 ") && heap.removeBest() == null);

        LostFoundSystem system = newSystem();
        LocalDate today = LocalDate.now();
        system.reportItem(Status.FOUND, "Black backpack", "Bags", "Red zip", "Library", today, "Ali", "0300");
        system.reportItem(Status.FOUND, "Backpack", "Bags", "", "Cafeteria", today, "Ali", "0300");
        system.reportItem(Status.FOUND, "Black pen", "Other", "", "Main gate", today, "Ali", "0300");
        system.reportItem(Status.LOST, "Keys", "Keys", "Red ring", "Library", today, "Ali", "0300");
        check("31. Search finds words in any order, newest first", names(system.search("", null, null))
                .equals("1004 1003 1002 1001 ") && names(system.search("library BLACK", null, null)).equals("1001 ")
                && names(system.search("1002", null, null)).equals("1002 "));
        check("32. Status and category narrow the search", names(system.search("black", Status.FOUND, "Bags"))
                .equals("1001 ") && system.search("black", Status.LOST, null).length == 0);
        check("33. Search does not give away the description of a found item",
                names(system.search("red", null, null)).equals("1004 "));

        MyHeap matches = system.findMatches(newItem(Status.LOST, "Black backpacks", "Bags", "Library, 2nd floor"));
        Match best = matches.removeBest();
        check("34. The most similar found item is the best match", best.getItem().getId() == 1001
                && best.getScore() == 100 && matches.removeBest().getItem().getId() == 1002 && matches.size() == 0);
        check("35. A found item is only compared with lost ones",
                system.findMatches(newItem(Status.FOUND, "Key", "Keys", "Library")).size() == 1
                && system.findMatches(newItem(Status.FOUND, "Black backpack", "Bags", "Library")).size() == 0);
    }

    static void testHistory() throws IOException {
        LostFoundSystem system = newSystem();
        report(system, Status.FOUND);
        report(system, Status.FOUND);
        report(system, Status.FOUND);
        claim(system, 1001, "2024-SE-001");
        claim(system, 1002, "2024-SE-001");
        claim(system, 1003, "2024-SE-001");
        system.processNextClaim(1001, false);
        system.processNextClaim(1002, true);

        File file = File.createTempFile("items", ".txt");
        file.deleteOnExit();
        new DataFile(file).save(system);
        LostFoundSystem loaded = newSystem();
        new DataFile(file).load(loaded);
        loaded.setUser(student("2024-SE-001"));
        String results = "";
        for (Claim claim : loaded.getMyClaims().toArray()) {
            results += claim.getItemId() + " " + claim.getStatus() + ", ";
        }
        check("36. A student sees the result of every claim, also after loading",
                results.equals("1003 Waiting, 1002 Approved, 1001 Not approved, "));
        check("37. A rejected student can claim again", claim(loaded, 1001, "2024-SE-001").isEmpty());

        boolean noReports = loaded.getMyReports().length == 0;
        loaded.setUser(student("2024-SE-000"));
        check("38. A student sees only their own reports and claims", noReports
                && names(loaded.getMyReports()).equals("1003 1002 1001 ") && loaded.getMyClaims().size() == 0);
    }

    static String names(Item[] items) {
        String ids = "";
        for (Item item : items) {
            ids += item.getId() + " ";
        }
        return ids;
    }

    // An item that is not in the system
    static Item newItem(Status status, String name, String category, String location) {
        return new Item(0, status, name, category, "", location, LocalDate.now(), "", "", "");
    }

    static User student(String rollNo) {
        return new User(rollNo, "Usman", "", 0, "");
    }

    // Approves the next claim. Returns the error message, or an empty string if it worked
    static String decide(LostFoundSystem system, int itemId) {
        try {
            system.processNextClaim(itemId, true);
            return "";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    // Returns the error message, or an empty string if it worked
    static String signUp(Accounts accounts, String rollNo, String password) throws IOException {
        try {
            accounts.signUp(rollNo, "Ali", password);
            return "";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

    // A system with a student logged in
    static LostFoundSystem newSystem() {
        LostFoundSystem system = new LostFoundSystem();
        system.setUser(new User("2024-SE-000", "Ali", "", 0, ""));
        return system;
    }

    static void check(String name, boolean passed) {
        if (passed) {
            System.out.println("PASS " + name);
        } else {
            System.out.println("FAIL " + name);
            failed++;
        }
    }

    static Item report(LostFoundSystem system, Status status) {
        return system.reportItem(status, "Umbrella", "Other", "", "Main gate", LocalDate.now(), "Ali", "0300");
    }

    // Returns the error message, or an empty string if it worked
    static String claim(LostFoundSystem system, int itemId, String rollNo) {
        try {
            system.addClaim(itemId, "Sara", rollNo, "0300", "My name is inside");
            return "";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    static String undo(LostFoundSystem system) {
        try {
            system.undoLastReport();
            return "";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    static String ids(LostFoundSystem system) {
        return names(system.getItems().toArray());
    }
}
