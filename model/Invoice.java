package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String invoiceId;
    private final Patient patient;
    private final double discount;
    private final ArrayList<InvoiceItem> items;
    private final ArrayList<Payment> payments = new ArrayList<>();

    public Invoice(String invoiceId, Patient patient, double discount,
                   List<InvoiceItem> items) {

        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID is required.");
        }

        if (patient == null) {
            throw new IllegalArgumentException("Patient is required.");
        }

        if (!Double.isFinite(discount) || discount < 0) {
            throw new IllegalArgumentException("Invalid discount.");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Invoice must contain items.");
        }

        double subtotal = 0;

        for (InvoiceItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Invalid invoice item.");
            }

            double price = item.getLineTotal();

            if (!Double.isFinite(price) || price < 0) {
                throw new IllegalArgumentException("Invalid invoice item.");
            }

            subtotal += price;
        }

        this.invoiceId = invoiceId;
        this.patient = patient;
        this.items = new ArrayList<>(items);
        this.discount = roundMoney(discount);

        if (this.discount > roundMoney(subtotal)) {
            throw new IllegalArgumentException("Discount exceeds subtotal.");
        }
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public Patient getPatient() {
        return patient;
    }

    public double getDiscount() {
        return discount;
    }

    public List<InvoiceItem> getItems() {
        return List.copyOf(items);
    }

    public List<Payment> getPayments() {
        return List.copyOf(payments);
    }

    public double getSubtotal() {
        double subtotal = 0;

        for (InvoiceItem item : items) {
            subtotal += item.getLineTotal();
        }

        return roundMoney(subtotal);
    }

    public double getTotalAmount() {
        return roundMoney(getSubtotal() - discount);
    }

    public double getTotalPaid() {
        double totalPaid = 0;

        for (Payment payment : payments) {
            totalPaid += payment.getAmount();
        }

        return roundMoney(totalPaid);
    }

    public double getBalance() {
        return roundMoney(getTotalAmount() - getTotalPaid());
    }

    public InvoiceStatus getStatus() {
        if (getBalance() == 0) {
            return InvoiceStatus.PAID;
        }

        if (getTotalPaid() == 0) {
            return InvoiceStatus.UNPAID;
        }

        return InvoiceStatus.PARTIALLY_PAID;
    }

    public void addPayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment is required.");
        }

        double amount = payment.getAmount();

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount.");
        }

        if (amount != roundMoney(amount)) {
            throw new IllegalArgumentException("Invalid payment amount.");
        }

        if (amount > getBalance()) {
            throw new IllegalArgumentException("Payment exceeds balance.");
        }

        payments.add(payment);
    }

    private static double roundMoney(double amount) {
        return BigDecimal.valueOf(amount)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}