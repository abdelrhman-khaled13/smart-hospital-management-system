package events.types;

import common.Money;
import events.DomainEvent;
import events.EventCategory;

import java.time.Instant;

public record PaymentRecorded(String invoiceId, String paymentId, Money amount, Instant occurredAt) implements DomainEvent {

    public PaymentRecorded(String invoiceId, String paymentId, Money amount) {
        this(invoiceId, paymentId, amount, Instant.now());
    }

    @Override
    public EventCategory category() {
        return EventCategory.BILLING;
    }

    @Override
    public String describe() {
        return "Payment received";
    }
}
