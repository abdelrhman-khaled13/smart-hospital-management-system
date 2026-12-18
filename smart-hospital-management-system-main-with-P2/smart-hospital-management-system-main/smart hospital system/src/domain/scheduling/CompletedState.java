package domain.scheduling;

import common.ErrorCode;
import common.Result;

/**
 */
public class CompletedState implements AppointmentState {

    @Override
    public String getName() {
        return "COMPLETED";
    }

    @Override
    public Result<Void> checkIn(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot check in a completed appointment.");
    }

    @Override
    public Result<Void> start(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot start a completed appointment.");
    }

    @Override
    public Result<Void> complete(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Appointment is already completed.");
    }

    @Override
    public Result<Void> cancel(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot cancel a completed appointment.");
    }

    @Override
    public Result<Void> markNoShow(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot mark a completed appointment as NO_SHOW.");
    }
}
