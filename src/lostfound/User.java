package lostfound;

// One account. Staff can decide claims, students can report and claim items.
public class User {
    private String rollNo;
    private String name;
    private boolean staff;

    // The password itself is never kept, only its hash
    private String salt;
    private int rounds;
    private String hash;

    public User(String rollNo, String name, boolean staff, String salt, int rounds, String hash) {
        this.rollNo = rollNo;
        this.name = name;
        this.staff = staff;
        this.salt = salt;
        this.rounds = rounds;
        this.hash = hash;
    }

    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
    public boolean isStaff() { return staff; }
    public String getSalt() { return salt; }
    public int getRounds() { return rounds; }
    public String getHash() { return hash; }
}
