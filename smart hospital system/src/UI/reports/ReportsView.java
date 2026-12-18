package UI.reports;

public interface ReportsView {
    void setMetrics(
            String patientsCount,
            String appointmentsCount,
            String completedConsultations,
            String revenueTotal);
    void setReportOutput(String reportText);
    void setStatusMessage(String message, boolean isError);
}
