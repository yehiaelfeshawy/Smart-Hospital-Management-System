package hospital.pattern;

import hospital.model.Doctor;
import hospital.model.Invoice;
import hospital.model.Patient;
import hospital.model.User;
import java.util.List;

/**
 * Defines hospital operations that require role/permission checks via AccessProxy.
 */
public interface HospitalOperations {
    void addPatient(Patient patient);
    void updatePatient(Patient patient);
    List<Patient> listPatients();
    void addDoctor(Doctor doctor);
    void updateDoctor(Doctor doctor);
    void deactivateDoctor(String doctorId);
    void addUser(User user);
    void issueInvoice(Invoice invoice);
    int dispenseMedication(String medicationId, int quantity);
}
