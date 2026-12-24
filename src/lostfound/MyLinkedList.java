package lostfound;

// Linked list of all items, in the order they were reported
public class MyLinkedList {

    private class Node {
        Item item;
        Node next;

        Node(Item item) {
            this.item = item;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    // Adds at the end. O(1) because we keep the tail.
    public void add(Item item) {
        Node node = new Node(item);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    // O(n) because we have to walk through the list to find the item
    public boolean remove(int id) {
        Node previous = null;
        Node current = head;
        while (current != null && current.item.getId() != id) {
            previous = current;
            current = current.next;
        }
        if (current == null) {
            return false;
        }

        if (previous == null) {
            head = current.next;
        } else {
            previous.next = current.next;
        }
        if (current == tail) {
            tail = previous;
        }
        size--;
        return true;
    }

    public int size() {
        return size;
    }

    // Copies the items into an array so they can be shown on screen
    public Item[] toArray() {
        Item[] items = new Item[size];
        Node current = head;
        for (int i = 0; i < size; i++) {
            items[i] = current.item;
            current = current.next;
        }
        return items;
    }
}
