package lostfound.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

// One of a few choices next to each other. The chosen one is dark.
class OptionButton extends JToggleButton {
    private HoverFade fade = new HoverFade(this);

    OptionButton(String text) {
        super(text);
        setFont(Theme.STRONG);
        setBorder(Theme.phone ? new EmptyBorder(11, 10, 11, 10) : new EmptyBorder(11, 18, 11, 18));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g).setColor(isSelected() ? Theme.NAVY : fade.getColor(Color.WHITE, Theme.BACKGROUND));
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (isFocusOwner()) {
            g.setColor(Theme.BLUE);
        } else {
            g.setColor(isSelected() ? Theme.NAVY : fade.getColor(Theme.BORDER, Theme.GREY));
        }
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        setForeground(isSelected() ? Color.WHITE : Theme.TEXT);
        super.paintComponent(g);
    }
}
