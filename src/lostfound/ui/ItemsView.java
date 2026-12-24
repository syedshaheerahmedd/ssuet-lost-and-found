package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.MyHeap;
import lostfound.Status;

// Search and filters, the items that fit, and the details of one item.
// On a phone the details take the place of the list.
class ItemsView extends JPanel {
    private MainWindow window;
    private LostFoundSystem system;

    private SearchBox searchBox = new SearchBox("Search by name, place or item ID");
    private OptionButton allButton = new OptionButton("All");
    private Status chosenStatus = null;   // null shows all of them
    private OptionButton[] statusButtons = new OptionButton[Status.values().length];
    private DropDown categoryBox = new DropDown(new String[] {"All categories", "Electronics", "Bags",
        "Cards and documents", "Keys", "Books and notes", "Clothing", "Other"});

    private ItemList itemList = new ItemList("Nothing fits. Try fewer words or another filter.");
    private JLabel countLabel = Theme.label("", Theme.SMALL, Theme.GREY);
    private RoundLabel structure = new RoundLabel("LinkedList", Theme.GREY, Theme.BACKGROUND);
    private JPanel filters = Theme.panel(new BorderLayout(12, 8));
    private RoundPanel listCard = new RoundPanel();
    private RoundPanel detailsCard = new RoundPanel();

    private JPanel tagPanel = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private TagLabel tag = new TagLabel(96, 39);
    private StatusLabel status = new StatusLabel();
    private DetailsPane details = new DetailsPane();
    private JPanel matchTitle = Theme.cardTitle("Possible matches", "Heap");
    private MatchList matches;
    private RoundButton foundButton = new RoundButton("I found this item", "check", Theme.NAVY);
    private RoundButton claimButton = new RoundButton("Claim this item", "person", Theme.NAVY);

    ItemsView(MainWindow window) {
        super(new BorderLayout(0, 20));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());

        createFilters();
        itemList.addListSelectionListener(e -> showDetails());
        JPanel top = Theme.panel(new BorderLayout());
        JPanel title = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        title.add(Theme.label("Newest first", Theme.HEADING, Theme.TEXT));
        title.add(Box.createHorizontalStrut(10));
        title.add(structure);
        top.add(title, BorderLayout.WEST);
        top.add(countLabel, BorderLayout.EAST);
        listCard.add(top, BorderLayout.NORTH);
        listCard.add(Theme.scroll(itemList), BorderLayout.CENTER);
        createDetailsCard();

        JPanel lists = Theme.panel(new BorderLayout(16, 0));
        lists.add(listCard, BorderLayout.CENTER);
        lists.add(detailsCard, Theme.phone ? BorderLayout.NORTH : BorderLayout.EAST);
        JPanel center = Theme.panel(new BorderLayout(0, 16));
        center.add(filters, BorderLayout.NORTH);
        center.add(lists, BorderLayout.CENTER);

