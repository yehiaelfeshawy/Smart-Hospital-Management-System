package hospital.service;

import hospital.model.Department;
import hospital.model.Doctor;
import hospital.storage.HospitalData;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Manages doctors, departments, and working schedules.
 */
public class DoctorService {
    /** Upper sanity bound for a consultation fee; adjust to your currency. */
    private static final double MAX_CONSULTATION_FEE = 100_000;

    private final HospitalData data;

    public DoctorService(HospitalData data) {
        this.data = Objects.requireNonNull(data, "HospitalData cannot be null");
    }

    public void addDepartment(Department department) {
        Objects.requireNonNull(department, "Department cannot be null");
        if (department.getDepartmentId().isBlank()) {
            throw new IllegalArgumentException("Department ID cannot be empty");
        }
        if (department.getName().isBlank()) {
            throw new IllegalArgumentException("Department name cannot be empty");
        }
        boolean exists = data.getDepartments().stream()
                .anyMatch(d -> d.getDepartmentId().equalsIgnoreCase(department.getDepartmentId())
                        || d.getName().equalsIgnoreCase(department.getName()));
        if (exists) {
            throw new IllegalArgumentException("Department already exists: " + department.getName());
        }
        data.getDepartments().add(department);
        data.notifyObservers();
    }

    public void addDoctor(Doctor doctor) {
        Objects.requireNonNull(doctor, "Doctor cannot be null");
        validateDoctor(doctor);
        if (findById(doctor.getDoctorId()).isPresent()) {
            throw new IllegalArgumentException("Doctor ID already exists: " + doctor.getDoctorId());
        }
        if (doctor.getDepartment() != null) {
            doctor.getDepartment().addDoctor(doctor);
        }
        data.getDoctors().add(doctor);
        data.notifyObservers();
    }

    /**
     * Updates an existing doctor's profile, department, fee, active status, and schedule.
     */
    public void updateDoctor(Doctor updated) {
        Objects.requireNonNull(updated, "Doctor cannot be null");
        validateDoctor(updated);
        Doctor existing = findById(updated.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + updated.getDoctorId()));

        Department oldDept = existing.getDepartment();
        Department newDept = updated.getDepartment();
        if (oldDept != null && !oldDept.equals(newDept)) {
            oldDept.removeDoctor(existing);
        }

        existing.setFullName(updated.getFullName());
        existing.setSpecialty(updated.getSpecialty());
        existing.setDepartment(newDept);
        existing.setConsultationFee(updated.getConsultationFee());
        existing.setActive(updated.isActive());
        existing.setSchedule(updated.getSchedule());

        if (newDept != null) {
            newDept.addDoctor(existing);
        }
        data.notifyObservers();
    }

    /**
     * Deactivates a doctor so new appointments cannot be booked with them.
     */
    public void deactivateDoctor(String doctorId) {
        Doctor existing = findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + doctorId));
        existing.setActive(false);
        data.notifyObservers();
    }

    public Optional<Doctor> findById(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            return Optional.empty();
        }
        String target = doctorId.trim();
        return data.getDoctors().stream()
                .filter(d -> d.getDoctorId().equalsIgnoreCase(target))
                .findFirst();
    }

    public List<Doctor> getAllDoctors() {
        return Collections.unmodifiableList(data.getDoctors());
    }

    public List<Department> getAllDepartments() {
        return Collections.unmodifiableList(data.getDepartments());
    }

    private void validateDoctor(Doctor doctor) {
        if (doctor.getDoctorId().isBlank()) {
            throw new IllegalArgumentException("Doctor ID cannot be empty");
        }
        if (doctor.getFullName().isBlank()) {
            throw new IllegalArgumentException("Doctor name cannot be empty");
        }
        if (doctor.getSpecialty().isBlank()) {
            throw new IllegalArgumentException("Doctor specialty cannot be empty");
        }
        double fee = doctor.getConsultationFee();
        if (Double.isNaN(fee) || Double.isInfinite(fee)) {
            throw new IllegalArgumentException("Consultation fee must be a valid number");
        }
        if (fee > MAX_CONSULTATION_FEE) {
            throw new IllegalArgumentException("Consultation fee cannot exceed " + MAX_CONSULTATION_FEE);
        }
    }
}
