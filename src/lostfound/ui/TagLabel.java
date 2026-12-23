package lostfound.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;

// Small luggage tag with an item ID on it
class TagLabel extends JComponent {
    private int id;

    TagLabel(int width, int height) {
        setPreferredSize(new Dimension(width, height));
    }

    void setId(int id) {
        this.id = id;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g);
        int width = getPreferredSize().width - 1;
        int height = getPreferredSize().height - 1;
        int y = (getHeight() - height) / 2;
        Theme.drawTag(g, 0, y, width, height);
        g.setFont(Theme.idFont(height * 0.48f));
        g.setColor(Theme.TAG_TEXT);
        Theme.drawCentered(g, "" + id, (width + height / 2) / 2, y + height / 2);
    }
}
