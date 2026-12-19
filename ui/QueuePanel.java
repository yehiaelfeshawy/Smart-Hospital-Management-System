package ui;

import model.*;
import service.*;
import pattern.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class QueuePanel extends JPanel implements DataObserver {
    private final DefaultListModel<QueueEntry> listModel = new DefaultListModel<>();
    private final QueueService queueService;
    private QueueEntry lastCalled;

    public QueuePanel(QueueService queueService, HospitalData data) {
        this.queueService = queueService;
        data.addObserver(this);

        initComponents();

        setBorder(new EmptyBorder(14, 14, 14, 14));
        list.setModel(listModel);

        callBtn.addActionListener(e -> {
            try {
                if (lastCalled != null) {
                    int choice = JOptionPane.showConfirmDialog(this,
                            lastCalled + " was called but not seen yet.\nLog absence and call the next patient?",
                            "Unanswered Call", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                    if (choice != JOptionPane.YES_OPTION) return;
                    queueService.markNoShow(lastCalled);
                    lastCalled = null;
                }
                lastCalled = queueService.callNext();
                if (lastCalled == null) {
                    calledLabel.setText("Currently called: None (queue empty)");
                    JOptionPane.showMessageDialog(this, "The queue is empty.");
                } else {
                    calledLabel.setText("Currently called: " + lastCalled);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, messageOf(ex), "Call Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        noShowBtn.addActionListener(e -> {
            QueueEntry target = list.getSelectedValue() != null ? list.getSelectedValue() : lastCalled;
            if (target == null) {
                JOptionPane.showMessageDialog(this, "Select a patient in the queue or call one first.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Log absence for " + target + "?\nThis closes the visit and blocks further check-in.",
                    "Confirm Absence", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
            try {
                queueService.markNoShow(target);
                if (target == lastCalled) {
                    lastCalled = null;
                    calledLabel.setText("Currently called: None (logged absence)");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, messageOf(ex), "No-Show Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        toggleStrategyBtn.addActionListener(e -> {
            if (queueService.getStrategy() instanceof NormalQueueStrategy) {
                queueService.setStrategy(new PriorityQueueStrategy());
            } else {
                queueService.setStrategy(new NormalQueueStrategy());
            }
            JOptionPane.showMessageDialog(this, "Active strategy: " + queueService.getStrategy().getStrategyName());
        });

        onDataChanged();
    }

    public QueueEntry getLastCalled() {
        return lastCalled;
    }

    private static String messageOf(Exception ex) {
        return ex.getMessage() != null ? ex.getMessage() : ex.toString();
    }

    @Override
    public void onDataChanged() {
        if (lastCalled != null && !"CHECKED_IN".equals(lastCalled.getAppointment().getStatus())) {
            lastCalled = null;
            calledLabel.setText("Currently called: None");
        }
        listModel.clear();
        queueService.getOrderedQueue().forEach(listModel::addElement);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        calledLabel = new javax.swing.JLabel();
        listScrollPane = new javax.swing.JScrollPane();
        list = new javax.swing.JList<>();
        controls = new javax.swing.JPanel();
        callBtn = new javax.swing.JButton();
        noShowBtn = new javax.swing.JButton();
        toggleStrategyBtn = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout(10, 10));

        calledLabel.setText("Currently called: None");
        add(calledLabel, java.awt.BorderLayout.PAGE_START);

        listScrollPane.setViewportView(list);

        add(listScrollPane, java.awt.BorderLayout.CENTER);

        controls.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));

        callBtn.setText("Call Next");
        controls.add(callBtn);

        noShowBtn.setText("Log Absence");
        controls.add(noShowBtn);

        toggleStrategyBtn.setText("Switch Strategy");
        controls.add(toggleStrategyBtn);

        add(controls, java.awt.BorderLayout.PAGE_END);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton callBtn;
    private javax.swing.JLabel calledLabel;
    private javax.swing.JPanel controls;
    private javax.swing.JList<QueueEntry> list;
    private javax.swing.JScrollPane listScrollPane;
    private javax.swing.JButton noShowBtn;
    private javax.swing.JButton toggleStrategyBtn;
    // End of variables declaration//GEN-END:variables
}
