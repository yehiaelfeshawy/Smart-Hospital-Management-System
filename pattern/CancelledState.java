package hospital.pattern;

import hospital.model.Appointment;
import java.io.Serializable;

/**
 * State Pattern: terminal state for a cancelled appointment.
 * Blocks all further state transitions.
 */
public class CancelledState implements AppointmentState, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public String getStateName() {
        return "CANCELLED";
    }

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Cannot check in a cancelled appointment.");
    }

    @Override
    public void startConsultation(Appointment appointment) {
        throw new IllegalStateException("Cannot start consultation for a cancelled appointment.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Cannot complete a cancelled appointment.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("Appointment is already cancelled.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("Cannot mark a cancelled appointment as no-show.");
    }
}
