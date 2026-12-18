package hospital.model;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Stores staff account details, assigned role, and permissions.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String fullName;
    private UserRole role;
    private boolean active;
    private Set<String> customPermissions;

    public User(String username, String password, String fullName, UserRole role) {
        this(username, password, fullName, role, true);
    }

    public User(String username, String password, String fullName, UserRole role, boolean active) {
        this.username = Objects.requireNonNull(username, "Username cannot be null").trim();
        this.password = Objects.requireNonNull(password, "Password cannot be null");
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
        this.role = Objects.requireNonNull(role, "Role cannot be null");
        this.active = active;
        this.customPermissions = new HashSet<>(role.getDefaultPermissions());
    }

    public Set<String> getPermissions() {
        if (customPermissions == null) {
            return role.getDefaultPermissions();
        }
        return Collections.unmodifiableSet(customPermissions);
    }

    public boolean hasPermission(String permission) {
        if (!active || permission == null) {
            return false;
        }
        return getPermissions().contains(permission);
    }

    public void grantPermission(String permission) {
        if (permission != null && !permission.isBlank()) {
            if (customPermissions == null) {
                customPermissions = new HashSet<>(role.getDefaultPermissions());
            }
            customPermissions.add(permission.trim());
        }
    }

    public void revokePermission(String permission) {
        if (customPermissions != null && permission != null) {
            customPermissions.remove(permission.trim());
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Objects.requireNonNull(username, "Username cannot be null").trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Objects.requireNonNull(password, "Password cannot be null");
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = Objects.requireNonNull(role, "Role cannot be null");
        this.customPermissions = new HashSet<>(role.getDefaultPermissions());
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return fullName + " (" + username + " - " + role + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return username.equalsIgnoreCase(user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username.toLowerCase());
    }
}
