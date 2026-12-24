package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// Card where a student makes an account
class SignUpForm extends RoundPanel {
    private LoginWindow window;

    private Field name = new Field("Your name", " ", new JTextField(10));
    private Field rollNo = new Field("Roll number", "For example: 2024-SE-041", new JTextField(10));
    private Field password = new Field("Password", "At least 8 characters.", new JPasswordField(10));
    private Field repeat = new Field("Repeat password", " ", new JPasswordField(10));

    SignUpForm(LoginWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(420, 590));

        RoundButton createButton = new RoundButton("Create account", Theme.NAVY);
        createButton.addActionListener(e -> create());
        window.getRootPane().setDefaultButton(createButton);   // Enter sends the form

        JPanel top = Theme.panel(new BorderLayout(0, 20));
        top.add(window.createChoice(true), BorderLayout.NORTH);
        top.add(Theme.pageTitle("Create your account", "You only need to do this once."), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(Theme.column(name, rollNo, password, repeat), BorderLayout.CENTER);
        add(createButton, BorderLayout.SOUTH);
        name.focus();
    }

    private void create() {
        boolean nameOk = name.isFilled("Enter your name.");
        boolean rollNoOk = rollNo.isFilled("Enter your roll number.");
        boolean passwordOk = password.isFilled("Enter a password.");
        if (passwordOk && password.getPassword().length() < 8) {
            password.showError("Use at least 8 characters.");
            passwordOk = false;
        }
        boolean repeatOk = repeat.getPassword().equals(password.getPassword());
        if (passwordOk && !repeatOk) {
            repeat.showError("The passwords are not the same.");
        }
        if (!nameOk || !rollNoOk || !passwordOk || !repeatOk) {
            return;
        }

        try {
            window.openApp(window.accounts.signUp(rollNo.getText(), name.getText(), password.getPassword()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            rollNo.showError(e.getMessage());
        } catch (IOException e) {
            repeat.showError("The account could not be saved on this computer.");
        }
    }
}
