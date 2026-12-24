package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

// Button with other parts inside it, like a card that can be clicked
class CardButton extends JButton {
    private Color color;
    private Color hoverColor;
    private HoverFade fade = new HoverFade(this);

    CardButton(String name, Color color, Color hoverColor) {
        this.color = color;
        this.hoverColor = hoverColor;
        setLayout(new BorderLayout(12, 0));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        setContentAreaFilled(false);
        setRequestFocusEnabled(Theme.phone);   // the same as in RoundButton
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(name);   // for screen readers
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g).setColor(fade.getColor(color, hoverColor));
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        if (isFocusOwner() && !Theme.phone) {
            g.setColor(Theme.BLUE);
            g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
        }
    }
}
