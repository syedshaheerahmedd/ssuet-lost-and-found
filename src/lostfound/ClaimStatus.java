package lostfound;

public enum ClaimStatus {
    WAITING("Waiting"), APPROVED("Approved"), REJECTED("Not approved");

    private String text;

    ClaimStatus(String text) {
        this.text = text;
    }

    public String toString() {
        return text;
    }
}
