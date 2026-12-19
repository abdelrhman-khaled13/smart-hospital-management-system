package service;

import common.Result;
import java.time.LocalDate;


public interface DashboardService {

    Result snapshot(LocalDate date);

    Result schedule(LocalDate date);

    Result weeklyOverview(LocalDate weekStart);

    Result recentActivity(int limit);

    default java.util.Map<String, Integer> getCounters() {
        java.util.Map<String, Integer> counters = new java.util.LinkedHashMap<>();
        Result result = snapshot(LocalDate.now());
        if (result.isSuccess() && result.getValue() instanceof service.dto.DashboardSnapshot) {
            service.dto.DashboardSnapshot snapshot = (service.dto.DashboardSnapshot) result.getValue();
            counters.put("patients", snapshot.registeredPatients());
            counters.put("users", snapshot.registeredUsers());
            counters.put("appointmentsToday", snapshot.appointmentsToday());
            counters.put("waiting", snapshot.waitingPatients());
            counters.put("completed", snapshot.completedConsultations());
        }
        return counters;
    }
}
