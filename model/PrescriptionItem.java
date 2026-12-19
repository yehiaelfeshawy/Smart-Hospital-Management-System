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
