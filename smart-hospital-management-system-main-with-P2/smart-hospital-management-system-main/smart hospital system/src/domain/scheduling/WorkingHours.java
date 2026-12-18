package domain.scheduling;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple working-hours model for a doctor.
 */
public class WorkingHours {
    private List<DayOfWeek> workingDays = new ArrayList<DayOfWeek>();
    private LocalTime startTime;
    private LocalTime endTime;

    public WorkingHours() {}

    public WorkingHours(List<DayOfWeek> workingDays, LocalTime startTime, LocalTime endTime) {
        this.workingDays = workingDays;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public List<DayOfWeek> getWorkingDays() { return workingDays; }
    public void setWorkingDays(List<DayOfWeek> workingDays) { this.workingDays = workingDays; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public boolean isWithinHours(DayOfWeek day, LocalTime time) {
        if (day == null || time == null || startTime == null || endTime == null) return false;
        if (!workingDays.contains(day)) return false;
        // start inclusive, end exclusive
        return (!time.isBefore(startTime)) && time.isBefore(endTime);
    }
}
