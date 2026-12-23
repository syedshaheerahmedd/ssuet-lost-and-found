package lostfound;

// Queue of claims. First In First Out, so the earliest claim is checked first.
public class MyQueue {

    private class Node {
        Claim claim;
        Node next;

        Node(Claim claim) {
            this.claim = claim;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    // Adds at the rear. O(1)
    public void enqueue(Claim claim) {
        Node node = new Node(claim);
        if (front == null) {
            front = node;
        } else {
            rear.next = node;
        }
        rear = node;
        size++;
    }

    // Removes from the front. O(1)
    public Claim dequeue() {
        if (front == null) {
            return null;
        }
        Claim claim = front.claim;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return claim;
    }

    public Claim peek() {
        if (front == null) {
            return null;
        }
        return front.claim;
    }

    public int size() {
        return size;
    }

    public boolean hasClaimFor(int itemId) {
        Node current = front;
        while (current != null) {
            if (current.claim.getItemId() == itemId) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // True if this student is already waiting for this item
    public boolean hasClaimFrom(String rollNo, int itemId) {
        Node current = front;
        while (current != null) {
            if (current.claim.getItemId() == itemId && current.claim.getRollNo().equalsIgnoreCase(rollNo)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // Front claim first
    public Claim[] toArray() {
        Claim[] claims = new Claim[size];
        Node current = front;
        for (int i = 0; i < size; i++) {
            claims[i] = current.claim;
            current = current.next;
        }
        return claims;
    }
}
