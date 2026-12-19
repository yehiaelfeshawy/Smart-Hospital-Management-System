package service;

import model.Invoice;
import model.Payment;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BillingService {

    private final HospitalData data;

    public BillingService(HospitalData data) {
        if (data == null) {
            throw new IllegalArgumentException("Hospital data cannot be null.");
        }

        this.data = data;
    }

    public void createInvoice(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        if (findById(invoice.getInvoiceId()).isPresent()) {
            throw new IllegalArgumentException("Invoice ID already exists.");
        }

        data.getInvoices().add(invoice);
        data.notifyObservers();
    }

    public Optional<Invoice> findById(String invoiceId) {
        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid invoice ID.");
        }

        for (Invoice invoice : data.getInvoices()) {
            if (invoice.getInvoiceId().trim().equalsIgnoreCase(invoiceId.trim())) {
                return Optional.of(invoice);
            }
        }

        return Optional.empty();
    }

    public void recordPayment(String invoiceId, double amount) {
        Optional<Invoice> invoice = findById(invoiceId);

        if (invoice.isEmpty()) {
            throw new IllegalArgumentException("Invoice not found.");
        }

        Payment payment = new Payment(amount, LocalDateTime.now());
        invoice.get().addPayment(payment);
        data.notifyObservers();
    }

    public List<Invoice> getAllInvoices() {
        return List.copyOf(data.getInvoices());
    }
}