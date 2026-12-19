package service;

import model.Medication;
import model.DispenseRecord;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class PharmacyService {

    private final HospitalData data;

    public PharmacyService(HospitalData data) {
        if (data == null) {
            throw new IllegalArgumentException("Hospital data is required.");
        }

        this.data = data;
    }

    public void addMedication(Medication medication) {
        if (medication == null) {
            throw new IllegalArgumentException("Medication is required.");
        }

        if (findById(medication.getMedicationId()).isPresent()) {
            throw new IllegalArgumentException("Medication ID already exists.");
        }

        data.getMedications().add(medication);
        data.notifyObservers();
    }

    public Optional<Medication> findById(String medicationId) {
        if (medicationId == null || medicationId.isBlank()) {
            throw new IllegalArgumentException("Medication ID is required.");
        }

        for (Medication medication : data.getMedications()) {
            if (medication.getMedicationId().strip()
                    .equalsIgnoreCase(medicationId.strip())) {
                return Optional.of(medication);
            }
        }

        return Optional.empty();
    }

    public int dispense(String medicationId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        Medication medication = requireMedication(medicationId);

        int actualQuantity = Math.min(quantity, medication.getStock());

        if (actualQuantity == 0) {
            throw new IllegalStateException("Medication is out of stock.");
        }

        DispenseRecord record = new DispenseRecord(
                medication.getMedicationId(),
                medication.getName(),
                actualQuantity,
                LocalDateTime.now()
        );

        data.getDispenseRecords().add(record);
        medication.setStock(medication.getStock() - actualQuantity);
        data.notifyObservers();

        return actualQuantity;
    }

    public void addStock(String medicationId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        Medication medication = requireMedication(medicationId);

        if (quantity > Integer.MAX_VALUE - medication.getStock()) {
            throw new IllegalArgumentException("Stock quantity is too large.");
        }

        medication.setStock(medication.getStock() + quantity);
        data.notifyObservers();
    }

    public List<Medication> getAllMedications() {
        return List.copyOf(data.getMedications());
    }

    public List<DispenseRecord> getDispenseRecords() {
        return List.copyOf(data.getDispenseRecords());
    }

    private Medication requireMedication(String medicationId) {
        Optional<Medication> result = findById(medicationId);

        if (result.isEmpty()) {
            throw new IllegalArgumentException("Medication not found.");
        }

        return result.get();
    }
}