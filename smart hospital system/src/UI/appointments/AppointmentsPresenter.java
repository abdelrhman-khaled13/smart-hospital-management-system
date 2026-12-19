package UI.appointments;

import common.Result;
import common.TypedLists;
import common.StorageException;
import domain.scheduling.Appointment;
import domain.value.TimeSlot;
import service.AppointmentService;
import service.QueueService;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentsPresenter {
    private final AppointmentsView view;
    private final AppointmentService service;
    private int counter = 1;
    private final QueueService queue;

    public AppointmentsPresenter(AppointmentsView view, AppointmentService service) {
        this(view, service, null);
    }

    public AppointmentsPresenter(AppointmentsView view, AppointmentService service, QueueService queue) {
        this.queue = queue;
        this.view = view;
        this.service = service;
    }

    public void onBook() {
        try {
            String patientId = view.getPatientId();
            String doctorId = view.getDoctorId();
            String dateText = view.getDate();
            String startText = view.getStart();
            String endText = view.getEnd();

            ArrayList<String> errors = new ArrayList<>();
            LocalDate date = null;
            LocalTime start = null, end = null;
            try { date = LocalDate.parse(dateText); } catch (DateTimeParseException ex) { errors.add("Date must use yyyy-MM-dd."); }
            try { start = LocalTime.parse(startText); } catch (DateTimeParseException ex) { errors.add("Start time must use HH:mm."); }
            try { end = LocalTime.parse(endText); } catch (DateTimeParseException ex) { errors.add("End time must use HH:mm."); }
            if (!errors.isEmpty()) { view.showError(String.join(" ", errors)); return; }

            Appointment appointment = new Appointment();
            appointment.setId("A" + counter);
            appointment.setPatientId(patientId);
            appointment.setDoctorId(doctorId);
            appointment.setSlot(new TimeSlot(date, start, end));

            Result result = service.book(appointment);
            if (result.isSuccess()) {
                counter++;
                String id = ((Appointment) result.getData()).getId();
                load();
                view.selectAppointment(id);
                view.showMessage("Appointment booked: " + id);
            } else {
                view.showError(result.getMessage());
            }
        } catch (StorageException exception) {
            view.showError(message(exception, "Could not book the appointment."));
        } catch (RuntimeException exception) {
            view.showError(exception.getMessage() == null
                    ? "Invalid input. Use date yyyy-MM-dd and time HH:mm." : exception.getMessage());
        }
    }

    public void onCheckIn() {
        String id = view.getSelectedAppointmentId();
        if (id == null || id.isBlank()) { view.showError("Select an appointment to check in."); return; }
        if (queue == null) { view.showError("Queue service is unavailable."); return; }
        try {
            Result result = queue.checkInPatient(id);
            if (result.isSuccess()) { view.showMessage("Patient checked in."); load(); }
            else view.showError(result.getMessage());
        } catch (StorageException | RuntimeException ex) {
            view.showError(message(ex, "Could not check in the patient."));
        }
    }

    public void load() {
        try {
            Result result = service.getAll();
            if (result.isSuccess()) view.showAppointments(TypedLists.copyOf(result.getData(), Appointment.class));
            else view.showError(result.getMessage());
        } catch (RuntimeException ex) {
            view.showError(message(ex, "Could not load appointments."));
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}

