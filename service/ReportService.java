package service;

import model.Appointment;
import model.Invoice;
import model.Medication;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private final HospitalData data;

    public ReportService(HospitalData data) {
        if (data == null) {
            throw new IllegalArgumentException("Hospital data cannot be null.");
        }

        this.data = data;
    }

    public int getTotalPatients() {
        return data.getPatients().size();
    }

    public int getTodayAppointments() {
        LocalDate today = LocalDate.now();
        int count = 0;

        for (Appointment appointment : data.getAppointments()) {
            if (appointment.getDateTime().toLocalDate().equals(today)) {
                count++;
            }
        }

        return count;
    }

    public int getQueueLength() {
        return data.getQueueEntries().size();
    }

    public double getTotalRevenue() {
        BigDecimal total = BigDecimal.ZERO;

        for (Invoice invoice : data.getInvoices()) {
            total = total.add(BigDecimal.valueOf(invoice.getTotalPaid()));
        }

        return total.doubleValue();
    }

    public double getOutstandingBalance() {
        BigDecimal total = BigDecimal.ZERO;

        for (Invoice invoice : data.getInvoices()) {
            total = total.add(BigDecimal.valueOf(invoice.getBalance()));
        }

        return total.doubleValue();
    }

    public int getCompletedConsultations() {
        int count = 0;

        for (Appointment appointment : data.getAppointments()) {
            if ("COMPLETED".equalsIgnoreCase(appointment.getStatus())) {
                count++;
            }
        }

        return count;
    }

    public int getCancelledAppointments() {
        int count = 0;

        for (Appointment appointment : data.getAppointments()) {
            if ("CANCELLED".equalsIgnoreCase(appointment.getStatus())) {
                count++;
            }
        }

        return count;
    }

    public List<Medication> getLowStockMedications(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative.");
        }

        List<Medication> lowStockMedications = new ArrayList<>();

        for (Medication medication : data.getMedications()) {
            if (medication.getStock() <= threshold) {
                lowStockMedications.add(medication);
            }
        }

        return List.copyOf(lowStockMedications);
    }
}
