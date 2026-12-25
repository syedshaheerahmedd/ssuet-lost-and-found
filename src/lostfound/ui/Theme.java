package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import lostfound.Status;

// Colours, fonts and small helper methods used by all the screens
class Theme {
    static final Color NAVY = new Color(22, 33, 58);
    static final Color LIGHT_NAVY = new Color(42, 58, 94);
    static final Color MENU_HOVER = new Color(32, 45, 75);
    static final Color BACKGROUND = new Color(243, 245, 249);
    static final Color LINE = new Color(223, 227, 235);
    static final Color BORDER = new Color(185, 193, 208);
    static final Color SELECTED = new Color(252, 244, 223);
    static final Color HOVER = new Color(248, 249, 252);
    static final Color TEXT = new Color(27, 36, 54);
    static final Color GREY = new Color(93, 103, 123);
    static final Color LIGHT_GREY = new Color(180, 190, 211);
    static final Color YELLOW = new Color(242, 179, 61);
    static final Color BLUE = new Color(59, 111, 224);
    static final Color GREEN = new Color(18, 107, 64);
    static final Color RED = new Color(180, 35, 24);
    static final Color LIGHT_RED = new Color(201, 52, 40);
    static final Color SHADOW = new Color(22, 33, 58, 45);
    static final Color TAG = new Color(251, 227, 169);
    static final Color TAG_HOVER = new Color(247, 215, 140);
    static final Color TAG_BORDER = new Color(221, 184, 94);
    static final Color TAG_TEXT = new Color(95, 63, 5);

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy");

    // True in the browser, where the page around the app is already a window
    static boolean web = Boolean.getBoolean("lostfound.web");

    // On a phone the parts of a page are under each other instead of side by side
    static boolean phone = getScreen().width < 1000;

    // The font files come with the app, so the text looks the same on every computer
    private static final Font REGULAR = loadFont("PublicSans-Regular.ttf");
    private static final Font SEMI_BOLD = loadFont("PublicSans-SemiBold.ttf");
    private static final Font BOLD = loadFont("PublicSans-Bold.ttf");

    // Every text in the app uses one of these styles
    static final Font SMALL = REGULAR.deriveFont(13f);
    static final Font BODY = REGULAR.deriveFont(14f);
    static final Font STRONG = SEMI_BOLD.deriveFont(14f);
    static final Font HEADING = SEMI_BOLD.deriveFont(16f);
    static final Font SUBTITLE = BOLD.deriveFont(20f);
    static final Font TITLE = BOLD.deriveFont(phone ? 24f : 28f);

    private static Rectangle getScreen() {
        return GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }

