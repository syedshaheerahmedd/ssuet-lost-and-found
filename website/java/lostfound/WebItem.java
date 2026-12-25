package lostfound;

import org.teavm.jso.JSExport;
import org.teavm.jso.JSProperty;

// What the logged-in student may see of an item
public class WebItem {
    private Item item;
    private String myRollNo = WebApp.system.getUser().getRollNo();

    WebItem(Item item) {
        this.item = item;
    }

    @JSExport @JSProperty
    public int getId() { return item.getId(); }

    @JSExport @JSProperty
    public String getName() { return item.getName(); }

    @JSExport @JSProperty
    public String getStatus() { return item.getStatus().name(); }

    @JSExport @JSProperty
    public String getCategory() { return item.getCategory(); }

    @JSExport @JSProperty
    public String getLocation() { return item.getLocation(); }

    @JSExport @JSProperty
    public String getDate() { return item.getDate().toString(); }

    @JSExport @JSProperty
    public String getReporter() { return item.getReporterName() + ", " + item.getReporterContact(); }

    // True if this student found the item and decides who gets it
    @JSExport @JSProperty
    public boolean isMine() {
        return item.getStatus() == Status.FOUND && WebApp.system.isFinder(item);
    }

    @JSExport @JSProperty
    public boolean isMyReport() { return item.getReporterRollNo().equals(myRollNo); }

    // Otherwise anyone could copy the description into a false claim
    @JSExport @JSProperty
    public boolean isSecret() { return item.getStatus() == Status.FOUND && !isMine(); }

    @JSExport @JSProperty
    public String getDescription() { return isSecret() ? "" : item.getDescription(); }

    // Empty if the finder is also the reporter, or has no account
    @JSExport @JSProperty
    public String getFinder() {
        if (item.getFinderRollNo().isEmpty() || item.getFinderRollNo().equals(item.getReporterRollNo())) {
            return "";
        }
        return item.getFinderName() + ", " + item.getFinderRollNo();
    }

    @JSExport @JSProperty
    public String getReturnedTo() {
        Claim claim = item.getReturnedTo();
        return claim == null ? "" : claim.getName() + ", " + claim.getRollNo();
    }

    // My place in the queue for this item, or 0
    @JSExport @JSProperty
    public int getPlace() { return WebApp.system.getClaims(item.getId()).getPlace(myRollNo); }

    @JSExport @JSProperty
    public int getWaiting() { return WebApp.system.getClaims(item.getId()).size(); }
}
