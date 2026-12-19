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
        this.hospitalData = hospitalData;
        this.strategy = strategy;
    }

    public void setStrategy(QueueStrategy strategy) {
        this.strategy = strategy;
        hospitalData.notifyObservers();
    }

    public QueueStrategy getStrategy() { return strategy; }

    public synchronized QueueEntry enqueue(Appointment appointment, boolean urgent) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null.");
        }
        QueueEntry entry = new QueueEntry(hospitalData.issueNextToken(), appointment, LocalDateTime.now(), urgent);
        hospitalData.getQueueEntries().add(entry);
        hospitalData.notifyObservers();
        return entry;
    }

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
