package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import lostfound.Item;
import lostfound.Match;
import lostfound.MyHeap;

// The best matches of an item, best first. A click opens the item.
class MatchList extends JPanel {
    private String emptyText;
    private Consumer<Item> onClick;

    MatchList(String emptyText, Consumer<Item> onClick) {
        this.emptyText = emptyText;
        this.onClick = onClick;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    // Takes the best ones out of the heap, at most "count" of them
    void setMatches(MyHeap heap, int count) {
        removeAll();
        String shown = " ";
        while (heap.size() > 0 && getComponentCount() < count) {
            Match match = heap.removeBest();
            // One item can match two reports of the same student
            if (!shown.contains(" " + match.getItem().getId() + " ")) {
                shown += match.getItem().getId() + " ";
                add(createRow(match));
            }
        }
        if (getComponentCount() == 0) {
            DetailsPane text = new DetailsPane();
            text.addText(emptyText, Theme.BODY, Theme.GREY);
            add(text);
        }
        revalidate();
        repaint();
    }

    private CardButton createRow(Match match) {
        Item item = match.getItem();
        boolean strong = match.getScore() >= 80;
        String likeness = (strong ? "Strong: " : "Possible: ") + match.getReason();

        TagLabel tag = new TagLabel(60, 25);
        tag.setId(item.getId());
        JPanel text = Theme.panel(new GridLayout(3, 1));
        text.add(Theme.label(item.getName(), Theme.STRONG, Theme.TEXT));
        text.add(Theme.label(item.getLocation(), Theme.SMALL, Theme.GREY));
        text.add(Theme.label(likeness, Theme.SMALL, strong ? Theme.GREEN : Theme.GREY));

        CardButton row = new CardButton(item + ", " + likeness, Color.WHITE, Theme.BACKGROUND);
        row.add(tag, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.addActionListener(e -> onClick.accept(item));
        return row;
    }
}
