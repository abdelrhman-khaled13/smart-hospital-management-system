package data.codecs;

import data.Entity;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.value.TimeSlot;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public final class AppointmentCodec implements RowCodec {
    private static final List<String> HEADER = Arrays.asList("id", "patientId", "doctorId", "departmentId", "date", "start", "end", "reason", "status");
    @Override public List<String> header() { return HEADER; }
    @Override public String[] toRow(Entity entity) {
        Appointment a = (Appointment) entity;
        TimeSlot slot = a.getSlot();
        return new String[]{a.getId(), a.getPatientId(), a.getDoctorId(), clean(a.getDepartmentId()),
                slot == null ? "" : RowCodec.write(slot.getDate()), slot == null ? "" : slot.getStart().toString(),
                slot == null ? "" : slot.getEnd().toString(), clean(a.getReason()), RowCodec.writeNamedValue(a.getStatus())};
    }
    @Override public Entity fromRow(String[] row) {
        RowCodec.requireColumns(row, HEADER.size());
        if (row[1].isBlank() || row[2].isBlank()) throw new IllegalArgumentException("Patient and doctor IDs are required.");
        if (row[4].isBlank() || row[5].isBlank() || row[6].isBlank())
            throw new IllegalArgumentException("Appointment date, start and end are required.");
        Appointment a = new Appointment();
        a.setId(RowCodec.text(row, 0)); a.setPatientId(RowCodec.text(row, 1)); a.setDoctorId(RowCodec.text(row, 2));
        a.setDepartmentId(RowCodec.text(row, 3));
        if (!row[4].isBlank()) a.setSlot(new TimeSlot(LocalDate.parse(row[4]), LocalTime.parse(row[5]), LocalTime.parse(row[6])));
        a.setReason(RowCodec.text(row, 7));
        a.setStatus(AppointmentStatus.valueOf(RowCodec.text(row, 8)));
        return a;
    }
    private static String clean(String value) { return value == null ? "" : value; }
}
