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

    // Place of this student in the queue. The front is 1, and 0 means not in the queue.
    public int getPlace(String rollNo) {
        int place = 1;
        Node current = front;
        while (current != null) {
            if (current.claim.getRollNo().equalsIgnoreCase(rollNo)) {
                return place;
            }
            place++;
            current = current.next;
        }
        return 0;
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
