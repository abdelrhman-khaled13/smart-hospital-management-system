package UI.screen.queue;

import domain.scheduling.QueueEntry;
import java.util.List;
public interface QueueView {
    String getAppointmentId();
    String getDoctorId();
    void showQueue(List entries);
    void showMessage(String msg);
    void showError(String msg);
}
