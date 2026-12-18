package security;

import common.Result;
import common.StorageException;
import service.AppointmentService;
import service.dto.BookingRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class SecuredAppointmentService implements AppointmentService {
    private final AppointmentService target;
    private final AuthorizationGuard guard;

    public SecuredAppointmentService(AppointmentService target, AuthorizationGuard guard) {
        if (target == null || guard == null) {
            throw new IllegalArgumentException("Target and guard are required");
        }
        this.target = target;
        this.guard = guard;
    }

    @Override public Result book(BookingRequest request) throws StorageException {
        guard.require(Permission.APPOINTMENT_BOOK);
        return target.book(request);
    }
    @Override public Result reschedule(String id, LocalDateTime start) throws StorageException {
        guard.require(Permission.APPOINTMENT_RESCHEDULE);
        return target.reschedule(id, start);
    }
    @Override public Result cancel(String id, String reason) throws StorageException {
        guard.require(Permission.APPOINTMENT_CANCEL);
        return target.cancel(id, reason);
    }
    @Override public Result checkIn(String id) throws StorageException {
        guard.require(Permission.CHECK_IN);
        return target.checkIn(id);
    }
    @Override public Result start(String id) throws StorageException {
        guard.require(Permission.QUEUE_CALL_NEXT);
        return target.start(id);
    }
    @Override public Result complete(String id) throws StorageException {
        guard.require(Permission.VISIT_COMPLETE);
        return target.complete(id);
    }
    @Override public Result markNoShow(String id) throws StorageException {
        guard.require(Permission.APPOINTMENT_MARK_NO_SHOW);
        return target.markNoShow(id);
    }
    @Override public Result getById(String id) {
        guard.require(Permission.APPOINTMENT_VIEW);
        return target.getById(id);
    }
    @Override public Result forPatient(String patientId) {
        guard.require(Permission.APPOINTMENT_VIEW);
        return target.forPatient(patientId);
    }
    @Override public Result forDoctor(String doctorId, LocalDate from, LocalDate to) {
        guard.require(Permission.APPOINTMENT_VIEW);
        return target.forDoctor(doctorId, from, to);
    }
    @Override public Result onDate(LocalDate date) {
        guard.require(Permission.APPOINTMENT_VIEW);
        return target.onDate(date);
    }
    @Override public Result slots(String doctorId, LocalDate date) {
        guard.require(Permission.APPOINTMENT_VIEW);
        return target.slots(doctorId, date);
    }
}
