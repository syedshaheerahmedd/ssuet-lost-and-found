package lostfound.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultCaret;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

// Read-only text that shows details like "Location" and its value under it
class DetailsPane extends JTextPane {

    DetailsPane() {
        setEditable(false);
        setOpaque(false);
        setBorder(null);
        // New text does not scroll the page
        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
    }

    // The height of the text is only known after the width, so a new width needs a new layout
    public void setBounds(int x, int y, int width, int height) {
        boolean newWidth = width != getWidth();
        super.setBounds(x, y, width, height);
        if (newWidth) {
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    // Swing only looks at the width if the height is not 0
    public Dimension getPreferredSize() {
        if (getWidth() > 0 && getHeight() == 0) {
            setSize(getWidth(), 1);
        }
        return super.getPreferredSize();
    }

    void addTitle(String title, Font font) {
        addText(title + "\n", font, Theme.TEXT);
        addSpace();
    }

    void addDetail(String name, String value) {
        addText(name + "\n", Theme.SMALL, Theme.GREY);
        addText(value + "\n", Theme.BODY, Theme.TEXT);
        addSpace();
    }

    private void addSpace() {
        addText("\n", Theme.SMALL.deriveFont(9f), Theme.TEXT);
    }

    void addText(String text, Font font, Color color) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, font.getName());
        StyleConstants.setFontSize(style, font.getSize());
        StyleConstants.setForeground(style, color);
        try {
            getDocument().insertString(getDocument().getLength(), text, style);
        } catch (BadLocationException e) {
            System.out.println("Could not show the text: " + e.getMessage());
        }
    }
}
