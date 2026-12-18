package domain.value;

import java.time.LocalDate;
import java.time.LocalTime;

public final class TimeSlot {
    private final LocalDate date;
    private final LocalTime start;
    private final LocalTime end;
    public TimeSlot(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null || !end.isAfter(start)) throw new IllegalArgumentException("A valid time slot is required.");
        this.date = date; this.start = start; this.end = end;
    }
    public LocalDate getDate() { return date; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public LocalTime getStartTime() { return start; }
    public LocalTime getEndTime() { return end; }
}
