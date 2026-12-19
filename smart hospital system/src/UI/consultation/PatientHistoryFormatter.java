package UI.consultation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import service.dto.ConsultationRecord;
import service.dto.VitalsInput;

final class PatientHistoryFormatter {
    private PatientHistoryFormatter() {}

    static String format(List<ConsultationRecord> source, String currentAppointmentId) {
        List<ConsultationRecord> records = new ArrayList<>(source);
        records.removeIf(record -> currentAppointmentId != null && currentAppointmentId.equals(record.appointmentId()));
        records.sort(Comparator.comparing(ConsultationRecord::createdAt).reversed());
        StringBuilder text = new StringBuilder();
        for (ConsultationRecord record : records) {
            if (text.length() > 0) text.append("\n\n");
            text.append(record.createdAt().toLocalDate()).append("  ·  ").append(record.appointmentId());
            text.append("\nDiagnosis: ").append(record.diagnosis());
            if (record.symptoms() != null && !record.symptoms().isBlank())
                text.append("\nSymptoms: ").append(record.symptoms());
            if (record.notes() != null && !record.notes().isBlank())
                text.append("\nNotes: ").append(record.notes());
            VitalsInput vitals = record.vitals();
            if (vitals != null) {
                if (vitals.systolic() > 0 && vitals.diastolic() > 0)
                    text.append("\nBlood pressure: ").append(vitals.systolic()).append('/').append(vitals.diastolic());
                if (vitals.heartRateBpm() > 0) text.append("\nHeart rate: ").append(vitals.heartRateBpm()).append(" bpm");
                if (vitals.temperatureCelsius() > 0) text.append("\nTemperature: ").append(vitals.temperatureCelsius()).append(" °C");
                if (vitals.oxygenSaturationPercent() > 0)
                    text.append("\nOxygen: ").append(vitals.oxygenSaturationPercent()).append('%');
            }
        }
        return text.length() == 0 ? "No previous visits recorded." : text.toString();
    }
}
