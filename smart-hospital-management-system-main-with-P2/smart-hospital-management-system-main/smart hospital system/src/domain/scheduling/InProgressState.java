package domain.scheduling;

import common.ErrorCode;
import common.Result;

/**
 */
public class InProgressState implements AppointmentState {

    @Override
    public String getName() {
        return "IN_PROGRESS";
    }

    @Override
    public Result<Void> checkIn(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Appointment is already in progress.");
    }

    @Override
    public Result<Void> start(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Appointment is already started.");
    }

    @Override
    public Result<Void> complete(Appointment appointment) {
        appointment.setState(new CompletedState());
        return Result.ok(null);
    }

    @Override
    public Result<Void> cancel(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot cancel an appointment in progress.");
    }

    @Override
    public Result<Void> markNoShow(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot mark in-progress appointment as NO_SHOW.");
    }
}
