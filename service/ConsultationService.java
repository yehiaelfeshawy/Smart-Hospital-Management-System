package service;

import model.*;
import pattern.*;

import java.util.List;
import java.util.stream.Collectors;

public class ConsultationService {
    private final HospitalData hospitalData;

    public ConsultationService(HospitalData hospitalData) {
        if (hospitalData == null) throw new IllegalArgumentException("Hospital data is required.");
        this.hospitalData = hospitalData;
    }

    // Returns an error message, or null when the consultation can be recorded.
    public String validateConsultation(String id, Appointment appointment, String symptoms,
                                       String vitals, String diagnosis, Prescription prescription) {
        if (id == null || id.isBlank()) return "Consultation ID is required.";
        if (hospitalData.getConsultations().stream()
                .anyMatch(c -> c.getConsultationId().equalsIgnoreCase(id))) {
            return "Consultation ID already exists: " + id;
        }
        if (appointment == null) return "Appointment is required.";
        if (!(appointment.getState() instanceof CheckedInState)) {
            return "Appointment must be checked in before the consultation (current state: "
                    + appointment.getStatus() + ").";
        }
        if (hospitalData.getConsultations().stream()
                .anyMatch(c -> c.getAppointment() == appointment)) {
            return "A consultation is already recorded for this appointment.";
        }
        if (symptoms == null || symptoms.isBlank()) return "Symptoms are required.";
        if (vitals == null || vitals.isBlank()) return "Vital signs are required.";
        if (diagnosis == null || diagnosis.isBlank()) return "Diagnosis is required.";
        if (prescription != null) {
            if (!prescription.getPatient().getPatientId()
                    .equalsIgnoreCase(appointment.getPatient().getPatientId())) {
                return "Prescription belongs to a different patient.";
            }
            if (!prescription.getDoctor().getDoctorId().equals(appointment.getDoctor().getDoctorId())) {
                return "Prescription was issued by a different doctor.";
            }
            if (prescription.getItems().isEmpty()) return "Prescription has no items.";
        }
        return null;
    }

    // Next unused consultation ID (never reuses an existing one).
    public synchronized String nextConsultationId() {
        int n = hospitalData.getConsultations().size() + 1;
        while (true) {
            final String candidate = "CON-" + n;
            boolean used = hospitalData.getConsultations().stream()
                    .anyMatch(c -> c.getConsultationId().equalsIgnoreCase(candidate));
            if (!used) return candidate;
            n++;
        }
    }

    public synchronized Consultation recordConsultation(String id, Appointment appointment, String symptoms,
                                           String vitals, String diagnosis, String notes,
                                           String testsOrdered, Prescription prescription) {
        String error = validateConsultation(id, appointment, symptoms, vitals, diagnosis, prescription);
        if (error != null) {
            throw new IllegalArgumentException(error);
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
        // The patient is being seen, so they must no longer wait in the queue.
        hospitalData.getQueueEntries().removeIf(q -> q.getAppointment() == appointment);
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
