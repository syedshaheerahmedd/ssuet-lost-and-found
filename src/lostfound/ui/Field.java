package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

// Text box with a name above it and a hint below it. Errors are shown in place of the hint.
class Field extends JPanel {
    private JTextComponent input;
    private String hint;
    private JLabel note;
    private boolean hasError;

    Field(String name, String hint, JTextComponent input) {
        super(new BorderLayout(0, 6));
        this.input = input;
        this.hint = hint;
        setOpaque(false);

        JLabel nameLabel = Theme.label(name, Theme.STRONG, Theme.TEXT);
        nameLabel.setLabelFor(input);
        note = Theme.label("", Theme.SMALL, Theme.GREY);
        input.setFont(Theme.BODY);
        if (input instanceof JTextArea) {
            ((JTextArea) input).setLineWrap(true);
            ((JTextArea) input).setWrapStyleWord(true);
        }
        if (input instanceof JPasswordField) {
            ((JPasswordField) input).setEchoChar('\u2022');
        }
        input.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                updateBorder();
            }

            public void focusLost(FocusEvent e) {
                updateBorder();
            }
        });

        input.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                // Enter does not change the text, so the error stays
                if (hasError && e.getKeyChar() != KeyEvent.VK_ENTER) {
                    clearError();
                }
            }
        });

        add(nameLabel, BorderLayout.NORTH);
        add(input, BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
        clearError();
    }

    String getText() {
        return input.getText().trim();
    }

    // Spaces at the ends are part of a password, so it is not trimmed
    String getPassword() {
        return new String(((JPasswordField) input).getPassword());
    }

    void focus() {
        SwingUtilities.invokeLater(() -> input.requestFocusInWindow());
    }

    void setText(String text) {
        input.setText(text);
    }

    void showError(String error) {
        hasError = true;
        note.setText(error);
        note.setForeground(Theme.RED);
        updateBorder();
    }

    void clearError() {
        hasError = false;
        note.setText(hint);
        note.setForeground(Theme.GREY);
        updateBorder();
    }

    // Shows the error and returns false if the box is empty
    boolean isFilled(String error) {
        if (getText().isEmpty()) {
            showError(error);
            return false;
        }
        clearError();
        return true;
    }

    private void updateBorder() {
        Color color = Theme.BORDER;
        if (hasError) {
            color = Theme.RED;
        } else if (input.isFocusOwner()) {
            color = Theme.BLUE;
        }
        input.setBorder(new RoundBorder(color, 9, 11));
    }
}
