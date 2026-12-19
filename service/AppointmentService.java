package service;

import model.*;
import pattern.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class AppointmentService {
    private final HospitalData hospitalData;

    public AppointmentService(HospitalData hospitalData) {
        this.hospitalData = hospitalData;
    }

    public boolean isSlotAvailable(Doctor doctor, LocalDateTime dateTime) {
        if (doctor == null || dateTime == null) return false;
        return hospitalData.getAppointments().stream()
                .noneMatch(a -> a.getDoctor().getDoctorId().equals(doctor.getDoctorId())
                        && a.getDateTime().equals(dateTime)
                        && !(a.getState() instanceof CancelledState));
    }

    public String validateBooking(Patient patient, Doctor doctor, LocalDateTime dateTime) {
        if (patient == null) return "Patient is required.";
        if (doctor == null) return "Doctor is required.";
        if (!doctor.isActive()) return "Selected doctor is currently inactive.";
        if (dateTime == null) return "Appointment date and time are required.";

        WorkSchedule schedule = doctor.getSchedule();
        if (schedule != null) {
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
        }

        if (!isSlotAvailable(doctor, dateTime)) {
            return "Doctor slot is already occupied: " + dateTime;
        }
        return null;
    }

    public synchronized Appointment bookAppointment(String id, Patient patient, Doctor doctor, LocalDateTime dateTime) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Appointment ID is required.");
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
