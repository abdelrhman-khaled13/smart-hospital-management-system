package com.careflow.ui.screen.appointments;

import com.careflow.common.Result;
import com.careflow.domain.scheduling.Appointment;
import com.careflow.domain.value.TimeSlot;
import com.careflow.service.AppointmentService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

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

            Result<Appointment> result = service.book(appointment);
            if (result.isSuccess()) {
                counter = counter + 1;
                view.showMessage("Appointment booked: " + result.getData().getId());
                load();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError("Invalid input. Use date yyyy-MM-dd and time HH:mm.");
        }
    }

    public void load() {
        Result<List<Appointment>> result = service.getAll();
        if (result.isSuccess()) {
            view.showAppointments(result.getData());
        } else {
            view.showError(result.getMessage());
        }
    }
}

