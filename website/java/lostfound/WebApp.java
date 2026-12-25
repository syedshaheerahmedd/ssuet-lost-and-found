package lostfound;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.teavm.jso.JSExport;
import org.teavm.jso.JSExportClasses;
import org.teavm.jso.browser.Storage;

// Connects the web page to the Java classes of the project. The page (app.js) only calls these methods.
@JSExportClasses({WebItem.class, WebClaim.class, WebMatch.class})
public class WebApp {
    private static File accountFile = new File("ssuet-lost-found-accounts.txt");
    private static File itemFile = new File("ssuet-lost-found-items.txt");

    static LostFoundSystem system = new LostFoundSystem();
    private static Accounts accounts;
    private static boolean saved = true;

    // Needed by TeaVM. The page calls start() when it is ready.
    public static void main(String[] args) {
    }

    // Also called again when another tab has changed something, so the student stays logged in
    @JSExport
    public static void start() throws IOException {
        User user = system.getUser();
        system = new LostFoundSystem();
        readFromBrowser(accountFile);
        readFromBrowser(itemFile);
        accounts = new Accounts(accountFile);
        DataFile dataFile = new DataFile(itemFile);
        if (itemFile.exists()) {
            dataFile.load(system);
        } else {
            Main.addSampleData(system);
        }
        system.setUser(user);
        system.setOnChange(() -> {
            try {
                dataFile.save(system);
                saveInBrowser(itemFile);
                saved = true;
            } catch (Exception e) {   // the storage of the browser is full or blocked
                saved = false;
            }
        });
    }

