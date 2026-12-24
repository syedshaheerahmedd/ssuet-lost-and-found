package lostfound;

// One student's request to get an item back
public class Claim {
    private int id;
    private int itemId;
    private String name;
    private String rollNo;
    private String contact;
    private String proof;
    private ClaimStatus status = ClaimStatus.WAITING;

    public Claim(int id, int itemId, String name, String rollNo, String contact, String proof) {
        this.id = id;
        this.itemId = itemId;
        this.name = name;
        this.rollNo = rollNo;
        this.contact = contact;
        this.proof = proof;
    }

    public int getId() { return id; }
    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public String getRollNo() { return rollNo; }
    public String getContact() { return contact; }
    public String getProof() { return proof; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
}
