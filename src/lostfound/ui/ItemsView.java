package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import javax.swing.Box;
import javax.swing.JPanel;
import javax.swing.JTextField;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// All items (linked list), search by ID (hash map) and the details of one item
class ItemsView extends JPanel {
    private MainWindow window;
    private LostFoundSystem system;

    private ItemList itemList = new ItemList();
    private JTextField searchBox = new JTextField(10);
    private Field searchField = new Field("Search by item ID", "The ID is on the item's tag.", searchBox);
    private JPanel tagPanel = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private TagLabel tag = new TagLabel(96, 39);
    private StatusLabel status = new StatusLabel();
    private DetailsPane details = new DetailsPane();
    private RoundButton foundButton = new RoundButton("Mark as found", "check", Theme.NAVY);
    private RoundButton claimButton = new RoundButton("Submit a claim", "person", Theme.NAVY);

    ItemsView(MainWindow window) {
        super(new BorderLayout(0, 24));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());

        itemList.addListSelectionListener(e -> showDetails());
        RoundPanel listCard = new RoundPanel();
        listCard.add(Theme.cardTitle("Items in report order", "LinkedList"), BorderLayout.NORTH);
        listCard.add(Theme.scroll(itemList), BorderLayout.CENTER);

        JPanel right = Theme.panel(new BorderLayout(0, 16));
        if (!Theme.phone) {
            right.setPreferredSize(new Dimension(340, 0));
        }
        right.add(createSearchCard(), BorderLayout.NORTH);
        right.add(createDetailsCard(), BorderLayout.CENTER);

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(listCard, BorderLayout.CENTER);
        // The list can be long, so on a phone the search and the details are above it
        center.add(right, Theme.phone ? BorderLayout.NORTH : BorderLayout.EAST);

        add(Theme.pageTitle("All items", "Select an item to claim it or mark it as found."),
                BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createSearchCard() {
        RoundButton searchButton = new RoundButton("Search", Theme.NAVY);
        searchButton.addActionListener(e -> search());
        searchBox.addActionListener(e -> search());   // pressing Enter

        JPanel top = Theme.panel(new BorderLayout());
        top.add(Theme.cardTitle("Find an item", "HashMap"), BorderLayout.WEST);
        top.add(searchButton, BorderLayout.EAST);

        RoundPanel card = new RoundPanel();
        card.add(top, BorderLayout.NORTH);
        card.add(searchField, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDetailsCard() {
        foundButton.addActionListener(e -> markFound());
        claimButton.addActionListener(e -> new ClaimDialog(window, itemList.getSelectedValue()).setVisible(true));

        tagPanel.add(tag);
        tagPanel.add(Box.createHorizontalStrut(12));
        tagPanel.add(status);
        // Only one of the two buttons is visible at a time
        JPanel buttons = Theme.panel(new BorderLayout());
        buttons.add(foundButton, BorderLayout.NORTH);
        buttons.add(claimButton, BorderLayout.SOUTH);

        RoundPanel card = new RoundPanel();
        card.add(tagPanel, BorderLayout.NORTH);
        card.add(Theme.scroll(details), BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private void search() {
        int id;
        try {
            id = Integer.parseInt(searchField.getText());
        } catch (NumberFormatException e) {
            searchField.showError("Enter a whole number.");
            return;
        }

        Item item = system.findItem(id);
        if (item == null) {
            itemList.clearSelection();
            searchField.showError("Item not found.");
        } else {
            selectItem(item);
        }
    }

    void selectItem(Item item) {
        searchField.clearError();
        itemList.setSelectedValue(item, !Theme.phone);
    }

    private void markFound() {
        Item item = itemList.getSelectedValue();
        system.markFound(item.getId());
        window.refresh();
        window.showMessage("Item " + item.getId() + " is marked as found.");
    }

    void refresh() {
        Item selected = itemList.getSelectedValue();
        itemList.setListData(system.getItems().toArray());
        itemList.setSelectedValue(selected, !Theme.phone);
        showDetails();
    }

    private void showDetails() {
        Item item = itemList.getSelectedValue();
        boolean claimed = item != null && system.getClaims().hasClaimFrom(system.getUser().getRollNo(), item.getId());
        tagPanel.setVisible(item != null);
        tagPanel.scrollRectToVisible(new Rectangle(1, 1));   // on a phone, goes up to the details
        foundButton.setVisible(item != null && item.getStatus() == Status.LOST);
        claimButton.setVisible(item != null && item.getStatus() == Status.FOUND && !claimed);
        details.setText("");
        if (item == null) {
            details.addDetail("No item selected", "Pick one from the list.");
            return;
        }

        tag.setId(item.getId());
        status.setStatus(item.getStatus());
        details.addTitle(item.getName(), Theme.SUBTITLE);
        if (claimed) {
            details.addDetail("Your claim", "Waiting in the queue.");
        }
        if (item.getStatus() == Status.RETURNED) {
            Claim claim = item.getReturnedTo();
            details.addDetail("Returned to", claim.getName() + ", " + claim.getRollNo());
        }
        if (item.getStatus() == Status.FOUND) {
            // Otherwise anyone could copy it into a false claim
            details.addDetail("Description", "Hidden. The owner must describe the item in the claim.");
        } else if (!item.getDescription().isEmpty()) {
            details.addDetail("Description", item.getDescription());
        }
        details.addDetail("Category", item.getCategory());
        details.addDetail("Location", item.getLocation());
        details.addDetail("Date", item.getDate().format(Theme.DATE));
        details.addDetail("Reported by", item.getReporterName() + ", " + item.getReporterContact());
    }
}
