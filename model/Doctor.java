package hospital.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Tracks doctor specialty, assigned department, consultation fee, active status, and work schedule.
 */
public class Doctor implements Serializable {
    private static final long serialVersionUID = 1L;

    private String doctorId;
    private String fullName;
    private String specialty;
    private Department department;
    private double consultationFee;
    private boolean active;
    private WorkSchedule schedule;

    public Doctor(String doctorId, String fullName, String specialty, Department department,
                  double consultationFee, boolean active, WorkSchedule schedule) {
        this.doctorId = Objects.requireNonNull(doctorId, "Doctor ID cannot be null").trim();
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
        this.specialty = specialty != null ? specialty.trim() : "";
        this.department = department;
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative");
        }
        this.consultationFee = consultationFee;
        this.active = active;
        this.schedule = schedule;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = Objects.requireNonNull(doctorId, "Doctor ID cannot be null").trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty != null ? specialty.trim() : "";
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative");
        }
        this.consultationFee = consultationFee;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public WorkSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(WorkSchedule schedule) {
        this.schedule = schedule;
    }

    @Override
    public String toString() {
        return fullName + " (" + specialty + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Doctor doctor)) return false;
        return doctorId.equalsIgnoreCase(doctor.doctorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(doctorId.toLowerCase());
    }
}
