package lostfound.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

// Button in the menu on the left
class MenuButton extends JToggleButton {
    private String icon;

    MenuButton(String text, String icon) {
        super(text);
        this.icon = icon;
        setFont(Theme.bold(15));
        setHorizontalAlignment(LEFT);
        setBorder(new EmptyBorder(0, 46, 4, 0));
        setMaximumSize(new Dimension(204, 44));
        setPreferredSize(new Dimension(204, 44));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g);
        if (isSelected() || getModel().isRollover()) {
            g.setColor(Theme.LIGHT_NAVY);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        if (isFocusOwner()) {
            g.setColor(Theme.LIGHT_GREY);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }

        // The icons are letters of a font that comes with Windows
        Font iconFont = new Font("Segoe MDL2 Assets", Font.PLAIN, 17);
        if (iconFont.canDisplayUpTo(icon) == -1) {
            g.setFont(iconFont);
            g.setColor(isSelected() ? Theme.YELLOW : Theme.LIGHT_GREY);
            g.drawString(icon, 15, 30);
        }

        setForeground(isSelected() ? Color.WHITE : Theme.LIGHT_GREY);
        super.paintComponent(g);
    }
}
