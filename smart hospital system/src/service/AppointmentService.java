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
}
