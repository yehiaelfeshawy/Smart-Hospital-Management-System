package pattern;

import model.*;

import java.util.Comparator;
import java.util.List;

public class NormalQueueStrategy implements QueueStrategy {
    @Override
    public QueueEntry selectNext(List<QueueEntry> entries) {
        if (entries == null || entries.isEmpty()) return null;
        return entries.stream()
                .min(Comparator.comparing(QueueEntry::getArrivalTime)
                        .thenComparingInt(QueueEntry::getTokenNumber))
                .orElse(null);
    }

    @Override
    public String getStrategyName() { return "Normal (FIFO)"; }
}
