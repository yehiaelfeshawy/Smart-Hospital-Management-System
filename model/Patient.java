package hospital.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Stores patient demographics, contact details, and emergency contact.
 */
public class Patient implements Serializable {
    private static final long serialVersionUID = 1L;

    private String patientId;
    private String fullName;
    private String phone;
    private String email;
    private LocalDate dateOfBirth;
    private String address;
    private String emergencyContact;

    public Patient(String patientId, String fullName, String phone, String email,
                   LocalDate dateOfBirth, String address, String emergencyContact) {
        this.patientId = Objects.requireNonNull(patientId, "Patient ID cannot be null").trim();
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
        this.phone = Objects.requireNonNull(phone, "Phone cannot be null").trim();
        this.email = email != null ? email.trim() : "";
        this.dateOfBirth = dateOfBirth;
        this.address = address != null ? address.trim() : "";
        this.emergencyContact = emergencyContact != null ? emergencyContact.trim() : "";
    }

    public int getAge() {
        if (dateOfBirth == null) {
            return -1;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = Objects.requireNonNull(patientId, "Patient ID cannot be null").trim();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = Objects.requireNonNull(fullName, "Full name cannot be null").trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Objects.requireNonNull(phone, "Phone cannot be null").trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : "";
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address != null ? address.trim() : "";
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact != null ? emergencyContact.trim() : "";
    }

    @Override
    public String toString() {
        return patientId + " - " + fullName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patient patient)) return false;
        return patientId.equalsIgnoreCase(patient.patientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patientId.toLowerCase());
    }
}
