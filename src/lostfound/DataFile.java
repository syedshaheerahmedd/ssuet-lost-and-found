package lostfound;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Saves the items and claims in a text file, one on each line.
// The hash map and the stack hold the same items as the list, so they are filled again when loading.
public class DataFile {
    private File file;

    public DataFile(File file) {
        this.file = file;
    }

    // Writes everything again after each change, so two open copies of the app overwrite each other
    public void save(LostFoundSystem system) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Item item : system.getItems().toArray()) {
            lines.add(join("item", item.getId(), item.getStatus().name(), item.getName(), item.getCategory(),
                    item.getDescription(), item.getLocation(), item.getDate(),
                    item.getReporterName(), item.getReporterContact(), item.getReporterRollNo(),
                    item.getFinderName(), item.getFinderRollNo()));
            if (item.getReturnedTo() != null) {
                lines.add(joinClaim("returned", item.getReturnedTo()));
            }
            for (Claim claim : system.getClaims(item.getId()).toArray()) {
                lines.add(joinClaim("claim", claim));
            }
        }
        for (Claim claim : system.getRejected().toArray()) {
            lines.add(joinClaim("rejected", claim));
        }
        // This line is last, so a file that was cut short can be noticed
        lines.add(join("next", system.getNextItemId(), system.getNextClaimId()));
        write(file, lines);
    }

    // Writes to a second file first, so the old data is still there if this fails halfway
    static void write(File file, List<String> lines) throws IOException {
        Path newFile = Path.of(file.getPath() + ".new");
        Files.write(newFile, String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
        Files.move(newFile, Path.of(file.getPath()), StandardCopyOption.REPLACE_EXISTING);
    }

    // Fills an empty system from the file
    public void load(LostFoundSystem system) throws IOException {
        boolean complete = false;
        for (String line : Files.readAllLines(Path.of(file.getPath()))) {
            String[] parts = line.split("\t", -1);
            for (int i = 0; i < parts.length; i++) {
                parts[i] = parts[i].translateEscapes();
            }
            switch (parts[0]) {
                case "item":
                    boolean old = parts.length == 10;   // the first version did not save the roll numbers
                    Item item = new Item(Integer.parseInt(parts[1]), Status.valueOf(parts[2]), parts[3], parts[4],
                            parts[5], parts[6], LocalDate.parse(parts[7]), parts[8], parts[9], old ? "" : parts[10]);
                    if (!old) {
                        item.setFinder(parts[11], parts[12]);
                    }
                    system.addItem(item);
                    break;
                case "returned":
                    Claim returned = readClaim(parts);
                    system.findItem(returned.getItemId()).returnTo(returned);
                    break;
                case "claim":
                    Claim claim = readClaim(parts);
                    system.getClaims(claim.getItemId()).enqueue(claim);
                    break;
                case "rejected":
                    system.addRejected(readClaim(parts));
                    break;
                case "next":
                    system.setNextIds(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    complete = true;
                    break;
                default:
                    throw new IOException("Unknown line: " + parts[0]);
            }
        }
        if (!complete) {
            throw new IOException("The file was cut short.");
        }
    }

    private static String joinClaim(String type, Claim claim) {
        return join(type, claim.getId(), claim.getItemId(), claim.getName(), claim.getRollNo(),
                claim.getContact(), claim.getProof());
    }

    private static Claim readClaim(String[] parts) {
        return new Claim(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                parts[3], parts[4], parts[5], parts[6]);
    }

    // Puts a tab between the values. A tab or new line inside a value is written as \t or \n.
    private static String join(Object... values) {
        String[] parts = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            parts[i] = values[i].toString().replace("\\", "\\\\").replace("\t", "\\t")
                    .replace("\n", "\\n").replace("\r", "\\r");
        }
        return String.join("\t", parts);
    }
}
