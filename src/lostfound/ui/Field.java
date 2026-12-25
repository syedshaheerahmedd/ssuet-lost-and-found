package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.KeyboardFocusManager;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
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
            // Tab goes to the next box, like in the other fields
            input.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
            input.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        }
        JPanel top = Theme.panel(new BorderLayout());
        top.add(nameLabel, BorderLayout.WEST);
        if (input instanceof JPasswordField) {
            top.add(createShowButton((JPasswordField) input), BorderLayout.EAST);
        }
        Theme.onFocusChange(input, focused -> updateBorder());
        onChange(() -> {
            if (hasError) {
                clearError();
            }
        });

        add(top, BorderLayout.NORTH);
        add(input, BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
        clearError();
    }

    // Shows or hides the letters of a password
    private JButton createShowButton(JPasswordField password) {
        password.setEchoChar('\u2022');
        JButton button = new JButton("Show");
        button.setFont(Theme.STRONG.deriveFont(13f));
        button.setForeground(Theme.BLUE);
        button.setBorder(new EmptyBorder(0, 12, 0, 2));
        button.setContentAreaFilled(false);
        button.setRequestFocusEnabled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> {
            boolean hidden = password.getEchoChar() != 0;
            password.setEchoChar(hidden ? 0 : '\u2022');
            button.setText(hidden ? "Hide" : "Show");
        });
        return button;
    }

    String getText() {
        return input.getText().trim();
    }

    // Spaces at the ends are part of a password, so it is not trimmed
    String getPassword() {
        return new String(((JPasswordField) input).getPassword());
    }

    // The text cursor moves with every letter, also with the keyboard of a phone
    void onChange(Runnable action) {
        input.addCaretListener(e -> action.run());
    }

    void setHint(String hint) {
        this.hint = hint;
        if (!hasError) {
            clearError();
        }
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
