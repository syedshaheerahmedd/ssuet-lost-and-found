package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Rectangle;
import java.util.Arrays;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import lostfound.Item;
import lostfound.LostFoundSystem;

// The window: menu on the left, one screen at a time on the right
public class MainWindow extends JFrame {
    LostFoundSystem system;

    private CardLayout cardLayout = new CardLayout();
    private JPanel pages = new JPanel(cardLayout);
    private JPanel menu = new JPanel();
    private ButtonGroup menuGroup = new ButtonGroup();

    // The strange letters are the icons
    private MenuButton dashboardButton = new MenuButton("Dashboard", "\uE80F");
    private MenuButton itemsButton = new MenuButton("All items", "\uE8FD");
    private MenuButton reportButton = new MenuButton("Report an item", "\uE710");
    private MenuButton claimsButton = new MenuButton("Claims", "\uE716");

    private DashboardView dashboardView;
    private ItemsView itemsView;
    private ReportView reportView;
    private ClaimsView claimsView;

    private JLabel message = Theme.label("", Theme.bold(14), Color.WHITE);
    private Timer messageTimer = new Timer(4000, e -> message.setVisible(false));

    public MainWindow(LostFoundSystem system) {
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
        addPage(claimsButton, claimsView);

        message.setOpaque(true);
        message.setBorder(new EmptyBorder(8, 16, 8, 16));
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

        setIconImages(Arrays.asList(getLogo(16), getLogo(32), getLogo(48)));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Smaller laptops cannot fit the full size
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1280, screen.width), Math.min(820, screen.height));
        setMinimumSize(new Dimension(1200, 680));
        setLocationRelativeTo(null);

        refresh();
        dashboardButton.setSelected(true);
    }

    private void createMenu() {
        JLabel title = Theme.label("Lost & Found", Theme.bold(18), Color.WHITE);
        title.setIcon(new ImageIcon(getLogo(60)));
        title.setIconTextGap(14);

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

    private Image getLogo(int size) {
        ImageIcon logo = new ImageIcon(MainWindow.class.getResource("logo.png"));
        return logo.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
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