    private static Font loadFont(String fileName) {
        try (InputStream file = Theme.class.getResourceAsStream(fileName)) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, file);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (Exception e) {
            System.out.println("Could not load " + fileName + ", using the default font.");
            return new Font("SansSerif", Font.PLAIN, 14);
        }
    }

    // Item IDs have a little more space between the numbers, so they are easy to read
    static Font idFont(float size) {
        return BOLD.deriveFont(size).deriveFont(Collections.singletonMap(TextAttribute.TRACKING, 0.04f));
    }

    static Color textColor(Status status) {
        if (status == Status.LOST) {
            return new Color(168, 51, 15);
        } else if (status == Status.FOUND) {
            return new Color(27, 87, 176);
        } else {
            return GREEN;
        }
    }

    static Color backColor(Status status) {
        if (status == Status.LOST) {
            return new Color(253, 235, 228);
        } else if (status == Status.FOUND) {
            return new Color(230, 239, 253);
        } else {
            return new Color(227, 244, 234);
        }
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        // Without this, an item named "<html>..." would be drawn as a web page
        label.putClientProperty("html.disable", true);
        return label;
    }

    // A panel with no background of its own
    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel pageTitle(String title, String subtitle) {
        JPanel panel = panel(new BorderLayout(0, 4));
        panel.add(label(title, TITLE, TEXT), BorderLayout.NORTH);
        panel.add(label(subtitle, BODY, GREY), BorderLayout.CENTER);
        return panel;
    }

    // Title of a card, with the name of the data structure next to it
    static JPanel cardTitle(String title, String structure) {
        JPanel panel = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.add(label(title, HEADING, TEXT));
        panel.add(Box.createHorizontalStrut(10));
        panel.add(new RoundLabel(structure, GREY, BACKGROUND));
        return panel;
    }

    // Space around a page. The right side is small on a phone because the scroll bar is there.
    static EmptyBorder pageBorder() {
        return phone ? new EmptyBorder(16, 12, 12, 2) : new EmptyBorder(24, 32, 12, 32);
    }

    // For the second part of a page: on the right, or below the first part on a phone
    static String side() {
        return phone ? BorderLayout.SOUTH : BorderLayout.EAST;
    }

    // Scroll bar for one part of a page. On a phone the whole page scrolls instead.
    static JComponent scroll(JComponent content) {
        return phone ? content : scrollPage(content);
    }

    // The content gets narrower with the window, so it only scrolls up and down
    static JComponent scrollPage(JComponent content) {
        JPanel top = new JPanel(new BorderLayout()) {
            public Dimension getPreferredSize() {
                return new Dimension(100, super.getPreferredSize().height);
            }
        };
        top.setOpaque(false);
        top.add(content, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(top);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        if (phone) {
            scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);   // keeps the same width
        }
        scroll.getVerticalScrollBar().setUnitIncrement(phone ? 4 : 16);   // small steps follow the finger
        scroll.getVerticalScrollBar().setUI(new SlimScrollBar());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setOpaque(false);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    // Puts the parts under each other, all with the same width
    static JPanel column(JComponent... parts) {
        JPanel panel = panel(new GridBagLayout());
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.insets = new Insets(0, 0, 8, 0);
        for (JComponent part : parts) {
            panel.add(part, place);
        }
        return panel;
    }

    static Image getLogo(int size) {
        ImageIcon logo = new ImageIcon(Theme.class.getResource("logo.png"));
        return logo.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
    }

    // Icon, size and place of the login window and the main window
    static void setUpWindow(JFrame window) {
        window.setIconImages(Arrays.asList(getLogo(16), getLogo(32), getLogo(48)));
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Smaller laptops cannot fit the full size
        Rectangle screen = getScreen();
        window.setSize(Math.min(1280, screen.width), Math.min(820, screen.height));
        window.setUndecorated(web);
        if (phone || web) {
            window.setExtendedState(JFrame.MAXIMIZED_BOTH);   // also fits after turning the phone
        } else {
            window.setMinimumSize(new Dimension(1200, 680));
        }
        window.setLocationRelativeTo(null);
    }

    // Opens the new window in the same place and closes the old one
    static void switchWindow(JFrame oldWindow, JFrame newWindow) {
        newWindow.setBounds(oldWindow.getBounds());
        newWindow.setExtendedState(oldWindow.getExtendedState());
        newWindow.setVisible(true);
        oldWindow.dispose();
    }

    // Tells the action when the keyboard moves into this part (true) or out of it (false)
    static void onFocusChange(JComponent part, Consumer<Boolean> action) {
        part.addFocusListener(new FocusListener() {
            public void focusGained(FocusEvent e) {
                action.accept(true);
            }

            public void focusLost(FocusEvent e) {
                action.accept(false);
            }
        });
    }

    // Opens the row that is clicked, or the selected row with Enter. A click below the rows does nothing.
    static <T> void openRows(JList<T> list, Consumer<T> open) {
        list.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = list.locationToIndex(e.getPoint());
                if (row >= 0 && list.getCellBounds(row, row).contains(e.getPoint())) {
                    open.accept(list.getModel().getElementAt(row));
                }
            }
        });
        list.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && list.getSelectedValue() != null) {
                    open.accept(list.getSelectedValue());
                }
            }
        });
    }

    static void closeOnEscape(JDialog dialog) {
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // Turns on smooth edges and smooth text
    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        return g2;
    }

    // Draws the luggage tag shape with a hole in it
    static void drawTag(Graphics g, int x, int y, int width, int height) {
        int cut = Math.min(height / 3, 34);
        int[] xPoints = {x + cut, x + width, x + width, x + cut, x, x};
        int[] yPoints = {y, y, y + height, y + height, y + height - cut, y + cut};
        g.setColor(TAG);
        g.fillPolygon(xPoints, yPoints, 6);
        g.setColor(TAG_BORDER);
        g.drawPolygon(xPoints, yPoints, 6);

        int hole = cut * 2 / 3;
        g.setColor(Color.WHITE);
        g.fillOval(x + hole, y + (height - hole) / 2, hole, hole);
        g.setColor(TAG_BORDER);
        g.drawOval(x + hole, y + (height - hole) / 2, hole, hole);
    }

    // Draws text with its middle at (x, y)
    static void drawCentered(Graphics g, String text, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x - fm.stringWidth(text) / 2, y + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
