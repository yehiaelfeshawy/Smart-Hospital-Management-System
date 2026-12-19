package service;

import model.*;
import pattern.*;

import java.util.List;
import java.util.stream.Collectors;

public class ConsultationService {
    private final HospitalData hospitalData;

    public ConsultationService(HospitalData hospitalData) {
        this.hospitalData = hospitalData;
    }

    public Consultation recordConsultation(String id, Appointment appointment, String symptoms,
                                           String vitals, String diagnosis, String notes,
                                           String testsOrdered, Prescription prescription) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Consultation ID is required.");
        }
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment is required.");
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis is required.");
        }

        AppointmentState previousState = appointment.getState();
        appointment.startConsultation();
        Consultation c = null;
        try {
            c = new Consultation(id, appointment, symptoms, vitals, diagnosis, notes, testsOrdered, prescription);
            hospitalData.getConsultations().add(c);
            appointment.complete();
        } catch (RuntimeException ex) {
            if (c != null) {
                hospitalData.getConsultations().remove(c);
            }
            appointment.setState(previousState);
            throw ex;
        }
        hospitalData.notifyObservers();
        return c;
    }

    public List<Consultation> getHistory(Patient patient) {
        if (patient == null) return List.of();
        return hospitalData.getConsultations().stream()
                .filter(c -> c.getAppointment().getPatient().getPatientId().equalsIgnoreCase(patient.getPatientId()))
                .collect(Collectors.toList());
    }

    public List<Consultation> getAllConsultations() {
        return hospitalData.getConsultations();
    }
}
