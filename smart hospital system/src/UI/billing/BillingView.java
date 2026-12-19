package UI.billing;

public interface BillingView {
    void setInvoiceHeader(String invoiceId, String patientInfo, String status);
    void setInvoiceItems(Object[][] rows);
    void setPaymentSummary(
            String subtotal,
            String discount,
            String total,
            String paid,
            String remaining);
    void setPaymentHistory(String historyText);
    void setStatusMessage(String message, boolean isError);
    void clearPaymentInput();
    default void setInvoiceChoices(java.util.List<service.dto.InvoiceSnapshot> invoices) {}
}