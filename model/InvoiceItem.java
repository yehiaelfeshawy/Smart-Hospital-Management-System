package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoiceItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String description;
    private final int quantity;
    private final double unitPrice;

    public InvoiceItem(String description, int quantity, double unitPrice) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Invalid unit price.");
        }

        if (!Double.isFinite(quantity * unitPrice)) {
            throw new IllegalArgumentException("Line total is too large.");
        }

        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return BigDecimal.valueOf(unitPrice)
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
