package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import lostfound.Claim;
import lostfound.Item;
import lostfound.LostFoundSystem;

// The reports and claims of the logged-in student, so nobody has to ask what happened
class ActivityView extends JPanel {
    private LostFoundSystem system;
    private ItemList reports = new ItemList("You have not reported anything yet.");
    private JList<Claim> claims = new JList<>();
    private JLabel noClaims = Theme.label("You have not claimed anything yet.", Theme.BODY, Theme.GREY);

    ActivityView(MainWindow window) {
        super(new BorderLayout(0, 24));
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());

        reports.openWith(window::openItem);
        RoundPanel reportCard = new RoundPanel();
        reportCard.add(Theme.label("Your reports", Theme.HEADING, Theme.TEXT), BorderLayout.NORTH);
        reportCard.add(Theme.scroll(reports), BorderLayout.CENTER);

        claims.setCellRenderer(new MyClaimRow(system));
        claims.setFixedCellHeight(76);
        claims.setFixedCellWidth(100);
        claims.setFocusable(false);
        claims.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                Claim claim = claims.getSelectedValue();
                Item item = claim == null ? null : system.findItem(claim.getItemId());
                if (item != null) {
                    window.openItem(item);
                }
            }
        });
        JPanel claimPanel = Theme.panel(new BorderLayout());
        claimPanel.add(noClaims, BorderLayout.NORTH);
        claimPanel.add(claims, BorderLayout.CENTER);
        RoundPanel claimCard = new RoundPanel();
        if (!Theme.phone) {
            claimCard.setPreferredSize(new Dimension(380, 0));
        }
        claimCard.add(Theme.label("Your claims", Theme.HEADING, Theme.TEXT), BorderLayout.NORTH);
        claimCard.add(Theme.scroll(claimPanel), BorderLayout.CENTER);

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(reportCard, BorderLayout.CENTER);
        center.add(claimCard, Theme.side());
        add(Theme.pageTitle("My activity", "What you reported, and what happened to your claims."), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    void refresh() {
        reports.setListData(system.getMyReports());
        claims.setListData(system.getMyClaims().toArray());
        noClaims.setVisible(claims.getModel().getSize() == 0);
    }
}
