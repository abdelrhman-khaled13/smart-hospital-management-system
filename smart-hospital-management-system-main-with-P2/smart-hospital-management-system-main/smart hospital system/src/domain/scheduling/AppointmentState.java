package domain.scheduling;

import common.Result;

/**
 * STATE PATTERN (core pattern owned by P2).
 * Each state decides which action is allowed.
 */
public interface AppointmentState {
    String getName();
    Result<Void> checkIn(Appointment appointment);
    Result<Void> start(Appointment appointment);
    Result<Void> complete(Appointment appointment);
    Result<Void> cancel(Appointment appointment);
    Result<Void> markNoShow(Appointment appointment);
}
