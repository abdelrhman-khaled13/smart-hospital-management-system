package security;

import common.Result;
import common.StorageException;
import domain.scheduling.Priority;
import service.QueueService;

public final class SecuredQueueService implements QueueService {
    private final QueueService target;
    private final AuthorizationGuard guard;

    public SecuredQueueService(QueueService target, AuthorizationGuard guard) {
        if (target == null || guard == null) {
            throw new IllegalArgumentException("Target and guard are required");
        }
        this.target = target;
        this.guard = guard;
    }

    @Override public Result checkIn(String appointmentId, Priority priority) throws StorageException {
        guard.require(Permission.CHECK_IN);
        return target.checkIn(appointmentId, priority);
    }
    @Override public Result currentQueue() {
        guard.require(Permission.QUEUE_VIEW);
        return target.currentQueue();
    }
    @Override public Result currentQueueFor(String doctorId) {
        guard.require(Permission.QUEUE_VIEW);
        return target.currentQueueFor(doctorId);
    }
    @Override public Result callNext(String doctorId) throws StorageException {
        guard.require(Permission.QUEUE_CALL_NEXT);
        return target.callNext(doctorId);
    }
    @Override public Result startConsultation(String entryId) throws StorageException {
        guard.require(Permission.CONSULTATION_RECORD);
        return target.startConsultation(entryId);
    }
    @Override public Result startConsultationForAppointment(String appointmentId) throws StorageException {
        guard.require(Permission.CONSULTATION_RECORD);
        return target.startConsultationForAppointment(appointmentId);
    }
    @Override public Result markNoResponse(String entryId) throws StorageException {
        guard.require(Permission.QUEUE_MANAGE);
        return target.markNoResponse(entryId);
    }
    @Override public Result changePriority(String entryId, Priority priority) throws StorageException {
        guard.require(Permission.QUEUE_MANAGE);
        return target.changePriority(entryId, priority);
    }
    @Override public Result closeToken(String appointmentId) throws StorageException {
        guard.require(Permission.VISIT_COMPLETE);
        return target.closeToken(appointmentId);
    }
    @Override public Result stats() {
        guard.require(Permission.QUEUE_VIEW);
        return target.stats();
    }
}
