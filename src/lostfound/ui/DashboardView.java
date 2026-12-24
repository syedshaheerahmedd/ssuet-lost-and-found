package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// First screen: the two things students come for, then what is new for them
class DashboardView extends JPanel {
    private MainWindow window;
    private LostFoundSystem system;

    private JPanel counts = new RoundPanel();
    private ItemList recentList = new ItemList("No items yet. Reported items will show here.");
    private TagLabel claimTag = new TagLabel(60, 25);
    private JLabel claimItem = Theme.label("", Theme.STRONG, Theme.TEXT);
    private JLabel claimStudent = Theme.label("", Theme.SMALL, Theme.GREY);
    private RoundButton reviewButton = new RoundButton("Review", Theme.NAVY);
    private MatchList matches;

    DashboardView(MainWindow window) {
        super(new BorderLayout(0, 24));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());

        CardButton lost = createAction("I lost something", "See likely matches at once", "search",
                Theme.TAG, Theme.TAG_HOVER, Theme.TAG_TEXT, Theme.TAG_TEXT);
        lost.addActionListener(e -> window.openReport(Status.LOST));
        CardButton found = createAction("I found something", "Help it get back to its owner", "check",
                Theme.NAVY, Theme.LIGHT_NAVY, Color.WHITE, Theme.LIGHT_GREY);
        found.addActionListener(e -> window.openReport(Status.FOUND));

        counts.setLayout(new GridLayout(1, 3, 4, 0));
        counts.setBorder(new EmptyBorder(6, 6, 6, 6));
        JPanel top = Theme.panel(Theme.phone ? new GridLayout(3, 1, 0, 12) : new GridLayout(1, 3, 16, 0));
        top.add(lost);
        top.add(found);
        top.add(counts);

        matches = new MatchList("When an item looks like one of your reports, it shows here.", window::openItem);
        RoundPanel matchCard = new RoundPanel();
        matchCard.add(Theme.cardTitle("Matches for you", "Heap"), BorderLayout.NORTH);
        matchCard.add(Theme.phone ? matches : Theme.scrollPage(matches), BorderLayout.CENTER);

        JPanel side = Theme.panel(new BorderLayout(0, 16));
        if (!Theme.phone) {
            side.setPreferredSize(new Dimension(360, 0));
        }
        side.add(createClaimCard(), BorderLayout.NORTH);
        side.add(matchCard, BorderLayout.CENTER);

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(top, BorderLayout.NORTH);
        center.add(createRecentCard(), Theme.phone ? BorderLayout.SOUTH : BorderLayout.CENTER);
        center.add(side, Theme.phone ? BorderLayout.CENTER : BorderLayout.EAST);

        String name = system.getUser().getName().split(" ")[0];
        add(Theme.pageTitle("Hello, " + name.substring(0, 1).toUpperCase() + name.substring(1), "Lost or found something on campus? Start here."),
                BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        if (Theme.phone) {
            // The menu on a phone has no room for this page
            RoundButton structures = new RoundButton("How it works", "tree", Color.WHITE);
            structures.addActionListener(e -> window.openStructures());
            add(structures, BorderLayout.SOUTH);
        }
    }

    private CardButton createAction(String title, String text, String icon, Color color, Color hover,
                                    Color titleColor, Color textColor) {
        CardButton card = new CardButton(title, color, hover);
        card.setBorder(new EmptyBorder(14, 20, 14, 18));
        ((BorderLayout) card.getLayout()).setHgap(16);
        JPanel texts = Theme.panel(new GridLayout(2, 1, 0, 2));
        texts.add(Theme.label(title, Theme.HEADING, titleColor));
        texts.add(Theme.label(text, Theme.SMALL, textColor));
        JLabel left = Theme.label("", Theme.BODY, titleColor);
        left.setIcon(new LineIcon(icon));
        JLabel right = Theme.label("", Theme.BODY, textColor);
        right.setIcon(new LineIcon("arrow"));
        card.add(left, BorderLayout.WEST);
        card.add(texts, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    // A click shows the items with this status
    private void addCount(Status status) {
        int count = system.countItems(status);
        CardButton button = new CardButton(count + " " + status, Color.WHITE, Theme.BACKGROUND);
        JLabel number = Theme.label("" + count, Theme.TITLE, Theme.textColor(status));
        JLabel name = Theme.label(status.toString(), Theme.SMALL, Theme.GREY);
        number.setHorizontalAlignment(JLabel.CENTER);
        name.setHorizontalAlignment(JLabel.CENTER);
        button.add(number, BorderLayout.CENTER);
        button.add(name, BorderLayout.SOUTH);
        button.addActionListener(e -> window.openItems(status));
        counts.add(button);
    }

    private JPanel createRecentCard() {
        recentList.openWith(window::openItem);
        RoundButton undoButton = new RoundButton(Theme.phone ? "Undo" : "Undo last report", "undo", Color.WHITE);
        undoButton.addActionListener(e -> undo());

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
        JPanel top = Theme.panel(new BorderLayout());
        top.add(Theme.cardTitle("Next claim", "Queue"), BorderLayout.WEST);
        top.add(reviewButton, BorderLayout.EAST);

        JPanel text = Theme.panel(new GridLayout(2, 1));
        text.add(claimItem);
        text.add(claimStudent);
        JPanel claim = Theme.panel(new BorderLayout(12, 0));
        claim.add(claimTag, BorderLayout.WEST);
        claim.add(text, BorderLayout.CENTER);

        RoundPanel card = new RoundPanel();
        card.add(top, BorderLayout.NORTH);
        card.add(claim, BorderLayout.CENTER);
        return card;
    }

    private void undo() {
        Item last = system.getRecent().peek();
        if (last == null) {
            window.showError("Nothing to undo.");
            return;
        }
        String text = last.getName() + " (" + last.getId() + ") will be removed for good.";
        if (!ConfirmDialog.ask(window, "Undo last report?", text, "Remove item", Theme.RED)) {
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
        counts.removeAll();
        for (Status status : Status.values()) {
            addCount(status);
        }
        counts.revalidate();
        recentList.setListData(system.getRecent().getTop(5));
        matches.setMatches(system.getMyMatches(), 3);

        Claim claim = system.getClaimsToDecide().peek();
        claimTag.setVisible(claim != null);
        reviewButton.setVisible(claim != null);
        if (claim == null) {
            claimItem.setText("No claims for you");
            claimStudent.setText("Claims for items you found wait here.");
        } else {
            claimTag.setId(claim.getItemId());
            claimItem.setText(system.findItem(claim.getItemId()).getName());
            claimStudent.setText("Claimed by " + claim.getName() + ", " + claim.getRollNo());
        }
    }
}
