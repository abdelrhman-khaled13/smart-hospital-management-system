package service.impl;

import common.Money;
import common.Result;
import data.Entity;
import data.Store;
import domain.people.Doctor;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.scheduling.Department;
import service.ReportService;
import service.dto.Report;
import service.dto.ReportType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ReportServiceImpl implements ReportService {
    private final Store patients;
    private final Store appointments;
    private final Store invoices;
    private final Store medications;
    private final Store prescriptions;
    private final Store doctors;
    private final Store departments;

    public ReportServiceImpl(Store patients, Store appointments, Store invoices, Store medications,
                             Store prescriptions, Store doctors, Store departments) {
        if (patients == null || appointments == null || invoices == null || medications == null
                || prescriptions == null || doctors == null || departments == null)
            throw new IllegalArgumentException("Report service dependencies are required.");
        this.patients = patients; this.appointments = appointments; this.invoices = invoices;
        this.medications = medications; this.prescriptions = prescriptions; this.doctors = doctors; this.departments = departments;
    }

    @Override public Result generate(ReportType type, LocalDate from, LocalDate to) {
        if (type == null) return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Select a report type.");
        if (from != null && to != null && from.isAfter(to))
            return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Start date must not be after end date.");
        if (type.equals(ReportType.FINANCIAL_SUMMARY)) return Result.ok(financialSummary(from, to));
        if (type.equals(ReportType.UNPAID_BALANCES)) return Result.ok(unpaidBalances(from, to));
        if (type.equals(ReportType.APPOINTMENTS_BY_DOCTOR)) return Result.ok(appointmentsByDoctor(from, to));
        if (type.equals(ReportType.APPOINTMENTS_BY_DEPARTMENT)) return Result.ok(appointmentsByDepartment(from, to));
        if (type.equals(ReportType.CANCELLATIONS_AND_NO_SHOWS)) return Result.ok(closedAppointments(from, to));
        if (type.equals(ReportType.LOW_STOCK)) return Result.ok(lowStock());
        if (type.equals(ReportType.DISPENSING_SUMMARY)) return Result.ok(dispensingSummary(from, to));
        return Result.fail(common.ErrorCode.VALIDATION_FAILED, "Unsupported report type.");
    }

    private Report financialSummary(LocalDate from, LocalDate to) {
        Money invoiced = Money.ZERO, paid = Money.ZERO, outstanding = Money.ZERO;
        int count = 0, unpaidCount = 0, partialCount = 0, paidCount = 0;
        for (Object value : invoices.findAll()) {
            StoredRow row = (StoredRow) value;
            if (!inRange(row.get(8), from, to)) continue;
            count++;
            if ("PARTIALLY_PAID".equals(row.get(7))) partialCount++;
            else if ("PAID".equals(row.get(7))) paidCount++;
            else if ("UNPAID".equals(row.get(7))) unpaidCount++;
            Money total = Money.parse(row.get(5));
            Money received = Money.parse(row.get(6));
            invoiced = invoiced.add(total); paid = paid.add(received); outstanding = outstanding.add(total.subtract(received));
        }
        return new Report("Financial Summary", from, to,
                new String[]{"Invoices", "Unpaid", "Partially paid", "Paid", "Invoiced (EGP)", "Received (EGP)", "Outstanding (EGP)"},
                new String[][]{{String.valueOf(count), String.valueOf(unpaidCount), String.valueOf(partialCount),
                        String.valueOf(paidCount), invoiced.toPlainString(), paid.toPlainString(), outstanding.toPlainString()}},
                new String[][]{{"Invoice count", String.valueOf(count)}, {"Partially paid", String.valueOf(partialCount)},
                        {"Invoiced (EGP)", invoiced.toPlainString()}, {"Received (EGP)", paid.toPlainString()},
                        {"Outstanding (EGP)", outstanding.toPlainString()}});
    }

    private Report unpaidBalances(LocalDate from, LocalDate to) {
        List<String[]> rows = new ArrayList<>();
        Money total = Money.ZERO;
        for (Object value : invoices.findAll()) {
            StoredRow row = (StoredRow) value;
            if (!inRange(row.get(8), from, to)) continue;
            Money remaining = Money.parse(row.get(5)).subtract(Money.parse(row.get(6)));
            if (!remaining.isPositive()) continue;
            total = total.add(remaining);
            rows.add(new String[]{row.get(0), lookup(patients, row.get(2), 1), row.get(7), remaining.toPlainString()});
        }
        return new Report("Unpaid Balances", from, to,
                new String[]{"Invoice", "Patient", "Status", "Remaining (EGP)"}, toRows(rows),
                new String[][]{{"Outstanding", total.toPlainString()}});
    }

    private Report appointmentsByDoctor(LocalDate from, LocalDate to) {
        return groupedAppointments("Appointments by Doctor", "Doctor", from, to, true);
    }

    private Report appointmentsByDepartment(LocalDate from, LocalDate to) {
        return groupedAppointments("Appointments by Department", "Department", from, to, false);
    }

    private Report groupedAppointments(String title, String label, LocalDate from, LocalDate to, boolean byDoctor) {
        List<String> keys = new ArrayList<>();
        List<Integer> totals = new ArrayList<>();
        List<Integer> complete = new ArrayList<>();
        for (Object value : appointments.findAll()) {
            Appointment appointment = (Appointment) value;
            if (appointment.getSlot() == null || !dateInRange(appointment.getSlot().getDate(), from, to)) continue;
            String id = byDoctor ? appointment.getDoctorId() : appointment.getDepartmentId();
            String name = byDoctor ? lookup(doctors, id, 1) : lookup(departments, id, 1);
            int index = keys.indexOf(name);
            if (index < 0) { keys.add(name); totals.add(0); complete.add(0); index = keys.size() - 1; }
            totals.set(index, totals.get(index) + 1);
            if (appointment.getStatus() == AppointmentStatus.COMPLETED)
                complete.set(index, complete.get(index) + 1);
        }
        String[][] rows = new String[keys.size()][];
        for (int i = 0; i < keys.size(); i++) rows[i] = new String[]{keys.get(i), String.valueOf(totals.get(i)), String.valueOf(complete.get(i))};
        return new Report(title, from, to, new String[]{label, "Appointments", "Completed"}, rows,
                new String[][]{{"Appointments", String.valueOf(sum(totals))}});
    }

    private Report closedAppointments(LocalDate from, LocalDate to) {
        List<String[]> rows = new ArrayList<>();
        int cancellations = 0, noShows = 0;
        for (Object value : appointments.findAll()) {
            Appointment appointment = (Appointment) value;
            if (appointment.getSlot() == null || !dateInRange(appointment.getSlot().getDate(), from, to)) continue;
            if (appointment.getStatus() != AppointmentStatus.CANCELLED && appointment.getStatus() != AppointmentStatus.NO_SHOW) continue;
            if (appointment.getStatus() == AppointmentStatus.CANCELLED) cancellations++; else noShows++;
            rows.add(new String[]{appointment.getId(), appointment.getPatientId(), appointment.getDoctorId(),
                    appointment.getSlot().getDate().toString(), appointment.getStatus().name()});
        }
        return new Report("Cancellations and No-Shows", from, to,
                new String[]{"Appointment", "Patient", "Doctor", "Date", "Status"}, toRows(rows),
                new String[][]{{"Cancellations", String.valueOf(cancellations)}, {"No-shows", String.valueOf(noShows)}});
    }

    private Report lowStock() {
        List<String[]> rows = new ArrayList<>();
        for (Object value : medications.findAll()) {
            StoredRow medication = (StoredRow) value;
            int stock = integer(medication.get(3));
            int reorder = integer(medication.get(4));
            if (stock <= reorder) rows.add(new String[]{medication.get(0), medication.get(1), String.valueOf(stock), String.valueOf(reorder)});
        }
        return new Report("Low Stock", null, null, new String[]{"Medication", "Name", "Stock", "Reorder Level"},
                toRows(rows), new String[][]{{"Low-stock items", String.valueOf(rows.size())}});
    }

    private Report dispensingSummary(LocalDate from, LocalDate to) {
        int pending = 0, partial = 0, dispensed = 0, rejected = 0;
        List<String[]> rows = new ArrayList<>();
        for (Object value : prescriptions.findAll()) {
            StoredRow prescription = (StoredRow) value;
            if (!inRange(prescription.get(6), from, to)) continue;
            String status = prescription.get(4);
            if ("PENDING".equals(status)) pending++;
            else if ("PARTIALLY_DISPENSED".equals(status)) partial++;
            else if ("DISPENSED".equals(status)) dispensed++;
            else if ("REJECTED".equals(status)) rejected++;
            rows.add(new String[]{prescription.get(0), prescription.get(3), status, prescription.get(5)});
        }
        return new Report("Dispensing Summary", from, to,
                new String[]{"Prescription", "Patient", "Status", "Details"}, toRows(rows),
                new String[][]{{"Pending", String.valueOf(pending)}, {"Partially dispensed", String.valueOf(partial)},
                        {"Dispensed", String.valueOf(dispensed)}, {"Rejected", String.valueOf(rejected)}});
    }

    private String lookup(Store store, String id, int nameColumn) {
        if (id == null || id.isBlank()) return "Unassigned";
        java.util.Optional<Entity> value = store.findById(id);
        if (!value.isPresent()) return id;
        Object entity = value.get();
        if (entity instanceof Doctor) return ((Doctor) entity).getName();
        if (entity instanceof Department) return ((Department) entity).getName();
        if (entity instanceof domain.people.Patient) return ((domain.people.Patient) entity).getName();
        return ((StoredRow) entity).get(nameColumn);
    }
    private boolean inRange(String timestamp, LocalDate from, LocalDate to) {
        LocalDate date = LocalDateTime.parse(timestamp).toLocalDate();
        return dateInRange(date, from, to);
    }
    private boolean dateInRange(LocalDate date, LocalDate from, LocalDate to) {
        return (from == null || !date.isBefore(from)) && (to == null || !date.isAfter(to));
    }
    private static int integer(String value) { return Integer.parseInt(value); }
    private static int sum(List<Integer> values) {
        int total = 0;
        for (Integer value : values) total += value;
        return total;
    }
    private static String[][] toRows(List<String[]> source) {
        String[][] result = new String[source.size()][];
        for (int i = 0; i < source.size(); i++) result[i] = source.get(i);
        return result;
    }
}
