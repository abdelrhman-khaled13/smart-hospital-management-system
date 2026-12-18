package service;

import common.Result;
import common.StorageException;
import service.dto.CompleteVisitRequest;


public interface VisitCompletionService {


    Result completeVisit(CompleteVisitRequest request) throws StorageException;
}
