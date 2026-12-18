package service.dto;

import common.Money;
import domain.billing.PaymentMethod;

public record PaymentRequest(String invoiceId, Money amount, PaymentMethod method) {
}
