package domain.pharmacy;

public class Prescription {
    public record Item(String medicationId, String dosage, String frequency,
                       int durationDays, int quantity, String instructions) {}

    private String appointmentId;
    private String prescriptionText;
    private Item[] items = new Item[0];

    public Prescription() {}

    public Prescription(String appointmentId, String prescriptionText) {
        this.appointmentId = appointmentId;
        this.prescriptionText = prescriptionText;
    }

    public Prescription(String appointmentId, Item[] items) {
        this.appointmentId = appointmentId;
        this.items = items == null ? new Item[0] : items.clone();
    }

    public String getAppointmentId() { return appointmentId; }
    public String getPrescriptionText() { return prescriptionText; }
    public Item[] getItems() { return items.clone(); }
}
