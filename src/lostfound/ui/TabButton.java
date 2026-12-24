package lostfound.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

// One side of the switch at the top of the login page. The chosen side is white.
class TabButton extends JToggleButton {
    private HoverFade fade = new HoverFade(this);

    TabButton(String text) {
        super(text);
        setFont(Theme.STRONG);
        setForeground(Theme.TEXT);
        setBorder(new EmptyBorder(10, 8, 10, 8));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g);
        if (isSelected()) {
            g.setColor(Theme.SHADOW);
            g.fillRoundRect(0, 1, getWidth() - 1, getHeight() - 1, 10, 10);
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 10, 10);
        } else {
            g.setColor(fade.getColor(Theme.LINE, Theme.HOVER));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 10, 10);
        }
        if (isFocusOwner() && !Theme.phone) {
            g.setColor(Theme.BLUE);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 2, 10, 10);
        }
        super.paintComponent(g);
    }
}
