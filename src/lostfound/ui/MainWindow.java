package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import lostfound.Accounts;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.User;

// The window: menu on the left, one screen at a time on the right
public class MainWindow extends JFrame {
    LostFoundSystem system;

    private CardLayout cardLayout = new CardLayout();
    private JPanel pages = new JPanel(cardLayout);
    private JPanel menu = new JPanel();
    private ButtonGroup menuGroup = new ButtonGroup();

    private MenuButton dashboardButton = new MenuButton("Dashboard", "home");
    private MenuButton itemsButton = new MenuButton("All items", "list");
    private MenuButton reportButton = new MenuButton("Report an item", "plus");
    private MenuButton claimsButton = new MenuButton("Claims", "person");

    private DashboardView dashboardView;
    private ItemsView itemsView;
    private ReportView reportView;
    private ClaimsView claimsView;

    private RoundLabel message = new RoundLabel("", Color.WHITE, Theme.NAVY);
    private Timer messageTimer = new Timer(4000, e -> message.setVisible(false));

    public MainWindow(LostFoundSystem system, Accounts accounts) {
        super("SSUET Lost & Found");
        this.system = system;
        dashboardView = new DashboardView(this);
        itemsView = new ItemsView(this);
        reportView = new ReportView(this);
        claimsView = new ClaimsView(this);

        createMenu();
        addPage(dashboardButton, dashboardView);
        addPage(itemsButton, itemsView);
        addPage(reportButton, reportView);
        if (system.getUser().isStaff()) {
            addPage(claimsButton, claimsView);
        }
        addAccount(accounts);

        message.setFont(Theme.STRONG);
        message.setBorder(new EmptyBorder(9, 20, 9, 20));
        message.setVisible(false);
        messageTimer.setRepeats(false);
        JPanel messageBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 32, 0));
        messageBar.setBackground(Theme.BACKGROUND);
        messageBar.setPreferredSize(new Dimension(0, 48));
        messageBar.add(message);

        JPanel right = new JPanel(new BorderLayout());
        right.add(pages, BorderLayout.CENTER);
        right.add(messageBar, BorderLayout.SOUTH);
        add(menu, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        Theme.setUpWindow(this);

        refresh();
        dashboardButton.setSelected(true);
    }

    private void createMenu() {
        JLabel title = Theme.label("Lost & Found", Theme.SUBTITLE, Color.WHITE);
        title.setIcon(new ImageIcon(Theme.getLogo(52)));
        title.setIconTextGap(12);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Theme.NAVY);
        menu.setBorder(new EmptyBorder(24, 14, 20, 14));
        menu.add(title);
        menu.add(Box.createVerticalStrut(24));
    }

    private void addPage(MenuButton button, JPanel page) {
        String name = button.getText();
        pages.add(page, name);
        button.addActionListener(e -> cardLayout.show(pages, name));
        menuGroup.add(button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(6));
    }

    // Name and log out button at the bottom of the menu
    private void addAccount(Accounts accounts) {
        User user = system.getUser();
        JLabel name = Theme.label(user.getName(), Theme.STRONG, Color.WHITE);
        JLabel role = Theme.label(user.isStaff() ? "Staff" : user.getRollNo(), Theme.SMALL, Theme.LIGHT_GREY);
        name.setBorder(new EmptyBorder(0, 16, 2, 0));
        role.setBorder(new EmptyBorder(0, 16, 10, 0));
        name.setMaximumSize(new Dimension(204, 24));

        MenuButton logOutButton = new MenuButton("Log out", "logout");
        logOutButton.addActionListener(e -> {
            system.setUser(null);
            Theme.switchWindow(this, new LoginWindow(system, accounts));
        });
        menu.add(Box.createVerticalGlue());
        menu.add(name);
        menu.add(role);
        menu.add(logOutButton);
    }

    // Called after every change so all the screens show the new data
    void refresh() {
        dashboardView.refresh();
        itemsView.refresh();
        reportView.refresh();
        claimsView.refresh();
        int waiting = system.getClaims().size();
        claimsButton.setText(waiting == 0 ? "Claims" : "Claims (" + waiting + ")");
    }

    void openItem(Item item) {
        itemsView.selectItem(item);
        itemsButton.doClick();
    }

    void openClaims() {
        claimsButton.doClick();
    }

    void showMessage(String text) {
        message.setText(text);
        message.setBackground(Theme.NAVY);
        message.setVisible(true);
        messageTimer.restart();
    }

    void showError(String text) {
        showMessage(text);
        message.setBackground(Theme.RED);
    }
}
