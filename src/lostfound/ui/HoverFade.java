package lostfound.ui;

import java.awt.Color;
import javax.swing.AbstractButton;
import javax.swing.Timer;

// Changes the colour of a button smoothly when the mouse moves over it
class HoverFade {
    private float amount = 0;   // 0 is the normal colour, 1 is the hover colour

    HoverFade(AbstractButton button) {
        Timer timer = new Timer(15, null);
        timer.addActionListener(e -> {
            if (button.getModel().isRollover()) {
                amount = Math.min(1, amount + 0.15f);
            } else {
                amount = Math.max(0, amount - 0.15f);
            }
            if (amount == 0 || amount == 1) {
                timer.stop();
            }
            button.repaint();
        });
        button.addChangeListener(e -> timer.start());
    }

    Color getColor(Color normal, Color hover) {
        int red = Math.round(normal.getRed() + (hover.getRed() - normal.getRed()) * amount);
        int green = Math.round(normal.getGreen() + (hover.getGreen() - normal.getGreen()) * amount);
        int blue = Math.round(normal.getBlue() + (hover.getBlue() - normal.getBlue()) * amount);
        return new Color(red, green, blue);
    }
}
