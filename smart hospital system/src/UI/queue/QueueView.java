package UI.queue;

import domain.scheduling.QueueEntry;
import java.util.List;
public interface QueueView {
    String getAppointmentId();
    String getDoctorId();
    default void selectAppointment(String id) {}
    void showQueue(List<QueueEntry> entries);
    void showMessage(String msg);
    void showError(String msg);
}
