package service;

import common.Result;
import common.StorageException;
import domain.scheduling.Priority;


public interface QueueService {

    Result checkIn(String appointmentId, Priority priority) throws StorageException;

    Result currentQueue();

    Result currentQueueFor(String doctorId);


    Result callNext(String doctorId) throws StorageException;

    Result startConsultation(String queueEntryId) throws StorageException;

    default Result startConsultationForAppointment(String appointmentId) throws StorageException {
        return Result.fail(common.ErrorCode.NOT_FOUND, "Queue token was not found for this appointment.");
    }


    Result markNoResponse(String queueEntryId) throws StorageException;

    Result changePriority(String queueEntryId, Priority priority) throws StorageException;

    Result closeToken(String appointmentId) throws StorageException;

    Result stats();

    default Result checkInPatient(String appointmentId) throws StorageException {
        return checkIn(appointmentId, Priority.NORMAL);
    }

    default Result getWaitingQueue() {
        Result result = currentQueue();
        if (result.isFailure()) return result;
        java.util.List<domain.scheduling.QueueEntry> waiting = new java.util.ArrayList<>();
        for (domain.scheduling.QueueEntry entry : common.TypedLists.copyOf(result.getData(), domain.scheduling.QueueEntry.class)) {
            if ("WAITING".equals(entry.getStatus())) waiting.add(entry);
        }
        return Result.ok(waiting);
    }
}
