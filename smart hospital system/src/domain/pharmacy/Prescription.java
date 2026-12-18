package domain.pharmacy;

public class Prescription {
    private String appointmentId;
    private String prescriptionText;

    public Prescription() {
    }

    public Prescription(String appointmentId, String prescriptionText) {
        this.appointmentId = appointmentId;
        this.prescriptionText = prescriptionText;
    }

    public String getAppointmentId() { return appointmentId; }
    public String getPrescriptionText() { return prescriptionText; }
}
