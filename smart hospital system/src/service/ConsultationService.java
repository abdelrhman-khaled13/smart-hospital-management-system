package service;

import common.Result;
import domain.clinical.Consultation;

public interface ConsultationService {
    Result save(Consultation consultation);
}
