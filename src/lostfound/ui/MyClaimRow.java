package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import lostfound.Claim;
import lostfound.ClaimStatus;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// One claim of the logged-in student, with its result and what to do next
class MyClaimRow extends JPanel implements ListCellRenderer<Claim> {
    private LostFoundSystem system;
    private TagLabel tag = new TagLabel(60, 25);
    private JLabel name = Theme.label("", Theme.STRONG, Theme.TEXT);
    private JLabel next = Theme.label("", Theme.SMALL, Theme.GREY);
    private JLabel result = Theme.label("", Theme.STRONG.deriveFont(13f), Theme.TEXT);

    MyClaimRow(LostFoundSystem system) {
        super(new BorderLayout(14, 0));
        this.system = system;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE), new EmptyBorder(8, 4, 8, 4)));
        JPanel text = Theme.panel(new GridLayout(3, 1));
        text.add(name);
        text.add(result);
        text.add(next);
        add(tag, BorderLayout.WEST);
        add(text, BorderLayout.CENTER);
    }

    public Component getListCellRendererComponent(JList<? extends Claim> list, Claim claim, int index,
                                                  boolean selected, boolean focused) {
        Item item = system.findItem(claim.getItemId());   // null if the report was undone
        tag.setId(claim.getItemId());
        name.setText(item == null ? "Removed report" : item.getName());
        if (claim.getStatus() == ClaimStatus.WAITING) {
            result.setText("Number " + getPlace(claim) + " in the queue");
            result.setForeground(Theme.TAG_TEXT);
            next.setText("The finder checks your proof.");
        } else if (claim.getStatus() == ClaimStatus.APPROVED) {
            result.setText(claim.getStatus().toString());
            result.setForeground(Theme.GREEN);
            next.setText("Collect it from " + (item.getFinderName().isEmpty() ? item.getReporterName() : item.getFinderName()) + ".");
        } else {
            result.setText(claim.getStatus().toString());
            result.setForeground(Theme.RED);
            next.setText(item != null && item.getStatus() == Status.FOUND
                    ? "You can claim again with better proof." : "The item is not available any more.");
        }
        getAccessibleContext().setAccessibleName(name.getText() + ", " + result.getText());
        return this;
    }

    private int getPlace(Claim claim) {
        int place = 1;
        for (Claim other : system.getClaims(claim.getItemId()).toArray()) {
            if (other == claim) {
                break;
            }
            place++;
        }
        return place;
    }
}
