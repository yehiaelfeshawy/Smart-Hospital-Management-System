package pattern;

import model.*;
import service.*;

public class CheckInFacade {
    private final AppointmentService appointmentService;
    private final QueueService queueService;

    public CheckInFacade(AppointmentService appointmentService, QueueService queueService) {
        this.appointmentService = appointmentService;
        this.queueService = queueService;
    }

    public QueueEntry checkInPatient(String appointmentId, boolean urgent) {
        Appointment appointment = appointmentService.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));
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
