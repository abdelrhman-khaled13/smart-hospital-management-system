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


    Result markNoResponse(String queueEntryId) throws StorageException;

    Result changePriority(String queueEntryId, Priority priority) throws StorageException;

    Result closeToken(String appointmentId) throws StorageException;

    Result stats();
}
