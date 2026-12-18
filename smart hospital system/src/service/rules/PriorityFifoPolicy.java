package service.rules;

import domain.scheduling.QueueEntry;

public final class PriorityFifoPolicy implements QueuePolicy {
    @Override public QueueEntry[] order(QueueEntry[] entries) {
        QueueEntry[] ordered = entries == null ? new QueueEntry[0] : entries.clone();
        for (int i = 1; i < ordered.length; i++) {
            QueueEntry current = ordered[i];
            int j = i - 1;
            while (j >= 0 && compare(ordered[j], current) > 0) {
                ordered[j + 1] = ordered[j]; j--;
            }
            ordered[j + 1] = current;
        }
        return ordered;
    }
    private static int compare(QueueEntry left, QueueEntry right) {
        int priority = Integer.compare(left.getPriority().ordinal(), right.getPriority().ordinal());
        return priority == 0 ? PureFifoPolicy.compareTime(left, right) : priority;
    }
}
