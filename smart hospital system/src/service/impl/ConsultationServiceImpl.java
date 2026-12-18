package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Result;
import common.StorageException;
import data.Store;
import data.UnitOfWork;
import data.Entity;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import service.ConsultationService;
import service.dto.ConsultationDraft;
import service.dto.ConsultationRecord;
import service.dto.TestRequestDraft;
import service.dto.VitalsInput;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ConsultationServiceImpl implements ConsultationService {
    public static final FlatRowCodec CONSULTATION_CODEC = new FlatRowCodec("id", "appointmentId", "symptoms",
            "systolic", "diastolic", "heartRate", "temperature", "oxygen", "diagnosis", "notes", "createdAt");
    public static final FlatRowCodec TEST_CODEC = new FlatRowCodec("id", "consultationId", "testName", "notes", "status", "createdAt");

    private final Store consultations;
    private final Store tests;
    private final Store appointments;
    private final UnitOfWork unitOfWork;
    private final IdGenerator ids;

    public ConsultationServiceImpl(Store consultations, Store tests, Store appointments, UnitOfWork unitOfWork, IdGenerator ids) {
        if (consultations == null || tests == null || appointments == null || unitOfWork == null || ids == null)
            throw new IllegalArgumentException("Consultation service dependencies are required.");
        this.consultations = consultations; this.tests = tests; this.appointments = appointments;
        this.unitOfWork = unitOfWork; this.ids = ids;
    }

    @Override public Result save(ConsultationDraft draft) throws StorageException {
        String invalid = validate(draft);
        if (invalid != null) return Result.fail(ErrorCode.VALIDATION_FAILED, invalid);
        Appointment appointment = findAppointment(draft.appointmentId());
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS)
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "A consultation can be recorded only for an in-progress appointment.");
        if (findRowByAppointment(draft.appointmentId()) != null)
            return Result.fail(ErrorCode.DUPLICATE_ENTRY, "A consultation is already recorded for this appointment.");

        VitalsInput vitals = draft.vitals();
        int systolic = vitals == null ? 0 : vitals.systolic();
        int diastolic = vitals == null ? 0 : vitals.diastolic();
        int heartRate = vitals == null ? 0 : vitals.heartRateBpm();
        double temperature = vitals == null ? 0 : vitals.temperatureCelsius();
        int oxygen = vitals == null ? 0 : vitals.oxygenSaturationPercent();
        StoredRow row = new StoredRow(ids.next("CON"), appointment.getId(), clean(draft.symptoms()),
                String.valueOf(systolic), String.valueOf(diastolic), String.valueOf(heartRate),
                String.valueOf(temperature), String.valueOf(oxygen), clean(draft.diagnosis()), clean(draft.notes()),
                LocalDateTime.now().toString());
        unitOfWork.execute(() -> consultations.save(row));
        return Result.ok(toRecord(row));
    }

    @Override public Result requestTest(String consultationId, TestRequestDraft draft) throws StorageException {
        StoredRow consultation = findRow(consultationId);
        if (consultation == null) return Result.fail(ErrorCode.NOT_FOUND, "Consultation was not found.");
        if (draft == null || clean(draft.testName()).isEmpty())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Test name is required.");
        StoredRow row = new StoredRow(ids.next("TST"), consultation.getId(), clean(draft.testName()),
                clean(draft.notes()), "REQUESTED", LocalDateTime.now().toString());
        unitOfWork.execute(() -> tests.save(row));
        return Result.ok(row);
    }

    @Override public Result getById(String consultationId) {
        StoredRow row = findRow(consultationId);
        return row == null ? Result.fail(ErrorCode.NOT_FOUND, "Consultation was not found.") : Result.ok(toRecord(row));
    }

    @Override public Result findByAppointment(String appointmentId) {
        StoredRow row = findRowByAppointment(appointmentId);
        return row == null ? Result.fail(ErrorCode.NOT_FOUND, "No consultation is recorded for this appointment.") : Result.ok(toRecord(row));
    }

    @Override public Result historyFor(String patientId) {
        if (patientId == null || patientId.isBlank()) return Result.fail(ErrorCode.VALIDATION_FAILED, "Patient id is required.");
        List<ConsultationRecord> result = new ArrayList<>();
        for (Entity value : consultations.findAll()) {
            StoredRow row = (StoredRow) value;
            Appointment appointment = findAppointment(row.get(1));
            if (appointment != null && patientId.equals(appointment.getPatientId())) result.add(toRecord(row));
        }
        return Result.ok(result);
    }

    @Override public Result testsFor(String consultationId) {
        StoredRow consultation = findRow(consultationId);
        if (consultation == null) return Result.fail(ErrorCode.NOT_FOUND, "Consultation was not found.");
        List<StoredRow> result = new ArrayList<>();
        for (Entity value : tests.findAll()) {
            StoredRow row = (StoredRow) value;
            if (consultation.getId().equals(row.get(1))) result.add(row);
        }
        return Result.ok(result);
    }

    private String validate(ConsultationDraft draft) {
        if (draft == null) return "Consultation details are required.";
        if (clean(draft.appointmentId()).isEmpty()) return "Appointment id is required.";
        if (clean(draft.diagnosis()).isEmpty()) return "Diagnosis is required.";
        VitalsInput v = draft.vitals();
        if (v == null) return null;
        if ((v.systolic() == 0) != (v.diastolic() == 0)) return "Enter both blood pressure values, or leave both blank.";
        if (v.systolic() < 0 || v.systolic() > 300 || v.diastolic() < 0 || v.diastolic() > 200)
            return "Blood pressure values must be between 0 and 300/200.";
        if (v.heartRateBpm() < 0 || v.heartRateBpm() > 300) return "Heart rate must be between 0 and 300 bpm.";
        if (!Double.isFinite(v.temperatureCelsius()) || v.temperatureCelsius() < 0 || v.temperatureCelsius() > 50)
            return "Temperature must be a valid value between 0 and 50 °C.";
        if (v.oxygenSaturationPercent() < 0 || v.oxygenSaturationPercent() > 100)
            return "Oxygen saturation must be between 0 and 100 percent.";
        return null;
    }

    private StoredRow findRow(String id) {
        if (id == null || id.isBlank()) return null;
        Optional<Entity> value = consultations.findById(id.trim());
        if (value.isPresent()) return (StoredRow) value.get();
        return findRowByAppointment(id.trim());
    }
    private StoredRow findRowByAppointment(String appointmentId) {
        for (Entity value : consultations.findAll()) {
            StoredRow row = (StoredRow) value;
            if (appointmentId != null && appointmentId.equals(row.get(1))) return row;
        }
        return null;
    }
    private Appointment findAppointment(String id) {
        Optional<Entity> value = appointments.findById(id);
        return value.isPresent() ? (Appointment) value.get() : null;
    }
    private static ConsultationRecord toRecord(StoredRow row) {
        VitalsInput vitals = new VitalsInput(Integer.parseInt(row.get(3)), Integer.parseInt(row.get(4)),
                Integer.parseInt(row.get(5)), Double.parseDouble(row.get(6)), Integer.parseInt(row.get(7)));
        return new ConsultationRecord(row.getId(), row.get(1), row.get(2), vitals, row.get(8), row.get(9),
                LocalDateTime.parse(row.get(10)));
    }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
