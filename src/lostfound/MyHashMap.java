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

    private Node<K, V>[] table = newTable(11);
    private int size;

    @SuppressWarnings("unchecked")   // Java cannot make an array with types in it
    private Node<K, V>[] newTable(int length) {
        return new Node[length];
    }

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
        size++;
        if (size > table.length * 3 / 4) {
            grow();
        }
    }

    // A full table has long chains, which are slow to search. So when it is more than 75% full,
    // everything moves to a table of about double the size, where each key gets a new index.
    private void grow() {
        Node<K, V>[] old = table;
        table = newTable(old.length * 2 + 1);
        for (Node<K, V> current : old) {
            while (current != null) {
                Node<K, V> next = current.next;
                int index = hash(current.key);
                current.next = table[index];
                table[index] = current;
                current = next;
            }
        }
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
        size--;
    }

    public int size() {
        return size;
    }

    public int getTableLength() {
        return table.length;
    }

    // The keys that share this index, to draw the table on screen
    public Object[] getChain(int index) {
        int count = 0;
        for (Node<K, V> node = table[index]; node != null; node = node.next) {
            count++;
        }
        Object[] keys = new Object[count];
        Node<K, V> current = table[index];
        for (int i = 0; i < count; i++) {
            keys[i] = current.key;
            current = current.next;
        }
        return keys;
    }
}
