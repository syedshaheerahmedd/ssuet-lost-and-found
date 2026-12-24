package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import lostfound.Claim;

// One row in the list of waiting claims, with its place in the queue of its item
class ClaimRow extends JPanel implements ListCellRenderer<Claim> {
    private JLabel number = Theme.label("", Theme.HEADING, Theme.TEXT);
    private JLabel name = Theme.label("", Theme.STRONG, Theme.TEXT);
    private JLabel rollNo = Theme.label("", Theme.SMALL, Theme.GREY);
    private TagLabel tag = new TagLabel(60, 25);

    ClaimRow() {
        super(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(8, 14, 8, 12));
        number.setPreferredSize(new Dimension(14, 0));   // keeps the names in one line
        JPanel middle = Theme.panel(new GridLayout(2, 1));
        middle.add(name);
        middle.add(rollNo);
        add(number, BorderLayout.WEST);
        add(middle, BorderLayout.CENTER);
        add(tag, BorderLayout.EAST);
    }

    public Component getListCellRendererComponent(JList<? extends Claim> list, Claim claim, int index,
                                                  boolean selected, boolean focused) {
        int place = 1;
        while (place <= index && list.getModel().getElementAt(index - place).getItemId() == claim.getItemId()) {
            place++;
        }
        number.setText("" + place);
        name.setText(claim.getName());
        rollNo.setText(claim.getRollNo());
        tag.setId(claim.getItemId());
        setBackground(selected ? Theme.SELECTED : Color.WHITE);
        return this;
    }
}
