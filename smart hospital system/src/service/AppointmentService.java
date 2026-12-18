package service;

import common.Result;

public interface AppointmentService {
    Result complete(String appointmentId);
}
