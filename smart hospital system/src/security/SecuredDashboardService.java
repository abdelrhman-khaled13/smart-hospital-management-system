package security;

import common.Result;
import service.DashboardService;
import java.time.LocalDate;

public final class SecuredDashboardService implements DashboardService {
    private final DashboardService target;
    private final AuthorizationGuard guard;

    public SecuredDashboardService(DashboardService target, AuthorizationGuard guard) {
        if (target == null || guard == null) {
            throw new IllegalArgumentException("Target and guard are required");
        }
        this.target = target;
        this.guard = guard;
    }

    @Override public Result snapshot(LocalDate date) {
        guard.require(Permission.DASHBOARD_VIEW);
        return target.snapshot(date);
    }
    @Override public Result schedule(LocalDate date) {
        guard.require(Permission.DASHBOARD_VIEW);
        return target.schedule(date);
    }
    @Override public Result weeklyOverview(LocalDate weekStart) {
        guard.require(Permission.DASHBOARD_VIEW);
        return target.weeklyOverview(weekStart);
    }
    @Override public Result recentActivity(int limit) {
        guard.require(Permission.DASHBOARD_VIEW);
        return target.recentActivity(limit);
    }
}
