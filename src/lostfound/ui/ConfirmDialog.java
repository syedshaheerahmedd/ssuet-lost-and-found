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

    private ConfirmDialog(JFrame window, String title, String text, String yesText) {
        super(window, title, true);

        RoundButton noButton = new RoundButton("Cancel", Color.WHITE);
        noButton.addActionListener(e -> dispose());
        RoundButton yesButton = new RoundButton(yesText, Theme.RED);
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
        content.add(Theme.label(text, Theme.BODY, Theme.GREY), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        Theme.closeOnEscape(this);
        pack();
        setSize(Math.min(440, window.getWidth() - 16), getHeight() + 16);
        setLocationRelativeTo(window);
    }

    // Returns true if the user clicked the yes button
    static boolean ask(JFrame window, String title, String text, String yesText) {
        ConfirmDialog dialog = new ConfirmDialog(window, title, text, yesText);
        dialog.setVisible(true);   // waits here until the dialog is closed
        return dialog.confirmed;
    }
}
