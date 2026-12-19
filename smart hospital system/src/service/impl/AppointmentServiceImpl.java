package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Result;
import common.StorageException;
import common.ValidationResult;
import data.Store;
import data.UnitOfWork;
import data.Entity;
import domain.people.Doctor;
import domain.people.Patient;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.value.TimeSlot;
import events.EventBus;
import events.types.AppointmentBooked;
import events.types.AppointmentCancelled;
import events.types.AppointmentRescheduled;
import service.AppointmentService;
import service.dto.BookingRequest;
import service.dto.SlotAvailability;
import service.rules.BookingRuleChain;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AppointmentServiceImpl implements AppointmentService {
    private final Store appointments;
    private final Store patients;
    private final Store doctors;
    private final Store departments;
    private final UnitOfWork unitOfWork;
    private final EventBus events;
    private final IdGenerator ids;
    private final BookingRuleChain rules;

    public AppointmentServiceImpl(Store appointments, Store patients, Store doctors, Store departments,
                                  UnitOfWork unitOfWork, EventBus events, IdGenerator ids, BookingRuleChain rules) {
        if (appointments == null || patients == null || doctors == null || unitOfWork == null || events == null || ids == null || rules == null)
            throw new IllegalArgumentException("Appointment service dependencies are required");
        this.appointments = appointments; this.patients = patients; this.doctors = doctors; this.departments = departments;
        this.unitOfWork = unitOfWork; this.events = events; this.ids = ids; this.rules = rules;
    }

    @Override public Result book(BookingRequest request) throws StorageException {
        ValidationResult valid = rules.validate(request);
        if (!valid.isValid()) return Result.fail(ErrorCode.VALIDATION_FAILED, valid.joined());
        Patient patient = findPatient(request.patientId());
        if (patient == null) return Result.fail(ErrorCode.NOT_FOUND, "Booking rejected: patient does not exist.");
        if (!patient.isActive()) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Booking rejected: patient is inactive.");
        Doctor doctor = findDoctor(request.doctorId());
        if (doctor == null) return Result.fail(ErrorCode.NOT_FOUND, "Booking rejected: doctor does not exist.");
        if (!doctor.isActive()) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Booking rejected: doctor is inactive.");
        if (request.departmentId() != null && !request.departmentId().isBlank() && departments != null
                && !departments.exists(request.departmentId())) return Result.fail(ErrorCode.NOT_FOUND, "Selected department does not exist.");
        if (overlaps(request.doctorId(), request.start(), request.end(), null)) return Result.fail(ErrorCode.SLOT_UNAVAILABLE, "That doctor already has an appointment in this time slot.");
        Appointment appointment = new Appointment();
        appointment.setId(ids.next("APT")); appointment.setPatientId(patient.getId()); appointment.setDoctorId(doctor.getId());
        appointment.setDepartmentId(request.departmentId()); appointment.setReason(clean(request.reason()));
        appointment.setSlot(new TimeSlot(request.start().toLocalDate(), request.start().toLocalTime(), request.end().toLocalTime()));
        appointment.setStatus(AppointmentStatus.BOOKED);
        unitOfWork.execute(() -> { appointments.save(appointment); });
        events.publish(new AppointmentBooked(appointment.getId(), patient.getId(), doctor.getId(), request.start()));
        return Result.ok(appointment);
    }

    @Override public Result reschedule(String id, LocalDateTime start) throws StorageException {
        Appointment appointment = findAppointment(id);
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (appointment.getStatus() != AppointmentStatus.BOOKED) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Only booked appointments can be rescheduled.");
        if (start == null) return Result.fail(ErrorCode.VALIDATION_FAILED, "New appointment time is required.");
        LocalDateTime end = start.plusMinutes(appointment.getSlot().getEnd().toSecondOfDay() / 60 - appointment.getSlot().getStart().toSecondOfDay() / 60);
        BookingRequest request = new BookingRequest(appointment.getPatientId(), appointment.getDoctorId(), appointment.getDepartmentId(), start, end, appointment.getReason());
        ValidationResult valid = rules.validate(request);
        if (!valid.isValid()) return Result.fail(ErrorCode.VALIDATION_FAILED, valid.joined());
        if (overlaps(appointment.getDoctorId(), start, end, appointment.getId())) return Result.fail(ErrorCode.SLOT_UNAVAILABLE, "That doctor already has an appointment in this time slot.");
        LocalDateTime oldStart = appointment.getSlot().getDate().atTime(appointment.getSlot().getStart());
        Appointment updated = copy(appointment);
        updated.setSlot(new TimeSlot(start.toLocalDate(), start.toLocalTime(), end.toLocalTime()));
        unitOfWork.execute(() -> { appointments.save(updated); });
        events.publish(new AppointmentRescheduled(id, oldStart, start));
        return Result.ok(updated);
    }

    @Override public Result cancel(String id, String reason) throws StorageException {
        Appointment appointment = findAppointment(id);
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "A completed appointment cannot be cancelled.");
        if (appointment.getStatus() == AppointmentStatus.CANCELLED || appointment.getStatus() == AppointmentStatus.NO_SHOW)
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Appointment is already closed.");
        Appointment updated = copy(appointment);
        updated.setStatus(AppointmentStatus.CANCELLED);
        unitOfWork.execute(() -> { appointments.save(updated); });
        events.publish(new AppointmentCancelled(id, clean(reason)));
        return Result.ok(updated);
    }

    @Override public Result checkIn(String id) throws StorageException { return transition(id, AppointmentStatus.BOOKED, AppointmentStatus.CHECKED_IN, "Appointment is not in the booked state."); }
    @Override public Result start(String id) throws StorageException { return transition(id, AppointmentStatus.CHECKED_IN, AppointmentStatus.IN_PROGRESS, "Patient must be checked in before consultation starts."); }
    @Override public Result complete(String id) throws StorageException { return transition(id, AppointmentStatus.IN_PROGRESS, AppointmentStatus.COMPLETED, "Only an in-progress appointment can be completed."); }

    @Override public Result markNoShow(String id) throws StorageException {
        Appointment a = findAppointment(id);
        if (a == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (a.getStatus() != AppointmentStatus.BOOKED && a.getStatus() != AppointmentStatus.CHECKED_IN)
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "This appointment cannot be marked as a no-show.");
        Appointment updated = copy(a);
        updated.setStatus(AppointmentStatus.NO_SHOW);
        unitOfWork.execute(() -> { appointments.save(updated); });
        return Result.ok(updated);
    }

    @Override public Result getById(String id) { Appointment a = findAppointment(id); return a == null ? Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.") : Result.ok(a); }
    @Override public Result forPatient(String patientId) { return Result.ok(filter(null, patientId, null, null)); }
    @Override public Result forDoctor(String doctorId, LocalDate from, LocalDate to) { return Result.ok(filter(doctorId, null, from, to)); }
    @Override public Result onDate(LocalDate date) { return Result.ok(filter(null, null, date, date)); }

    @Override public Result slots(String doctorId, LocalDate date) {
        if (findDoctor(doctorId) == null || date == null) return Result.fail(ErrorCode.VALIDATION_FAILED, "Choose a valid doctor and date.");
        List<SlotAvailability> result = new ArrayList<>();
        LocalTime start = LocalTime.of(8, 0);
        while (start.plusMinutes(30).compareTo(LocalTime.of(18, 0)) <= 0) {
            LocalDateTime slotStart = date.atTime(start); LocalDateTime slotEnd = slotStart.plusMinutes(30);
            String occupiedBy = findOverlapId(doctorId, slotStart, slotEnd, null);
            result.add(new SlotAvailability(slotStart, slotEnd, occupiedBy));
            start = start.plusMinutes(30);
        }
        return Result.ok(result);
    }

    private Result transition(String id, AppointmentStatus from, AppointmentStatus to, String problem) throws StorageException {
        Appointment a = findAppointment(id);
        if (a == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (a.getStatus() != from) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, problem);
        Appointment updated = copy(a);
        updated.setStatus(to);
        unitOfWork.execute(() -> { appointments.save(updated); });
        return Result.ok(updated);
    }
    private boolean overlaps(String doctorId, LocalDateTime start, LocalDateTime end, String ignoreId) { return findOverlapId(doctorId, start, end, ignoreId) != null; }
    private String findOverlapId(String doctorId, LocalDateTime start, LocalDateTime end, String ignoreId) {
        for (Entity value : appointments.findAll()) {
            Appointment a = (Appointment) value;
            if (a.getId().equals(ignoreId) || !a.getDoctorId().equals(doctorId) || a.getSlot() == null) continue;
            if (a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.NO_SHOW) continue;
            LocalDateTime existingStart = a.getSlot().getDate().atTime(a.getSlot().getStart());
            LocalDateTime existingEnd = a.getSlot().getDate().atTime(a.getSlot().getEnd());
            if (start.isBefore(existingEnd) && end.isAfter(existingStart)) return a.getId();
        }
        return null;
    }
    private List<Appointment> filter(String doctorId, String patientId, LocalDate from, LocalDate to) {
        List<Appointment> found = new ArrayList<>();
        for (Entity value : appointments.findAll()) {
            Appointment a = (Appointment) value;
            if (doctorId != null && !doctorId.equals(a.getDoctorId())) continue;
            if (patientId != null && !patientId.equals(a.getPatientId())) continue;
            if (a.getSlot() == null || a.getSlot().getDate() == null) continue;
            LocalDate date = a.getSlot().getDate();
            if (from != null && date.isBefore(from)) continue;
            if (to != null && date.isAfter(to)) continue;
            found.add(a);
        }
        return found;
    }
    private Patient findPatient(String id) { Optional<Entity> f = patients.findById(id); return f.isPresent() ? (Patient) f.get() : null; }
    private Doctor findDoctor(String id) { Optional<Entity> f = doctors.findById(id); return f.isPresent() ? (Doctor) f.get() : null; }
    private Appointment findAppointment(String id) { if (id == null) return null; Optional<Entity> f = appointments.findById(id); return f.isPresent() ? (Appointment) f.get() : null; }
    private static Appointment copy(Appointment source) {
        Appointment result = new Appointment();
        result.setId(source.getId()); result.setPatientId(source.getPatientId()); result.setDoctorId(source.getDoctorId());
        result.setDepartmentId(source.getDepartmentId()); result.setReason(source.getReason());
        result.setSlot(source.getSlot()); result.setStatus(source.getStatus());
        return result;
    }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
