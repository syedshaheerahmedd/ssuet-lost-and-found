package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// First screen: counts, newest reports (stack) and the next claim (queue)
class DashboardView extends JPanel {
    private MainWindow window;
    private LostFoundSystem system;

    private JLabel lostCount = Theme.label("0", Theme.NUMBER, Theme.TEXT);
    private JLabel foundCount = Theme.label("0", Theme.NUMBER, Theme.TEXT);
    private JLabel returnedCount = Theme.label("0", Theme.NUMBER, Theme.TEXT);
    private JLabel claimCount = Theme.label("0", Theme.NUMBER, Theme.TEXT);
    private ItemList recentList = new ItemList();
    private TagLabel claimTag = new TagLabel(88, 36);
    private DetailsPane claimDetails = new DetailsPane();
    private RoundButton reviewButton = new RoundButton("Review claim", "person", Theme.NAVY);

    DashboardView(MainWindow window) {
        super(new BorderLayout(0, 24));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 32, 12, 32));

        JPanel counts = Theme.panel(new GridLayout(1, 4, 16, 0));
        counts.add(createCountCard("Lost", lostCount));
        counts.add(createCountCard("Found", foundCount));
        counts.add(createCountCard("Returned", returnedCount));
        counts.add(createCountCard("Pending claims", claimCount));

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(counts, BorderLayout.NORTH);
        center.add(createRecentCard(), BorderLayout.CENTER);
        center.add(createClaimCard(), BorderLayout.EAST);

        add(Theme.pageTitle("Dashboard", system.getUser().isStaff()
                ? "What has been reported, and which claim needs a decision."
                : "What has been reported, and where your claims are."), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createCountCard(String name, JLabel count) {
        RoundPanel card = new RoundPanel();
        card.add(Theme.label(name, Theme.BODY, Theme.GREY), BorderLayout.NORTH);
        card.add(count, BorderLayout.CENTER);
        return card;
    }

    private JPanel createRecentCard() {
        // Open an item by clicking it or pressing Enter
        recentList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (recentList.rowAt(e.getPoint()) >= 0) {
                    window.openItem(recentList.getSelectedValue());
                }
            }
        });
        recentList.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && recentList.getSelectedValue() != null) {
                    window.openItem(recentList.getSelectedValue());
                }
            }
        });

        RoundButton undoButton = new RoundButton("Undo last report", "undo", Color.WHITE);
        undoButton.addActionListener(e -> undo());
        undoButton.setVisible(system.getUser().isStaff());

        JPanel top = Theme.panel(new BorderLayout());
        top.add(Theme.cardTitle("Recent reports", "Stack"), BorderLayout.WEST);
        top.add(undoButton, BorderLayout.EAST);

        RoundPanel card = new RoundPanel();
        card.add(top, BorderLayout.NORTH);
        card.add(Theme.scroll(recentList), BorderLayout.CENTER);
        return card;
    }

    private JPanel createClaimCard() {
        reviewButton.addActionListener(e -> window.openClaims());

        JPanel tagPanel = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tagPanel.add(claimTag);
        JPanel middle = Theme.panel(new BorderLayout(0, 12));
        middle.add(tagPanel, BorderLayout.NORTH);
        middle.add(Theme.scroll(claimDetails), BorderLayout.CENTER);

        RoundPanel card = new RoundPanel();
        card.setPreferredSize(new Dimension(320, 0));
        card.add(Theme.cardTitle(system.getUser().isStaff() ? "Next claim" : "Your claims", "Queue"), BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        card.add(reviewButton, BorderLayout.SOUTH);
        return card;
    }

    private void undo() {
        Item last = system.getRecent().peek();
        if (last == null) {
            window.showError("Nothing to undo.");
            return;
        }
        String text = "Item " + last.getId() + " will be removed. You cannot bring it back.";
        if (!ConfirmDialog.ask(window, "Undo last report?", text, "Remove item")) {
            return;
        }
        try {
            system.undoLastReport();
            window.refresh();
            window.showMessage("Removed item " + last.getId() + ".");
        } catch (IllegalStateException e) {
            window.showError(e.getMessage());
        }
    }

    void refresh() {
        lostCount.setText("" + system.countItems(Status.LOST));
        foundCount.setText("" + system.countItems(Status.FOUND));
        returnedCount.setText("" + system.countItems(Status.RETURNED));
        claimCount.setText("" + system.getClaims().size());
        recentList.setListData(system.getRecent().getTop(5));

        claimDetails.setText("");
        if (system.getUser().isStaff()) {
            showNextClaim();
        } else {
            showMyClaims();
        }
    }

    private void showNextClaim() {
        Claim claim = system.getClaims().peek();
        claimTag.setVisible(claim != null);
        reviewButton.setVisible(claim != null);
        if (claim == null) {
            claimDetails.addDetail("No pending claims", "New claims will wait here.");
        } else {
            claimTag.setId(claim.getItemId());
            claimDetails.addTitle(system.findItem(claim.getItemId()).getName(), Theme.SUBTITLE);
            claimDetails.addDetail("Claimed by", claim.getName() + ", " + claim.getRollNo());
        }
    }

    private void showMyClaims() {
        claimTag.setVisible(false);
        reviewButton.setVisible(false);
        String rollNo = system.getUser().getRollNo();
        boolean none = true;
        for (Item item : system.getItems().toArray()) {
            Claim got = item.getReturnedTo();
            if (got != null && got.getRollNo().equals(rollNo)) {
                claimDetails.addDetail(item.getId() + " " + item.getName(), "Approved. The item is yours.");
                none = false;
            }
        }
        Claim[] claims = system.getClaims().toArray();
        for (int i = 0; i < claims.length; i++) {
            if (claims[i].getRollNo().equals(rollNo)) {
                String name = system.findItem(claims[i].getItemId()).getName();
                claimDetails.addDetail(claims[i].getItemId() + " " + name, "Number " + (i + 1) + " in the queue.");
                none = false;
            }
        }
        if (none) {
            claimDetails.addDetail("No claims yet", "Open a found item to claim it.");
        }
    }
}
