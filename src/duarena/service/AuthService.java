package duarena.service;

import duarena.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public class AuthService {
    private static final String HEADER = "# email|name|department|passwordHash";
    private static final Pattern DU_EMAIL_PATTERN =
            Pattern.compile("^[a-z0-9._%+-]+@([a-z0-9-]+\\.)*du\\.ac\\.bd$");
    private final Path usersFile;

    public record AuthResult(boolean success, String message, User user) {}

    public AuthService() {
        this(Path.of("data", "users.txt"));
    }

    public AuthService(Path usersFile) {
        this.usersFile = usersFile;
    }

    public Path getUsersFile() {
        return usersFile;
    }

    public AuthResult register(String emailInput, String nameInput, String departmentInput, String password) {
        String email = normalizeEmail(emailInput);
        String name = nameInput == null ? "" : nameInput.trim();
        String department = departmentInput == null ? "" : departmentInput.trim();
        String rawPassword = password == null ? "" : password;

        if (email.isEmpty() || rawPassword.isBlank()) {
            return new AuthResult(false, "Email and password are required.", null);
        }
        if (!isValidDuEmail(email)) {
            return new AuthResult(false, "Use a valid DU email (e.g., name@cs.du.ac.bd).", null);
        }
        if (name.isEmpty()) {
            return new AuthResult(false, "Name is required.", null);
        }
        if (department.isEmpty()) {
            return new AuthResult(false, "Department is required.", null);
        }
        if (rawPassword.length() < 4) {
            return new AuthResult(false, "Password must be at least 4 characters.", null);
        }

        try {
            ensureStorageReady();
            List<User> users = loadUsers();
            boolean exists = users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
            if (exists) {
                return new AuthResult(false, "Account already exists. Please Sign In.", null);
            }

            User newUser = new User(email, name, department, hashPassword(rawPassword));
            String line = String.join("|",
                    escape(newUser.getEmail()),
                    escape(newUser.getName()),
                    escape(newUser.getDepartment()),
                    escape(newUser.getPasswordHash())) + System.lineSeparator();

            Files.writeString(usersFile, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            return new AuthResult(true, "Registration successful.", newUser);
        } catch (IOException e) {
            return new AuthResult(false, "Could not save account data: " + e.getMessage(), null);
        }
    }

    public AuthResult login(String emailInput, String password) {
        String email = normalizeEmail(emailInput);
        String rawPassword = password == null ? "" : password;

        if (email.isEmpty() || rawPassword.isBlank()) {
            return new AuthResult(false, "Email and password are required.", null);
        }
        if (!isValidDuEmail(email)) {
            return new AuthResult(false, "Use a valid DU email (e.g., name@cs.du.ac.bd).", null);
        }

        try {
            ensureStorageReady();
            Optional<User> match = loadUsers().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(email))
                    .findFirst();

            if (match.isEmpty()) {
                return new AuthResult(false, "No account found for this email. Please Sign Up first.", null);
            }

            User user = match.get();
            if (!user.getPasswordHash().equals(hashPassword(rawPassword))) {
                return new AuthResult(false, "Incorrect password.", null);
            }

            return new AuthResult(true, "Sign in successful.", user);
        } catch (IOException e) {
            return new AuthResult(false, "Could not read account data: " + e.getMessage(), null);
        }
    }

    public List<User> loadUsers() throws IOException {
        ensureStorageReady();
        List<User> users = new ArrayList<>();
        List<String> lines = Files.readAllLines(usersFile, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            List<String> parts = splitEscaped(line);
            if (parts.size() >= 4) {
                users.add(new User(parts.get(0), parts.get(1), parts.get(2), parts.get(3)));
            }
        }
        return users;
    }

    private void ensureStorageReady() throws IOException {
        Path parent = usersFile.getParent();
        if (parent != null && Files.notExists(parent)) {
            Files.createDirectories(parent);
        }
        if (Files.notExists(usersFile)) {
            Files.writeString(usersFile, HEADER + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE_NEW);
        }
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean isValidDuEmail(String email) {
        return DU_EMAIL_PATTERN.matcher(email).matches();
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", "")
                .replace("\n", "");
    }

    private static List<String> splitEscaped(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaping) {
                current.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '|') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
