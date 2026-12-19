package model;
import java.io.Serializable;
import java.time.LocalDateTime;

public class QueueEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private int tokenNumber;
    private Appointment appointment;
    private LocalDateTime arrivalTime;
    private boolean urgent;

    public QueueEntry(int tokenNumber, Appointment appointment, LocalDateTime arrivalTime, boolean urgent) {
        if (tokenNumber <= 0) throw new IllegalArgumentException("Token number must be positive.");
        if (appointment == null) throw new IllegalArgumentException("Appointment is required.");
        if (arrivalTime == null) throw new IllegalArgumentException("Arrival time is required.");
        this.tokenNumber = tokenNumber;
        this.appointment = appointment;
        this.arrivalTime = arrivalTime;
        this.urgent = urgent;
    }

    public int getTokenNumber() { return tokenNumber; }
    public Appointment getAppointment() { return appointment; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public boolean isUrgent() { return urgent; }

    @Override
    public String toString() {
        return "Token #" + tokenNumber + " - " + appointment.getPatient().getFullName() + (urgent ? " [URGENT]" : "");
    }
}
