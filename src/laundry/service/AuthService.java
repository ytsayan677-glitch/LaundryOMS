package laundry.service;

import laundry.exception.LaundryException;
import laundry.exception.ValidationException;
import laundry.model.Role;
import laundry.model.Staff;
import laundry.storage.StaffRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Handles login. Passwords are never stored in clear text (SHA-256 hash). */
public class AuthService {
    private final StaffRepository staff;

    public AuthService(StaffRepository staff) {
        this.staff = staff;
        if (staff.findAll().isEmpty()) {
            staff.save(new Staff("ST-001", "Sayan Karmakar", "9830012345", "sayan@freshfold.in",
                    "admin", hash("admin123"), Role.ADMIN));
            staff.save(new Staff("ST-002", "Keya Karmakar", "9830054321", "keya@freshfold.in",
                    "staff", hash("staff123"), Role.STAFF));
        }
    }

    public Staff login(String username, String password) throws LaundryException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Please enter both username and password.");
        }
        String h = hash(password);
        for (Staff s : staff.findAll()) {
            if (s.getUsername().equalsIgnoreCase(username.trim()) && s.getPasswordHash().equals(h)) {
                return s;
            }
        }
        throw new ValidationException("Invalid username or password.");
    }

    public static String hash(String text) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
