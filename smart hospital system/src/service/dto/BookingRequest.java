package service.dto;

import java.time.LocalDateTime;

public final class BookingRequest {
    private final String patientId;
    private final String doctorId;
    private final String departmentId;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final String reason;

    public BookingRequest(String patientId, String doctorId, String departmentId, LocalDateTime start, String reason) {
        this(patientId, doctorId, departmentId, start, start == null ? null : start.plusMinutes(30), reason);
    }

    public BookingRequest(String patientId, String doctorId, String departmentId, LocalDateTime start, LocalDateTime end, String reason) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.departmentId = departmentId;
        this.start = start;
        this.end = end;
        this.reason = reason;
    }

    public String patientId() { return patientId; }
    public String doctorId() { return doctorId; }
    public String departmentId() { return departmentId; }
    public LocalDateTime start() { return start; }
    public LocalDateTime end() { return end; }
    public String reason() { return reason; }
}
