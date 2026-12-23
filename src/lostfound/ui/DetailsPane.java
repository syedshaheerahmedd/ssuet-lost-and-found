package lostfound.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

// Read-only text that shows details like "Location" and its value under it
class DetailsPane extends JTextPane {

    DetailsPane() {
        setEditable(false);
        setOpaque(false);
        setBorder(null);
    }

    void addTitle(String title) {
        addText(title + "\n", Theme.bold(18), Theme.TEXT);
        addSpace();
    }

    void addDetail(String name, String value) {
        addText(name + "\n", Theme.font(12), Theme.GREY);
        addText(value + "\n", Theme.font(14), Theme.TEXT);
        addSpace();
    }

    private void addSpace() {
        addText("\n", Theme.font(8), Theme.TEXT);
    }

    private void addText(String text, Font font, Color color) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, font.getName());
        StyleConstants.setFontSize(style, font.getSize());
        StyleConstants.setForeground(style, color);
        try {
            getDocument().insertString(getDocument().getLength(), text, style);
        } catch (BadLocationException e) {
            System.out.println("Could not show the text: " + e.getMessage());
        }
        setCaretPosition(0);   // stay scrolled to the top
    }
}
