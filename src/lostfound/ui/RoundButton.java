package lostfound.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

// Button with round corners. The main button of a screen is dark, the others are white.
class RoundButton extends JButton {
    private boolean dark;

    RoundButton(String text, boolean dark) {
        super(text);
        this.dark = dark;
        setFont(Theme.bold(14));
        setForeground(dark ? Color.WHITE : Theme.TEXT);
        setBorder(new EmptyBorder(10, 20, 10, 20));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    protected void paintComponent(Graphics g) {
        boolean mouseOver = getModel().isRollover();
        if (dark) {
            g.setColor(mouseOver ? Theme.LIGHT_NAVY : Theme.NAVY);
        } else {
            g.setColor(mouseOver ? Theme.SELECTED : Color.WHITE);
        }
        Theme.smooth(g).fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        // A blue border shows which button the keyboard is on
        g.setColor(isFocusOwner() ? Theme.BLUE : Theme.BORDER);
        if (isFocusOwner() || !dark) {
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        super.paintComponent(g);
    }
}
