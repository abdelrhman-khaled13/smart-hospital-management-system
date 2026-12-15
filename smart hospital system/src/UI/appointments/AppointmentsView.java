package com.careflow.ui.screen.appointments;

import com.careflow.domain.scheduling.Appointment;
import java.util.List;
public interface AppointmentsView {
    String getPatientId(); String getDoctorId(); String getDate(); String getStart(); String getEnd();
    void showAppointments(List<Appointment> appointments);
    void showMessage(String msg); void showError(String msg);
}
