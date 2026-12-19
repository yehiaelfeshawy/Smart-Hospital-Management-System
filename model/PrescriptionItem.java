package model;
import java.io.Serializable;

public class PrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private Medication medication;
    private String dosage;
    private String frequency;
    private int durationDays;
    private String instructions;

    public PrescriptionItem(Medication medication, String dosage, String frequency, int durationDays, String instructions) {
        if (medication == null) throw new IllegalArgumentException("Medication is required.");
        if (dosage == null || dosage.isBlank()) throw new IllegalArgumentException("Dosage is required.");
        if (frequency == null || frequency.isBlank()) throw new IllegalArgumentException("Frequency is required.");
        if (durationDays <= 0) throw new IllegalArgumentException("Duration must be at least 1 day.");
        this.medication = medication;
        this.dosage = dosage;
        this.frequency = frequency;
        this.durationDays = durationDays;
        this.instructions = instructions;
    }

    public Medication getMedication() { return medication; }
    public String getDosage() { return dosage; }
    public String getFrequency() { return frequency; }
    public int getDurationDays() { return durationDays; }
    public String getInstructions() { return instructions; }

    @Override
    public String toString() {
        return medication.getName() + " " + dosage + " (" + frequency + " for " + durationDays + " days)";
    }
}
