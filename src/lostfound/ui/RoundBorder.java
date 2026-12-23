package lostfound.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.border.AbstractBorder;

// A thin border with round corners and some space inside
class RoundBorder extends AbstractBorder {
    private Color color;
    private int vertical;
    private int horizontal;

    RoundBorder(Color color, int vertical, int horizontal) {
        this.color = color;
        this.vertical = vertical;
        this.horizontal = horizontal;
    }

    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Theme.smooth(g).setColor(color);
        g.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
    }

    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(vertical, horizontal, vertical, horizontal);
        return insets;
    }
}
