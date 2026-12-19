package model;
import java.io.Serializable;
import java.time.LocalDateTime;

public class DispenseRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String medicationId;
    private final String medicationName;
    private final int quantityDispensed;
    private final LocalDateTime dispensedAt;

    public DispenseRecord(String medicationId, String medicationName,
                          int quantityDispensed, LocalDateTime dispensedAt) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID is required.");
        }
        if (medicationName == null || medicationName.isBlank()) {
            throw new IllegalArgumentException("Medication name is required.");
        }
        if (quantityDispensed <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (dispensedAt == null) {
            throw new IllegalArgumentException("Dispensing date and time are required.");
        }

        this.medicationId = medicationId;
        this.medicationName = medicationName;
        this.quantityDispensed = quantityDispensed;
        this.dispensedAt = dispensedAt;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public int getQuantityDispensed() {
        return quantityDispensed;
    }

    public LocalDateTime getDispensedAt() {
        return dispensedAt;
    }
}