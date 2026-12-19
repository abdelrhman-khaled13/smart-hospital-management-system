package service.impl;

import common.Money;
import common.Result;
import data.Store;
import data.Entity;
import domain.people.Doctor;
import domain.people.Patient;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.scheduling.Department;
import domain.scheduling.QueueEntry;
import events.ActivityLog;
import service.DashboardService;
import service.dto.DailyCount;
import service.dto.DashboardSnapshot;
import service.dto.ScheduleRow;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DashboardServiceImpl implements DashboardService {
    private final Store patients;
    private final Store doctors;
    private final Store departments;
    private final Store appointments;
    private final Store queue;
    private final ActivityLog activityLog;
    private final Store payments;
    private final Store medications;
    private final Store users;

    public DashboardServiceImpl(Store patients, Store doctors, Store departments, Store appointments, Store queue, ActivityLog activityLog) {
        this(patients, doctors, departments, appointments, queue, activityLog, null, null);
    }

    public DashboardServiceImpl(Store patients, Store doctors, Store departments, Store appointments, Store queue,
                                ActivityLog activityLog, Store payments, Store medications) {
        this(patients, doctors, departments, appointments, queue, activityLog, payments, medications, null);
    }

    public DashboardServiceImpl(Store patients, Store doctors, Store departments, Store appointments, Store queue,
                                ActivityLog activityLog, Store payments, Store medications, Store users) {
        this.users = users;
        this.patients = patients; this.doctors = doctors; this.departments = departments;
        this.appointments = appointments; this.queue = queue; this.activityLog = activityLog;
        this.payments = payments; this.medications = medications;
    }

    @Override public Result snapshot(LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        int patientsToday = 0, appointmentsToday = 0, completed = 0, cancellations = 0, waiting = 0;
        List<String> patientIdsToday = new ArrayList<>();
        for (Entity value : appointments.findAll()) {
            Appointment appointment = (Appointment) value;
            if (appointment.getSlot() != null && day.equals(appointment.getSlot().getDate())) {
                appointmentsToday++;
                if (!patientIdsToday.contains(appointment.getPatientId())) patientIdsToday.add(appointment.getPatientId());
                if (appointment.getStatus() == AppointmentStatus.COMPLETED) completed++;
                if (appointment.getStatus() == AppointmentStatus.CANCELLED || appointment.getStatus() == AppointmentStatus.NO_SHOW) cancellations++;
            }
        }
        patientsToday = patientIdsToday.size();
        for (Entity value : queue.findAll()) if ("WAITING".equals(((QueueEntry) value).getStatus())) waiting++;
        Money revenueToday = Money.ZERO;
        if (payments != null) for (Entity value : payments.findAll()) {
            service.impl.StoredRow payment = (service.impl.StoredRow) value;
            if (day.equals(java.time.LocalDateTime.parse(payment.get(4)).toLocalDate()))
                revenueToday = revenueToday.add(Money.parse(payment.get(2)));
        }
        int lowStock = 0;
        if (medications != null) for (Entity value : medications.findAll()) {
            service.impl.StoredRow medication = (service.impl.StoredRow) value;
            if (Integer.parseInt(medication.get(3)) <= Integer.parseInt(medication.get(4))) lowStock++;
        }
        return Result.ok(new DashboardSnapshot(patients.count(), patientsToday, appointmentsToday, waiting,
                completed, cancellations, revenueToday, lowStock, users == null ? 0 : users.count()));
    }

    @Override public Result schedule(LocalDate date) {
        LocalDate day = date == null ? LocalDate.now() : date;
        List<ScheduleRow> rows = new ArrayList<>();
        for (Entity value : appointments.findAll()) {
            Appointment appointment = (Appointment) value;
            if (appointment.getSlot() == null || !day.equals(appointment.getSlot().getDate())) continue;
            rows.add(new ScheduleRow(appointment.getSlot().getStart(), doctorName(appointment.getDoctorId()),
                    patientName(appointment.getPatientId()), departmentName(appointment.getDepartmentId()), appointment.getStatus().name()));
        }
        return Result.ok(rows);
    }

    @Override public Result weeklyOverview(LocalDate weekStart) {
        LocalDate start = weekStart == null ? LocalDate.now().with(WeekFields.ISO.dayOfWeek(), 1) : weekStart;
        List<DailyCount> counts = new ArrayList<>();
        for (int day = 0; day < 7; day++) {
            LocalDate date = start.plusDays(day); int total = 0; int done = 0;
            for (Entity value : appointments.findAll()) {
                Appointment appointment = (Appointment) value;
                if (appointment.getSlot() != null && date.equals(appointment.getSlot().getDate())) {
                    total++;
                    if (appointment.getStatus() == AppointmentStatus.COMPLETED) done++;
                }
            }
            counts.add(new DailyCount(date, total, done));
        }
        return Result.ok(counts);
    }

    @Override public Result recentActivity(int limit) {
        if (limit < 0) return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Activity limit cannot be negative.");
        return Result.ok(activityLog.recent(limit));
    }

    private String patientName(String id) {
        Optional<Entity> found = patients.findById(id); return found.isPresent() ? ((Patient) found.get()).getName() : id;
    }
    private String doctorName(String id) {
        Optional<Entity> found = doctors.findById(id); return found.isPresent() ? ((Doctor) found.get()).getName() : id;
    }
    private String departmentName(String id) {
        if (id == null || id.isBlank()) return "";
        Optional<Entity> found = departments.findById(id); return found.isPresent() ? ((Department) found.get()).getName() : id;
    }
}
