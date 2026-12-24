package lostfound.ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import javax.swing.Icon;

// Small icon drawn with lines, 18 pixels wide and high
class LineIcon implements Icon {
    private String name;

    LineIcon(String name) {
        this.name = name;
    }

    public int getIconWidth() {
        return 18;
    }

    public int getIconHeight() {
        return 18;
    }

    public void paintIcon(Component button, Graphics g, int x, int y) {
        g.setColor(button.getForeground());
        draw(name, g, x, y);
    }

    static void draw(String name, Graphics g, int x, int y) {
        Theme.smooth(g).setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (name.equals("home")) {
            g.drawPolyline(new int[] {x, x + 9, x + 18}, new int[] {y + 9, y + 1, y + 9}, 3);
            g.drawPolyline(new int[] {x + 3, x + 3, x + 15, x + 15}, new int[] {y + 7, y + 17, y + 17, y + 7}, 4);
        } else if (name.equals("list")) {
            for (int line = 3; line <= 15; line += 6) {
                g.drawLine(x, y + line, x + 1, y + line);
                g.drawLine(x + 6, y + line, x + 18, y + line);
            }
        } else if (name.equals("plus")) {
            g.drawLine(x + 9, y + 2, x + 9, y + 16);
            g.drawLine(x + 2, y + 9, x + 16, y + 9);
        } else if (name.equals("person")) {
            g.drawOval(x + 5, y, 8, 8);
            g.drawArc(x + 1, y + 11, 16, 14, 0, 180);
        } else if (name.equals("undo")) {
            g.drawPolyline(new int[] {x + 6, x + 2, x + 6}, new int[] {y + 2, y + 6, y + 10}, 3);
            g.drawLine(x + 2, y + 6, x + 11, y + 6);
            g.drawArc(x + 6, y + 6, 10, 10, -90, 180);
            g.drawLine(x + 11, y + 16, x + 7, y + 16);
        } else if (name.equals("logout")) {
            g.drawPolyline(new int[] {x + 7, x + 2, x + 2, x + 7}, new int[] {y + 2, y + 2, y + 16, y + 16}, 4);
            g.drawLine(x + 7, y + 9, x + 16, y + 9);
            g.drawPolyline(new int[] {x + 12, x + 16, x + 12}, new int[] {y + 5, y + 9, y + 13}, 3);
        } else if (name.equals("check")) {
            g.drawPolyline(new int[] {x + 3, x + 7, x + 15}, new int[] {y + 10, y + 14, y + 5}, 3);
        } else if (name.equals("search")) {
            g.drawOval(x + 1, y + 1, 11, 11);
            g.drawLine(x + 11, y + 11, x + 16, y + 16);
        } else if (name.equals("clock")) {
            g.drawOval(x + 1, y + 1, 16, 16);
            g.drawPolyline(new int[] {x + 9, x + 9, x + 12}, new int[] {y + 5, y + 9, y + 11}, 3);
        } else if (name.equals("tree")) {
            g.drawOval(x + 6, y, 5, 5);
            g.drawOval(x, y + 12, 5, 5);
            g.drawOval(x + 12, y + 12, 5, 5);
            g.drawLine(x + 7, y + 6, x + 4, y + 11);
            g.drawLine(x + 10, y + 6, x + 13, y + 11);
        } else if (name.equals("arrow")) {
            g.drawLine(x + 2, y + 9, x + 15, y + 9);
            g.drawPolyline(new int[] {x + 10, x + 15, x + 10}, new int[] {y + 4, y + 9, y + 14}, 3);
        } else if (name.equals("back")) {
            g.drawLine(x + 3, y + 9, x + 16, y + 9);
            g.drawPolyline(new int[] {x + 8, x + 3, x + 8}, new int[] {y + 4, y + 9, y + 14}, 3);
        } else if (name.equals("cross")) {
            g.drawLine(x + 4, y + 4, x + 14, y + 14);
            g.drawLine(x + 14, y + 4, x + 4, y + 14);
        }
    }
}
