package pattern;

import model.Appointment;
import java.io.Serializable;

public class InProgressState implements AppointmentState, Serializable {

    private static final long serialVersionUID = 1L;

    @Override
    public String getStateName() {
        return "IN_PROGRESS";
    }

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Patient is already checked in.");
    }

    @Override
    public void startConsultation(Appointment appointment) {
        throw new IllegalStateException("Consultation is already in progress.");
    }

    @Override
    public void complete(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }

        if (!"IN_PROGRESS".equals(appointment.getStatus())) {
            throw new IllegalStateException("Appointment is not in progress.");
        }

        appointment.setState(new CompletedState());
    }

    @Override
    public void cancel(Appointment appointment) {
        throw new IllegalStateException("An appointment in progress cannot be cancelled.");
    }

    @Override
    public void markNoShow(Appointment appointment) {
        throw new IllegalStateException("A patient in consultation cannot be marked as no-show.");
    }
}