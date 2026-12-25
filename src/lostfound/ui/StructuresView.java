package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;

// Shows how the data structures hold the items and claims that are in the app now
class StructuresView extends JPanel {
    // Name, what the app uses it for, and how fast it is
    private static final String[][] STRUCTURES = {
        {"Hash map", "Finds an item by its ID without looking at the others.",
            "Find, add and remove are O(1) on average. IDs in the same place are linked in a chain, "
            + "and the table grows when it is more than 75% full."},
        {"Linked list", "Keeps all the items in the order they were reported.",
            "Adding at the end is O(1). Searching by name is O(n), because every item is checked."},
        {"Stack", "Shows the newest reports and undoes the last one.",
            "Last in, first out. Adding (push) and taking off (pop) are O(1)."},
        {"Queue", "Each item has its own queue of claims, so the earliest claim is decided first.",
            "First in, first out. Joining and leaving are O(1)."},
        {"Heap", "Ranks the items that look like a lost or found one, best match on top.",
            "The top is always the highest score. Adding and taking out the best are O(log n)."},
    };

    private DetailsPane text = new DetailsPane();
    private StructureDrawing drawing;

    StructuresView(MainWindow window) {
        super(new BorderLayout(0, 24));
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());
        drawing = new StructureDrawing(window.system);

        JPanel options = Theme.panel(new GridLayout(Theme.phone ? 2 : 1, 0, 8, 8));
        ButtonGroup group = new ButtonGroup();
        for (String[] structure : STRUCTURES) {
            OptionButton button = new OptionButton(structure[0]);
            button.addActionListener(e -> show(structure));
            group.add(button);
            options.add(button);
            if (structure == STRUCTURES[0]) {
                button.setSelected(true);
            }
        }

        RoundPanel card = new RoundPanel();
        card.add(text, BorderLayout.NORTH);
        card.add(Theme.scroll(drawing), BorderLayout.CENTER);
        JPanel center = Theme.panel(new BorderLayout(0, 16));
        center.add(options, BorderLayout.NORTH);
        center.add(card, BorderLayout.CENTER);
        add(Theme.pageTitle("How it works", "The data structures behind the app, live."),
                BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        show(STRUCTURES[0]);
    }

    void refresh() {
        drawing.refresh();
    }

    private void show(String[] structure) {
        text.setText("");
        text.addTitle(structure[1], Theme.HEADING);
        text.addText(structure[2], Theme.BODY, Theme.GREY);
        drawing.show(structure[0]);
    }
}
