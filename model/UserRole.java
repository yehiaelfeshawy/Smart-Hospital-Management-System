package hospital.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Defines the five hospital roles and their default permission sets.
 */
public enum UserRole {
    ADMIN(Set.of(
        "MANAGE_USERS", "MANAGE_DOCTORS", "MANAGE_DEPARTMENTS",
        "MANAGE_PATIENTS", "VIEW_PATIENTS", "MANAGE_APPOINTMENTS",
        "MANAGE_QUEUE", "CONDUCT_CONSULTATION", "DISPENSE_MEDICATION",
        "MANAGE_INVENTORY", "ISSUE_INVOICE", "RECORD_PAYMENT", "VIEW_REPORTS"
    )),
    RECEPTIONIST(Set.of(
        "MANAGE_PATIENTS", "VIEW_PATIENTS", "MANAGE_APPOINTMENTS", "MANAGE_QUEUE"
    )),
    DOCTOR(Set.of(
        "VIEW_PATIENTS", "MANAGE_QUEUE", "CONDUCT_CONSULTATION"
    )),
    PHARMACIST(Set.of(
        "VIEW_PATIENTS", "DISPENSE_MEDICATION", "MANAGE_INVENTORY"
    )),
    ACCOUNTANT(Set.of(
        "VIEW_PATIENTS", "ISSUE_INVOICE", "RECORD_PAYMENT", "VIEW_REPORTS"
    ));

    private final Set<String> defaultPermissions;

    UserRole(Set<String> defaultPermissions) {
        this.defaultPermissions = Collections.unmodifiableSet(new HashSet<>(defaultPermissions));
    }

    public Set<String> getDefaultPermissions() {
        return defaultPermissions;
    }

    public boolean hasPermission(String permission) {
        return permission != null && defaultPermissions.contains(permission);
    }
}
