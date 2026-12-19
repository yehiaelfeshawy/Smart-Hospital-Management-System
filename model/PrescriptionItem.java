package model;
import java.io.Serializable;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private Medication medication;
    private String dosage;
    private String frequency;
    private int durationDays;
    private String instructions;
    private int prescribedQuantity;
    private int dispensedQuantity;

    public PrescriptionItem(Medication medication, String dosage, String frequency, int durationDays, String instructions,
                            int prescribedQuantity) {
        if (medication == null) throw new IllegalArgumentException("Medication is required.");
        if (dosage == null || dosage.isBlank()) throw new IllegalArgumentException("Dosage is required.");
        if (frequency == null || frequency.isBlank()) throw new IllegalArgumentException("Frequency is required.");
        if (durationDays <= 0) throw new IllegalArgumentException("Duration must be at least 1 day.");
        if (prescribedQuantity <= 0) throw new IllegalArgumentException("Prescribed quantity must be positive.");
        this.medication = medication;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
        this.prescribedQuantity = prescribedQuantity;
        this.dispensedQuantity = 0;
    }

    public Medication getMedication() { return medication; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getDurationDays() { return durationDays; }
    public String getInstructions() { return instructions; }
    public int getPrescribedQuantity() { return prescribedQuantity; }
    public int getDispensedQuantity() { return dispensedQuantity; }
    public int getRemainingQuantity() { return prescribedQuantity - dispensedQuantity; }

    // Used by pharmacy: a partial fill leaves the rest pending, and never more than what remains.
    public void recordDispensed(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be greater than zero.");
        if (quantity > getRemainingQuantity()) {
            throw new IllegalArgumentException("Cannot dispense more than the remaining prescribed quantity ("
                    + getRemainingQuantity() + ").");
        }
        dispensedQuantity += quantity;
    }

    @Override
    public String toString() {
        return medication.getName() + " " + dosage + " (" + frequency + " for " + durationDays + " days, qty "
                + prescribedQuantity + ")";
    }
}
