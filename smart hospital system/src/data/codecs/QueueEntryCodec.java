package data.codecs;

import data.Entity;
import domain.scheduling.Priority;
import domain.scheduling.QueueEntry;
import java.util.Arrays;
import java.util.List;

public final class QueueEntryCodec implements RowCodec {
    private static final List<String> HEADER = Arrays.asList("id", "appointmentId", "patientId", "doctorId", "token", "priority", "status", "checkedInAt");
    @Override public List<String> header() { return HEADER; }
    @Override public String[] toRow(Entity entity) {
        QueueEntry q = (QueueEntry) entity;
        return new String[]{q.getId(), q.getAppointmentId(), q.getPatientId(), q.getDoctorId(),
                Integer.toString(q.getTokenNumber()), RowCodec.writeNamedValue(q.getPriority()), q.getStatus(), RowCodec.write(q.getCheckedInAt())};
    }
    @Override public Entity fromRow(String[] row) {
        RowCodec.requireColumns(row, HEADER.size());
        QueueEntry q = new QueueEntry();
        q.setId(RowCodec.text(row, 0)); q.setAppointmentId(RowCodec.text(row, 1)); q.setPatientId(RowCodec.text(row, 2));
        q.setDoctorId(RowCodec.text(row, 3)); q.setTokenNumber(RowCodec.integer(row, 4));
        q.setPriority(Priority.valueOf(RowCodec.text(row, 5))); q.setStatus(RowCodec.text(row, 6));
        q.setCheckedInAt(RowCodec.dateTime(row, 7));
        return q;
    }
}
