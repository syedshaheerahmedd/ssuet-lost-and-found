package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// Asks the user before something is removed
class ConfirmDialog extends JDialog {
    private boolean confirmed = false;

    private ConfirmDialog(JFrame window, String title, String text, String yesText, Color color) {
        super(window, title, true);

        RoundButton noButton = new RoundButton("Cancel", Color.WHITE);
        noButton.addActionListener(e -> dispose());
        RoundButton yesButton = new RoundButton(yesText, color);
        yesButton.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(noButton);
        buttons.add(yesButton);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(24, 28, 20, 20));
        content.add(Theme.label(title, Theme.SUBTITLE, Theme.TEXT), BorderLayout.NORTH);
        int width = Math.min(440, window.getWidth() - 16);
        DetailsPane message = new DetailsPane();
        message.addText(text, Theme.BODY, Theme.GREY);
        message.setSize(width - 48, 1);   // with the width known, it can tell how high the text is
        message.setFocusable(false);
        content.add(message, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        Theme.closeOnEscape(this);
        pack();
        setSize(width, getHeight() + 16);
        setLocationRelativeTo(window);
    }

    // Returns true if the user clicked the yes button
    static boolean ask(JFrame window, String title, String text, String yesText, Color color) {
        ConfirmDialog dialog = new ConfirmDialog(window, title, text, yesText, color);
        dialog.setVisible(true);   // waits here until the dialog is closed
        return dialog.confirmed;
    }
}
