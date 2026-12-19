package service;

import model.*;
import pattern.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class QueueService {
    private final HospitalData hospitalData;
    private QueueStrategy strategy;

    public QueueService(HospitalData hospitalData, QueueStrategy strategy) {
        if (hospitalData == null) throw new IllegalArgumentException("Hospital data is required.");
        if (strategy == null) throw new IllegalArgumentException("Queue strategy is required.");
        this.hospitalData = hospitalData;
        this.strategy = strategy;
    }

    public void setStrategy(QueueStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("Queue strategy is required.");
        this.strategy = strategy;
        hospitalData.notifyObservers();
    }

    public QueueStrategy getStrategy() { return strategy; }

    // Returns an error message, or null when the appointment can join the queue.
    public String validateEnqueue(Appointment appointment) {
        if (appointment == null) return "Appointment cannot be null.";
        if (!(appointment.getState() instanceof CheckedInState)) {
            return "Only checked-in appointments can join the queue.";
        }
        boolean alreadyQueued = hospitalData.getQueueEntries().stream()
                .anyMatch(q -> q.getAppointment().getAppointmentId()
                        .equalsIgnoreCase(appointment.getAppointmentId()));
        if (alreadyQueued) return "Patient is already in the queue.";
        return null;
    }

    public synchronized QueueEntry enqueue(Appointment appointment, boolean urgent) {
        String error = validateEnqueue(appointment);
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        QueueEntry entry = new QueueEntry(hospitalData.issueNextToken(), appointment, LocalDateTime.now(), urgent);
        hospitalData.getQueueEntries().add(entry);
        hospitalData.notifyObservers();
        return entry;
    }

    // Returns null when the queue is empty.
    public synchronized QueueEntry callNext() {
        QueueEntry next = strategy.selectNext(hospitalData.getQueueEntries());
        if (next != null) {
            hospitalData.getQueueEntries().remove(next);
            hospitalData.notifyObservers();
        }
        return next;
    }

    public synchronized void markNoShow(QueueEntry entry) {
        if (entry == null) return;
        entry.getAppointment().markNoShow();
        hospitalData.getQueueEntries().remove(entry);
        hospitalData.notifyObservers();
    }

    public List<QueueEntry> getOrderedQueue() {
        List<QueueEntry> remaining = new ArrayList<>(hospitalData.getQueueEntries());
        List<QueueEntry> ordered = new ArrayList<>();
        while (!remaining.isEmpty()) {
            QueueEntry next = strategy.selectNext(remaining);
            if (next == null) break;
            ordered.add(next);
            remaining.remove(next);
        }
        return ordered;
    }

    public List<QueueEntry> getQueue() { return hospitalData.getQueueEntries(); }
}
