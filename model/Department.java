package hospital.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Groups doctors under a hospital department.
 */
public class Department implements Serializable {
    private static final long serialVersionUID = 1L;

    private String departmentId;
    private String name;
    private List<Doctor> doctors;

    public Department(String departmentId, String name) {
        this.departmentId = Objects.requireNonNull(departmentId, "Department ID cannot be null").trim();
        this.name = Objects.requireNonNull(name, "Department name cannot be null").trim();
        this.doctors = new ArrayList<>();
    }

    public void addDoctor(Doctor doctor) {
        if (doctor == null) {
            return;
        }
        if (doctors == null) {
            doctors = new ArrayList<>();
        }
        if (!doctors.contains(doctor)) {
            doctors.add(doctor);
        }
    }

    public void removeDoctor(Doctor doctor) {
        if (doctors != null && doctor != null) {
            doctors.remove(doctor);
        }
    }

    public List<Doctor> getDoctors() {
        if (doctors == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(doctors);
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = Objects.requireNonNull(departmentId, "Department ID cannot be null").trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Department name cannot be null").trim();
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department that)) return false;
        return departmentId.equalsIgnoreCase(that.departmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId.toLowerCase());
    }
}
