package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// The front claim next to its item, and the rest of the queue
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

        claimList.setCellRenderer(new ClaimRow());
        claimList.setFixedCellHeight(62);
        claimList.setFixedCellWidth(100);   // the list still stretches to fill the card
        claimList.setFocusable(false);
        RoundPanel queueCard = new RoundPanel();
        if (!Theme.phone) {
            queueCard.setPreferredSize(new Dimension(320, 0));
        }
        queueCard.add(Theme.cardTitle("In the queue", "Queue"), BorderLayout.NORTH);
        queueCard.add(Theme.scroll(claimList), BorderLayout.CENTER);

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(createFrontCard(), BorderLayout.CENTER);
        center.add(queueCard, Theme.side());
        add(Theme.pageTitle("Claims", "The earliest claim is always decided first."), BorderLayout.NORTH);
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
        Claim claim = system.getClaims().peek();
        boolean returned = system.processNextClaim(approve);
        window.refresh();
        if (returned) {
            window.showMessage("Item " + claim.getItemId() + " is returned to " + claim.getName() + ".");
        } else {
            window.showMessage("Claim " + claim.getId() + " is rejected.");
        }
    }

    void refresh() {
        claimList.setListData(system.getClaims().toArray());
        itemDetails.setText("");
        claimDetails.setText("");

        Claim claim = system.getClaims().peek();
        tag.setVisible(claim != null);
        status.setVisible(claim != null);
        rejectButton.setVisible(claim != null);
        approveButton.setVisible(claim != null);
        if (claim == null) {
            title.setText("No pending claims");
            advice.setText("");
            itemDetails.addDetail("How to add one", "Open a found item and submit a claim.");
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

        claimDetails.addTitle("The student", Theme.HEADING);
        claimDetails.addDetail("Name", claim.getName());
        claimDetails.addDetail("Roll number", claim.getRollNo());
        claimDetails.addDetail("Contact", claim.getContact());
        claimDetails.addDetail("Proof of ownership", claim.getProof());

        if (item.getStatus() == Status.RETURNED) {
            approveButton.setVisible(false);
            advice.setText("This item is already returned, so reject this.");
        } else if (system.isMine(claim)) {
            approveButton.setVisible(false);
            advice.setText("Another student must approve your claim.");
        } else {
            advice.setText("Check the proof first. This cannot be undone.");
        }
    }
}
