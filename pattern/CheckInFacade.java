package pattern;

import model.*;
import service.*;

import java.time.LocalDate;

public class CheckInFacade {
    private final AppointmentService appointmentService;
    private final QueueService queueService;

    public CheckInFacade(AppointmentService appointmentService, QueueService queueService) {
        if (appointmentService == null || queueService == null) {
            throw new IllegalArgumentException("Services are required.");
        }
        this.appointmentService = appointmentService;
        this.queueService = queueService;
    }

    // Returns an error message, or null when the booking can be checked in.
    public String validateCheckIn(Appointment appointment) {
        if (appointment == null) return "Appointment is required.";
        if (!appointment.getDateTime().toLocalDate().equals(LocalDate.now())) {
            return "Only appointments scheduled for today can be checked in.";
        }
        if (!appointment.getDoctor().isActive()) {
            return "Selected doctor is currently inactive.";
        }
        return null;
    }

    public QueueEntry checkInPatient(String appointmentId, boolean urgent) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID is required.");
        }
        Appointment appointment = appointmentService.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
        String error = validateCheckIn(appointment);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        AppointmentState previousState = appointment.getState();
        appointment.checkIn();
        try {
            return queueService.enqueue(appointment, urgent);
        } catch (RuntimeException ex) {
            appointment.setState(previousState);
            throw ex;
        }
    }
}
