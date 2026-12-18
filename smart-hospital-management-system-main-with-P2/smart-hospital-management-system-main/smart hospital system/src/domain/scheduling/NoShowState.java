package domain.scheduling;

import common.ErrorCode;
import common.Result;

/**
 */
public class NoShowState implements AppointmentState {

    @Override
    public String getName() {
        return "NO_SHOW";
    }

    @Override
    public Result<Void> checkIn(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot check in a no-show appointment.");
    }

    @Override
    public Result<Void> start(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot start a no-show appointment.");
    }

    @Override
    public Result<Void> complete(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot complete a no-show appointment.");
    }

    @Override
    public Result<Void> cancel(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot cancel a no-show appointment.");
    }

    @Override
    public Result<Void> markNoShow(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Appointment is already marked as NO_SHOW.");
    }
}
