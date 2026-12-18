package service.rules;

import domain.scheduling.QueueEntry;
import java.time.LocalDateTime;

public final class PureFifoPolicy implements QueuePolicy {
    @Override public QueueEntry[] order(QueueEntry[] entries) {
        QueueEntry[] ordered = entries == null ? new QueueEntry[0] : entries.clone();
        for (int i = 1; i < ordered.length; i++) {
            QueueEntry current = ordered[i];
            int j = i - 1;
            while (j >= 0 && compareTime(ordered[j], current) > 0) {
                ordered[j + 1] = ordered[j]; j--;
            }
            ordered[j + 1] = current;
        }
        return ordered;
    }
    static int compareTime(QueueEntry left, QueueEntry right) {
        LocalDateTime a = left.getCheckedInAt();
        LocalDateTime b = right.getCheckedInAt();
        if (a == null && b == null) return Integer.compare(left.getTokenNumber(), right.getTokenNumber());
        if (a == null) return -1;
        if (b == null) return 1;
        int time = a.compareTo(b);
        return time == 0 ? Integer.compare(left.getTokenNumber(), right.getTokenNumber()) : time;
    }
}
