package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.MyQueue;
import lostfound.Status;

// The front claim of one item, and all the claims this student can decide
class ClaimsView extends JPanel {
    private MainWindow window;
    private LostFoundSystem system;

    private JLabel title = Theme.label("", Theme.SUBTITLE, Theme.TEXT);
    private TagLabel tag = new TagLabel(96, 39);
    private StatusLabel status = new StatusLabel();
    private DetailsPane itemDetails = new DetailsPane();
    private DetailsPane claimDetails = new DetailsPane();
    private JLabel advice = Theme.label("", Theme.BODY, Theme.GREY);
    private RoundButton approveButton = new RoundButton("Approve and return item", "check", Theme.NAVY);
    private RoundButton rejectButton = new RoundButton("Reject claim", "cross", Color.WHITE);
    private JList<Claim> claimList = new JList<>();

    ClaimsView(MainWindow window) {
        super(new BorderLayout(0, 24));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());

        claimList.setCellRenderer(new ClaimRow(system));
        claimList.setFixedCellHeight(62);
        claimList.setFixedCellWidth(100);   // the list still stretches to fill the card
        claimList.setCursor(new Cursor(Cursor.HAND_CURSOR));
        claimList.addListSelectionListener(e -> showClaim());
        RoundPanel queueCard = new RoundPanel();
        if (!Theme.phone) {
            queueCard.setPreferredSize(new Dimension(320, 0));
        }
        queueCard.add(Theme.cardTitle("Waiting for you", "Queue"), BorderLayout.NORTH);
        queueCard.add(Theme.scroll(claimList), BorderLayout.CENTER);

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(createFrontCard(), BorderLayout.CENTER);
        center.add(queueCard, Theme.side());
        add(Theme.pageTitle("Claims", "You decide claims for items you found, earliest first."), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createFrontCard() {
        approveButton.addActionListener(e -> decide(true));
        rejectButton.addActionListener(e -> decide(false));

        JPanel top = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.add(title);
        top.add(Box.createHorizontalStrut(12));
        top.add(tag);
        if (!Theme.phone) {
            top.add(Box.createHorizontalStrut(12));
            top.add(status);
        }

        JPanel middle = Theme.panel(Theme.phone ? new BorderLayout(0, 8) : new GridLayout(1, 2, 24, 0));
        middle.add(Theme.scroll(itemDetails), BorderLayout.NORTH);
        middle.add(Theme.scroll(claimDetails), BorderLayout.CENTER);

        JPanel buttons = Theme.panel(new BorderLayout(0, 8));
        if (Theme.phone) {
            buttons.add(approveButton, BorderLayout.NORTH);
            buttons.add(rejectButton, BorderLayout.SOUTH);
        } else {
            buttons.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
            buttons.add(rejectButton);
            buttons.add(Box.createHorizontalStrut(10));
            buttons.add(approveButton);
        }
        JPanel bottom = Theme.panel(new BorderLayout(0, 12));
        bottom.add(advice, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        RoundPanel card = new RoundPanel();
        card.add(top, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void decide(boolean approve) {
        Claim claim = claimList.getSelectedValue();
        String item = system.findItem(claim.getItemId()).getName();
        if (approve && !ConfirmDialog.ask(window, "Give it to " + claim.getName() + "?",
                item + " will be marked as returned. This cannot be undone.", "Approve", Theme.NAVY)) {
            return;
        }
        boolean returned = system.processNextClaim(claim.getItemId(), approve);
        window.refresh();
        if (returned) {
            window.showMessage("Item " + claim.getItemId() + " is returned to " + claim.getName() + ".");
        } else {
            window.showMessage("Claim " + claim.getId() + " is rejected.");
        }
    }

    void refresh() {
        Claim old = claimList.getSelectedValue();
        MyQueue claims = system.getClaimsToDecide();
        claimList.setListData(claims.toArray());
        // Stays on the same item while it has claims
        claimList.setSelectedValue(old == null ? null : system.getClaims(old.getItemId()).peek(), false);
        if (claimList.isSelectionEmpty()) {
            claimList.setSelectedValue(claims.peek(), false);
        }
        showClaim();
    }

    private void showClaim() {
        Claim claim = claimList.getSelectedValue();
        if (claim != null && claim != system.getClaims(claim.getItemId()).peek()) {
            // A later claim has to wait, so this goes to the front claim of the item
            claimList.setSelectedValue(system.getClaims(claim.getItemId()).peek(), false);
            return;
        }

        title.scrollRectToVisible(new Rectangle(1, 1));   // on a phone, goes up to the claim
        itemDetails.setText("");
        claimDetails.setText("");
        tag.setVisible(claim != null);
        status.setVisible(claim != null);
        rejectButton.setVisible(claim != null);
        approveButton.setVisible(claim != null);
        if (claim == null) {
            title.setText("No claims for you");
            advice.setText("");
            itemDetails.addDetail("Your items", "Claims for items you found will wait here.");
            itemDetails.addDetail("Something is yours?", "Open it in All items and submit a claim.");
            return;
        }

        Item item = system.findItem(claim.getItemId());
        title.setText("Claim " + claim.getId() + " for item");
        tag.setId(item.getId());
        status.setStatus(item.getStatus());

        itemDetails.addTitle("The item", Theme.HEADING);
        itemDetails.addDetail("Name", item.getName());
        itemDetails.addDetail("Description", item.getDescription().isEmpty() ? "None given" : item.getDescription());
        itemDetails.addDetail("Location", item.getLocation());
        itemDetails.addDetail("Date", item.getDate().format(Theme.DATE));
        if (!item.getReporterRollNo().isEmpty() && !item.getReporterRollNo().equals(item.getFinderRollNo())) {
            itemDetails.addDetail("Reported lost by", item.getReporterName() + ", " + item.getReporterRollNo());
        }

        claimDetails.addTitle("The student", Theme.HEADING);
        claimDetails.addDetail("Name", claim.getName());
        claimDetails.addDetail("Roll number", claim.getRollNo());
        claimDetails.addDetail("Contact", claim.getContact());
        claimDetails.addDetail("Proof of ownership", claim.getProof());

        if (item.getStatus() == Status.RETURNED) {
            approveButton.setVisible(false);
            advice.setText("This item is already returned, so reject this.");
        } else {
            advice.setText("Does the proof fit the description of the item?");
        }
    }
}
