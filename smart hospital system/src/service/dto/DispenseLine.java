package service.dto;

public record DispenseLine(String prescriptionItemId, int quantity, PrescriptionLine legacyReplacement) {
    public DispenseLine(String prescriptionItemId, int quantity) { this(prescriptionItemId, quantity, null); }
}
