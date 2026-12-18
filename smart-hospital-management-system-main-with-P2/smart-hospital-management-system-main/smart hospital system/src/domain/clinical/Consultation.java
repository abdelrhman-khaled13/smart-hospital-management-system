package domain.clinical;

import data.Entity;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Consultation implements Entity {
    private String id;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private LocalDateTime dateTime;
    private String symptoms;
    private String diagnosis;
    private String notes;
    private VitalsSigns vitals;
    private List<TestRequest> testRequests = new ArrayList<TestRequest>();

    public Consultation() {
        this.dateTime = LocalDateTime.now();
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public VitalsSigns getVitals() { return vitals; }
    public void setVitals(VitalsSigns vitals) { this.vitals = vitals; }

    public List<TestRequest> getTestRequests() { return testRequests; }
    public void addTestRequest(TestRequest request) { this.testRequests.add(request); }
}
