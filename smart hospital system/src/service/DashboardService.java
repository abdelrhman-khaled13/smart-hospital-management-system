package service;

import common.Result;
import java.time.LocalDate;


public interface DashboardService {

    Result snapshot(LocalDate date);

    Result schedule(LocalDate date);

    Result weeklyOverview(LocalDate weekStart);

    Result recentActivity(int limit);
}
