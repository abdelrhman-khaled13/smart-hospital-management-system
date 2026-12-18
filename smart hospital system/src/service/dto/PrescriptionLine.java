package service.dto;

public record PrescriptionLine(
        String medicationId,
        String dosage,
        String frequency,
        int durationDays,
        int quantity,
        String instructions) {
}
