package lostfound;

import java.time.LocalDate;

// One lost or found item
public class Item {
    private int id;
    private Status status;
    private String name;
    private String category;
    private String description;
    private String location;
    private LocalDate date;
    private String reporterName;
    private String reporterContact;
    private Claim returnedTo;   // null until the item is returned

    public Item(int id, Status status, String name, String category, String description,
                String location, LocalDate date, String reporterName, String reporterContact) {
        this.id = id;
        this.status = status;
        this.name = name;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.reporterName = reporterName;
        this.reporterContact = reporterContact;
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
    public Claim getReturnedTo() { return returnedTo; }

    public void setStatus(Status status) { this.status = status; }

    // Remembers which student got the item
    public void returnTo(Claim claim) {
        status = Status.RETURNED;
        returnedTo = claim;
    }

    public String toString() {
        return id + " " + name + ", " + location + ", " + status;
    }
}
