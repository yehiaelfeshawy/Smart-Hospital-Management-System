package model;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;
    private String prescriptionId;
    private Patient patient;
    private Doctor doctor;
    private LocalDate dateIssued;
    private List<PrescriptionItem> items = new ArrayList<>();

    public Prescription(String prescriptionId, Patient patient, Doctor doctor, List<PrescriptionItem> items) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException("Prescription ID is required.");
        }
        if (patient == null) throw new IllegalArgumentException("Patient is required.");
        if (doctor == null) throw new IllegalArgumentException("Doctor is required.");
        this.prescriptionId = prescriptionId;
        this.patient = patient;
        this.doctor = doctor;
        this.dateIssued = LocalDate.now();
        if (items != null) this.items.addAll(items);
    }

    public String getPrescriptionId() { return prescriptionId; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDate getDateIssued() { return dateIssued; }
    public List<PrescriptionItem> getItems() { return items; }
}
