package ui;

import model.*;
import service.*;
import pattern.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.List;

public class ConsultationPanel extends JPanel implements DataObserver {
    private final HospitalData data;
    private final ConsultationService consultationService;

    public ConsultationPanel(ConsultationService consultationService, HospitalData data) {
        this.consultationService = consultationService;
        this.data = data;
        data.addObserver(this);

        initComponents();

        setBorder(new EmptyBorder(14, 14, 14, 14));
        historyArea.setEditable(false);

        viewHistoryBtn.addActionListener(e -> loadHistory());
        recordBtn.addActionListener(e -> recordVisit());
        onDataChanged();
    }

    private void loadHistory() {
        Appointment selected = (Appointment) appointmentBox.getSelectedItem();
        if (selected == null) {
            historyArea.setText("No called appointment selected.");
            return;
        }
        List<Consultation> history = consultationService.getHistory(selected.getPatient());
        if (history.isEmpty()) {
            historyArea.setText("No previous consultations for " + selected.getPatient().getFullName() + ".");
            return;
        }
        StringBuilder sb = new StringBuilder("=== History for " + selected.getPatient().getFullName() + " ===\n");
        for (Consultation c : history) {
            sb.append(c.getConsultationId()).append(" | Diagnosis: ").append(c.getDiagnosis())
              .append(" | Symptoms: ").append(c.getSymptoms())
              .append(" | Vitals: ").append(c.getVitals())
              .append(" | Tests: ").append(c.getTestsOrdered())
              .append(" | Notes: ").append(c.getNotes());
            if (c.getPrescription() != null && !c.getPrescription().getItems().isEmpty()) {
                sb.append(" | Rx: ").append(c.getPrescription().getItems());
            }
            sb.append("\n");
        }
        historyArea.setText(sb.toString());
    }

    private void recordVisit() {
        Appointment selected = (Appointment) appointmentBox.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a called appointment first.");
            return;
        }
        if (symptomsField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Symptoms are required.");
            return;
        }
        if (vitalsField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Vital signs are required.");
            return;
        }
        if (diagnosisField.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Diagnosis is required.");
            return;
        }

        Medication med = (Medication) medicationBox.getSelectedItem();
        String dosage = dosageField.getText().trim();
        String frequency = frequencyField.getText().trim();
        String durationText = durationField.getText().trim();
        boolean anyRxField = !dosage.isEmpty() || !frequency.isEmpty() || !durationText.isEmpty()
                || !instructionsField.getText().isBlank();
        if (med == null && anyRxField) {
            JOptionPane.showMessageDialog(this, "Select a medication, or clear the prescription fields.");
            return;
        }

