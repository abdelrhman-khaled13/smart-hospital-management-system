package service.rules;

import domain.scheduling.QueueEntry;

public interface QueuePolicy {
    QueueEntry[] order(QueueEntry[] entries);
}
