package lostfound.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JList;
import lostfound.Item;

// List of items. The row under the mouse is highlighted.
class ItemList extends JList<Item> {
    private int hoverRow = -1;
    private String emptyText;

    ItemList(String emptyText) {
        this.emptyText = emptyText;
        setCellRenderer(new ItemRow());
        setFixedCellHeight(Theme.phone ? 84 : 66);
        setFixedCellWidth(100);   // the list still stretches to fill the card
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                setHoverRow(rowAt(e.getPoint()));
            }

            public void mouseExited(MouseEvent e) {
                setHoverRow(-1);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    // Opens an item by clicking it or pressing Enter
    void openWith(Consumer<Item> open) {
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (rowAt(e.getPoint()) >= 0) {
                    open.accept(getSelectedValue());
                }
            }
        });
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && getSelectedValue() != null) {
                    open.accept(getSelectedValue());
                }
            }
        });
    }

    // Leaves room for the text of an empty list
    public Dimension getPreferredSize() {
        return new Dimension(100, Math.max(44, super.getPreferredSize().height));
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getModel().getSize() == 0) {
            Theme.smooth(g).setColor(Theme.GREY);
            g.setFont(Theme.BODY);
            g.drawString(emptyText, 0, 30);
        }
    }

    // Returns -1 if there is no row at this point
    int rowAt(Point point) {
        int row = locationToIndex(point);
        if (row >= 0 && getCellBounds(row, row).contains(point)) {
            return row;
        }
        return -1;
    }

    int getHoverRow() {
        return hoverRow;
    }

    private void setHoverRow(int row) {
        hoverRow = row;
        setCursor(new Cursor(row >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }
}
