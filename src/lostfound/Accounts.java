package lostfound;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

// All the student accounts. They are saved in a text file, one account on each line.
public class Accounts {
    private static final int MIN_ROUNDS = 1000;
    private static final int HASH_TIME = 300;   // milliseconds

    private MyHashMap<String, User> users = new MyHashMap<>();   // search by roll number
    private File file;

    public Accounts(File file) throws IOException {
        this.file = file;
        for (String line : readLines()) {
            String[] parts = line.split("\t");
            if (parts.length == 5) {
                users.put(parts[0], new User(parts[0], parts[1], parts[2],
                        Integer.parseInt(parts[3]), parts[4]));
            }
        }
    }

    public User signUp(String rollNo, String name, String password) throws IOException {
        rollNo = rollNo.trim().toUpperCase();
        if (!rollNo.matches("[A-Z0-9-]{5,20}") || !rollNo.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("Use letters, numbers and dashes only.");
        }
        name = name.trim().replace('\t', ' ');
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("Use at least 8 characters.");
        }
        if (users.get(rollNo) != null) {
            throw new IllegalStateException("This roll number already has an account.");
        }

        // The salt gives two people with the same password different hashes
        byte[] saltBytes = new byte[16];
        new SecureRandom().nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        int rounds = countRounds();
        User user = new User(rollNo, name, salt, rounds, hash(password, salt, rounds));

        // Writes the whole file again, because the browser version cannot add to the end of a file
        List<String> lines = readLines();
        lines.add(rollNo + "\t" + name + "\t" + salt + "\t" + rounds + "\t" + user.getHash());
        Files.write(file.toPath(), lines);
        users.put(rollNo, user);
        return user;
    }

    // Returns null if the roll number or the password is wrong
    public User login(String rollNo, String password) {
        User user = users.get(rollNo.trim().toUpperCase());
        if (user == null || !hash(password, user.getSalt(), user.getRounds()).equals(user.getHash())) {
            return null;
        }
        return user;
    }

    private List<String> readLines() throws IOException {
        if (!file.exists()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Files.readAllLines(file.toPath()));
    }

    // Hashing again and again makes it slow to guess a password from the saved file.
    // shortcut: PBKDF2 is the usual way, but it needs over 10 seconds in the browser version.
    // Change to it if the accounts move to a server.
    private static String hash(String password, String salt, int rounds) {
        MessageDigest sha = getSha();
        byte[] hash = sha.digest((salt + password).getBytes(StandardCharsets.UTF_8));
        for (int i = 0; i < rounds; i++) {
            hash = sha.digest(hash);
        }
        return Base64.getEncoder().encodeToString(hash);
    }

    // Finds how many rounds this computer can do in a short time
    private static int countRounds() {
        MessageDigest sha = getSha();
        byte[] hash = new byte[32];
        long end = System.currentTimeMillis() + HASH_TIME;
        int rounds = 0;
        while (rounds < MIN_ROUNDS || System.currentTimeMillis() < end) {
            hash = sha.digest(hash);
            rounds++;
        }
        return rounds;
    }

    private static MessageDigest getSha() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);   // every Java has SHA-256
        }
    }
}
