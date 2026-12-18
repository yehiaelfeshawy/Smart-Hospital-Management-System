package hospital.pattern;

import hospital.model.Appointment;
import java.io.Serializable;

/**
 * State Pattern: represents a booked appointment.
 * Allowed transitions: CHECKED IN, CANCELLED, NO SHOW.
 */
public class BookedState implements AppointmentState, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public String getStateName() {
        return "BOOKED";
    }

    @Override
    public void checkIn(Appointment appointment) {
        appointment.setState(new CheckedInState());
    }

    @Override
    public void startConsultation(Appointment appointment) {
        throw new IllegalStateException("Cannot start consultation before patient checks in.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Cannot complete an appointment that has not started.");
    }

    @Override
    public void cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
    }

    @Override
    public void markNoShow(Appointment appointment) {
        appointment.setState(new NoShowState());
    }
}