        add(Theme.pageTitle("All items", "Find your item, then open it to claim it."), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private void createFilters() {
        // The text cursor moves with every letter, also with the keyboard of a phone
        searchBox.addCaretListener(e -> showItems());
        categoryBox.addActionListener(e -> showItems());
        categoryBox.getAccessibleContext().setAccessibleName("Category");

        JPanel options = Theme.panel(new GridLayout(1, 4, 8, 0));
        ButtonGroup group = new ButtonGroup();
        addOption(allButton, null, group, options);
        for (Status choice : Status.values()) {
            statusButtons[choice.ordinal()] = new OptionButton(choice.toString());
            addOption(statusButtons[choice.ordinal()], choice, group, options);
        }
        allButton.setSelected(true);

        if (Theme.phone) {
            filters.add(searchBox, BorderLayout.NORTH);
            filters.add(options, BorderLayout.CENTER);
            filters.add(categoryBox, BorderLayout.SOUTH);
        } else {
            JPanel right = Theme.panel(new BorderLayout(12, 0));
            options.setPreferredSize(new Dimension(440, 40));
            right.add(options, BorderLayout.CENTER);
            right.add(categoryBox, BorderLayout.EAST);
            filters.add(searchBox, BorderLayout.CENTER);
            filters.add(right, BorderLayout.EAST);
        }
    }

    private void addOption(OptionButton button, Status choice, ButtonGroup group, JPanel panel) {
        button.addActionListener(e -> {
            chosenStatus = choice;
            showItems();
        });
        group.add(button);
        panel.add(button);
    }

    private void createDetailsCard() {
        foundButton.addActionListener(e -> markFound());
        claimButton.addActionListener(e -> new ClaimDialog(window, itemList.getSelectedValue()).setVisible(true));
        matches = new MatchList("", this::selectItem);

        tagPanel.add(tag);
        tagPanel.add(Box.createHorizontalStrut(12));
        tagPanel.add(status);
        JPanel top = Theme.panel(new BorderLayout(0, 14));
        top.add(tagPanel, BorderLayout.CENTER);
        if (Theme.phone) {
            RoundButton backButton = new RoundButton("Back to the list", "back", Color.WHITE);
            backButton.addActionListener(e -> itemList.clearSelection());
            top.add(backButton, BorderLayout.NORTH);
        } else {
            detailsCard.setPreferredSize(new Dimension(360, 0));
        }

        JPanel text = Theme.panel(new BorderLayout(0, 4));
        text.add(details, BorderLayout.NORTH);
        text.add(matchTitle, BorderLayout.CENTER);
        text.add(matches, BorderLayout.SOUTH);
        // Only one of the two buttons is visible at a time
        JPanel buttons = Theme.panel(new BorderLayout());
        buttons.add(foundButton, BorderLayout.NORTH);
        buttons.add(claimButton, BorderLayout.SOUTH);

        detailsCard.add(top, BorderLayout.NORTH);
        detailsCard.add(Theme.phone ? text : Theme.scrollPage(text), BorderLayout.CENTER);
        detailsCard.add(buttons, BorderLayout.SOUTH);
    }

    // Shows the items that fit the search and the filters
    private void showItems() {
        Item selected = itemList.getSelectedValue();
        String text = searchBox.getText().trim();
        // A whole ID is found by the hash map in one step. Everything else has to check the whole list.
        Item exact = text.matches("\\d{1,9}") ? system.findItem(Integer.parseInt(text)) : null;
        if (exact != null) {
            itemList.setListData(new Item[] {exact});
            selected = Theme.phone ? null : exact;
        } else {
            int category = categoryBox.getSelectedIndex();
            itemList.setListData(system.search(text, chosenStatus,
                    category == 0 ? null : (String) categoryBox.getSelectedItem()));
        }
        structure.setText(exact != null ? "HashMap" : "LinkedList");
        int count = itemList.getModel().getSize();
        countLabel.setText(count == 1 ? "1 item" : count + " items");
        itemList.setSelectedValue(selected, !Theme.phone);
        showDetails();
    }

    void showStatus(Status choice) {
        clearFilters();
        statusButtons[choice.ordinal()].setSelected(true);
        chosenStatus = choice;
        itemList.clearSelection();
        showItems();
    }

    private void clearFilters() {
        chosenStatus = null;
        allButton.setSelected(true);
        categoryBox.setSelectedIndex(0);
        searchBox.setText("");
    }

    void selectItem(Item item) {
        clearFilters();
        showItems();
        itemList.setSelectedValue(item, !Theme.phone);
    }

    private void markFound() {
        Item item = itemList.getSelectedValue();
        boolean owner = item.getReporterRollNo().equals(system.getUser().getRollNo());
        String text = owner ? "It will be marked as returned to you. This cannot be undone."
                : "Claims for it will come to you, and you decide who gets it. This cannot be undone.";
        if (!ConfirmDialog.ask(window, owner ? "Is it back with you?" : "Did you find it?", text, "Yes", Theme.NAVY)) {
            return;
        }
        system.markFound(item.getId());
        window.refresh();
        window.showMessage(item.getStatus() == Status.RETURNED
                ? item.getName() + " is back with you." : "Thank you. " + item.getName() + " is marked as found.");
    }

    void refresh() {
        showItems();
    }

    private void showDetails() {
        Item item = itemList.getSelectedValue();
        String rollNo = system.getUser().getRollNo();
        boolean mine = item != null && item.getStatus() == Status.FOUND && system.isFinder(item);
        int place = item == null ? 0 : getPlace(item, rollNo);
        if (Theme.phone) {
            filters.setVisible(item == null);
            listCard.setVisible(item == null);
            detailsCard.setVisible(item != null);
        }
        // Starts at the top, after the new text has its place
        SwingUtilities.invokeLater(() -> {
            (Theme.phone ? this : details).scrollRectToVisible(new Rectangle(1, 1));
        });
        tagPanel.setVisible(item != null);
        foundButton.setVisible(item != null && item.getStatus() == Status.LOST);
        claimButton.setVisible(item != null && item.getStatus() == Status.FOUND && place == 0 && !mine);
        matchTitle.setVisible(false);
        matches.setVisible(false);
        details.setText("");
        if (item == null) {
            details.addDetail("No item selected", "Pick one from the list to see more.");
            return;
        }

        tag.setId(item.getId());
        status.setStatus(item.getStatus());
        foundButton.setText(item.getReporterRollNo().equals(rollNo) ? "I got it back" : "I found this item");
        details.addTitle(item.getName(), Theme.SUBTITLE);
        if (mine) {
            int waiting = system.getClaims(item.getId()).size();
            details.addDetail("You have this item", waiting == 0 ? "Nobody has claimed it yet."
                    : waiting + " waiting on the Claims page.");
        }
        if (place > 0) {
            details.addDetail("Your claim", "Number " + place + " in the queue.");
        }
        if (item.getStatus() == Status.RETURNED) {
            Claim claim = item.getReturnedTo();
            details.addDetail("Returned to", claim.getName() + ", " + claim.getRollNo());
        }
        details.addDetail("Place and date", item.getLocation() + ", " + item.getDate().format(Theme.DATE));
        details.addDetail("Category", item.getCategory());
        if (item.getStatus() == Status.FOUND && !mine) {
            // Otherwise anyone could copy it into a false claim
            details.addDetail("Description", "Hidden. The owner must describe the item in the claim.");
        } else if (!item.getDescription().isEmpty()) {
            details.addDetail("Description", item.getDescription());
        }
        details.addDetail("Reported by", item.getReporterName() + ", " + item.getReporterContact());
        if (!item.getFinderRollNo().isEmpty() && !item.getFinderRollNo().equals(item.getReporterRollNo())) {
            details.addDetail("Found by", item.getFinderName() + ", " + item.getFinderRollNo());
        }

        MyHeap heap = system.findMatches(item);
        matchTitle.setVisible(heap.size() > 0);
        matches.setVisible(heap.size() > 0);
        matches.setMatches(heap, 3);
    }

    // Place of this student in the queue of the item, or 0 if they did not claim it
    private int getPlace(Item item, String rollNo) {
        Claim[] claims = system.getClaims(item.getId()).toArray();
        for (int i = 0; i < claims.length; i++) {
            if (claims[i].getRollNo().equalsIgnoreCase(rollNo)) {
                return i + 1;
            }
        }
        return 0;
    }
}
