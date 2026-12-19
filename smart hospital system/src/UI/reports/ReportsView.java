package UI.reports;

import service.dto.Report;

public interface ReportsView {
    void setMetrics(String patientsCount, String appointmentsCount, String completedConsultations, String revenueTotal);
    void showReport(Report report);
    void setStatusMessage(String message, boolean isError);
}
