package service;

import model.*;
import storage.*;
import pattern.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HospitalData implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<User> users = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();
    private List<Doctor> doctors = new ArrayList<>();
    private List<Department> departments = new ArrayList<>();
    private List<Appointment> appointments = new ArrayList<>();
    private List<QueueEntry> queueEntries = new ArrayList<>();
    private List<Consultation> consultations = new ArrayList<>();
    private List<Medication> medications = new ArrayList<>();
    private List<DispenseRecord> dispenseRecords = new ArrayList<>();
    private List<Invoice> invoices = new ArrayList<>();
    private int lastToken = 0;

    private transient List<DataObserver> observers = new ArrayList<>();
    private transient DataStorage storage;

    public HospitalData() {
        this(null);
    }

    public HospitalData(DataStorage storage) {
        this.storage = storage;
    }

    public void setStorage(DataStorage storage) {
        this.storage = storage;
    }

    public DataStorage getStorage() {
        return storage;
    }

    public synchronized int issueNextToken() {
        return ++lastToken;
    }

    public int getLastToken() {
        return lastToken;
    }

    public void saveToStorage(String filePath) throws IOException {
        if (storage == null) {
            throw new IllegalStateException("No DataStorage configured.");
        }
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path is required.");
        }
        storage.save(this, filePath);
    }

    public void addObserver(DataObserver observer) {
        if (observers == null) observers = new ArrayList<>();
        if (observer != null && !observers.contains(observer)) observers.add(observer);
    }

    public void removeObserver(DataObserver observer) {
        if (observers != null) observers.remove(observer);
    }

    public void notifyObservers() {
        if (observers == null) return;
        for (DataObserver o : new ArrayList<>(observers)) {
            try {
                o.onDataChanged();
            } catch (RuntimeException ex) {
                // One failing view must not stop the others or make a completed change look failed.
                System.err.println("Observer failed to refresh: " + ex);
            }
        }
    }

    public List<User> getUsers() { return users; }
    public List<Patient> getPatients() { return patients; }
    public List<Doctor> getDoctors() { return doctors; }
    public List<Department> getDepartments() { return departments; }
    public List<Appointment> getAppointments() { return appointments; }
    public List<QueueEntry> getQueueEntries() { return queueEntries; }
    public List<Consultation> getConsultations() { return consultations; }
    public List<Medication> getMedications() { return medications; }
    public List<DispenseRecord> getDispenseRecords() { return dispenseRecords; }
    public List<Invoice> getInvoices() { return invoices; }
}
