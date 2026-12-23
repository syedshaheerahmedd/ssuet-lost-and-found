package lostfound.ui;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.time.format.DateTimeFormatter;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import lostfound.Status;

// Colours, fonts and small helper methods used by all the screens
class Theme {
    static final Color NAVY = new Color(22, 33, 58);
    static final Color LIGHT_NAVY = new Color(42, 58, 94);
    static final Color BACKGROUND = new Color(243, 245, 249);
    static final Color LINE = new Color(223, 227, 235);
    static final Color BORDER = new Color(185, 193, 208);
    static final Color SELECTED = new Color(252, 244, 223);
    static final Color TEXT = new Color(27, 36, 54);
    static final Color GREY = new Color(93, 103, 123);
    static final Color LIGHT_GREY = new Color(180, 190, 211);
    static final Color YELLOW = new Color(242, 179, 61);
    static final Color BLUE = new Color(59, 111, 224);
    static final Color RED = new Color(180, 35, 24);
    static final Color TAG = new Color(251, 227, 169);
    static final Color TAG_BORDER = new Color(221, 184, 94);
    static final Color TAG_TEXT = new Color(95, 63, 5);

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy");

    static Font font(int size) {
        return new Font("Segoe UI", Font.PLAIN, size);
    }

    static Font bold(int size) {
        return new Font("Segoe UI Semibold", Font.PLAIN, size);
    }

    static Font idFont(int size) {
        return new Font("Consolas", Font.BOLD, size);
    }

    static Color textColor(Status status) {
        if (status == Status.LOST) {
            return new Color(168, 51, 15);
        } else if (status == Status.FOUND) {
            return new Color(27, 87, 176);
        } else {
            return new Color(18, 107, 64);
        }
    }

    static Color backColor(Status status) {
        if (status == Status.LOST) {
            return new Color(253, 235, 228);
        } else if (status == Status.FOUND) {
            return new Color(230, 239, 253);
        } else {
            return new Color(227, 244, 234);
        }
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        // Without this, an item named "<html>..." would be drawn as a web page
        label.putClientProperty("html.disable", true);
        return label;
    }

    // A panel with no background of its own
    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel pageTitle(String title, String subtitle) {
        JPanel panel = panel(new GridLayout(2, 1));
        panel.add(label(title, bold(26), TEXT));
        panel.add(label(subtitle, font(14), GREY));
        return panel;
    }

    // Title of a card, with the name of the data structure next to it
    static JPanel cardTitle(String title, String structure) {
        JLabel name = label(structure, idFont(12), GREY);
        name.setBorder(new RoundBorder(BORDER, 3, 8));

        JPanel panel = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.add(label(title + "  ", bold(17), TEXT));
        panel.add(name);
        return panel;
    }

    static JScrollPane scroll(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    // Turns on smooth edges and smooth text
    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        return g2;
    }

    // Draws the luggage tag shape with a hole in it
    static void drawTag(Graphics g, int x, int y, int width, int height) {
        int cut = Math.min(height / 3, 34);
        int[] xPoints = {x + cut, x + width, x + width, x + cut, x, x};
        int[] yPoints = {y, y, y + height, y + height, y + height - cut, y + cut};
        g.setColor(TAG);
        g.fillPolygon(xPoints, yPoints, 6);
        g.setColor(TAG_BORDER);
        g.drawPolygon(xPoints, yPoints, 6);

        int hole = cut * 2 / 3;
        g.setColor(Color.WHITE);
        g.fillOval(x + hole, y + (height - hole) / 2, hole, hole);
        g.setColor(TAG_BORDER);
        g.drawOval(x + hole, y + (height - hole) / 2, hole, hole);
    }

    // Draws text with its middle at (x, y)
    static void drawCentered(Graphics g, String text, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x - fm.stringWidth(text) / 2, y + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
