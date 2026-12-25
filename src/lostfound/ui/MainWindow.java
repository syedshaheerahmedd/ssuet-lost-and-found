package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import lostfound.Accounts;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;
import lostfound.User;

// The window: menu on the left (at the bottom on a phone), and one screen at a time
public class MainWindow extends JFrame {
    LostFoundSystem system;

    private CardLayout cardLayout = new CardLayout();
    private JPanel pages = new JPanel(cardLayout);
    private JPanel menu = new JPanel();
    private ButtonGroup menuGroup = new ButtonGroup();

    private MenuButton dashboardButton = new MenuButton(Theme.phone ? "Home" : "Dashboard", "home");
    private MenuButton itemsButton = new MenuButton(Theme.phone ? "Items" : "All items", "list");
    private MenuButton reportButton = new MenuButton(Theme.phone ? "Report" : "Report an item", "plus");
    private MenuButton claimsButton = new MenuButton("Claims", "person");
    private MenuButton activityButton = new MenuButton(Theme.phone ? "Activity" : "My activity", "clock");
    private MenuButton structuresButton = new MenuButton("How it works", "tree");

    private DashboardView dashboardView;
    private ItemsView itemsView;
    private ReportView reportView;
    private ClaimsView claimsView;
    private ActivityView activityView;
    private StructuresView structuresView;

    private RoundLabel message = new RoundLabel("", Color.WHITE, Theme.NAVY);
    private Timer messageTimer = new Timer(4000, e -> message.setVisible(false));

    public MainWindow(LostFoundSystem system, Accounts accounts) {
        super("SSUET Lost & Found");
        this.system = system;
        dashboardView = new DashboardView(this);
        itemsView = new ItemsView(this);
        reportView = new ReportView(this);
        claimsView = new ClaimsView(this);
        activityView = new ActivityView(this);
        structuresView = new StructuresView(this);

        createMenu();
        addPage(dashboardButton, dashboardView);
        addPage(itemsButton, itemsView);
        addPage(reportButton, reportView);
        addPage(claimsButton, claimsView);
        addPage(activityButton, activityView);
        addPage(structuresButton, structuresView);
        addAccount(accounts);

        message.setFont(Theme.STRONG);
        message.setBorder(new EmptyBorder(9, 20, 9, 20));
        message.setVisible(false);
        messageTimer.setRepeats(false);
        if (Theme.phone) {
            message.setFont(Theme.STRONG.deriveFont(13f));
            message.setBorder(new EmptyBorder(9, 12, 9, 12));
        }
        getLayeredPane().add(message, JLayeredPane.POPUP_LAYER);   // over the page, so it needs no room of its own

        pages.setBackground(Theme.BACKGROUND);
        add(menu, Theme.phone ? BorderLayout.SOUTH : BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);

        Theme.setUpWindow(this);

        refresh();
        dashboardButton.setSelected(true);
        SwingUtilities.invokeLater(() -> dashboardButton.requestFocusInWindow());
    }

    private void createMenu() {
        menu.setBackground(Theme.NAVY);
        if (Theme.phone) {
            menu.setLayout(new GridLayout(1, 5));
            menu.setBorder(new EmptyBorder(4, 4, 4, 4));
            return;
        }

        JLabel title = Theme.label("Lost & Found", Theme.SUBTITLE, Color.WHITE);
        title.setIcon(new ImageIcon(Theme.getLogo(52)));
        title.setIconTextGap(12);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(24, 14, 20, 14));
        menu.add(title);
        menu.add(Box.createVerticalStrut(24));
    }

    private void addPage(MenuButton button, JPanel page) {
        String name = button.getText();
        pages.add(Theme.phone ? Theme.scrollPage(page) : page, name);
        // Waits until the text box of the old page is left
        button.addActionListener(e -> SwingUtilities.invokeLater(() -> cardLayout.show(pages, name)));
        menuGroup.add(button);
        if (Theme.phone && button == structuresButton) {
            return;   // no room in the menu, so the first page has a button for it
        }
        menu.add(button);
        if (!Theme.phone) {
            menu.add(Box.createVerticalStrut(6));
        }
    }

    // Name and log out button at the bottom of the menu, or at the top on a phone
    private void addAccount(Accounts accounts) {
        User user = system.getUser();
        JLabel name = Theme.label(user.getName(), Theme.STRONG, Color.WHITE);
        JLabel rollNo = Theme.label(user.getRollNo(), Theme.SMALL, Theme.LIGHT_GREY);
        if (Theme.phone) {
            addTopBar(name, rollNo, accounts);
        } else {
            addToMenu(name, rollNo, accounts);
        }
    }

    private void addTopBar(JLabel name, JLabel rollNo, Accounts accounts) {
        RoundButton logOutButton = new RoundButton("Log out", "logout", Theme.LIGHT_NAVY);
        logOutButton.addActionListener(e -> logOut(accounts));
        JPanel text = Theme.panel(new GridLayout(2, 1));
        text.add(name);
        text.add(rollNo);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(Theme.NAVY);
        top.setBorder(new EmptyBorder(8, 12, 8, 12));
        top.add(new JLabel(new ImageIcon(Theme.getLogo(40))), BorderLayout.WEST);
        top.add(text, BorderLayout.CENTER);
        top.add(logOutButton, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
    }

    private void addToMenu(JLabel name, JLabel rollNo, Accounts accounts) {
        name.setBorder(new EmptyBorder(0, 16, 2, 0));
        rollNo.setBorder(new EmptyBorder(0, 16, 10, 0));
        name.setMaximumSize(new Dimension(204, 24));

        MenuButton logOutButton = new MenuButton("Log out", "logout");
        logOutButton.addActionListener(e -> logOut(accounts));
        menu.add(Box.createVerticalGlue());
        menu.add(name);
        menu.add(rollNo);
        menu.add(logOutButton);
    }

    private void logOut(Accounts accounts) {
        system.setUser(null);
        Theme.switchWindow(this, new LoginWindow(system, accounts));
    }

    // Called after every change so all the screens show the new data
    void refresh() {
        dashboardView.refresh();
        itemsView.refresh();
        reportView.refresh();
        claimsView.refresh();
        activityView.refresh();
        structuresView.refresh();
        int waiting = system.getClaimsToDecide().size();
        claimsButton.setText(waiting == 0 ? "Claims" : "Claims (" + waiting + ")");
    }

    void openItem(Item item) {
        itemsView.selectItem(item);
        itemsButton.doClick();
    }

    void openItems(Status status) {
        itemsView.showStatus(status);
        itemsButton.doClick();
    }

    void openReport(Status status) {
        reportButton.doClick();
        reportView.setStatus(status);   // after opening the page, because a hidden text box cannot get the cursor
    }

    void openStructures() {
        structuresButton.doClick();
    }

    void openClaims() {
        claimsButton.doClick();
    }

    void showMessage(String text) {
        message.setText(text);
        message.setBackground(Theme.NAVY);
        // Next to the title of the page, or above the menu on a phone
        Dimension size = message.getPreferredSize();
        int width = Math.min(size.width, pages.getWidth() - 16);
        int x = pages.getX() + pages.getWidth() - width;
        int y = pages.getY() + pages.getHeight() - size.height;
        message.setBounds(Theme.phone ? x / 2 : x - 32, Theme.phone ? y - 12 : 28, width, size.height);
        message.setVisible(true);
        messageTimer.restart();
    }

    void showError(String text) {
        showMessage(text);
        message.setBackground(Theme.RED);
    }
}
