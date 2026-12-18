package domain.scheduling;

import common.ErrorCode;
import common.Result;

/**
 * BOOKED state.
 * Allowed: check-in, cancel, mark no-show.
 */
public class BookedState implements AppointmentState {

    @Override
    public String getName() {
        return "BOOKED";
    }

    @Override
    public Result<Void> checkIn(Appointment appointment) {
        appointment.setState(new CheckedInState());
        return Result.ok(null);
    }

    @Override
    public Result<Void> start(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot start a booked appointment before check-in.");
    }

    @Override
    public Result<Void> complete(Appointment appointment) {
        return Result.fail(ErrorCode.INVALID_STATE, "Cannot complete a booked appointment.");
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
