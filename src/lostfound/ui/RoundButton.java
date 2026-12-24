package lostfound.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

// Button with round corners and a small shadow. It moves down when it is pressed.
// Navy is for the main action, white for the others and red for removing something.
class RoundButton extends JButton {
    private Color color;
    private Color hoverColor = Theme.BACKGROUND;
    private HoverFade fade = new HoverFade(this);

    RoundButton(String text, Color color) {
        super(text);
        this.color = color;
        if (color == Theme.NAVY) {
            hoverColor = Theme.LIGHT_NAVY;
        } else if (color == Theme.RED) {
            hoverColor = Theme.LIGHT_RED;
        }
        setFont(Theme.STRONG);
        setForeground(color == Color.WHITE ? Theme.TEXT : Color.WHITE);
        setBorder(new EmptyBorder(10, 20, 12, 20));
        setIconTextGap(8);
        setContentAreaFilled(false);
        setFocusPainted(false);
        // A click does not show the keyboard border. On a phone it leaves the text box, so the keyboard closes.
        setRequestFocusEnabled(Theme.phone);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    RoundButton(String text, String icon, Color color) {
        this(text, color);
        setIcon(new LineIcon(icon));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int width = getWidth() - 1;
        int height = getHeight() - 3;
        if (getModel().isArmed()) {
            g.translate(0, 2);
        } else {
            g.setColor(Theme.SHADOW);
            g.fillRoundRect(0, 2, width, height, 12, 12);
        }

        g.setColor(fade.getColor(color, hoverColor));
        g.fillRoundRect(0, 0, width, height, 12, 12);
        if (color == Color.WHITE) {
            g.setColor(fade.getColor(Theme.BORDER, Theme.GREY));
            g.drawRoundRect(0, 0, width, height, 12, 12);
        }

        // Shows which button the keyboard is on
        if (isFocusOwner() && !Theme.phone) {
            g.setColor(color == Color.WHITE ? Theme.BLUE : Theme.YELLOW);
            g2.setStroke(new BasicStroke(2));
            g.drawRoundRect(3, 3, width - 6, height - 6, 8, 8);
        }
        super.paintComponent(g);
    }
}
