package pattern;

import model.Patient;
import model.Doctor;
import model.Medication;
import model.Prescription;
import model.PrescriptionItem;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionBuilder {

    private String prescriptionId;
    private Patient patient;
    private Doctor doctor;
    private final List<PrescriptionItem> items = new ArrayList<>();

    public PrescriptionBuilder setId(String prescriptionId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            throw new IllegalArgumentException("Invalid prescription ID.");
        }

        this.prescriptionId = prescriptionId.trim();
        return this;
    }

    public PrescriptionBuilder setPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }

        this.patient = patient;
        return this;
    }

    public PrescriptionBuilder setDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null.");
        }

        this.doctor = doctor;
        return this;
    }

    public PrescriptionBuilder addItem(Medication medication, String dosage,
            String frequency, int durationDays, String instructions,
            int prescribedQuantity) {

        if (medication == null) {
            throw new IllegalArgumentException("Medication cannot be null.");
        }

        if (dosage == null || dosage.isBlank()) {
            throw new IllegalArgumentException("Dosage is required.");
        }

        if (frequency == null || frequency.isBlank()) {
            throw new IllegalArgumentException("Frequency is required.");
        }

        if (durationDays <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }

        if (instructions == null) {
            throw new IllegalArgumentException("Instructions cannot be null.");
        }

        if (prescribedQuantity <= 0) {
            throw new IllegalArgumentException("Prescribed quantity must be positive.");
        }

        PrescriptionItem item = new PrescriptionItem(
                medication, dosage.trim(), frequency.trim(),
                durationDays, instructions.trim(), prescribedQuantity);

        items.add(item);
        return this;
    }

    public Prescription build() {
        if (prescriptionId == null) {
            throw new IllegalStateException("Prescription ID is required.");
        }

        if (patient == null) {
            throw new IllegalStateException("Patient is required.");
        }

        if (doctor == null) {
            throw new IllegalStateException("Doctor is required.");
        }

        if (items.isEmpty()) {
            throw new IllegalStateException("Prescription must contain at least one medication.");
        }

        Prescription prescription = new Prescription(
                prescriptionId, patient, doctor, LocalDateTime.now(),
                new ArrayList<>(items));

        // Resetting the builder so a new prescription starts with no old items.
        prescriptionId = null;
        patient = null;
        doctor = null;
        items.clear();

        return prescription;
    }
}