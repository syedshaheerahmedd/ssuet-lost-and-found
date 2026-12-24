package lostfound;

import java.util.Arrays;

// Max heap of matches, kept in an array. The best match is always at index 0.
// The children of index i are at 2i + 1 and 2i + 2.
public class MyHeap {
    private Match[] matches = new Match[7];
    private int size;

    // Adds at the end and moves it up while it is better than its parent. O(log n)
    public void add(Match match) {
        if (size == matches.length) {
            matches = Arrays.copyOf(matches, size * 2 + 1);
        }
        matches[size] = match;
        int i = size;
        size++;
        while (i > 0 && isBetter(i, (i - 1) / 2)) {
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    // Takes out the best match. The last one goes to the top and moves down. O(log n)
    public Match removeBest() {
        if (size == 0) {
            return null;
        }
        Match best = matches[0];
        size--;
        matches[0] = matches[size];
        matches[size] = null;

        int i = 0;
        while (true) {
            int biggest = i;
            for (int child = 2 * i + 1; child <= 2 * i + 2; child++) {
                if (child < size && isBetter(child, biggest)) {
                    biggest = child;
                }
            }
            if (biggest == i) {
                return best;
            }
            swap(i, biggest);
            i = biggest;
        }
    }

    public int size() {
        return size;
    }

    // In the order of the array, which is not sorted
    public Match[] toArray() {
        return Arrays.copyOf(matches, size);
    }

    // If the scores are the same, the newer item is better
    private boolean isBetter(int a, int b) {
        if (matches[a].getScore() != matches[b].getScore()) {
            return matches[a].getScore() > matches[b].getScore();
        }
        return matches[a].getItem().getId() > matches[b].getItem().getId();
    }

    private void swap(int a, int b) {
        Match match = matches[a];
        matches[a] = matches[b];
        matches[b] = match;
    }
}
