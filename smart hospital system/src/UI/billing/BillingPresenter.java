package UI.billing;

import common.Result;
import domain.billing.Invoice;
import domain.billing.Payment;
import security.SecuredBillingService;

public class BillingPresenter {
    private final BillingView view;
    private final SecuredBillingService billingService;
    private Invoice currentInvoice;

    public BillingPresenter(BillingView view, SecuredBillingService billingService) {
        this.view = view;
        this.billingService = billingService;
    }

    public void loadInvoice(
            String invoiceId,
            String patientInfo,
            String status,
            Object[][] items,
            String subtotal,
            String discount,
            String total,
            String paid,
            String remaining,
            String historyText) {
        this.currentInvoice = new Invoice(invoiceId);
        view.setInvoiceHeader(invoiceId, patientInfo, status);
        view.setInvoiceItems(items);
        view.setPaymentSummary(subtotal, discount, total, paid, remaining);
        view.setPaymentHistory(historyText);
    }

    public void loadInvoice(
            Invoice invoice,
            String patientInfo,
            String status,
            Object[][] items,
            String subtotal,
            String discount,
            String total,
            String paid,
            String remaining,
            String historyText) {
        if (invoice == null) {
            this.currentInvoice = null;
            view.setInvoiceHeader("", patientInfo, status);
        } else {
            this.currentInvoice = invoice;
            view.setInvoiceHeader(invoice.getId(), patientInfo, status);
        }
        view.setInvoiceItems(items);
        view.setPaymentSummary(subtotal, discount, total, paid, remaining);
        view.setPaymentHistory(historyText);
    }

    public void onProcessPayment(String amountText) {
        if (currentInvoice == null || currentInvoice.getId() == null || currentInvoice.getId().isBlank()) {
            view.setStatusMessage("No invoice loaded.", true);
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountText.trim());
        } catch (NumberFormatException e) {
            view.setStatusMessage("Payment amount must be a valid number.", true);
            return;
        }
        if (amount <= 0) {
            view.setStatusMessage("Payment amount must be greater than zero.", true);
            return;
        }

        Payment payment = new Payment(currentInvoice.getId(), amount);
        Result result = billingService.recordPayment(payment);
        if (result.isSuccess()) {
            view.setStatusMessage("Payment recorded: EGP " + amount, false);
            view.clearPaymentInput();
        } else {
            view.setStatusMessage(result.getMessage(), true);
        }
    }
}