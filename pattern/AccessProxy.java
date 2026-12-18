package hospital.pattern;

import hospital.model.Doctor;
import hospital.model.Invoice;
import hospital.model.Patient;
import hospital.model.User;
import hospital.service.BillingService;
import hospital.service.DoctorService;
import hospital.service.PatientService;
import hospital.service.PharmacyService;
import hospital.service.UserService;
import java.util.List;
import java.util.Objects;

/**
 * Proxy Pattern: enforces role-based permission checks before forwarding
 * restricted hospital operations to the underlying services.
 */
public class AccessProxy implements HospitalOperations {
    private final User currentUser;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final UserService userService;
    private final BillingService billingService;
    private final PharmacyService pharmacyService;

    public AccessProxy(User currentUser,
                       PatientService patientService,
                       DoctorService doctorService,
                       UserService userService,
                       BillingService billingService,
                       PharmacyService pharmacyService) {
        this.currentUser = Objects.requireNonNull(currentUser, "Current user cannot be null");
        this.patientService = Objects.requireNonNull(patientService, "PatientService cannot be null");
        this.doctorService = Objects.requireNonNull(doctorService, "DoctorService cannot be null");
        this.userService = Objects.requireNonNull(userService, "UserService cannot be null");
        this.billingService = Objects.requireNonNull(billingService, "BillingService cannot be null");
        this.pharmacyService = Objects.requireNonNull(pharmacyService, "PharmacyService cannot be null");
    }

    private void requirePermission(String permission) {
        if (!currentUser.hasPermission(permission)) {
            throw new SecurityException(
                    "Access denied for user '" + currentUser.getUsername()
                    + "' (" + currentUser.getRole() + "). Missing permission: " + permission);
        }
    }

    @Override
    public void addPatient(Patient patient) {
        requirePermission("MANAGE_PATIENTS");
        patientService.registerPatient(patient);
    }

    @Override
    public void updatePatient(Patient patient) {
        requirePermission("MANAGE_PATIENTS");
        patientService.updatePatient(patient);
    }

    @Override
    public List<Patient> listPatients() {
        requirePermission("VIEW_PATIENTS");
        return patientService.getAllPatients();
    }

    @Override
    public void addDoctor(Doctor doctor) {
        requirePermission("MANAGE_DOCTORS");
        doctorService.addDoctor(doctor);
    }

    @Override
    public void updateDoctor(Doctor doctor) {
        requirePermission("MANAGE_DOCTORS");
        doctorService.updateDoctor(doctor);
    }

    @Override
    public void deactivateDoctor(String doctorId) {
        requirePermission("MANAGE_DOCTORS");
        doctorService.deactivateDoctor(doctorId);
    }

    @Override
    public void addUser(User user) {
        requirePermission("MANAGE_USERS");
        userService.addUser(user);
    }

    @Override
    public void issueInvoice(Invoice invoice) {
        requirePermission("ISSUE_INVOICE");
        billingService.issueInvoice(invoice);
    }

    @Override
    public int dispenseMedication(String medicationId, int quantity) {
        requirePermission("DISPENSE_MEDICATION");
        return pharmacyService.dispense(medicationId, quantity);
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
