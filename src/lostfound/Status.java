package lostfound;

public enum Status {
    LOST("Lost"), FOUND("Found"), RETURNED("Returned");

    private String text;

    Status(String text) {
        this.text = text;
    }

    public String toString() {
        return text;
    }
}
