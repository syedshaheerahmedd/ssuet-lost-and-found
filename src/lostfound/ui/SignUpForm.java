package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.io.IOException;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// Card where a student makes an account. It also makes the staff account when the app is new.
class SignUpForm extends RoundPanel {
    private LoginWindow window;
    private boolean staff;

    private Field name = new Field("Your name", " ", new JTextField(10));
    private Field rollNo = new Field("Roll number", "For example: 2024-SE-041", new JTextField(10));
    private Field password = new Field("Password", "At least 8 characters.", new JPasswordField(10));
    private Field repeat = new Field("Repeat password", " ", new JPasswordField(10));

    SignUpForm(LoginWindow window, boolean staff) {
        this.window = window;
        this.staff = staff;
        setPreferredSize(new Dimension(420, staff ? 450 : 590));

        RoundButton createButton = new RoundButton("Create account", Theme.NAVY);
        createButton.addActionListener(e -> create());
        window.getRootPane().setDefaultButton(createButton);   // Enter sends the form

        if (staff) {
            add(Theme.pageTitle("Create the staff account", "Do this once. Log in later with the word: staff"),
                    BorderLayout.NORTH);
            add(Theme.column(name, password, repeat), BorderLayout.CENTER);
            add(Theme.column(createButton), BorderLayout.SOUTH);
        } else {
            RoundButton backButton = new RoundButton("Back to log in", Color.WHITE);
            backButton.addActionListener(e -> window.showLogin());
            add(Theme.pageTitle("Create an account", "For students. You can claim items with it."),
                    BorderLayout.NORTH);
            add(Theme.column(name, rollNo, password, repeat), BorderLayout.CENTER);
            add(Theme.column(createButton, backButton), BorderLayout.SOUTH);
        }
        name.focus();
    }

    private void create() {
        boolean nameOk = name.isFilled("Enter your name.");
        boolean rollNoOk = staff || rollNo.isFilled("Enter your roll number.");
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
            if (staff) {
                window.openApp(window.accounts.addStaff(name.getText(), password.getPassword()));
            } else {
                window.openApp(window.accounts.addStudent(rollNo.getText(), name.getText(), password.getPassword()));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            rollNo.showError(e.getMessage());
        } catch (IOException e) {
            repeat.showError("The account could not be saved on this computer.");
        }
    }
}
