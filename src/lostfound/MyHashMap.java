package lostfound;

// Hash map that finds a value by its key. Items are found by ID and accounts by roll number.
// If two keys get the same index, they are linked together in a chain.
public class MyHashMap<K, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    // The size never grows. 101 is enough for a few hundred items.
    @SuppressWarnings("unchecked")   // Java cannot make an array with types in it
    private Node<K, V>[] table = new Node[101];

    // hashCode() of an ID is the ID itself. For text, Java makes a number from the letters.
    // abs() is needed because a negative number would give a negative index
    private int hash(K key) {
        return Math.abs(key.hashCode() % table.length);
    }

    public void put(K key, V value) {
        int index = hash(key);
        Node<K, V> current = table[index];
        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        Node<K, V> node = new Node<>(key, value);
        node.next = table[index];
        table[index] = node;
    }

    // O(1) on average. Returns null if the key is not there.
    public V get(K key) {
        Node<K, V> current = table[hash(key)];
        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public void remove(K key) {
        int index = hash(key);
        Node<K, V> previous = null;
        Node<K, V> current = table[index];
        while (current != null && !current.key.equals(key)) {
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
