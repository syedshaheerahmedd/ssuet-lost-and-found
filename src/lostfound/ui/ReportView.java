package lostfound.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import lostfound.Item;
import lostfound.LostFoundSystem;
import lostfound.Status;

// Form for reporting a lost or found item
class ReportView extends JPanel {
    // STRICT refuses dates like 31/02/2026
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private MainWindow window;
    private LostFoundSystem system;

    private OptionButton lostButton = new OptionButton("I lost something");
    private OptionButton foundButton = new OptionButton("I found something");
    private Field name = new Field("Item name", "For example: Black backpack", new JTextField(10));
    private DropDown category = new DropDown(Item.CATEGORIES);
    private Field location = new Field("Location", "For example: Library, 2nd floor", new JTextField(10));
    private Field date = new Field("Date", "Day/month/year", new JTextField(10));
    private Field description = new Field("Description (optional)",
            "Colour, brand or anything that identifies it.", new JTextArea(3, 20));
    private Field reporterContact = new Field("Phone or email", " ", new JTextField(10));
    private TagPreview preview = new TagPreview();
    private MatchList matches;

    ReportView(MainWindow window) {
        super(new BorderLayout(0, 24));
        this.window = window;
        this.system = window.system;
        setBackground(Theme.BACKGROUND);
        setBorder(Theme.pageBorder());

        date.setText(LocalDate.now().format(DATE_FORMAT));
        name.onChange(this::refresh);
        location.onChange(this::refresh);
        date.onChange(this::refresh);
        category.addActionListener(e -> refresh());
        lostButton.addItemListener(e -> refresh());
        reporterContact.setText(system.getMyContact());
        matches = new MatchList("Type a name and place to see items like it.", window::openItem);

        JPanel center = Theme.panel(new BorderLayout(16, 16));
        center.add(createFormCard(), BorderLayout.CENTER);
        center.add(createTagCard(), Theme.side());
        add(Theme.pageTitle("Report an item", "Tell us what was lost or found, and where."), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createFormCard() {
        ButtonGroup group = new ButtonGroup();
        JPanel choice = Theme.panel(Theme.phone ? new GridLayout(1, 2, 8, 0) : new FlowLayout(FlowLayout.LEFT, 0, 0));
        group.add(lostButton);
        group.add(foundButton);
        lostButton.setSelected(true);
        choice.add(lostButton);
        if (!Theme.phone) {
            choice.add(Box.createHorizontalStrut(8));
        }
        choice.add(foundButton);

        JLabel categoryLabel = Theme.label("Category", Theme.STRONG, Theme.TEXT);
        categoryLabel.setLabelFor(category);
        JPanel categoryPanel = Theme.panel(new BorderLayout(0, 6));
        categoryPanel.add(categoryLabel, BorderLayout.NORTH);
        categoryPanel.add(category, BorderLayout.CENTER);
        categoryPanel.add(Theme.label(" ", Theme.SMALL, Theme.GREY), BorderLayout.SOUTH);

        RoundButton addButton = new RoundButton("Add report", "plus", Theme.NAVY);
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
        form.add(Theme.phone ? reporterContact : createRow(reporterContact, Theme.panel(null)));
        form.add(Box.createVerticalStrut(14));
        form.add(buttonPanel);

        RoundPanel card = new RoundPanel();
        card.add(Theme.scroll(form), BorderLayout.CENTER);
        return card;
    }

    private JPanel createRow(JComponent left, JComponent right) {
        JPanel row = Theme.panel(Theme.phone ? new GridLayout(2, 1, 0, 10) : new GridLayout(1, 2, 16, 0));
        row.add(left);
        row.add(right);
        return row;
    }

    private JPanel createTagCard() {
        RoundPanel card = new RoundPanel();
        card.add(Theme.label("Item tag", Theme.HEADING, Theme.TEXT), BorderLayout.NORTH);
        card.add(preview, BorderLayout.CENTER);
        card.add(Theme.label("Keep this ID to search for the item later.", Theme.SMALL, Theme.GREY),
                BorderLayout.SOUTH);

        RoundPanel matchCard = new RoundPanel();
        matchCard.add(Theme.cardTitle("Is it already here?", "Heap"), BorderLayout.NORTH);
        matchCard.add(Theme.scroll(matches), BorderLayout.CENTER);
        JPanel side = Theme.panel(new BorderLayout(0, 16));
        side.add(card, BorderLayout.NORTH);
        side.add(matchCard, BorderLayout.CENTER);
        return side;
    }

    private void addReport() {
        LocalDate day = checkDate();
        boolean nameOk = name.isFilled("Enter the item name.");
        boolean locationOk = location.isFilled("Enter where it was lost or found.");
        boolean contactOk = reporterContact.isFilled("Enter a phone number or email.");
        if (day == null || !nameOk || !locationOk || !contactOk) {
            return;
        }

        Status status = lostButton.isSelected() ? Status.LOST : Status.FOUND;
        Item item = system.reportItem(status, name.getText(), (String) category.getSelectedItem(),
                description.getText(), location.getText(), day,
                system.getUser().getName(), reporterContact.getText());

        name.setText("");
        category.setSelectedIndex(0);
        location.setText("");
        description.setText("");
        date.setText(LocalDate.now().format(DATE_FORMAT));
        window.refresh();
        window.openItem(item);
        int found = system.findMatches(item).size();
        window.showMessage("Report added with ID " + item.getId()
                + (found == 0 ? "." : ". Look at the possible matches."));
    }

    // Returns null and shows an error if the date is wrong
    private LocalDate checkDate() {
        LocalDate day = readDate();
        if (day == null) {
            date.showError("Use a real day/month/year.");
        } else if (day.isAfter(LocalDate.now())) {
            date.showError("The date cannot be in the future.");
            return null;
        }
        return day;
    }

    // Returns null if the text is not a date
    private LocalDate readDate() {
        try {
            return LocalDate.parse(date.getText(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    void setStatus(Status status) {
        OptionButton button = status == Status.LOST ? lostButton : foundButton;
        button.setSelected(true);
        if (!Theme.phone) {
            name.focus();   // on a phone the keyboard would cover the form
        }
    }

    void refresh() {
        boolean lost = lostButton.isSelected();
        if (lost) {
            location.setHint("Where you last had it. For example: Library");
            description.setHint("Colour, brand or anything that identifies it.");
        } else {
            location.setHint("Where you found it. For example: Library");
            description.setHint("Kept secret. The owner must describe it to claim it.");
        }
        preview.update(system.getNextItemId(), name.getText(), location.getText());

        LocalDate day = readDate();
        if (day == null) {
            day = LocalDate.now();   // the date is not complete yet
        }
        Item typed = new Item(0, lost ? Status.LOST : Status.FOUND, name.getText(),
                (String) category.getSelectedItem(), "", location.getText(), day, "", "", "");
        matches.setMatches(system.findMatches(typed), 3);
    }
}
