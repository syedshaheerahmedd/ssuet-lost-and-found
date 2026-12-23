package lostfound.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;

// Big tag on the report screen that shows what the user is typing
class TagPreview extends JComponent {
    private int id;
    private String name = "";
    private String location = "";

    TagPreview() {
        setPreferredSize(new Dimension(290, 180));
    }

    void update(int id, String name, String location) {
        this.id = id;
        this.name = name.isEmpty() ? "Item name" : name;
        this.location = location.isEmpty() ? "Location" : location;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g);
        Theme.drawTag(g, 0, 0, 288, 178);
        g.setColor(Theme.TAG_TEXT);
        g.setFont(Theme.font(12));
        g.drawString("SSUET Lost & Found", 64, 36);
        g.setFont(Theme.idFont(46));
        g.drawString("" + id, 62, 88);

        g.clipRect(0, 0, 276, 178);   // long names must not run over the edge
        g.setFont(Theme.bold(17));
        g.drawString(name, 64, 126);
        g.setFont(Theme.font(13));
        g.drawString(location, 64, 150);
    }
}
