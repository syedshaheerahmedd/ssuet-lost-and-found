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

        // 1001 and 1102 both give index 92
        MyHashMap<Integer, Item> map = new MyHashMap<>();
        map.put(1001, first);
        map.put(1102, second);
        boolean bothFound = map.get(1001) == first && map.get(1102) == second;
        map.remove(1001);
        check("4. Two IDs with the same index", bothFound && map.get(1001) == null && map.get(1102) == second);

        String error = claim(system, 1001, "2024-SE-001");
        check("5. Lost item cannot be claimed", !error.isEmpty() && system.getClaims().size() == 0);

        claim(system, 1002, "2024-SE-001");
        claim(system, 1002, "2024-SE-002");
        boolean firstApproved = system.processNextClaim(true);
        boolean secondApproved = system.processNextClaim(true);
        check("6. Only the first claim gets the item", firstApproved && !secondApproved);

        error = "";
        try {
            system.processNextClaim(true);
        } catch (IllegalStateException e) {
            error = e.getMessage();
        }
        check("7. No claim to process", error.equals("No pending claims."));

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
        check("12. Same student cannot claim twice", !error.isEmpty() && other.getClaims().size() == 2);

        other.processNextClaim(true);
        other.processNextClaim(true);
        check("13. Item remembers who got it", item.getReturnedTo().getRollNo().equals("2024-SE-001"));

        testAccounts();

        if (failed == 0) {
            System.out.println("All 18 test cases passed.");
        } else {
            System.out.println(failed + " test cases FAILED.");
            System.exit(1);
        }
    }

    static void testAccounts() throws IOException {
        File file = File.createTempFile("accounts", ".txt");
        file.deleteOnExit();
        Accounts accounts = new Accounts(file);
        User staff = accounts.addStaff("Staff", "test-staff-1");
        User sara = accounts.addStudent("2024-se-001", "Sara", "test-sara-1");

        Accounts reopened = new Accounts(file);
        String text = String.join("\n", Files.readAllLines(file.toPath()));
        check("14. Accounts are saved without the password", !text.contains("test-sara-1")
                && reopened.login("2024-SE-001", "test-sara-1") != null
                && reopened.login("staff", "test-staff-1").isStaff());
        check("15. Wrong password or roll number is refused", reopened.login("2024-SE-001", "test-staff-1") == null
                && reopened.login("2024-SE-999", "test-sara-1") == null);
        check("16. Bad or repeated sign-ups are refused",
                !signUp(accounts, "2024-SE-001", "test-other-1").isEmpty()
                && !signUp(accounts, "2024-SE-002", "short").isEmpty()
                && !signUp(accounts, "staff", "test-other-1").isEmpty());

        LostFoundSystem system = newSystem();
        report(system, Status.FOUND);
        system.setUser(sara);
        system.submitClaim(1001, "0300", "My name is inside");
        boolean refused = false;
        try {
            system.processNextClaim(true);
        } catch (IllegalStateException e) {
            refused = true;
        }
        check("17. A student cannot approve or undo", refused && !undo(system).isEmpty()
                && system.findItem(1001).getStatus() == Status.FOUND);

        Claim claim = system.getClaims().peek();
        system.setUser(staff);
        system.processNextClaim(true);
        check("18. A claim uses the account, and staff can approve it",
                claim.getName().equals("Sara") && claim.getRollNo().equals("2024-SE-001")
                && system.findItem(1001).getStatus() == Status.RETURNED);
    }

    // Returns the error message, or an empty string if it worked
    static String signUp(Accounts accounts, String rollNo, String password) throws IOException {
        try {
            accounts.addStudent(rollNo, "Ali", password);
            return "";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

    // A system with staff logged in
    static LostFoundSystem newSystem() {
        LostFoundSystem system = new LostFoundSystem();
        system.setUser(new User(Accounts.STAFF_ID, "Staff", true, "", 0, ""));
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
        String ids = "";
        for (Item item : system.getItems().toArray()) {
            ids += item.getId() + " ";
        }
        return ids;
    }
}
