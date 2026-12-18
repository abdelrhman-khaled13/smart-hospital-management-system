package UI.reports;

import common.Result;
import security.SecuredDashboardService;
import security.SecuredReportService;
import service.dto.DashboardSnapshot;
import service.dto.ReportType;
import java.time.LocalDate;

public class ReportsPresenter {
    private final ReportsView view;
    private final SecuredReportService reportService;
    private final SecuredDashboardService dashboardService;

    public ReportsPresenter(ReportsView view, SecuredReportService reportService) {
        this(view, reportService, null);
    }

    public ReportsPresenter(ReportsView view, SecuredReportService reportService, SecuredDashboardService dashboardService) {
        this.view = view;
        this.reportService = reportService;
        this.dashboardService = dashboardService;
    }

    public void onGenerateReport(String filterText) {
        try {
            LocalDate filterDate = null;
            if (filterText != null && !filterText.isBlank()) {
                try { filterDate = LocalDate.parse(filterText.trim()); }
                catch (java.time.format.DateTimeParseException ex) {
                    view.setStatusMessage("Enter a date in yyyy-MM-dd format, or leave the filter blank.", true);
                    return;
                }
            }
            Result result = filterDate == null ? reportService.generateSummary()
                    : reportService.generate(ReportType.FINANCIAL_SUMMARY, filterDate, filterDate);
            String header = (filterText == null || filterText.isBlank())
                    ? "Report Summary (All Dates)\n"
                    : "Report Summary (Filter: " + filterText + ")\n";
            if (result.isSuccess()) {
                String summary = result.getValue() == null
                        ? "No report data." : result.getValue().toString();
                view.setReportOutput(header + summary);
                loadMetrics();
                view.setStatusMessage("Report generated.", false);
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (RuntimeException ex) {
            view.setStatusMessage(ex.getMessage() == null ? "Report could not be generated." : ex.getMessage(), true);
        }
    }

    private void loadMetrics() {
        if (dashboardService == null) return;
        Result result = dashboardService.snapshot(LocalDate.now());
        if (result.isSuccess() && result.getValue() instanceof DashboardSnapshot) {
            DashboardSnapshot snapshot = (DashboardSnapshot) result.getValue();
            view.setMetrics(String.valueOf(snapshot.registeredPatients()),
                    String.valueOf(snapshot.appointmentsToday()),
                    String.valueOf(snapshot.completedConsultations()),
                    snapshot.revenueToday().toString());
        } else if (!result.isSuccess()) {
            view.setStatusMessage(result.getMessage(), true);
        }
    }
}
