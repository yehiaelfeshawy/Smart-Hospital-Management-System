package model;
import java.io.Serializable;
import java.time.LocalDateTime;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;
    private String consultationId;
    private Appointment appointment;
    private String symptoms;
    private String vitals;
    private String diagnosis;
    private String notes;
    private String testsOrdered;
    private Prescription prescription;
    private LocalDateTime dateTime;

    public Consultation(String consultationId, Appointment appointment, String symptoms, String vitals,
                        String diagnosis, String notes, String testsOrdered, Prescription prescription) {
        if (consultationId == null || consultationId.isBlank()) {
            throw new IllegalArgumentException("Consultation ID is required.");
        }
        if (appointment == null) throw new IllegalArgumentException("Appointment is required.");
        this.consultationId = consultationId;
        this.appointment = appointment;
        this.symptoms = symptoms;
        this.vitals = vitals;
        this.diagnosis = diagnosis;
        this.notes = notes;
        this.testsOrdered = testsOrdered;
        this.prescription = prescription;
        this.dateTime = LocalDateTime.now();
    }

    public String getConsultationId() { return consultationId; }
    public Appointment getAppointment() { return appointment; }
    public String getSymptoms() { return symptoms; }
    public String getVitals() { return vitals; }
    public String getDiagnosis() { return diagnosis; }
    public String getNotes() { return notes; }
    public String getTestsOrdered() { return testsOrdered; }
    public Prescription getPrescription() { return prescription; }
    public LocalDateTime getDateTime() { return dateTime; }
}
