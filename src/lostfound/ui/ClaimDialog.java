package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import lostfound.Item;
import lostfound.User;

// Small window where a student claims an item
class ClaimDialog extends JDialog {
    private MainWindow window;
    private Item item;

    private Field contact = new Field("Phone or email", " ", new JTextField(10));
    private Field proof = new Field("Proof of ownership",
            "For example: a mark on it, or what is inside.", new JTextArea(3, 20));

    ClaimDialog(MainWindow window, Item item) {
        super(window, "Claim item " + item.getId(), true);
        this.window = window;
        this.item = item;

        JPanel form = Theme.panel(null);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(contact);
        form.add(Box.createVerticalStrut(8));
        form.add(proof);

        RoundButton cancelButton = new RoundButton("Cancel", Color.WHITE);
        cancelButton.addActionListener(e -> dispose());
        RoundButton submitButton = new RoundButton("Submit claim", Theme.NAVY);
        submitButton.addActionListener(e -> submit());
        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(cancelButton);
        buttons.add(submitButton);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(22, 26, 20, 26));
        User user = window.system.getUser();
        content.add(Theme.pageTitle("Claim " + item.getName(), "As " + user.getName() + ", " + user.getRollNo()),
                BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        Theme.closeOnEscape(this);
        getRootPane().setDefaultButton(submitButton);   // Enter submits the form
        setSize(new Dimension(Math.min(520, window.getWidth() - 16), 440));
        setLocationRelativeTo(window);
    }

    private void submit() {
        boolean contactOk = contact.isFilled("Enter a phone number or email.");
        boolean proofOk = proof.isFilled("Describe something that proves it is yours.");
        if (!contactOk || !proofOk) {
            return;
        }

        try {
            window.system.submitClaim(item.getId(), contact.getText(), proof.getText());
        } catch (IllegalStateException e) {
            proof.showError(e.getMessage());
            return;
        }
        dispose();
        window.refresh();
        window.showMessage("Claim submitted. It is number " + window.system.getClaims().size() + " in the queue.");
    }
}
