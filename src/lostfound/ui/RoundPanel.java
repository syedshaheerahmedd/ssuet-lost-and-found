package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// White card with round corners
class RoundPanel extends JPanel {

    RoundPanel() {
        super(new BorderLayout(0, 12));
        setOpaque(false);
        setBorder(Theme.phone ? new EmptyBorder(16, 16, 16, 16) : new EmptyBorder(20, 22, 20, 22));
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g).setColor(Color.WHITE);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g.setColor(Theme.LINE);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
    }
}
