package lostfound;

// Hash map that finds an item by its ID.
// If two IDs get the same index, they are linked together in a chain.
public class MyHashMap {

    private class Node {
        int id;
        Item item;
        Node next;

        Node(int id, Item item) {
            this.id = id;
            this.item = item;
        }
    }

    // The size never grows. 101 is enough for a few hundred items.
    private Node[] table = new Node[101];

    // abs() is needed because a negative ID would give a negative index
    private int hash(int id) {
        return Math.abs(id % table.length);
    }

    public void put(int id, Item item) {
        int index = hash(id);
        Node current = table[index];
        while (current != null) {
            if (current.id == id) {
                current.item = item;
                return;
            }
            current = current.next;
        }

        Node node = new Node(id, item);
        node.next = table[index];
        table[index] = node;
    }

    // O(1) on average. Returns null if the ID is not there.
    public Item get(int id) {
        Node current = table[hash(id)];
        while (current != null) {
            if (current.id == id) {
                return current.item;
            }
            current = current.next;
        }
        return null;
    }

    public void remove(int id) {
        int index = hash(id);
        Node previous = null;
        Node current = table[index];
        while (current != null && current.id != id) {
            previous = current;
            current = current.next;
        }
        if (current == null) {
            return;
        }

        if (previous == null) {
            table[index] = current.next;
        } else {
            previous.next = current.next;
        }
    }
}
