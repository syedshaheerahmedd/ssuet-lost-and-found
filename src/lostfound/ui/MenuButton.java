package lostfound.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

// Button in the menu on the left. On a phone the menu is at the bottom, with the icons above the text.
class MenuButton extends JToggleButton {
    private String icon;
    private HoverFade fade = new HoverFade(this);

    MenuButton(String text, String icon) {
        super(text);
        this.icon = icon;
        setFont(Theme.STRONG);
        setHorizontalAlignment(LEFT);
        setBorder(new EmptyBorder(0, 48, 0, 0));
        setMaximumSize(new Dimension(204, 44));
        setPreferredSize(new Dimension(204, 44));
        if (Theme.phone) {
            setFont(Theme.STRONG.deriveFont(12f));
            setHorizontalAlignment(CENTER);
            setBorder(new EmptyBorder(30, 0, 6, 0));
            setPreferredSize(new Dimension(80, 56));
        }
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g).setColor(isSelected() ? Theme.LIGHT_NAVY : fade.getColor(Theme.NAVY, Theme.MENU_HOVER));
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (isFocusOwner()) {
            g.setColor(Theme.GREY);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }

        g.setColor(isSelected() ? Theme.YELLOW : Theme.LIGHT_GREY);
        LineIcon.draw(icon, g, Theme.phone ? getWidth() / 2 - 9 : 16, Theme.phone ? 8 : 13);

        setForeground(isSelected() ? Color.WHITE : Theme.LIGHT_GREY);
        super.paintComponent(g);
    }
}
