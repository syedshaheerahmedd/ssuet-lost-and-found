package lostfound;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import lostfound.ui.LoginWindow;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using the default Java look.");
        }

        // The accounts are saved in the home folder of the computer user
        File file = new File(System.getProperty("user.home"), "ssuet-lost-found-accounts.txt");
        Accounts accounts;
        try {
            accounts = new Accounts(file);
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Could not read the accounts in " + file);
            return;
        }

        LostFoundSystem system = new LostFoundSystem();
        File itemFile = new File(System.getProperty("user.home"), "ssuet-lost-found-items.txt");
        DataFile dataFile = new DataFile(itemFile);
        if (itemFile.exists()) {
            try {
                dataFile.load(system);
            } catch (IOException | RuntimeException e) {
                // Stops here, because saving now would replace the student's data
                JOptionPane.showMessageDialog(null, "Could not read the items in " + itemFile);
                return;
            }
        } else {
            addSampleData(system);
        }
        system.setOnChange(() -> {
            try {
                dataFile.save(system);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "This change could not be saved. It will be lost when the app closes.");
            }
        });
        SwingUtilities.invokeLater(() -> new LoginWindow(system, accounts).setVisible(true));
    }

    // Made-up items and claims so the app does not start empty
    static void addSampleData(LostFoundSystem system) {
        LocalDate today = LocalDate.now();
        system.reportItem(Status.LOST, "Casio scientific calculator", "Electronics",
                "fx-991, scratched cover", "Exam hall", today.minusDays(6), "Hamza Tariq", "0300-0000001");
        system.reportItem(Status.FOUND, "Blue water bottle", "Other",
                "Steel, 1 litre, small dent near the base", "Cafeteria", today.minusDays(5),
                "Cafeteria staff", "Ext. 114");
        system.reportItem(Status.FOUND, "Black backpack", "Bags",
                "Two zips, laptop sleeve, red key ring on the handle", "Library, 2nd floor",
                today.minusDays(4), "Library desk", "Ext. 120");
        system.reportItem(Status.LOST, "Student ID card", "Cards and documents",
                "", "Main gate", today.minusDays(3), "Sana Iqbal", "0300-0000002");
        system.reportItem(Status.FOUND, "Wireless earbuds", "Electronics",
                "White case with a sticker on the lid", "Computer lab 3", today.minusDays(1),
                "Lab assistant", "Ext. 131");
        system.reportItem(Status.LOST, "Data structures notebook", "Books and notes",
                "Green cover, spiral bound", "Lecture room 12", today, "Bilal Ahmed", "0300-0000003");

        system.reportItem(Status.FOUND, "Casio calculator", "Electronics",
                "Name written inside the cover", "Library, 1st floor", today, "Library desk", "Ext. 120");
        system.reportItem(Status.FOUND, "Scientific calculator", "Electronics",
                "Scratched cover, sticker on the back", "Exam office", today, "Exam office", "Ext. 105");

        system.addClaim(1003, "Ayesha Khan", "2024-SE-041", "0300-0000004",
                "Red key ring on the handle, and a grey laptop charger inside.");
        system.addClaim(1003, "Usman Ali", "2023-CS-112", "0300-0000005",
                "It is a black bag with books in it.");
        system.addClaim(1002, "Maryam Shah", "2024-SE-077", "0300-0000006",
                "Dent near the base, and my initials MS under the lid.");
    }
}
