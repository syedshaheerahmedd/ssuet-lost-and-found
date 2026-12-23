package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import lostfound.Accounts;
import lostfound.LostFoundSystem;
import lostfound.User;

// First window of the app. The main window opens after logging in.
public class LoginWindow extends JFrame {
    Accounts accounts;

    private LostFoundSystem system;
    private JPanel right = new JPanel(new GridBagLayout());   // keeps the form in the middle

    public LoginWindow(LostFoundSystem system, Accounts accounts) {
        super("SSUET Lost & Found");
        this.system = system;
        this.accounts = accounts;

        right.setBackground(Theme.BACKGROUND);
        add(createWelcome(), BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        Theme.setUpWindow(this);

        if (accounts.hasStaff()) {
            showLogin();
        } else {
            showForm(new SignUpForm(this, true));
        }
    }

    private JPanel createWelcome() {
        JPanel text = Theme.panel(null);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        addCentered(text, new JLabel(new ImageIcon(Theme.getLogo(132))), 28);
        addCentered(text, Theme.label("Lost & Found", Theme.TITLE, Color.WHITE), 10);
        addCentered(text, Theme.label("Report it, find it, claim it.", Theme.BODY, Theme.LIGHT_GREY), 0);

        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(Theme.NAVY);
        left.setPreferredSize(new Dimension(460, 0));
        left.add(text);
        return left;
    }

    private void addCentered(JPanel panel, JLabel label, int spaceBelow) {
        label.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(spaceBelow));
    }

    void showLogin() {
        showForm(new LoginForm(this));
    }

    void showSignUp() {
        showForm(new SignUpForm(this, false));
    }

    private void showForm(JPanel form) {
        right.removeAll();
        right.add(form);
        right.revalidate();
        right.repaint();
    }

    void openApp(User user) {
        system.setUser(user);
        Theme.switchWindow(this, new MainWindow(system, accounts));
    }
}
