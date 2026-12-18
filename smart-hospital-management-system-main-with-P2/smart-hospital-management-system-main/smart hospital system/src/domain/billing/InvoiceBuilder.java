package domain.billing;

import common.ErrorCode;
import common.Money;
import common.Result;
import java.util.ArrayList;
import java.util.List;

/**
 * BUILDER PATTERN (core pattern owned by P2).
 * Builds an invoice step by step.
 * Returns Result instead of throwing exceptions for normal validation.
 */
public class InvoiceBuilder {
    private String invoiceId;
    private String patientId;
    private String appointmentId;
    private List<InvoiceItem> items = new ArrayList<InvoiceItem>();
    private Money discount = Money.zero();

    public InvoiceBuilder invoiceId(String invoiceId) {
        this.invoiceId = invoiceId;
        return this;
    }

    public InvoiceBuilder forPatient(String patientId) {
        this.patientId = patientId;
        return this;
    }

    public InvoiceBuilder forAppointment(String appointmentId) {
        this.appointmentId = appointmentId;
        return this;
    }

    public InvoiceBuilder addItem(String description, double amount) {
        InvoiceItem item = new InvoiceItem(description, new Money(amount));
        this.items.add(item);
        return this;
    }

    public InvoiceBuilder discount(double amount) {
        this.discount = new Money(amount);
        return this;
    }

    public Result<Invoice> build() {
        // 1) validate required data
        if (patientId == null || patientId.trim().isEmpty()) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Patient ID is required for invoice.");
        }

        if (items.isEmpty()) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Invoice must have at least one item.");
        }

        if (discount.isNegative()) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Discount cannot be negative.");
        }

        // 2) calculate items total
        double sum = 0.0;
        for (int i = 0; i < items.size(); i++) {
            InvoiceItem item = items.get(i);
            if (item.getAmount() == null || item.getAmount().isNegative()) {
                return Result.fail(ErrorCode.VALIDATION_ERROR, "Invoice item amount is invalid.");
            }
            sum = sum + item.getAmount().getAmount();
        }

        // 3) calculate final total
        double total = sum - discount.getAmount();
        if (total < 0) {
            return Result.fail(ErrorCode.VALIDATION_ERROR, "Total cannot be negative.");
        }

        // 4) create invoice object
        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setPatientId(patientId);
        invoice.setAppointmentId(appointmentId);

        for (int i = 0; i < items.size(); i++) {
            invoice.addItem(items.get(i));
        }

        invoice.setDiscount(discount);
        invoice.setTotal(new Money(total));
        invoice.setPaidAmount(Money.zero());
        invoice.setStatus(Invoice.InvoiceStatus.UNPAID);

        return Result.ok(invoice);
    }
}
