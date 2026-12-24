package lostfound;

// An item that may be the same as another one, with a score up to 100
public class Match {
    private Item item;
    private int score;
    private String reason;   // what is similar, like "name, place"

    public Match(Item item, int score, String reason) {
        this.item = item;
        this.score = score;
        this.reason = reason;
    }

    public Item getItem() { return item; }
    public int getScore() { return score; }
    public String getReason() { return reason; }
}
