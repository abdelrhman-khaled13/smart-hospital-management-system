package service;

import common.Result;
import common.StorageException;
import service.dto.BookingRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;


public interface AppointmentService {


    Result book(BookingRequest request) throws StorageException;


    Result reschedule(String appointmentId, LocalDateTime newStart) throws StorageException;


    Result cancel(String appointmentId, String reason) throws StorageException;


    Result checkIn(String appointmentId) throws StorageException;

    Result start(String appointmentId) throws StorageException;

    Result complete(String appointmentId) throws StorageException;

    Result markNoShow(String appointmentId) throws StorageException;

    Result getById(String appointmentId);

    Result forPatient(String patientId);


    Result forDoctor(String doctorId, LocalDate from, LocalDate to);

    Result onDate(LocalDate date);


    Result slots(String doctorId, LocalDate date);

    default Result book(domain.scheduling.Appointment appointment) throws StorageException {
        if (appointment == null || appointment.getSlot() == null) {
            return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Appointment and time slot are required.");
        }
        return book(new BookingRequest(appointment.getPatientId(), appointment.getDoctorId(),
                appointment.getDepartmentId(), appointment.getSlot().getDate().atTime(appointment.getSlot().getStart()),
                appointment.getSlot().getDate().atTime(appointment.getSlot().getEnd()), appointment.getReason()));
    }

    default Result getAll() {
        // The appointment list includes bookings on every date.
        return onDate(null);
    }
}
