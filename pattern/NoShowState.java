package pattern;

import model.Appointment;
import java.io.Serializable;

public class NoShowState implements AppointmentState, Serializable {

    private static final long serialVersionUID = 1L;

    @Override
    public String getStateName() {
        return "NO_SHOW";
    }

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("A no-show appointment cannot be checked in.");
    }

    @Override
    public void startConsultation(Appointment appointment) {
        throw new IllegalStateException("A no-show appointment cannot start a consultation.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("A no-show appointment cannot be completed.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("An appointment marked as no-show cannot be cancelled.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("The appointment is already marked as no-show.");
    }
}