    // Java files only exist until the page is closed, so their text is also kept in the storage of the browser
    private static void readFromBrowser(File file) throws IOException {
        String text = Storage.getLocalStorage().getItem(file.getName());
        if (text != null) {
            Files.write(Path.of(file.getPath()), text.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void saveInBrowser(File file) throws IOException {
        String text = new String(Files.readAllBytes(Path.of(file.getPath())), StandardCharsets.UTF_8);
        Storage.getLocalStorage().setItem(file.getName(), text);
    }

    // False if the last change could not be saved
    @JSExport
    public static boolean isSaved() {
        return saved;
    }

    @JSExport
    public static boolean login(String rollNo, String password) {
        system.setUser(accounts.login(rollNo, password));
        return system.getUser() != null;
    }

    // Returns the problem, or an empty text if the account was made
    @JSExport
    public static String signUp(String rollNo, String name, String password) {
        try {
            User user = accounts.signUp(rollNo, name, password);
            saveInBrowser(accountFile);
            system.setUser(user);
            return "";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        } catch (Exception e) {
            return "The account could not be saved in this browser.";
        }
    }

    @JSExport
    public static void logOut() {
        system.setUser(null);
    }

    @JSExport
    public static String getUserName() {
        return system.getUser().getName();
    }

    @JSExport
    public static String getRollNo() {
        return system.getUser().getRollNo();
    }

    @JSExport
    public static String getMyContact() {
        return system.getMyContact();
    }

    @JSExport
    public static String[] getCategories() {
        return Item.CATEGORIES;
    }

    @JSExport
    public static String getToday() {
        return LocalDate.now().toString();
    }

    @JSExport
    public static int getNextItemId() {
        return system.getNextItemId();
    }

    @JSExport
    public static int countItems(String status) {
        return system.countItems(Status.valueOf(status));
    }

    // Returns null if there is no item with this ID
    @JSExport
    public static WebItem findItem(int id) {
        Item item = system.findItem(id);
        return item == null ? null : new WebItem(item);
    }

    // An empty status or category means all of them
    @JSExport
    public static WebItem[] search(String text, String status, String category) {
        return wrap(system.search(text, status.isEmpty() ? null : Status.valueOf(status),
                category.isEmpty() ? null : category));
    }

    @JSExport
    public static WebItem[] getRecent(int count) {
        return wrap(system.getRecent().getTop(count));
    }

    @JSExport
    public static WebItem[] getAllItems() {
        return wrap(system.getItems().toArray());
    }

    @JSExport
    public static WebItem[] getMyReports() {
        return wrap(system.getMyReports());
    }

    @JSExport
    public static WebClaim[] getMyClaims() {
        return wrap(system.getMyClaims().toArray());
    }

    @JSExport
    public static WebClaim[] getClaimsToDecide() {
        return wrap(system.getClaimsToDecide().toArray());
    }

    // The numbers of the claims that wait for this item. Shows no names, because only the finder may see them.
    @JSExport
    public static int[] getClaimIds(int itemId) {
        Claim[] claims = system.getClaims(itemId).toArray();
        int[] ids = new int[claims.length];
        for (int i = 0; i < claims.length; i++) {
            ids[i] = claims[i].getId();
        }
        return ids;
    }

    @JSExport
    public static WebMatch[] getMyMatches() {
        return takeBest(system.getMyMatches());
    }

    @JSExport
    public static WebMatch[] findMatches(int itemId) {
        return takeBest(system.findMatches(system.findItem(itemId)));
    }

    // Matches for a report that is not sent yet
    @JSExport
    public static WebMatch[] findMatchesFor(String status, String name, String category, String location, String date) {
        LocalDate day = date.isEmpty() ? LocalDate.now() : LocalDate.parse(date);
        return takeBest(system.findMatches(new Item(0, Status.valueOf(status), name, category, "",
                location, day, "", "", "")));
    }

    // The matches in the order the heap keeps them, to draw it
    @JSExport
    public static WebMatch[] getHeap(int itemId) {
        Match[] matches = system.findMatches(system.findItem(itemId)).toArray();
        WebMatch[] result = new WebMatch[matches.length];
        for (int i = 0; i < matches.length; i++) {
            result[i] = new WebMatch(matches[i]);
        }
        return result;
    }

    @JSExport
    public static int getTableLength() {
        return system.getItemsById().getTableLength();
    }

    // The IDs that are in one place of the hash table
    @JSExport
    public static int[] getChain(int place) {
        Object[] keys = system.getItemsById().getChain(place);
        int[] ids = new int[keys.length];
        for (int i = 0; i < keys.length; i++) {
            ids[i] = (Integer) keys[i];
        }
        return ids;
    }

    // Returns the ID of the new item
    @JSExport
    public static int reportItem(String status, String name, String category, String description,
                                 String location, String date, String contact) {
        return system.reportItem(Status.valueOf(status), name, category, description, location,
                LocalDate.parse(date), system.getUser().getName(), contact).getId();
    }

    @JSExport
    public static void markFound(int id) {
        system.markFound(id);
    }

    // Returns the problem, or an empty text if the claim was added
    @JSExport
    public static String submitClaim(int itemId, String contact, String proof) {
        try {
            system.submitClaim(itemId, contact, proof);
            return "";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    // Returns true if the item was given to the student
    @JSExport
    public static boolean processNextClaim(int itemId, boolean approve) {
        return system.processNextClaim(itemId, approve);
    }

    // Returns the reason why the last report cannot be undone, or an empty text
    @JSExport
    public static String getUndoProblem() {
        try {
            system.getReportToUndo();
            return "";
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    @JSExport
    public static void undoLastReport() {
        system.undoLastReport();
    }

    private static WebItem[] wrap(Item[] items) {
        WebItem[] result = new WebItem[items.length];
        for (int i = 0; i < items.length; i++) {
            result[i] = new WebItem(items[i]);
        }
        return result;
    }

    private static WebClaim[] wrap(Claim[] claims) {
        WebClaim[] result = new WebClaim[claims.length];
        for (int i = 0; i < claims.length; i++) {
            result[i] = new WebClaim(claims[i]);
        }
        return result;
    }

    // Takes the matches out of the heap, best first
    private static WebMatch[] takeBest(MyHeap heap) {
        WebMatch[] result = new WebMatch[heap.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = new WebMatch(heap.removeBest());
        }
        return result;
    }
}
