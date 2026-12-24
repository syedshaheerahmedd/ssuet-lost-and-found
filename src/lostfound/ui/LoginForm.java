package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import lostfound.User;

// Card where a student logs in
class LoginForm extends RoundPanel {
    private LoginWindow window;
    private Field rollNo = new Field("Roll number", "For example: 2024-SE-041", new JTextField(10));
    private Field password = new Field("Password", " ", new JPasswordField(10));

    LoginForm(LoginWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(420, 410));

        RoundButton loginButton = new RoundButton("Log in", Theme.NAVY);
        loginButton.addActionListener(e -> login());

        JPanel top = Theme.panel(new BorderLayout(0, 20));
        top.add(window.createChoice(false), BorderLayout.NORTH);
        top.add(Theme.pageTitle("Welcome back", "Log in with your roll number and password."), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(Theme.column(rollNo, password), BorderLayout.CENTER);
        add(loginButton, BorderLayout.SOUTH);
        window.getRootPane().setDefaultButton(loginButton);   // Enter logs in
        rollNo.focus();
    }

    private void login() {
        boolean rollNoOk = rollNo.isFilled("Enter your roll number.");
        boolean passwordOk = password.isFilled("Enter your password.");
        if (!rollNoOk || !passwordOk) {
            return;
        }

        User user = window.accounts.login(rollNo.getText(), password.getPassword());
        if (user == null) {
            // Does not say which one is wrong, so nobody can find out who has an account
            password.setText("");
            password.showError("Wrong roll number or password.");
            password.focus();
        } else {
            window.openApp(user);
        }
    }
}
