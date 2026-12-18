package domain.value;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Value object representing a time slot for an appointment.
 */
public class TimeSlot {
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    public TimeSlot() {}

    public TimeSlot(LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    // Simple overlap check used by booking rules (P1) and screens.
    public boolean overlaps(TimeSlot other) {
        if (other == null) return false;
        if (this.date == null || other.date == null) return false;
        if (!this.date.equals(other.date)) return false;
        // overlap when start < other.end AND other.start < this.end
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
    }

    @Override
    public String toString() {
        return date + " " + startTime + "-" + endTime;
    }
}
