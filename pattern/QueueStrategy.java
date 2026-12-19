package pattern;

import model.*;

import java.util.List;

public interface QueueStrategy {
    QueueEntry selectNext(List<QueueEntry> entries);
    String getStrategyName();
}
