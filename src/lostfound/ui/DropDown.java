package lostfound.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;

// Drop-down list that looks like the text boxes
class DropDown extends JComboBox<String> {

    DropDown(String[] choices) {
        super(choices);
        setUI(new BasicComboBoxUI() {
            protected JButton createArrowButton() {
                return new ArrowButton();
            }

            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focused) {
                // nothing, the box is already white
            }
        });
        setRenderer(new ChoiceRow());
        setFont(Theme.BODY);
        setBackground(Color.WHITE);
        setMaximumRowCount(choices.length);
        setBorder(new RoundBorder(Theme.BORDER, 3, 3));
        addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                setBorder(new RoundBorder(Theme.BLUE, 3, 3));
            }

            public void focusLost(FocusEvent e) {
                setBorder(new RoundBorder(Theme.BORDER, 3, 3));
            }
        });

        JComponent popup = (JComponent) getUI().getAccessibleChild(this, 0);
        popup.setBorder(new LineBorder(Theme.BORDER));
    }

    // One choice in the list
    private static class ChoiceRow extends DefaultListCellRenderer {
        public Component getListCellRendererComponent(JList<?> list, Object choice, int index,
                                                      boolean selected, boolean focused) {
            super.getListCellRendererComponent(list, choice, index, selected, false);
            setBorder(new EmptyBorder(7, index >= 0 ? 10 : 8, 7, 8));
            setForeground(Theme.TEXT);
            // index is -1 for the box itself
            setBackground(selected && index >= 0 ? Theme.SELECTED : Color.WHITE);
            return this;
        }
    }

    private static class ArrowButton extends JButton {
        ArrowButton() {
            setBorder(null);
            setContentAreaFilled(false);
        }

        protected void paintComponent(Graphics g) {
            int x = getWidth() / 2;
            int y = getHeight() / 2;
            Theme.smooth(g).setColor(Theme.GREY);
            g.drawPolyline(new int[] {x - 5, x, x + 5}, new int[] {y - 2, y + 3, y - 2}, 3);
        }
    }
}
