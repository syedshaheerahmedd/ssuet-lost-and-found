package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// Form for reporting a lost or found item
class ReportView extends JPanel {
    // STRICT refuses dates like 31/02/2026
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private MainWindow window;
    private LostFoundSystem system;

    private JRadioButton lostButton = new JRadioButton("I lost something", true);
    private JRadioButton foundButton = new JRadioButton("I found something");
    private JTextField nameBox = new JTextField(10);
    private JTextField locationBox = new JTextField(10);
    private Field name = new Field("Item name", "For example: Black backpack", nameBox);
    private JComboBox<String> category = new JComboBox<>(new String[] {
        "Electronics", "Bags", "Cards and documents", "Keys", "Books and notes", "Clothing", "Other"});
    private Field location = new Field("Location", "For example: Library, 2nd floor", locationBox);
    private Field date = new Field("Date", "Day/month/year", new JTextField(10));
    private Field description = new Field("Description (optional)",
            "Colour, brand, or anything that helps identify it.", new JTextArea(3, 20));
    private Field reporterName = new Field("Your name", " ", new JTextField(10));
    private Field reporterContact = new Field("Phone or email", " ", new JTextField(10));
    private TagPreview preview = new TagPreview();

    ReportView(MainWindow window) {
        super(new BorderLayout(0, 20));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(24, 32, 12, 32));

        date.setText(LocalDate.now().format(DATE_FORMAT));
        KeyAdapter typing = new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                refresh();
            }
        };
        nameBox.addKeyListener(typing);
        locationBox.addKeyListener(typing);

        JPanel center = Theme.panel(new BorderLayout(16, 0));
        center.add(createFormCard(), BorderLayout.CENTER);
        center.add(createTagCard(), BorderLayout.EAST);
        add(Theme.pageTitle("Report an item", "Tell us what was lost or found, and where."), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        ButtonGroup group = new ButtonGroup();
        JPanel choice = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (JRadioButton button : new JRadioButton[] {lostButton, foundButton}) {
            button.setFont(Theme.bold(15));
            button.setOpaque(false);
            button.setBorder(new EmptyBorder(0, 0, 0, 24));
            group.add(button);
            choice.add(button);
        }

        JLabel categoryLabel = Theme.label("Category", Theme.bold(13), Theme.TEXT);
        categoryLabel.setLabelFor(category);
        category.setFont(Theme.font(14));
        JPanel categoryPanel = Theme.panel(new BorderLayout(0, 5));
        categoryPanel.add(categoryLabel, BorderLayout.NORTH);
        categoryPanel.add(category, BorderLayout.CENTER);
        categoryPanel.add(Theme.label(" ", Theme.font(12), Theme.GREY), BorderLayout.SOUTH);

        RoundButton addButton = new RoundButton("Add report", true);
        addButton.addActionListener(e -> addReport());
        JPanel buttonPanel = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonPanel.add(addButton);

        JPanel form = Theme.panel(null);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(choice);
        form.add(Box.createVerticalStrut(16));
        form.add(createRow(name, categoryPanel));
        form.add(Box.createVerticalStrut(10));
        form.add(createRow(location, date));
        form.add(Box.createVerticalStrut(10));
        form.add(description);
        form.add(Box.createVerticalStrut(10));
        form.add(createRow(reporterName, reporterContact));
        form.add(Box.createVerticalStrut(6));
        form.add(buttonPanel);

        JPanel top = Theme.panel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        RoundPanel card = new RoundPanel();
        card.add(Theme.scroll(top), BorderLayout.CENTER);
        return card;
    }

    private JPanel createRow(JComponent left, JComponent right) {
        JPanel row = Theme.panel(new GridLayout(1, 2, 16, 0));
        row.add(left);
        row.add(right);
        return row;
    }

    private JPanel createTagCard() {
        RoundPanel card = new RoundPanel();
        card.add(Theme.label("Item tag", Theme.bold(17), Theme.TEXT), BorderLayout.NORTH);
        card.add(preview, BorderLayout.CENTER);
        card.add(Theme.label("Keep this ID to search for the item later.", Theme.font(13), Theme.GREY),
                BorderLayout.SOUTH);
        JPanel top = Theme.panel(new BorderLayout());
        top.add(card, BorderLayout.NORTH);
        return top;
    }

    private void addReport() {
        LocalDate day = readDate();
        boolean nameOk = name.isFilled("Enter the item name.");
        boolean locationOk = location.isFilled("Enter where it was lost or found.");
        boolean reporterOk = reporterName.isFilled("Enter your name.");
        boolean contactOk = reporterContact.isFilled("Enter a phone number or email.");
        if (day == null || !nameOk || !locationOk || !reporterOk || !contactOk) {
            return;
        }

        Status status = lostButton.isSelected() ? Status.LOST : Status.FOUND;
        Item item = system.reportItem(status, name.getText(), (String) category.getSelectedItem(),
                description.getText(), location.getText(), day, reporterName.getText(), reporterContact.getText());

        name.setText("");
        location.setText("");
        description.setText("");
        reporterName.setText("");
        reporterContact.setText("");
        date.setText(LocalDate.now().format(DATE_FORMAT));
        window.refresh();
        window.openItem(item);
        window.showMessage("Report added. The item ID is " + item.getId() + ".");
    }

    // Returns null and shows an error if the date is wrong
    private LocalDate readDate() {
        try {
            LocalDate day = LocalDate.parse(date.getText(), DATE_FORMAT);
            if (day.isAfter(LocalDate.now())) {
                date.showError("The date cannot be in the future.");
                return null;
            }
            date.clearError();
            return day;
        } catch (DateTimeParseException e) {
            date.showError("Use a real day/month/year.");
            return null;
        }
    }

    void refresh() {
        preview.update(system.getNextItemId(), name.getText(), location.getText());
    }
}
