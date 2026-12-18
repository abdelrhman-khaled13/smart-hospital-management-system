package service.dto;

import common.Money;
import domain.billing.InvoiceStatus;
import java.time.LocalDateTime;

public record InvoiceSnapshot(String id, String appointmentId, String patientId, InvoiceStatus status,
                              Money subtotal, Money discount, Money total, Money paid,
                              LocalDateTime createdAt, InvoiceItemView[] items) {
    public InvoiceSnapshot {
        items = items == null ? new InvoiceItemView[0] : items.clone();
    }
    @Override public InvoiceItemView[] items() { return items.clone(); }
    public Money remaining() { return total.subtract(paid); }
}
