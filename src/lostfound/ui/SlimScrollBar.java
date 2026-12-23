package lostfound.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicScrollBarUI;

// Thin scroll bar without arrow buttons
class SlimScrollBar extends BasicScrollBarUI {

    protected void paintTrack(Graphics g, JComponent bar, Rectangle track) {
        // nothing, so only the handle is visible
    }

    protected void paintThumb(Graphics g, JComponent bar, Rectangle thumb) {
        Theme.smooth(g).setColor(isThumbRollover() ? Theme.GREY : Theme.BORDER);
        g.fillRoundRect(thumb.x + 3, thumb.y, 6, thumb.height, 6, 6);
    }

    protected JButton createDecreaseButton(int orientation) {
        return createEmptyButton();
    }

    protected JButton createIncreaseButton(int orientation) {
        return createEmptyButton();
    }

    private JButton createEmptyButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }
}
