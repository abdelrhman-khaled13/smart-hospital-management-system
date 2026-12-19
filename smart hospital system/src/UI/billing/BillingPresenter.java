package UI.billing;

import common.Result;
import common.Money;
import common.TypedLists;
import common.StorageException;
import domain.billing.Invoice;
import service.dto.PaymentRequest;
import domain.billing.PaymentMethod;
import security.SecuredBillingService;
import service.dto.InvoiceRequest;
import service.dto.InvoiceQuery;
import service.dto.InvoiceSnapshot;
import service.dto.InvoiceItemView;
import service.dto.PaymentView;
import java.util.List;

public class BillingPresenter {
    private final BillingView view;
    private final SecuredBillingService billingService;
    private Invoice currentInvoice;
    private String currentAppointmentId;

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
        Money amount;
        try {
            amount = Money.parse(amountText);
        } catch (IllegalArgumentException | NullPointerException ex) {
            view.setStatusMessage("Payment amount must be a valid number.", true);
            return;
        }
        if (!amount.isPositive()) {
            view.setStatusMessage("Payment amount must be greater than zero.", true);
            return;
        }
        String invoiceId = currentInvoice.getId();
        try {
            Result result = billingService.recordPayment(new PaymentRequest(invoiceId, amount, PaymentMethod.CASH));
            if (result.isSuccess()) {
                view.setStatusMessage("Payment recorded: EGP " + amount, false);
                view.clearPaymentInput();
                onLoadInvoice(invoiceId);
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (StorageException | RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    public void onLoadInvoice(String invoiceId) {
        if (invoiceId == null || invoiceId.isBlank()) {
            view.setStatusMessage("Enter an invoice id.", true);
            return;
        }
        String id = invoiceId.trim();
        try {
            Result result = billingService.getInvoice(id);
            if (!result.isSuccess()) {
                view.setStatusMessage(result.getMessage(), true);
            } else if (!(result.getData() instanceof InvoiceSnapshot)) {
                view.setStatusMessage("Invoice data is incomplete.", true);
            } else {
                showSnapshot((InvoiceSnapshot) result.getData());
            }
        } catch (RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    public void reloadCurrent() {
        if (currentInvoice != null) onLoadInvoice(currentInvoice.getId());
        else loadInvoices();
    }

    public void loadInvoices() {
        try {
            Result result = billingService.search(InvoiceQuery.all());
            if (!result.isSuccess()) { view.setStatusMessage(result.getMessage(), true); return; }
            List<InvoiceSnapshot> invoices = new java.util.ArrayList<>(TypedLists.copyOf(result.getData(), InvoiceSnapshot.class));
            invoices.sort(java.util.Comparator.comparing(InvoiceSnapshot::createdAt).reversed());
            view.setInvoiceChoices(invoices);
        } catch (RuntimeException ex) { view.setStatusMessage(message(ex), true); }
    }

    public void onSyncMedicines() {
        if (currentInvoice == null || currentAppointmentId == null) {
            view.setStatusMessage("Load an invoice first.", true);
            return;
        }
        try {
            Result result = billingService.createInvoice(InvoiceRequest.syncMedicines(currentAppointmentId));
            if (!result.isSuccess()) { view.setStatusMessage(result.getMessage(), true); return; }
            showSnapshot((InvoiceSnapshot) result.getData());
            view.setStatusMessage("Dispensed medicine charges are up to date.", false);
        } catch (StorageException | RuntimeException ex) { view.setStatusMessage(message(ex), true); }
    }

    public void onCreateInvoice(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            view.setStatusMessage("Enter a completed appointment id.", true);
            return;
        }
        String id = appointmentId.trim();
        InvoiceRequest request = new InvoiceRequest(id,
                new service.dto.InvoiceItemDraft[0], Money.ZERO);
        try {
            Result result = billingService.createInvoice(request);
            if (!result.isSuccess()) {
                view.setStatusMessage(result.getMessage(), true);
            } else if (!(result.getData() instanceof InvoiceSnapshot)) {
                view.setStatusMessage("Invoice data is incomplete.", true);
            } else {
                InvoiceSnapshot snapshot = (InvoiceSnapshot) result.getData();
                showSnapshot(snapshot);
                view.setStatusMessage("Invoice created: " + snapshot.id(), false);
            }
        } catch (StorageException exception) {
            view.setStatusMessage(message(exception), true);
        } catch (RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    private void showSnapshot(InvoiceSnapshot snapshot) {
        currentInvoice = new Invoice(snapshot.id());
        currentAppointmentId = snapshot.appointmentId();
        view.setInvoiceHeader(snapshot.id(), "Patient " + snapshot.patientId(), snapshot.status().name());
        InvoiceItemView[] invoiceItems = snapshot.items();
        Object[][] rows = new Object[invoiceItems.length][4];
        for (int i = 0; i < invoiceItems.length; i++) {
            rows[i][0] = invoiceItems[i].description();
            rows[i][1] = invoiceItems[i].quantity();
            rows[i][2] = invoiceItems[i].unitPrice().toString();
            rows[i][3] = invoiceItems[i].amount().toString();
        }
        view.setInvoiceItems(rows);
        view.setPaymentSummary(snapshot.subtotal().toString(), snapshot.discount().toString(), snapshot.total().toString(),
                snapshot.paid().toString(), snapshot.remaining().toString());
        Result historyResult = billingService.paymentHistory(snapshot.id());
        showPaymentHistory(snapshot.id(), historyResult);
        loadInvoices();
    }

    private void showPaymentHistory(String invoiceId, Result historyResult) {
        if (currentInvoice == null || !invoiceId.equals(currentInvoice.getId())) return;
        if (!historyResult.isSuccess()) {
            view.setStatusMessage(historyResult.getMessage(), true);
            return;
        }
        StringBuilder history = new StringBuilder();
        List<PaymentView> historyItems = TypedLists.copyOf(historyResult.getData(), PaymentView.class);
        for (PaymentView payment : historyItems) {
            if (history.length() > 0) history.append('\n');
            history.append(payment.recordedAt()).append(" — ").append(payment.amount())
                    .append(" (").append(payment.method()).append(')');
        }
        view.setPaymentHistory(history.toString());
    }

    private static String message(Exception ex) {
        return ex.getMessage() == null ? "Billing operation could not be completed." : ex.getMessage();
    }
}
