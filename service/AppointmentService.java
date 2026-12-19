package service;

import model.*;
import pattern.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentService {
    private final HospitalData hospitalData;

    public AppointmentService(HospitalData hospitalData) {
        if (hospitalData == null) throw new IllegalArgumentException("Hospital data is required.");
        this.hospitalData = hospitalData;
    }

    public boolean isSlotAvailable(Doctor doctor, LocalDateTime dateTime) {
        if (doctor == null || dateTime == null) return false;
        return hospitalData.getAppointments().stream()
                .noneMatch(a -> a.getDoctor().getDoctorId().equals(doctor.getDoctorId())
                        && a.getDateTime().equals(dateTime)
                        && !(a.getState() instanceof CancelledState));
    }

    // Returns the active appointment occupying this doctor's slot, if any.
    public Optional<Appointment> findAppointmentAt(Doctor doctor, LocalDateTime dateTime) {
        if (doctor == null || dateTime == null) return Optional.empty();
        return hospitalData.getAppointments().stream()
                .filter(a -> a.getDoctor().getDoctorId().equals(doctor.getDoctorId())
                        && a.getDateTime().equals(dateTime)
                        && !(a.getState() instanceof CancelledState))
                .findFirst();
    }

    // All slot start times of a doctor's working day (empty if no valid schedule).
    public List<LocalDateTime> getSlotsForDay(Doctor doctor, LocalDate date) {
        List<LocalDateTime> slots = new ArrayList<>();
        if (doctor == null || date == null) return slots;
        WorkSchedule schedule = doctor.getSchedule();
        if (schedule == null || schedule.getAppointmentLengthMinutes() <= 0) return slots;
        int length = schedule.getAppointmentLengthMinutes();
        LocalDateTime slot = date.atTime(schedule.getStartTime());
        LocalDateTime shiftEnd = date.atTime(schedule.getEndTime());
        while (!slot.plusMinutes(length).isAfter(shiftEnd)) {
            slots.add(slot);
            slot = slot.plusMinutes(length);
        }
        return slots;
    }

    private boolean isRegisteredPatient(Patient patient) {
        return hospitalData.getPatients().stream()
                .anyMatch(p -> p.getPatientId().equalsIgnoreCase(patient.getPatientId()));
    }

    private boolean isRegisteredDoctor(Doctor doctor) {
        return hospitalData.getDoctors().stream()
                .anyMatch(d -> d.getDoctorId().equals(doctor.getDoctorId()));
    }

    public String validateBooking(Patient patient, Doctor doctor, LocalDateTime dateTime) {
        if (patient == null) return "Patient is required.";
        if (doctor == null) return "Doctor is required.";
        if (!isRegisteredPatient(patient)) return "Patient is not registered.";
        if (!isRegisteredDoctor(doctor)) return "Doctor is not registered.";
        if (!doctor.isActive()) return "Selected doctor is currently inactive.";
        if (dateTime == null) return "Appointment date and time are required.";
        if (dateTime.getSecond() != 0 || dateTime.getNano() != 0) {
            return "Appointment time must not include seconds.";
        }
        if (dateTime.isBefore(LocalDateTime.now())) return "Appointment time is in the past.";

        WorkSchedule schedule = doctor.getSchedule();
        if (schedule == null) {
            return "Doctor has no working schedule.";
        }
        LocalTime time = dateTime.toLocalTime();
        int durationMinutes = schedule.getAppointmentLengthMinutes();
        if (durationMinutes <= 0) {
            return "Invalid doctor schedule.";
        }
        LocalDateTime slotEnd = dateTime.plusMinutes(durationMinutes);
        LocalDateTime shiftEnd = dateTime.toLocalDate().atTime(schedule.getEndTime());

        if (time.isBefore(schedule.getStartTime()) || slotEnd.isAfter(shiftEnd)) {
            return "Selected time is outside doctor's working hours ("
                    + schedule.getStartTime() + " - " + schedule.getEndTime()
                    + ", " + durationMinutes + " min slot).";
        }

        long minutesFromStart = Duration.between(schedule.getStartTime(), time).toMinutes();
        if (minutesFromStart % durationMinutes != 0) {
            return "Selected time must align to " + durationMinutes + "-minute slots starting at "
                    + schedule.getStartTime() + ".";
        }

        if (!isSlotAvailable(doctor, dateTime)) {
            return "Doctor slot is already occupied: " + dateTime;
        }

        boolean patientBusy = hospitalData.getAppointments().stream()
                .anyMatch(a -> a.getPatient().getPatientId().equalsIgnoreCase(patient.getPatientId())
                        && a.getDateTime().equals(dateTime)
                        && !(a.getState() instanceof CancelledState));
        if (patientBusy) {
            return "Patient already has an appointment at " + dateTime;
        }
        return null;
    }

    // Next unused appointment ID (never reuses an existing one).
    public synchronized String nextAppointmentId() {
        int n = hospitalData.getAppointments().size() + 1;
        while (findById("APT-" + n).isPresent()) n++;
        return "APT-" + n;
    }

    public synchronized Appointment bookAppointment(String id, Patient patient, Doctor doctor, LocalDateTime dateTime) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Appointment ID is required.");
        }
        if (findById(id).isPresent()) {
            throw new IllegalArgumentException("Appointment ID already exists: " + id);
        }
        String error = validateBooking(patient, doctor, dateTime);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        Appointment appointment = new Appointment(id, patient, doctor, dateTime);
        hospitalData.getAppointments().add(appointment);
        hospitalData.notifyObservers();
        return appointment;
    }

    public synchronized Appointment rescheduleAppointment(String id, LocalDateTime newDateTime) {
        Appointment appointment = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + id));
        if (!(appointment.getState() instanceof BookedState)) {
            throw new IllegalStateException("Only BOOKED appointments can be rescheduled.");
        }
        if (newDateTime != null && newDateTime.equals(appointment.getDateTime())) {
            throw new IllegalArgumentException("New time is the same as the current time.");
        }
        String error = validateBooking(appointment.getPatient(), appointment.getDoctor(), newDateTime);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        appointment.setDateTime(newDateTime);
        hospitalData.notifyObservers();
        return appointment;
    }

    public Optional<Appointment> findById(String id) {
        if (id == null) return Optional.empty();
        return hospitalData.getAppointments().stream()
                .filter(a -> a.getAppointmentId().equalsIgnoreCase(id))
                .findFirst();
    }

    public synchronized void cancelAppointment(String id) {
        Appointment a = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + id));
        a.cancel();
        hospitalData.getQueueEntries()
                .removeIf(q -> q.getAppointment().getAppointmentId().equalsIgnoreCase(id));
        hospitalData.notifyObservers();
    }

    public List<Appointment> getAllAppointments() {
        return hospitalData.getAppointments();
    }
}
