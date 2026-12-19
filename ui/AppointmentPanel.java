package ui;

import model.*;
import service.*;
import pattern.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Optional;

public class AppointmentPanel extends JPanel implements DataObserver {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final DefaultListModel<Appointment> listModel = new DefaultListModel<>();

    private final AppointmentService appointmentService;
    private final PatientService patientService;
    private final DoctorService doctorService;

    public AppointmentPanel(AppointmentService appointmentService, PatientService patientService,
                            DoctorService doctorService, CheckInFacade checkInFacade, HospitalData data) {
        this.appointmentService = appointmentService;
        this.patientService = patientService;
        this.doctorService = doctorService;
        data.addObserver(this);

        initComponents();

        setBorder(new EmptyBorder(14, 14, 14, 14));
        list.setModel(listModel);
        dateTimeField.setText(LocalDateTime.now().plusHours(1).withMinute(0).format(FMT));
        slotRangeBox.setModel(new DefaultComboBoxModel<>(new String[]{"Day", "Week"}));

        bookBtn.addActionListener(e -> {
            Patient p = (Patient) patientBox.getSelectedItem();
            Doctor d = (Doctor) doctorBox.getSelectedItem();
            LocalDateTime dt = parseDateTime();
            if (dt == null) return;

            String error = appointmentService.validateBooking(p, d, dt);
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                String id = appointmentService.nextAppointmentId();
                appointmentService.bookAppointment(id, p, d, dt);
                JOptionPane.showMessageDialog(this, "Appointment " + id + " booked for " + dt.format(FMT) + ".");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, messageOf(ex), "Booking Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        rescheduleBtn.addActionListener(e -> {
            Appointment selected = list.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an appointment to reschedule.");
                return;
            }
            LocalDateTime dt = parseDateTime();
            if (dt == null) return;
            try {
                appointmentService.rescheduleAppointment(selected.getAppointmentId(), dt);
                JOptionPane.showMessageDialog(this, "Appointment rescheduled to " + dt.format(FMT) + ".");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, messageOf(ex), "Reschedule Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> {
            Appointment selected = list.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an appointment to cancel.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Cancel appointment " + selected.getAppointmentId() + " for "
                            + selected.getPatient().getFullName() + "?",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
            try {
                appointmentService.cancelAppointment(selected.getAppointmentId());
                JOptionPane.showMessageDialog(this, "Appointment " + selected.getAppointmentId() + " cancelled.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, messageOf(ex), "Cancel Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        checkInBtn.addActionListener(e -> {
            Appointment selected = list.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an appointment to check in.");
                return;
            }
            try {
                QueueEntry entry = checkInFacade.checkInPatient(selected.getAppointmentId(), urgentBox.isSelected());
                JOptionPane.showMessageDialog(this, "Checked in. Queue token #" + entry.getTokenNumber() + ".");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, messageOf(ex), "Check-In Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        slotsBtn.addActionListener(e -> showSlots());

        onDataChanged();
    }

    private LocalDateTime parseDateTime() {
        try {
            return LocalDateTime.parse(dateTimeField.getText().trim(), FMT);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Use a valid date and time in format yyyy-MM-dd HH:mm", "Invalid Date/Time", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private void showSlots() {
        Doctor d = (Doctor) doctorBox.getSelectedItem();
        if (d == null) {
            JOptionPane.showMessageDialog(this, "Select a doctor first.");
            return;
        }
        LocalDateTime dt = parseDateTime();
        if (dt == null) return;

        int days = "Week".equals(slotRangeBox.getSelectedItem()) ? 7 : 1;
        StringBuilder sb = new StringBuilder("Slots for " + d.getFullName() + "\n");
        boolean any = false;
        for (int i = 0; i < days; i++) {
            LocalDate date = dt.toLocalDate().plusDays(i);
            List<LocalDateTime> slots = appointmentService.getSlotsForDay(d, date);
            if (slots.isEmpty()) continue;
            any = true;
            sb.append("\n").append(date).append("\n");
            for (LocalDateTime slot : slots) {
                Optional<Appointment> booked = appointmentService.findAppointmentAt(d, slot);
                sb.append("  ").append(slot.toLocalTime()).append("  ")
                  .append(booked.isPresent() ? "OCCUPIED (" + booked.get().getPatient().getFullName() + ")" : "OPEN")
                  .append("\n");
            }
        }
        if (!any) {
            sb.append("\nNo working schedule is defined for this doctor.");
        }
        JTextArea area = new JTextArea(sb.toString(), 20, 36);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Doctor Slots", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String messageOf(Exception ex) {
        return ex.getMessage() != null ? ex.getMessage() : ex.toString();
    }

    @Override
    public void onDataChanged() {
        Appointment selectedAppt = list.getSelectedValue();
        Patient selectedPatient = (Patient) patientBox.getSelectedItem();
        Doctor selectedDoctor = (Doctor) doctorBox.getSelectedItem();

        listModel.clear();
        appointmentService.getAllAppointments().forEach(listModel::addElement);
        if (selectedAppt != null) {
            list.setSelectedValue(selectedAppt, true);
        }

        patientBox.removeAllItems();
        patientService.getAllPatients().forEach(patientBox::addItem);
        if (selectedPatient != null) {
            patientBox.setSelectedItem(selectedPatient);
        }

        doctorBox.removeAllItems();
        doctorService.getAllDoctors().forEach(doctorBox::addItem);
        if (selectedDoctor != null) {
            doctorBox.setSelectedItem(selectedDoctor);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        listScrollPane = new javax.swing.JScrollPane();
        list = new javax.swing.JList<>();
        form = new javax.swing.JPanel();
        patientLabel = new javax.swing.JLabel();
        patientBox = new javax.swing.JComboBox<>();
        doctorLabel = new javax.swing.JLabel();
        doctorBox = new javax.swing.JComboBox<>();
        dateTimeLabel = new javax.swing.JLabel();
        dateTimeField = new javax.swing.JTextField();
        bookBtn = new javax.swing.JButton();
        rescheduleBtn = new javax.swing.JButton();
        cancelBtn = new javax.swing.JButton();
        slotRangeBox = new javax.swing.JComboBox<>();
        slotsBtn = new javax.swing.JButton();
        urgentBox = new javax.swing.JCheckBox();
        checkInBtn = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(10, 10));

        listScrollPane.setViewportView(list);

        add(listScrollPane, java.awt.BorderLayout.CENTER);

        form.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));

        patientLabel.setText("Patient:");
        form.add(patientLabel);

        form.add(patientBox);

        doctorLabel.setText("Doctor:");
        form.add(doctorLabel);

        form.add(doctorBox);

        dateTimeLabel.setText("Date/Time (yyyy-MM-dd HH:mm):");
        form.add(dateTimeLabel);

        dateTimeField.setColumns(16);
        form.add(dateTimeField);

        bookBtn.setText("Book");
        form.add(bookBtn);

        rescheduleBtn.setText("Reschedule");
        form.add(rescheduleBtn);

        cancelBtn.setText("Cancel");
        form.add(cancelBtn);

        form.add(slotRangeBox);

        slotsBtn.setText("Show Slots");
        form.add(slotsBtn);

        urgentBox.setText("Urgent");
        form.add(urgentBox);

        checkInBtn.setText("Check In");
        form.add(checkInBtn);

        add(form, java.awt.BorderLayout.PAGE_END);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bookBtn;
    private javax.swing.JButton cancelBtn;
    private javax.swing.JButton checkInBtn;
    private javax.swing.JTextField dateTimeField;
    private javax.swing.JLabel dateTimeLabel;
    private javax.swing.JComboBox<Doctor> doctorBox;
    private javax.swing.JLabel doctorLabel;
    private javax.swing.JPanel form;
    private javax.swing.JList<Appointment> list;
    private javax.swing.JScrollPane listScrollPane;
    private javax.swing.JComboBox<Patient> patientBox;
    private javax.swing.JLabel patientLabel;
    private javax.swing.JButton rescheduleBtn;
    private javax.swing.JComboBox<String> slotRangeBox;
    private javax.swing.JButton slotsBtn;
    private javax.swing.JCheckBox urgentBox;
    // End of variables declaration//GEN-END:variables
}
