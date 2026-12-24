package lostfound;

// The account of one student
public class User {
    private String rollNo;
    private String name;

    // The password itself is never kept, only its hash
    private String salt;
    private int rounds;
    private String hash;

    public User(String rollNo, String name, String salt, int rounds, String hash) {
        this.rollNo = rollNo;
        this.name = name;
        this.salt = salt;
        this.rounds = rounds;
        this.hash = hash;
    }

    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
    public String getSalt() { return salt; }
    public int getRounds() { return rounds; }
    public String getHash() { return hash; }
}
