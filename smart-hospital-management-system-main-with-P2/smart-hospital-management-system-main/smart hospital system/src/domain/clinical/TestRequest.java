package domain.clinical;

import data.Entity;

public class TestRequest implements Entity {
    private String id;
    private String consultationId;
    private String testName;
    private String status; // REQUESTED / DONE / CANCELLED (simple string for beginner)

    public TestRequest() { this.status = "REQUESTED"; }

    public TestRequest(String id, String consultationId, String testName) {
        this.id = id;
        this.consultationId = consultationId;
        this.testName = testName;
        this.status = "REQUESTED";
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getConsultationId() { return consultationId; }
    public void setConsultationId(String consultationId) { this.consultationId = consultationId; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
