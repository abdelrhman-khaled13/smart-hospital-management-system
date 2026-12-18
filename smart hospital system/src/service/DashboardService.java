package com.careflow.service;

import com.careflow.common.Result;
import com.careflow.events.ActivityEntry;
import com.careflow.service.dto.DailyCount;
import com.careflow.service.dto.DashboardSnapshot;
import com.careflow.service.dto.ScheduleRow;
import java.time.LocalDate;
import java.util.List;

/** Read-only figures for the Overview screen, always computed from the current data. */
public interface DashboardService {

    Result<DashboardSnapshot> snapshot(LocalDate date);

    /** "Today's Schedule" for any date. */
    Result<List<ScheduleRow>> schedule(LocalDate date);

    /** Seven days starting at {@code weekStart}, for the bar chart. */
    Result<List<DailyCount>> weeklyOverview(LocalDate weekStart);

    /** Newest first, from the ActivityLog. */
    Result<List<ActivityEntry>> recentActivity(int limit);
}
