package UI.appointments;

import domain.scheduling.Appointment;
import java.util.List;
public interface AppointmentsView {
    default String getSelectedAppointmentId() { return ""; }
    String getPatientId(); String getDoctorId(); String getDate(); String getStart(); String getEnd();
    default void selectAppointment(String id) {}
    void showAppointments(List<Appointment> appointments);
    void showMessage(String msg); void showError(String msg);
}
