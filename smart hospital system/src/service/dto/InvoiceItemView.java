package service.dto;

import common.Money;

public record InvoiceItemView(String id, String description, int quantity, Money unitPrice, Money amount) {
}
