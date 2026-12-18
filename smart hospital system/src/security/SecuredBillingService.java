package security;

import common.Money;
import common.Result;
import common.StorageException;
import domain.billing.Payment;
import domain.billing.PaymentMethod;
import service.BillingService;
import service.dto.InvoiceItemDraft;
import service.dto.InvoiceQuery;
import service.dto.InvoiceRequest;
import service.dto.PaymentRequest;

public final class SecuredBillingService implements BillingService {
    private final BillingService target;
    private final AuthorizationGuard guard;

    public SecuredBillingService(BillingService target, AuthorizationGuard guard) {
        if (target == null || guard == null) throw new IllegalArgumentException("Target and guard are required");
        this.target = target;
        this.guard = guard;
    }

    @Override public Result createInvoice(InvoiceRequest request) throws StorageException {
        guard.require(Permission.INVOICE_CREATE); return target.createInvoice(request);
    }
    @Override public Result addItem(String id, InvoiceItemDraft item) throws StorageException {
        guard.require(Permission.INVOICE_CREATE); return target.addItem(id, item);
    }
    @Override public Result applyDiscount(String id, Money discount) throws StorageException {
        guard.require(Permission.INVOICE_CREATE); return target.applyDiscount(id, discount);
    }
    @Override public Result recordPayment(PaymentRequest request) throws StorageException {
        guard.require(Permission.PAYMENT_RECORD); return target.recordPayment(request);
    }
    @Override public Result recordPayment(Payment payment) {
        guard.require(Permission.PAYMENT_RECORD);
        if (payment == null) return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Payment is required.");
        PaymentRequest request = new PaymentRequest(payment.getInvoiceId(),
                Money.of(java.math.BigDecimal.valueOf(payment.getAmount())), PaymentMethod.CASH);
        try {
            return target.recordPayment(request);
        } catch (StorageException ex) {
            return Result.fail(common.ErrorCode.STORAGE_ERROR, ex.getMessage());
        }
    }
    @Override public Result getInvoice(String id) {
        guard.require(Permission.INVOICE_VIEW); return target.getInvoice(id);
    }
    @Override public Result invoicesForPatient(String patientId) {
        guard.require(Permission.INVOICE_VIEW); return target.invoicesForPatient(patientId);
    }
    @Override public Result search(InvoiceQuery query) {
        guard.require(Permission.INVOICE_VIEW); return target.search(query);
    }
    @Override public Result paymentHistory(String invoiceId) {
        guard.require(Permission.INVOICE_VIEW); return target.paymentHistory(invoiceId);
    }
    @Override public Result outstandingBalance(String patientId) {
        guard.require(Permission.INVOICE_VIEW); return target.outstandingBalance(patientId);
    }
}
