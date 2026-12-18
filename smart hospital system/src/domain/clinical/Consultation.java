package domain.clinical;

public class Consultation {
    private String appointmentId;
    private String bloodPressure;
    private String heartRate;
    private String temperature;
    private String oxygen;
    private String diagnosis;
    private String notes;

    public Consultation() {
    }

    public Consultation(
            String appointmentId,
            String bloodPressure,
            String heartRate,
            String temperature,
            String oxygen,
            String diagnosis,
            String notes) {
        this.appointmentId = appointmentId;
        this.bloodPressure = bloodPressure;
        this.heartRate = heartRate;
        this.temperature = temperature;
        this.oxygen = oxygen;
        this.diagnosis = diagnosis;
        this.notes = notes;
    }

    public String getAppointmentId() { return appointmentId; }
    public String getBloodPressure() { return bloodPressure; }
    public String getHeartRate() { return heartRate; }
    public String getTemperature() { return temperature; }
    public String getOxygen() { return oxygen; }
    public String getDiagnosis() { return diagnosis; }
    public String getNotes() { return notes; }
}
