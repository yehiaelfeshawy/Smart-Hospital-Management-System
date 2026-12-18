package hospital.model;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Defines a doctor's daily working hours and appointment slot duration.
 */
public class WorkSchedule implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalTime startTime;
    private LocalTime endTime;
    private int appointmentLengthMinutes;

    public WorkSchedule(LocalTime startTime, LocalTime endTime, int appointmentLengthMinutes) {
        this.startTime = Objects.requireNonNull(startTime, "Start time cannot be null");
        this.endTime = Objects.requireNonNull(endTime, "End time cannot be null");
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        if (appointmentLengthMinutes <= 0) {
            throw new IllegalArgumentException("Appointment length must be positive");
        }
        requireSlotFitsWindow(appointmentLengthMinutes);
        this.appointmentLengthMinutes = appointmentLengthMinutes;
    }

    /**
     * Checks whether a given appointment start time fits completely inside working hours.
     */
    public boolean isWithinWorkingHours(LocalTime time) {
        if (time == null) {
            return false;
        }
        LocalTime slotEnd = time.plusMinutes(appointmentLengthMinutes);
        return !time.isBefore(startTime) && !slotEnd.isAfter(endTime);
    }

    private void requireSlotFitsWindow(int lengthMinutes) {
        long windowMinutes = Duration.between(startTime, endTime).toMinutes();
        if (lengthMinutes > windowMinutes) {
            throw new IllegalArgumentException("Appointment length (" + lengthMinutes
                    + " min) cannot exceed the working window (" + windowMinutes + " min)");
        }
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = Objects.requireNonNull(startTime, "Start time cannot be null");
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = Objects.requireNonNull(endTime, "End time cannot be null");
    }

    public int getAppointmentLengthMinutes() {
        return appointmentLengthMinutes;
    }

    public void setAppointmentLengthMinutes(int appointmentLengthMinutes) {
        if (appointmentLengthMinutes <= 0) {
            throw new IllegalArgumentException("Appointment length must be positive");
        }
        requireSlotFitsWindow(appointmentLengthMinutes);
        this.appointmentLengthMinutes = appointmentLengthMinutes;
    }

    @Override
    public String toString() {
        return startTime + " - " + endTime + " (" + appointmentLengthMinutes + " min slots)";
    }
}
