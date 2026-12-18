package domain.scheduling;

import common.ErrorCode;
import common.Result;

/**
 */
public class CheckedInState implements AppointmentState {

    @Override
    public String getName() {
        return "CHECKED_IN";
    }

    @Override
    public Result<Void> checkIn(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Appointment is already checked in.");
    }

    @Override
    public Result<Void> start(Appointment appointment) {
        appointment.setState(new InProgressState());
        return Result.ok(null);
    }

    @Override
    public Result<Void> complete(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot complete before consultation starts.");
    }

    @Override
    public Result<Void> cancel(Appointment appointment) {
        appointment.setState(new CancelledState());
        return Result.ok(null);
    }

    @Override
    public Result<Void> markNoShow(Appointment appointment) {
        appointment.setState(new NoShowState());
        return Result.ok(null);
    }
}
