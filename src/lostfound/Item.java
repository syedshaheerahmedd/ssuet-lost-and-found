package lostfound;

import java.time.LocalDate;

// One lost or found item
public class Item {
    public static final String[] CATEGORIES = {
        "Electronics", "Bags", "Cards and documents", "Keys", "Books and notes", "Clothing", "Other"};

    private int id;
    private Status status;
    private String name;
    private String category;
    private String description;
    private String location;
    private LocalDate date;
    private String reporterName;
    private String reporterContact;
    private String reporterRollNo;   // empty if the reporter has no account, like in the sample items
    private String finderName = "";
    private String finderRollNo = "";
    private Claim returnedTo;   // null until the item is returned

    public Item(int id, Status status, String name, String category, String description,
                String location, LocalDate date, String reporterName, String reporterContact, String reporterRollNo) {
        this.id = id;
        this.status = status;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.reporterName = reporterName;
        this.reporterContact = reporterContact;
        this.reporterRollNo = reporterRollNo;
    }

    public int getId() { return id; }
    public Status getStatus() { return status; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public LocalDate getDate() { return date; }
    public String getReporterName() { return reporterName; }
    public String getReporterContact() { return reporterContact; }
    public String getReporterRollNo() { return reporterRollNo; }
    public String getFinderName() { return finderName; }
    public String getFinderRollNo() { return finderRollNo; }
    public Claim getReturnedTo() { return returnedTo; }

    public void setStatus(Status status) { this.status = status; }

    // The finder has the item and decides who gets it
    public void setFinder(String name, String rollNo) {
        finderName = name;
        finderRollNo = rollNo;
    }

    // Remembers which student got the item
    public void returnTo(Claim claim) {
        status = Status.RETURNED;
        returnedTo = claim;
        claim.setStatus(ClaimStatus.APPROVED);
    }

    public String toString() {
        return id + " " + name + ", " + location + ", " + status;
    }
}
