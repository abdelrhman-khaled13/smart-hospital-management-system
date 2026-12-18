package security;

import common.Result;
import service.ReportService;

public class SecuredReportService implements ReportService {
    private final ReportService target;
    private final AuthorizationGuard guard;

    public SecuredReportService(ReportService target, AuthorizationGuard guard) {
        this.target = target;
        this.guard = guard;
    }

    @Override
    public Result generateSummary() {
        guard.require(Permission.VIEW_REPORTS);
        return target.generateSummary();
    }
}