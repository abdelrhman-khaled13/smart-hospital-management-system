package service.dto;

import common.Money;

public record InvoiceItemDraft(String description, int quantity, Money unitPrice) {
}
