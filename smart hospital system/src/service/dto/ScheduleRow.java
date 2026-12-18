package service.dto;

import java.time.LocalTime;

public record ScheduleRow(LocalTime time, String doctorName, String patientName, String departmentName, String status) {
}
