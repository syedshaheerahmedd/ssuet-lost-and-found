package lostfound.ui;

import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

// Text box with a search icon, and a grey hint while it is empty
class SearchBox extends JTextField {
    private String hint;

    SearchBox(String hint) {
        super(10);
        this.hint = hint;
        setFont(Theme.BODY);
        updateBorder();
        getAccessibleContext().setAccessibleName(hint);
        addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                updateBorder();
            }

            public void focusLost(FocusEvent e) {
                updateBorder();
            }
        });
    }

    private void updateBorder() {
        setBorder(BorderFactory.createCompoundBorder(
                new RoundBorder(isFocusOwner() ? Theme.BLUE : Theme.BORDER, 1, 1), new EmptyBorder(9, 38, 9, 10)));
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Theme.GREY);
        LineIcon.draw("search", g, 13, getHeight() / 2 - 9);
        if (getText().isEmpty()) {
            g.setFont(getFont());
            g.drawString(hint, 39, getHeight() / 2 + 5);
        }
    }
}
