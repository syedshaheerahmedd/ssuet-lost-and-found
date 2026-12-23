package lostfound;

// Stack of reported items. Last In First Out, so the newest report is on top.
public class MyStack {

    private class Node {
        Item item;
        Node next;

        Node(Item item) {
            this.item = item;
        }
    }

    private Node top;
    private int size;

    // O(1)
    public void push(Item item) {
        Node node = new Node(item);
        node.next = top;
        top = node;
        size++;
    }

    // O(1)
    public Item pop() {
        if (top == null) {
            return null;
        }
        Item item = top.item;
        top = top.next;
        size--;
        return item;
    }

    public Item peek() {
        if (top == null) {
            return null;
        }
        return top.item;
    }

    // Returns the newest items, at most "count" of them
    public Item[] getTop(int count) {
        if (count > size) {
            count = size;
        }
        Item[] items = new Item[count];
        Node current = top;
        for (int i = 0; i < count; i++) {
            items[i] = current.item;
            current = current.next;
        }
        return items;
    }
}
