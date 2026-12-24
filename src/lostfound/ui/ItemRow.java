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
import lostfound.Item;

// One row in a list of items
class ItemRow extends JPanel implements ListCellRenderer<Item> {
    private TagLabel tag = new TagLabel(70, 29);
    private JLabel name = Theme.label("", Theme.STRONG, Theme.TEXT);
    private JLabel place = Theme.label("", Theme.SMALL, Theme.GREY);
    private JLabel date = Theme.label("", Theme.SMALL, Theme.GREY);
    private StatusLabel status = new StatusLabel();

    ItemRow() {
        super(new BorderLayout(16, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                Theme.phone ? new EmptyBorder(10, 4, 10, 4) : new EmptyBorder(10, 12, 10, 12)));

        JPanel middle = Theme.panel(new GridLayout(0, 1));
        middle.add(name);
        middle.add(place);
        add(middle, BorderLayout.CENTER);

        if (Theme.phone) {
            middle.add(date);
            JPanel left = Theme.panel(new BorderLayout());
            left.add(tag, BorderLayout.NORTH);
            left.add(status, BorderLayout.SOUTH);
            add(left, BorderLayout.WEST);
        } else {
            JPanel right = Theme.panel(new BorderLayout(20, 0));
            right.add(date, BorderLayout.CENTER);
            right.add(status, BorderLayout.EAST);
            add(tag, BorderLayout.WEST);
            add(right, BorderLayout.EAST);
        }
    }

    public Component getListCellRendererComponent(JList<? extends Item> list, Item item, int index,
                                                  boolean selected, boolean focused) {
        tag.setId(item.getId());
        name.setText(item.getName());
        place.setText(item.getCategory() + ", " + item.getLocation());
        date.setText(item.getDate().format(Theme.DATE));
        status.setStatus(item.getStatus());
        if (selected) {
            setBackground(Theme.SELECTED);
        } else if (index == ((ItemList) list).getHoverRow()) {
            setBackground(Theme.HOVER);
        } else {
            setBackground(Color.WHITE);
        }
        getAccessibleContext().setAccessibleName(item.toString());   // for screen readers
        return this;
    }
}
