package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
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
        add(createWelcome(), Theme.phone ? BorderLayout.NORTH : BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        Theme.setUpWindow(this);

        showLogin();
    }

    private JPanel createWelcome() {
        JPanel text = Theme.panel(null);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        addCentered(text, new JLabel(new ImageIcon(Theme.getLogo(Theme.phone ? 60 : 132))), Theme.phone ? 6 : 28);
        addCentered(text, Theme.label("Lost & Found", Theme.phone ? Theme.SUBTITLE : Theme.TITLE, Color.WHITE),
                Theme.phone ? 2 : 10);
        addCentered(text, Theme.label("Report it, find it, claim it.", Theme.BODY, Theme.LIGHT_GREY),
                Theme.phone ? 0 : 36);
        if (!Theme.phone) {
            addPoint(text, "search", "See items that look like yours at once");
            addPoint(text, "person", "Claim an item by proving it is yours");
            addPoint(text, "check", "The student who found it decides");
        }

        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(Theme.NAVY);
        left.setPreferredSize(Theme.phone ? new Dimension(0, 150) : new Dimension(460, 0));
        left.add(text);
        return left;
    }

    private void addCentered(JPanel panel, JLabel label, int spaceBelow) {
        label.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(spaceBelow));
    }

    private void addPoint(JPanel panel, String icon, String text) {
        JLabel point = Theme.label(text, Theme.BODY, Color.WHITE);
        point.setIcon(new LineIcon(icon));
        point.setIconTextGap(14);
        JPanel row = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 7));
        row.setMaximumSize(new Dimension(290, 34));
        row.add(point);
        panel.add(row);
    }

    // Both forms have this at the top, so a new student sees at once where to start
    JPanel createChoice(boolean newAccount) {
        TabButton loginButton = new TabButton("Log in");
        TabButton signUpButton = new TabButton("New account");
        ButtonGroup group = new ButtonGroup();
        group.add(loginButton);
        group.add(signUpButton);
        if (newAccount) {
            signUpButton.setSelected(true);
            loginButton.addActionListener(e -> showLogin());
        } else {
            loginButton.setSelected(true);
            signUpButton.addActionListener(e -> showSignUp());
        }

        JPanel choice = new JPanel(new GridLayout(1, 2, 4, 0)) {
            protected void paintComponent(Graphics g) {
                Theme.smooth(g).setColor(Theme.LINE);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
        };
        choice.setOpaque(false);
        choice.setBorder(new EmptyBorder(4, 4, 4, 4));
        choice.add(loginButton);
        choice.add(signUpButton);
        return choice;
    }

    void showLogin() {
        showForm(new LoginForm(this));
    }

    void showSignUp() {
        showForm(new SignUpForm(this));
    }

    private void showForm(JPanel form) {
        right.removeAll();
        if (Theme.phone) {
            right.setLayout(new BorderLayout());
            right.setBorder(Theme.pageBorder());
            right.add(Theme.scrollPage(form));
        } else {
            // Both forms start at the same height, so the switch does not move
            JPanel place = Theme.panel(new BorderLayout());
            place.setPreferredSize(new Dimension(420, 600));
            place.add(form, BorderLayout.NORTH);
            right.add(place);
        }
        right.revalidate();
        right.repaint();
    }

    void openApp(User user) {
        system.setUser(user);
        Theme.switchWindow(this, new MainWindow(system, accounts));
    }
}
