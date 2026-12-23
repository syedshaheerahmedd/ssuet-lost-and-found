package lostfound.ui;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

// Label with a coloured background and round ends
class RoundLabel extends JLabel {

    RoundLabel(String text, Color textColor, Color backColor) {
        super(text);
        setFont(Theme.SMALL);
        setForeground(textColor);
        setBackground(backColor);
        setHorizontalAlignment(CENTER);
        setBorder(new EmptyBorder(3, 10, 3, 10));
        putClientProperty("html.disable", true);
    }

    protected void paintComponent(Graphics g) {
        int height = getPreferredSize().height;
        Theme.smooth(g).setColor(getBackground());
        g.fillRoundRect(0, (getHeight() - height) / 2, getWidth(), height, height, height);
        super.paintComponent(g);
    }
}
