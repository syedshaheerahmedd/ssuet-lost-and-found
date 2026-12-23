package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import lostfound.User;

// Card where students and staff log in
class LoginForm extends RoundPanel {
    private LoginWindow window;
    private Field rollNo = new Field("Roll number", "Staff log in with the word: staff", new JTextField(10));
    private Field password = new Field("Password", " ", new JPasswordField(10));

    LoginForm(LoginWindow window) {
        this.window = window;
        setPreferredSize(new Dimension(420, 410));

        RoundButton loginButton = new RoundButton("Log in", Theme.NAVY);
        loginButton.addActionListener(e -> login());
        RoundButton signUpButton = new RoundButton("Create a student account", Color.WHITE);
        signUpButton.addActionListener(e -> window.showSignUp());

        add(Theme.pageTitle("Log in", "Use your roll number and password."), BorderLayout.NORTH);
        add(Theme.column(rollNo, password), BorderLayout.CENTER);
        add(Theme.column(loginButton, signUpButton), BorderLayout.SOUTH);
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
