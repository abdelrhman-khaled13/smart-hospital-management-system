package UI.reports;

import common.Result;
import security.SecuredDashboardService;
import security.SecuredReportService;
import service.dto.DashboardSnapshot;
import service.dto.Report;
import service.dto.ReportType;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReportsPresenter {
    private final ReportsView view;
    private final SecuredReportService reports;
    private final SecuredDashboardService dashboard;

    public ReportsPresenter(ReportsView view, SecuredReportService reports) { this(view, reports, null); }

    public ReportsPresenter(ReportsView view, SecuredReportService reports, SecuredDashboardService dashboard) {
        this.view = view; this.reports = reports; this.dashboard = dashboard;
    }

    public void onGenerateReport(ReportType type, String fromText, String toText) {
        LocalDate from, to;
        try {
            from = date(fromText); to = date(toText);
        } catch (DateTimeParseException ex) {
            view.setStatusMessage("Use yyyy-MM-dd for the date range.", true); return;
        }
        if (from != null && to != null && from.isAfter(to)) {
            view.setStatusMessage("The start date must be on or before the end date.", true); return;
        }
        try {
            Result result = reports.generate(type, from, to);
            if (!result.isSuccess()) { view.setStatusMessage(result.getMessage(), true); return; }
            if (!(result.getData() instanceof Report report)) {
                view.setStatusMessage("Report data is incomplete.", true); return;
            }
            view.showReport(report);
            view.setStatusMessage("Report generated. " + report.rows().length + " row(s).", false);
        } catch (RuntimeException ex) {
            view.setStatusMessage(ex.getMessage() == null ? "Report could not be generated." : ex.getMessage(), true);
        }
        loadMetrics();
    }

    private static LocalDate date(String text) {
        return text == null || text.isBlank() ? null : LocalDate.parse(text.trim());
    }

    public void loadMetrics() {
        if (dashboard == null) return;
        try {
            Result result = dashboard.snapshot(LocalDate.now());
            if (result.isSuccess() && result.getData() instanceof DashboardSnapshot snapshot) {
                view.setMetrics(String.valueOf(snapshot.registeredPatients()), String.valueOf(snapshot.appointmentsToday()),
                        String.valueOf(snapshot.completedConsultations()), snapshot.revenueToday().toString());
            }
        } catch (RuntimeException ignored) { }
    }
}
