package service.dto;

import common.Money;

public record MedicationDraft(
        String name,
        String category,
        int initialStock,
        int reorderLevel,
        Money unitPrice) {
}
