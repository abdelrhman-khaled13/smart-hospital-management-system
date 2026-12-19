package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Result;
import common.StorageException;
import data.Store;
import data.UnitOfWork;
import data.Entity;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.scheduling.Priority;
import domain.scheduling.QueueEntry;
import events.EventBus;
import events.types.PatientCheckedIn;
import events.types.QueueChanged;
import service.AppointmentService;
import service.QueueService;
import service.dto.QueueStats;
import service.rules.QueuePolicy;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class QueueServiceImpl implements QueueService {
    private final Store queue;
    private final Store appointments;
    private final AppointmentService appointmentService;
    private final UnitOfWork unitOfWork;
    private final EventBus events;
    private final IdGenerator ids;
    private final QueuePolicy policy;

    public QueueServiceImpl(Store queue, Store appointments, AppointmentService appointmentService,
                            UnitOfWork unitOfWork, EventBus events, IdGenerator ids, QueuePolicy policy) {
        if (queue == null || appointments == null || appointmentService == null || unitOfWork == null || events == null || ids == null || policy == null)
            throw new IllegalArgumentException("Queue service dependencies are required");
        this.queue = queue; this.appointments = appointments; this.appointmentService = appointmentService;
        this.unitOfWork = unitOfWork; this.events = events; this.ids = ids; this.policy = policy;
    }

    @Override public Result checkIn(String appointmentId, Priority priority) throws StorageException {
        Appointment appointment = findAppointment(appointmentId);
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (appointment.getStatus() != AppointmentStatus.BOOKED) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Only booked appointments can check in.");
        if (findForAppointment(appointmentId) != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "Appointment is already in the queue.");
        QueueEntry entry = new QueueEntry();
        entry.setId(ids.next("Q")); entry.setAppointmentId(appointment.getId()); entry.setPatientId(appointment.getPatientId());
        entry.setDoctorId(appointment.getDoctorId()); entry.setPriority(priority == null ? Priority.NORMAL : priority);
        entry.setTokenNumber(allocateNextToken()); entry.setStatus("WAITING"); entry.setCheckedInAt(LocalDateTime.now());
        events.beginBatch();
        try {
            unitOfWork.execute(() -> {
                try {
                    Result checked = appointmentService.checkIn(appointmentId);
                    if (checked.isFailure()) throw new IllegalStateException(checked.getMessage());
                    queue.save(entry);
                } catch (StorageException ex) {
                    throw new IllegalStateException(ex);
                }
            });
            events.publish(new PatientCheckedIn(appointment.getId(), appointment.getPatientId(), Integer.toString(entry.getTokenNumber())));
            events.publish(new QueueChanged(appointment.getDoctorId()));
            events.commitBatch();
            return Result.ok(entry);
        } catch (IllegalStateException ex) {
            events.discardBatch();
            if (ex.getCause() instanceof StorageException) throw (StorageException) ex.getCause();
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, ex.getMessage());
        } catch (StorageException ex) {
            events.discardBatch();
            throw ex;
        }
    }

    @Override public Result currentQueue() { return Result.ok(activeQueue(null)); }
    @Override public Result currentQueueFor(String doctorId) { return Result.ok(activeQueue(doctorId)); }

    @Override public Result callNext(String doctorId) throws StorageException {
        QueueEntry[] waiting = ordered(doctorId, "WAITING");
        if (waiting.length == 0) return Result.fail(ErrorCode.NOT_FOUND, "No patients are waiting for this doctor.");
        QueueEntry selected = copy(waiting[0]); selected.setStatus("CALLED");
        unitOfWork.execute(() -> { queue.save(selected); });
        events.publish(new QueueChanged(doctorId));
        return Result.ok(selected);
    }

    @Override public Result startConsultation(String entryId) throws StorageException {
        QueueEntry entry = findEntry(entryId);
        if (entry == null) return Result.fail(ErrorCode.NOT_FOUND, "Queue token was not found.");
        if (!"CALLED".equals(entry.getStatus())) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Call the patient before starting consultation.");
        events.beginBatch();
        try {
            unitOfWork.execute(() -> {
                try {
                    Result started = appointmentService.start(entry.getAppointmentId());
                    if (started.isFailure()) throw new IllegalStateException(started.getMessage());
                    entry.setStatus("IN_CONSULTATION");
                    queue.save(entry);
                } catch (StorageException ex) {
                    throw new IllegalStateException(ex);
                }
            });
            events.publish(new QueueChanged(entry.getDoctorId()));
            events.commitBatch();
            return Result.ok(entry);
        } catch (IllegalStateException ex) {
            events.discardBatch();
            if (ex.getCause() instanceof StorageException) throw (StorageException) ex.getCause();
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, ex.getMessage());
        } catch (StorageException ex) {
            events.discardBatch();
            throw ex;
        }
    }

    @Override public Result startConsultationForAppointment(String appointmentId) throws StorageException {
        QueueEntry entry = findForAppointment(appointmentId);
        if (entry == null) return Result.fail(ErrorCode.NOT_FOUND, "Queue token was not found for this appointment.");
        return startConsultation(entry.getId());
    }

    @Override public Result markNoResponse(String entryId) throws StorageException {
        QueueEntry entry = findEntry(entryId);
        if (entry == null) return Result.fail(ErrorCode.NOT_FOUND, "Queue token was not found.");
        if (!"CALLED".equals(entry.getStatus())) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Only a called token can be marked as no response.");
        QueueEntry updated = copy(entry); updated.setStatus("NO_RESPONSE");
        unitOfWork.execute(() -> { queue.save(updated); });
        events.publish(new QueueChanged(updated.getDoctorId())); return Result.ok(updated);
    }

    @Override public Result changePriority(String entryId, Priority priority) throws StorageException {
        QueueEntry entry = findEntry(entryId);
        if (entry == null) return Result.fail(ErrorCode.NOT_FOUND, "Queue token was not found.");
        if (!"WAITING".equals(entry.getStatus())) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Priority can only change while a patient is waiting.");
        if (priority == null) return Result.fail(ErrorCode.VALIDATION_FAILED, "Choose a valid priority.");
        QueueEntry updated = copy(entry); updated.setPriority(priority);
        unitOfWork.execute(() -> { queue.save(updated); });
        events.publish(new QueueChanged(updated.getDoctorId())); return Result.ok(updated);
    }

    @Override public Result closeToken(String appointmentId) throws StorageException {
        QueueEntry entry = findForAppointment(appointmentId);
        if (entry == null) return Result.fail(ErrorCode.NOT_FOUND, "Queue token was not found.");
        if ("COMPLETED".equals(entry.getStatus())) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Queue token is already closed.");
        QueueEntry updated = copy(entry); updated.setStatus("COMPLETED");
        unitOfWork.execute(() -> { queue.save(updated); });
        events.publish(new QueueChanged(updated.getDoctorId())); return Result.ok(updated);
    }

    @Override public Result stats() {
        int waiting = 0, called = 0, active = 0; long waitMinutes = 0; int seen = 0;
        for (Object value : queue.findAll()) {
            QueueEntry entry = (QueueEntry) value;
            if ("WAITING".equals(entry.getStatus())) waiting++;
            if ("CALLED".equals(entry.getStatus())) called++;
            if ("IN_CONSULTATION".equals(entry.getStatus())) active++;
            if ("COMPLETED".equals(entry.getStatus()) && entry.getCheckedInAt() != null) {
                waitMinutes += Math.max(0, Duration.between(entry.getCheckedInAt(), LocalDateTime.now()).toMinutes()); seen++;
            }
        }
        return Result.ok(new QueueStats(waiting, called, active, seen == 0 ? 0 : (double) waitMinutes / seen));
    }

    private QueueEntry[] activeQueue(String doctorId) {
        List<QueueEntry> entries = new ArrayList<>();
        for (String status : new String[]{"WAITING", "CALLED", "IN_CONSULTATION"}) {
            for (QueueEntry entry : ordered(doctorId, status)) entries.add(entry);
        }
        return entries.toArray(new QueueEntry[0]);
    }

    private int allocateNextToken() {
        int max = 0;
        for (Entity value : queue.findAll()) {
            max = Math.max(max, ((QueueEntry) value).getTokenNumber());
        }
        return Math.addExact(max, 1);
    }

    private QueueEntry[] ordered(String doctorId, String status) {
        List<QueueEntry> found = new ArrayList<>();
        for (Entity value : queue.findAll()) {
            QueueEntry entry = (QueueEntry) value;
            if (status != null && !status.equals(entry.getStatus())) continue;
            if (doctorId != null && !doctorId.isBlank() && !doctorId.equals(entry.getDoctorId())) continue;
            found.add(entry);
        }
        return policy.order(found.toArray(new QueueEntry[0]));
    }
    private QueueEntry findEntry(String id) { if (id == null) return null; Optional<Entity> f = queue.findById(id); return f.isPresent() ? (QueueEntry) f.get() : null; }
    private QueueEntry findForAppointment(String appointmentId) {
        if (appointmentId == null) return null;
        for (Entity value : queue.findAll()) { QueueEntry entry = (QueueEntry) value; if (appointmentId.equals(entry.getAppointmentId())) return entry; }
        return null;
    }
    private static QueueEntry copy(QueueEntry source) {
        QueueEntry copy = new QueueEntry();
        copy.setId(source.getId()); copy.setAppointmentId(source.getAppointmentId()); copy.setPatientId(source.getPatientId());
        copy.setDoctorId(source.getDoctorId()); copy.setTokenNumber(source.getTokenNumber()); copy.setPriority(source.getPriority());
        copy.setStatus(source.getStatus()); copy.setCheckedInAt(source.getCheckedInAt());
        return copy;
    }
    private Appointment findAppointment(String id) { if (id == null) return null; Optional<Entity> f = appointments.findById(id); return f.isPresent() ? (Appointment) f.get() : null; }
}