        int durationDays = 0;
        if (med != null) {
            if (dosage.isEmpty() || frequency.isEmpty() || durationText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Dosage, frequency and duration are required for a prescription.");
                return;
            }
            try {
                durationDays = Integer.parseInt(durationText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Duration must be a whole number of days.");
                return;
            }
            if (durationDays <= 0) {
                JOptionPane.showMessageDialog(this, "Duration must be at least 1 day.");
                return;
            }
        }

        String id = consultationService.nextConsultationId();
        String tests = testsField.getText().trim().isEmpty() ? "None" : testsField.getText().trim();

        try {
            Prescription prescription = null;
            if (med != null) {
                String rxId = "RX-" + id.substring(4);
                prescription = new PrescriptionBuilder()
                        .setId(rxId)
                        .setPatient(selected.getPatient())
                        .setDoctor(selected.getDoctor())
                        .addItem(med, dosage, frequency, durationDays, instructionsField.getText().trim())
                        .build();
            }

            String error = consultationService.validateConsultation(id, selected,
                    symptomsField.getText().trim(), vitalsField.getText().trim(),
                    diagnosisField.getText().trim(), prescription);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int choice = JOptionPane.showConfirmDialog(this,
                    "Save consultation and complete the visit for " + selected.getPatient().getFullName()
                            + "?\nThis cannot be undone.",
                    "Confirm Completion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;

            consultationService.recordConsultation(id, selected,
                    symptomsField.getText().trim(),
                    vitalsField.getText().trim(),
                    diagnosisField.getText().trim(),
                    notesField.getText().trim(),
                    tests,
                    prescription);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage() != null ? ex.getMessage() : ex.toString(),
                    "Consultation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        symptomsField.setText("");
        vitalsField.setText("");
        diagnosisField.setText("");
        notesField.setText("");
        testsField.setText("");
        dosageField.setText("");
        frequencyField.setText("");
        durationField.setText("");
        instructionsField.setText("");
        medicationBox.setSelectedIndex(-1);
        JOptionPane.showMessageDialog(this, "Consultation " + id + " saved and visit completed.");
    }

    @Override
    public void onDataChanged() {
        Appointment selected = (Appointment) appointmentBox.getSelectedItem();
        appointmentBox.removeAllItems();
        data.getAppointments().stream()
                .filter(a -> "CHECKED_IN".equals(a.getStatus())
                        && data.getQueueEntries().stream().noneMatch(q -> q.getAppointment() == a))
                .forEach(appointmentBox::addItem);
        if (selected != null) {
            appointmentBox.setSelectedItem(selected);
        }

        Medication selectedMed = (Medication) medicationBox.getSelectedItem();
        medicationBox.removeAllItems();
        data.getMedications().forEach(medicationBox::addItem);
        if (selectedMed != null) {
            medicationBox.setSelectedItem(selectedMed);
        } else {
            medicationBox.setSelectedIndex(-1);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        top = new javax.swing.JPanel();
        appointmentLabel = new javax.swing.JLabel();
        appointmentBox = new javax.swing.JComboBox<>();
        viewHistoryBtn = new javax.swing.JButton();
        historyScrollPane = new javax.swing.JScrollPane();
        historyArea = new javax.swing.JTextArea();
        bottom = new javax.swing.JPanel();
        form = new javax.swing.JPanel();
        symptomsLabel = new javax.swing.JLabel();
        symptomsField = new javax.swing.JTextField();
        vitalsLabel = new javax.swing.JLabel();
        vitalsField = new javax.swing.JTextField();
        diagnosisLabel = new javax.swing.JLabel();
        diagnosisField = new javax.swing.JTextField();
        notesLabel = new javax.swing.JLabel();
        notesField = new javax.swing.JTextField();
        testsLabel = new javax.swing.JLabel();
        testsField = new javax.swing.JTextField();
        medicationLabel = new javax.swing.JLabel();
        medicationBox = new javax.swing.JComboBox<>();
        dosageLabel = new javax.swing.JLabel();
        dosageField = new javax.swing.JTextField();
        frequencyLabel = new javax.swing.JLabel();
        frequencyField = new javax.swing.JTextField();
        durationLabel = new javax.swing.JLabel();
        durationField = new javax.swing.JTextField();
        instructionsLabel = new javax.swing.JLabel();
        instructionsField = new javax.swing.JTextField();
        recordBtn = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(10, 10));

        top.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));

        appointmentLabel.setText("Called Appointment:");
        top.add(appointmentLabel);

        top.add(appointmentBox);

        viewHistoryBtn.setText("Load History");
        top.add(viewHistoryBtn);

        add(top, java.awt.BorderLayout.PAGE_START);

        historyArea.setEditable(false);
        historyScrollPane.setViewportView(historyArea);

        add(historyScrollPane, java.awt.BorderLayout.CENTER);

        bottom.setLayout(new java.awt.BorderLayout(8, 8));

        form.setLayout(new java.awt.GridLayout(5, 4, 8, 6));

        symptomsLabel.setText("Symptoms:");
        form.add(symptomsLabel);

        symptomsField.setColumns(14);
        form.add(symptomsField);

        vitalsLabel.setText("Vitals:");
        form.add(vitalsLabel);

        vitalsField.setColumns(12);
        form.add(vitalsField);

        diagnosisLabel.setText("Diagnosis:");
        form.add(diagnosisLabel);

        diagnosisField.setColumns(14);
        form.add(diagnosisField);

        notesLabel.setText("Notes:");
        form.add(notesLabel);

        notesField.setColumns(16);
        form.add(notesField);

        testsLabel.setText("Tests Ordered:");
        form.add(testsLabel);

        testsField.setColumns(14);
        form.add(testsField);

        medicationLabel.setText("Medication (optional):");
        form.add(medicationLabel);

        form.add(medicationBox);

        dosageLabel.setText("Dosage:");
        form.add(dosageLabel);

        dosageField.setColumns(10);
        form.add(dosageField);

        frequencyLabel.setText("Frequency:");
        form.add(frequencyLabel);

        frequencyField.setColumns(10);
        form.add(frequencyField);

        durationLabel.setText("Duration (days):");
        form.add(durationLabel);

        durationField.setColumns(5);
        form.add(durationField);

        instructionsLabel.setText("Instructions:");
        form.add(instructionsLabel);

        instructionsField.setColumns(14);
        form.add(instructionsField);

        bottom.add(form, java.awt.BorderLayout.CENTER);

        recordBtn.setText("Record & Complete Visit");
        bottom.add(recordBtn, java.awt.BorderLayout.LINE_END);

        add(bottom, java.awt.BorderLayout.PAGE_END);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<Appointment> appointmentBox;
    private javax.swing.JLabel appointmentLabel;
    private javax.swing.JPanel bottom;
    private javax.swing.JTextField diagnosisField;
    private javax.swing.JLabel diagnosisLabel;
    private javax.swing.JTextField dosageField;
    private javax.swing.JLabel dosageLabel;
    private javax.swing.JTextField durationField;
    private javax.swing.JLabel durationLabel;
    private javax.swing.JPanel form;
    private javax.swing.JTextField frequencyField;
    private javax.swing.JLabel frequencyLabel;
    private javax.swing.JTextArea historyArea;
    private javax.swing.JScrollPane historyScrollPane;
    private javax.swing.JTextField instructionsField;
    private javax.swing.JLabel instructionsLabel;
    private javax.swing.JComboBox<Medication> medicationBox;
    private javax.swing.JLabel medicationLabel;
    private javax.swing.JTextField notesField;
    private javax.swing.JLabel notesLabel;
    private javax.swing.JButton recordBtn;
    private javax.swing.JTextField symptomsField;
    private javax.swing.JLabel symptomsLabel;
    private javax.swing.JTextField testsField;
    private javax.swing.JLabel testsLabel;
    private javax.swing.JPanel top;
    private javax.swing.JButton viewHistoryBtn;
    private javax.swing.JTextField vitalsField;
    private javax.swing.JLabel vitalsLabel;
    // End of variables declaration//GEN-END:variables
}
