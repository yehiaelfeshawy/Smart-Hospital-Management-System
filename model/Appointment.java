package model;

import pattern.*;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;
    private AppointmentState state;

    public Appointment(String appointmentId, Patient patient, Doctor doctor, LocalDateTime dateTime) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.dateTime = dateTime;
        this.state = new BookedState();
    }

    public String getAppointmentId() { return appointmentId; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public AppointmentState getState() { return state; }
    public void setState(AppointmentState state) { this.state = state; }
    public String getStatus() { return state.getStateName(); }

    public void checkIn() { state.checkIn(this); }
    public void startConsultation() { state.startConsultation(this); }
    public void complete() { state.complete(this); }
    public void cancel() { state.cancel(this); }
    public void markNoShow() { state.markNoShow(this); }

    @Override
    public String toString() {
        return appointmentId + " | " + patient.getFullName() + " with " + doctor.getFullName() + " [" + getStatus() + "]";
    }
}
