package hospital.service;

import hospital.model.User;
import hospital.model.UserRole;
import hospital.storage.HospitalData;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Handles authentication and staff account management.
 */
public class UserService {
    private static final int MIN_PASSWORD_LENGTH = 4;
    private static final int MAX_PASSWORD_LENGTH = 64;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{3,30}$");

    private final HospitalData data;

    public UserService(HospitalData data) {
        this.data = Objects.requireNonNull(data, "HospitalData cannot be null");
    }

    /**
     * Authenticates an active user by username and password.
     */
    public Optional<User> authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            return Optional.empty();
        }
        String target = username.trim();
        return data.getUsers().stream()
                .filter(u -> u.isActive()
                        && u.getUsername().equalsIgnoreCase(target)
                        && u.getPassword().equals(password))
                .findFirst();
    }

    /**
     * Adds a new user after checking for required fields and duplicate usernames.
     */
    public void addUser(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        validateUser(user);
        boolean exists = data.getUsers().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(user.getUsername()));
        if (exists) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }
        data.getUsers().add(user);
        data.notifyObservers();
    }

    /**
     * Updates an existing user's details (name, password, role, active status).
     */
    public void updateUser(User updated) {
        Objects.requireNonNull(updated, "User cannot be null");
        validateUser(updated);
        User existing = findByUsername(updated.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + updated.getUsername()));
        existing.setFullName(updated.getFullName());
        existing.setPassword(updated.getPassword());
        existing.setRole(updated.getRole());
        existing.setActive(updated.isActive());
        data.notifyObservers();
    }

    public Optional<User> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        String target = username.trim();
        return data.getUsers().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(target))
                .findFirst();
    }

    public List<User> getAllUsers() {
        return Collections.unmodifiableList(data.getUsers());
    }

    private void validateUser(User user) {
        if (user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (!USERNAME_PATTERN.matcher(user.getUsername()).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-30 characters: letters, digits, '.', '_' or '-' only");
        }
        if (user.getFullName().isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        String password = user.getPassword();
        if (password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must be " + MIN_PASSWORD_LENGTH + "-"
                    + MAX_PASSWORD_LENGTH + " characters long");
        }
    }
}
