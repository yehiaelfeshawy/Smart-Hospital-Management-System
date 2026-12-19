package pattern;

import model.*;

import java.io.Serializable;

public interface AppointmentState extends Serializable {
    String getStateName();
    void checkIn(Appointment appointment);
    void startConsultation(Appointment appointment);
    void complete(Appointment appointment);
    void cancel(Appointment appointment);
    void markNoShow(Appointment appointment);
}
