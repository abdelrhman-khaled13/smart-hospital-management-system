package UI.reports;

import common.Result;
import security.SecuredReportService;

public class ReportsPresenter {
    private final ReportsView view;
    private final SecuredReportService reportService;

    public ReportsPresenter(ReportsView view, SecuredReportService reportService) {
        this.view = view;
        this.reportService = reportService;
    }

    public void onGenerateReport(String filterText) {
        Result result = reportService.generateSummary();
        if (result.isSuccess()) {
            String summary = result.getValue() == null ? "No report data." : result.getValue().toString();
            String header = (filterText == null || filterText.isBlank())
                    ? "Report Summary (All Dates)\n"
                    : "Report Summary (Filter: " + filterText + ")\n";
            view.setReportOutput(header + summary);
            view.setStatusMessage("Report generated.", false);
        } else {
            view.setStatusMessage(result.getMessage(), true);
        }
    }
}
