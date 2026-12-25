package lostfound;

import org.teavm.jso.JSExport;
import org.teavm.jso.JSProperty;

// One claim. The page only gets claims that this student made, or can decide.
public class WebClaim {
    private Claim claim;
    private Item item;   // null if the report was undone

    WebClaim(Claim claim) {
        this.claim = claim;
        this.item = WebApp.system.findItem(claim.getItemId());
    }

    @JSExport @JSProperty
    public int getId() { return claim.getId(); }

    @JSExport @JSProperty
    public int getItemId() { return claim.getItemId(); }

    @JSExport @JSProperty
    public String getName() { return claim.getName(); }

    @JSExport @JSProperty
    public String getRollNo() { return claim.getRollNo(); }

    @JSExport @JSProperty
    public String getContact() { return claim.getContact(); }

    @JSExport @JSProperty
    public String getProof() { return claim.getProof(); }

    @JSExport @JSProperty
    public String getStatus() { return claim.getStatus().name(); }

    @JSExport @JSProperty
    public int getPlace() {
        return item == null ? 0 : WebApp.system.getClaims(item.getId()).getPlace(claim.getRollNo());
    }

    @JSExport @JSProperty
    public String getItemName() { return item == null ? "Removed report" : item.getName(); }

    @JSExport @JSProperty
    public String getItemStatus() { return item == null ? "" : item.getStatus().name(); }

    // The description of the item, so the student who decides can compare it with the proof
    @JSExport @JSProperty
    public String getItemDescription() {
        return claim.getStatus() == ClaimStatus.WAITING && !isMyClaim() ? item.getDescription() : "";
    }

    // Who reported the item as lost, if someone else found it
    @JSExport @JSProperty
    public String getOwner() {
        if (item == null || item.getReporterRollNo().isEmpty()
                || item.getReporterRollNo().equals(item.getFinderRollNo())) {
            return "";
        }
        return item.getReporterName() + ", " + item.getReporterRollNo();
    }

    // Who has the item, for the student who got it
    @JSExport @JSProperty
    public String getHolder() {
        if (item == null) {
            return "";
        }
        return item.getFinderName().isEmpty() ? item.getReporterName() : item.getFinderName();
    }

    private boolean isMyClaim() {
        return claim.getRollNo().equalsIgnoreCase(WebApp.system.getUser().getRollNo());
    }
}
