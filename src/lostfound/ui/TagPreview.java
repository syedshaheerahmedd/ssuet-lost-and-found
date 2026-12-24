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
        setPreferredSize(new Dimension(290, 134));
    }

    void update(int id, String name, String location) {
        this.id = id;
        this.name = name.isEmpty() ? "Item name" : name;
        this.location = location.isEmpty() ? "Location" : location;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g);
        Theme.drawTag(g, 0, 0, 288, 132);
        g.setColor(Theme.TAG_TEXT);
        g.setFont(Theme.SMALL);
        g.drawString("SSUET Lost & Found", 64, 28);
        g.setFont(Theme.idFont(36));
        g.drawString("" + id, 62, 64);

        g.setFont(Theme.HEADING);
        g.drawString(shorten(name, g), 64, 92);
        g.setFont(Theme.SMALL);
        g.drawString(shorten(location, g), 64, 114);
    }

    // Cuts a long text so it does not run over the edge of the tag
    private String shorten(String text, Graphics g) {
        if (g.getFontMetrics().stringWidth(text) <= 205) {
            return text;
        }
        while (g.getFontMetrics().stringWidth(text + "...") > 205) {
            text = text.substring(0, text.length() - 1);
        }
        return text.trim() + "...";
    }
}
