package security;

import common.Result;
import service.ReportService;
import service.dto.ReportType;
import java.time.LocalDate;

public final class SecuredReportService implements ReportService {
    private final ReportService target;
    private final AuthorizationGuard guard;

    public SecuredReportService(ReportService target, AuthorizationGuard guard) {
        if (target == null || guard == null) throw new IllegalArgumentException("Target and guard are required");
        this.target = target;
        this.guard = guard;
    }

    @Override public Result generate(ReportType type, LocalDate from, LocalDate to) {
        Permission permission = type == ReportType.FINANCIAL_SUMMARY || type == ReportType.UNPAID_BALANCES
                ? Permission.BILLING_REPORT_VIEW : Permission.REPORT_VIEW;
        guard.require(permission);
        return target.generate(type, from, to);
    }
}
