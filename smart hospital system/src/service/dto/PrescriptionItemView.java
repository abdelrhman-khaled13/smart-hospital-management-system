package service.dto;

public record PrescriptionItemView(String id, String medicationId, String medicationName,
        String dosage, String frequency, int durationDays, int quantity, String instructions, int dispensed) {
    public int remaining() { return Math.max(0, quantity - dispensed); }
    public boolean isLegacy() { return "FREE_TEXT".equalsIgnoreCase(medicationId); }
}
