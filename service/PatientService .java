package hospital.service;

import hospital.model.Patient;
import hospital.storage.HospitalData;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Registers, validates, updates, and searches patient records.
 */
public class PatientService {
    private static final int MAX_AGE_YEARS = 120;
    private static final int MIN_PHONE_DIGITS = 7;
    private static final int MAX_PHONE_DIGITS = 15;
    // Starts with a letter; letters, spaces, dots, apostrophes and hyphens afterwards; 2-100 chars.
    private static final Pattern NAME_PATTERN = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,99}$");
    // Optional leading '+', then digits and common separators.
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9 ()-]+$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final HospitalData data;

    public PatientService(HospitalData data) {
        this.data = Objects.requireNonNull(data, "HospitalData cannot be null");
    }

    /**
     * Registers a new patient after validating required fields and preventing duplicates.
     */
    public void registerPatient(Patient patient) {
        validatePatient(patient);
        if (findById(patient.getPatientId()).isPresent()) {
            throw new IllegalArgumentException("Patient ID already exists: " + patient.getPatientId());
        }
        boolean duplicatePhone = data.getPatients().stream()
                .anyMatch(p -> p.getFullName().equalsIgnoreCase(patient.getFullName())
                        && p.getPhone().equalsIgnoreCase(patient.getPhone()));
        if (duplicatePhone) {
            throw new IllegalArgumentException("Duplicate patient record (same name and phone): " + patient.getFullName());
        }
        data.getPatients().add(patient);
        data.notifyObservers();
    }

    /**
     * Updates an existing patient's information.
     */
    public void updatePatient(Patient updated) {
        validatePatient(updated);
        Patient existing = findById(updated.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + updated.getPatientId()));
        boolean duplicate = data.getPatients().stream()
                .anyMatch(p -> !p.getPatientId().equalsIgnoreCase(updated.getPatientId())
                        && p.getFullName().equalsIgnoreCase(updated.getFullName())
                        && p.getPhone().equalsIgnoreCase(updated.getPhone()));
        if (duplicate) {
            throw new IllegalArgumentException("Another patient already has the same name and phone: " + updated.getFullName());
        }
        existing.setFullName(updated.getFullName());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setDateOfBirth(updated.getDateOfBirth());
        existing.setAddress(updated.getAddress());
        existing.setEmergencyContact(updated.getEmergencyContact());
        data.notifyObservers();
    }

    /**
     * Generates the next unique patient ID based on currently loaded records (e.g., P-1001).
     */
    public String generateNextPatientId() {
        int max = 1000;
        for (Patient p : data.getPatients()) {
            String id = p.getPatientId();
            if (id != null && id.toUpperCase().startsWith("P-")) {
                try {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > max) {
                        max = num;
                    }
                } catch (NumberFormatException ignored) {
                    // Skip non-numeric suffixes
                }
            }
        }
        return "P-" + (max + 1);
    }

    public Optional<Patient> findById(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            return Optional.empty();
        }
        String target = patientId.trim();
        return data.getPatients().stream()
                .filter(p -> p.getPatientId().equalsIgnoreCase(target))
                .findFirst();
    }

    public List<Patient> searchByName(String query) {
        if (query == null || query.isBlank()) {
            return getAllPatients();
        }
        String q = query.trim().toLowerCase();
        return data.getPatients().stream()
                .filter(p -> p.getFullName().toLowerCase().contains(q)
                        || p.getPatientId().toLowerCase().contains(q)
                        || p.getPhone().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Patient> getAllPatients() {
        return Collections.unmodifiableList(data.getPatients());
    }

    private void validatePatient(Patient patient) {
        Objects.requireNonNull(patient, "Patient cannot be null");
        if (patient.getPatientId().isBlank()) {
            throw new IllegalArgumentException("Patient ID cannot be empty");
        }
        if (patient.getFullName().isBlank()) {
            throw new IllegalArgumentException("Patient full name cannot be empty");
        }
        if (!NAME_PATTERN.matcher(patient.getFullName()).matches()) {
            throw new IllegalArgumentException(
                    "Patient name must be 2-100 characters, start with a letter and contain only letters, spaces, . ' -");
        }
        if (patient.getPhone().isBlank()) {
            throw new IllegalArgumentException("Patient phone number cannot be empty");
        }
        validatePhone(patient.getPhone());
        String email = patient.getEmail();
        if (email != null && !email.isBlank() && !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + email);
        }
        LocalDate dob = patient.getDateOfBirth();
        if (dob != null) {
            LocalDate today = LocalDate.now();
            if (dob.isAfter(today)) {
                throw new IllegalArgumentException("Date of birth cannot be in the future");
            }
            if (dob.isBefore(today.minusYears(MAX_AGE_YEARS))) {
                throw new IllegalArgumentException("Patient age cannot exceed " + MAX_AGE_YEARS + " years");
            }
        }
    }

    private void validatePhone(String phone) {
        int digits = phone.replaceAll("[^0-9]", "").length();
        if (!PHONE_PATTERN.matcher(phone).matches()
                || digits < MIN_PHONE_DIGITS || digits > MAX_PHONE_DIGITS) {
            throw new IllegalArgumentException("Invalid phone number (expected " + MIN_PHONE_DIGITS + "-"
                    + MAX_PHONE_DIGITS + " digits, optional leading +): " + phone);
        }
    }
}
