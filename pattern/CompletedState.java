package pattern;

import model.Appointment;
import java.io.Serializable;

public class CompletedState implements AppointmentState, Serializable {

    private static final long serialVersionUID = 1L;

    @Override
    public String getStateName() {
        return "COMPLETED";
    }

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("A completed appointment cannot be checked in.");
    }

    @Override
    public void startConsultation(Appointment appointment) {
        throw new IllegalStateException("The consultation has already finished.");
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("The appointment is already completed.");
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("A completed appointment cannot be cancelled.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("A completed appointment cannot be marked as no-show.");
    }
}