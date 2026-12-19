package pattern;

import model.*;

public class CheckedInState implements AppointmentState {
    @Override
    public String getStateName() { return "CHECKED_IN"; }

    @Override
    public void checkIn(Appointment appointment) {
        throw new IllegalStateException("Patient is already checked in.");
    }

    @Override
    public void startConsultation(Appointment appointment) {
        appointment.setState(new InProgressState());
    }

    @Override
    public void complete(Appointment appointment) {
        throw new IllegalStateException("Must start consultation before completing.");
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
