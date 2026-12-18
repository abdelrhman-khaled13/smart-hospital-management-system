package domain.scheduling;

import common.ErrorCode;
import common.Result;

/**
 */
public class CancelledState implements AppointmentState {

    @Override
    public String getName() {
        return "CANCELLED";
    }

    @Override
    public Result<Void> checkIn(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot check in a cancelled appointment.");
    }

    @Override
    public Result<Void> start(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot start a cancelled appointment.");
    }

    @Override
    public Result<Void> complete(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot complete a cancelled appointment.");
    }

    @Override
    public Result<Void> cancel(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Appointment is already cancelled.");
    }

    @Override
    public Result<Void> markNoShow(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot mark a cancelled appointment as NO_SHOW.");
    }
}
