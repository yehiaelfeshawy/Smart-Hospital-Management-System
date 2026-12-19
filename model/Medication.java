package model;
import java.io.Serializable;

public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String medicationId;
    private final String name;
    private final double unitPrice;
    private int stock;

    public Medication(String medicationId, String name, double unitPrice, int stock) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Medication name is required.");
        }
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Invalid medication price.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }

        this.medicationId = medicationId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.stock = stock;
    }

    public String getMedicationId() {
        return medicationId;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stock = stock;
    }
}
