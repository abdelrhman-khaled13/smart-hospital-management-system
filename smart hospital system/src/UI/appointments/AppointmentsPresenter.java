package UI.appointments;

import common.Result;
import common.TypedLists;
import common.StorageException;
import domain.scheduling.Appointment;
import domain.value.TimeSlot;
import service.AppointmentService;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentsPresenter {
    private final AppointmentsView view;
    private final AppointmentService service;
    private int counter = 1;

    public AppointmentsPresenter(AppointmentsView view, AppointmentService service) {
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

            LocalDate date = LocalDate.parse(dateText);
            LocalTime start = LocalTime.parse(startText);
            LocalTime end = LocalTime.parse(endText);

            Appointment appointment = new Appointment();
            appointment.setId("A" + counter);
            appointment.setPatientId(patientId);
            appointment.setDoctorId(doctorId);
            appointment.setSlot(new TimeSlot(date, start, end));

            Result result = service.book(appointment);
            if (result.isSuccess()) {
                counter++;
                view.showMessage("Appointment booked: " + ((Appointment) result.getData()).getId());
                load();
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

    public void load() {
        Result result = service.getAll();
        if (result.isSuccess()) {
            view.showAppointments(TypedLists.copyOf(result.getData(), Appointment.class));
        } else {
            view.showError(result.getMessage());
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}

