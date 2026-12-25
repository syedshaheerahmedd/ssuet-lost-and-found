package lostfound.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Match;
import lostfound.MyHashMap;
import lostfound.MyHeap;

// Draws one of the data structures with the real data that is in it now
class StructureDrawing extends JComponent {
    private static final int TAG_WIDTH = 64;
    private static final int TAG_HEIGHT = 27;
    private static final int LEVEL_HEIGHT = 78;   // between two levels of the heap

    private LostFoundSystem system;
    private String structure = "Hash map";

    StructureDrawing(LostFoundSystem system) {
        this.system = system;
    }

    void show(String structure) {
        this.structure = structure;
        refresh();
    }

    void refresh() {
        revalidate();
        repaint();
    }

    protected void paintComponent(Graphics g) {
        draw(Theme.smooth(g));
    }

    // Draws on a tiny picture that nobody sees, only to know the height
    public Dimension getPreferredSize() {
        return new Dimension(100, draw(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).getGraphics()));
    }

    // A narrow window needs more lines
    public void setBounds(int x, int y, int width, int height) {
        boolean newWidth = width != getWidth();
        super.setBounds(x, y, width, height);
        if (newWidth) {
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    // Each method returns the height it needs
    private int draw(Graphics g) {
        if (structure.equals("Hash map")) {
            return drawHashMap(g);
        } else if (structure.equals("Linked list")) {
            return drawLinkedList(g);
        } else if (structure.equals("Stack")) {
            return drawStack(g);
        } else if (structure.equals("Queue")) {
            return drawQueues(g);
        } else {
            return drawHeap(g);
        }
    }

    private int drawHashMap(Graphics g) {
        MyHashMap<Integer, Item> map = system.getItemsById();
        int length = map.getTableLength();
        drawText(g, map.size() + " items in " + length + " places. Place = ID % " + length + ".", 0, 14);

        int rows = Theme.phone ? length : 12;
        int columnWidth = Math.max(170, getWidth() / ((length + rows - 1) / rows));
        for (int i = 0; i < length; i++) {
            int x = i / rows * columnWidth;
            int y = 30 + i % rows * 32;
            g.setColor(Theme.BACKGROUND);
            g.fillRoundRect(x, y, 34, TAG_HEIGHT, 8, 8);
            g.setColor(Theme.GREY);
            g.setFont(Theme.SMALL);
            Theme.drawCentered(g, "" + i, x + 17, y + TAG_HEIGHT / 2);
            x += 34;
            for (Object id : map.getChain(i)) {
                drawArrow(g, x + 3, x + 21, y + TAG_HEIGHT / 2);
                drawId(g, (Integer) id, x + 24, y);
                x += 24 + TAG_WIDTH;
            }
        }
        return 30 + Math.min(rows, length) * 32;
    }

    private int drawLinkedList(Graphics g) {
        Item[] items = system.getItems().toArray();
        if (items.length == 0) {
            drawText(g, "There are no items now, so the list is empty.", 0, 14);
            return 30;
        }
        int step = TAG_WIDTH + 30;
        int perRow = Math.max(1, (getWidth() + 30) / step);
        for (int i = 0; i < items.length; i++) {
            int x = i % perRow * step;
            int y = 24 + i / perRow * 58;
            if (i == 0) {
                drawText(g, "head", x + 18, y - 8);
            } else if (i == items.length - 1) {
                drawText(g, "tail", x + 20, y - 8);
            }
            drawId(g, items[i].getId(), x, y);
            if (i < items.length - 1 && i % perRow < perRow - 1) {
                drawArrow(g, x + TAG_WIDTH + 5, x + step - 5, y + TAG_HEIGHT / 2);
            }
        }
        int rows = (items.length + perRow - 1) / perRow;
        return 24 + rows * 58;
    }

    private int drawStack(Graphics g) {
        Item[] items = system.getRecent().getTop(10);
        int y = 4;
        for (Item item : items) {
            drawId(g, item.getId(), 52, y);
            g.setFont(Theme.BODY);
            g.setColor(Theme.TEXT);
            g.drawString(item.getName(), 52 + TAG_WIDTH + 14, y + 18);
            if (item == items[0]) {
                drawText(g, "top", 0, y + 18);
                drawArrow(g, 26, 47, y + TAG_HEIGHT / 2);
            }
            y += 34;
        }
        int hidden = system.getItems().size() - items.length;
        drawText(g, hidden > 0 ? "and " + hidden + " more below" : "bottom of the stack", 52, y + 14);
        return y + 24;
    }

    // One queue for each item. Shows no names, because only the finder may see who claimed the item.
    private int drawQueues(Graphics g) {
        int y = 24;
        for (Item item : system.getItems().toArray()) {
            Claim[] claims = system.getClaims(item.getId()).toArray();
            if (claims.length == 0) {
                continue;
            }
            drawId(g, item.getId(), 0, y);
            int x = TAG_WIDTH + 30;
            drawText(g, "front", x + 22, y - 8);
            for (Claim claim : claims) {
                g.setColor(Theme.backColor(item.getStatus()));
                g.fillRoundRect(x, y, 78, TAG_HEIGHT, 10, 10);
                g.setColor(Theme.textColor(item.getStatus()));
                g.setFont(Theme.SMALL);
                Theme.drawCentered(g, "Claim " + claim.getId(), x + 39, y + TAG_HEIGHT / 2);
                x += 78;
                if (claim != claims[claims.length - 1]) {
                    drawArrow(g, x + 5, x + 21, y + TAG_HEIGHT / 2);
                    x += 26;
                }
            }
            y += 62;
        }
        if (y == 24) {
            drawText(g, "No claims are waiting now, so all the queues are empty.", 0, 14);
        }
        return y;
    }

    private int drawHeap(Graphics g) {
        // The newest item with two matches or more, because one match alone does not look like a heap
        Item item = null;
        MyHeap heap = new MyHeap();
        Item[] items = system.getItems().toArray();
        for (int i = items.length - 1; i >= 0 && heap.size() < 2; i--) {
            MyHeap other = system.findMatches(items[i]);
            if (other.size() > heap.size()) {
                heap = other;
                item = items[i];
            }
        }
        if (item == null) {
            drawText(g, "No lost item looks like a found one now, so the heap is empty.", 0, 14);
            return 30;
        }

        drawText(g, "Matches for item " + item.getId() + ", " + item.getName(), 0, 14);
        int count = Math.min(heap.size(), Theme.phone ? 7 : 15);   // more do not fit on the screen
        Match[] matches = Arrays.copyOf(heap.toArray(), count);
        drawNode(g, matches, 0, 0, Math.min(getWidth(), 620), 30);

        int levels = 0;
        for (int i = count; i > 0; i = i / 2) {   // each level has room for double the matches
            levels++;
        }
        int y = levels * LEVEL_HEIGHT;
        drawText(g, "The same heap as an array:", 0, y + 28);
        for (int i = 0; i < count; i++) {
            int x = i * 44;
            g.setColor(Theme.BORDER);
            g.drawRect(x, y + 40, 44, 30);
            g.setColor(Theme.TEXT);
            Theme.drawCentered(g, "" + matches[i].getScore(), x + 22, y + 55);
            g.setColor(Theme.GREY);
            Theme.drawCentered(g, "" + i, x + 22, y + 82);
        }
        return y + 96;
    }

    // Draws the match in the middle between left and right, and then its children below it
    private void drawNode(Graphics g, Match[] matches, int i, int left, int right, int y) {
        int x = (left + right) / 2;
        drawId(g, matches[i].getItem().getId(), x - TAG_WIDTH / 2, y);
        g.setFont(Theme.SMALL);
        g.setColor(Theme.TEXT);
        Theme.drawCentered(g, "score " + matches[i].getScore(), x, y + 37);

        int childY = y + LEVEL_HEIGHT;
        if (2 * i + 1 < matches.length) {
            g.setColor(Theme.BORDER);
            g.drawLine(x, y + 44, (left + x) / 2, childY);
            drawNode(g, matches, 2 * i + 1, left, x, childY);
        }
        if (2 * i + 2 < matches.length) {
            g.setColor(Theme.BORDER);
            g.drawLine(x, y + 44, (x + right) / 2, childY);
            drawNode(g, matches, 2 * i + 2, x, right, childY);
        }
    }

    private void drawId(Graphics g, int id, int x, int y) {
        Theme.drawTag(g, x, y, TAG_WIDTH, TAG_HEIGHT);
        g.setFont(Theme.idFont(12.5f));
        g.setColor(Theme.TAG_TEXT);
        Theme.drawCentered(g, "" + id, x + TAG_WIDTH / 2 + 6, y + TAG_HEIGHT / 2);
    }

    private void drawText(Graphics g, String text, int x, int y) {
        g.setFont(Theme.SMALL);
        g.setColor(Theme.GREY);
        g.drawString(text, x, y);
    }

    private void drawArrow(Graphics g, int from, int to, int y) {
        g.setColor(Theme.GREY);
        g.drawLine(from, y, to, y);
        g.drawPolyline(new int[] {to - 4, to, to - 4}, new int[] {y - 4, y, y + 4}, 3);
    }
}
