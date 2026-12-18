package service.dto;

import common.Money;
import domain.billing.PaymentMethod;
import java.time.LocalDateTime;

public record PaymentView(String id, String invoiceId, Money amount, PaymentMethod method, LocalDateTime recordedAt) {
}
