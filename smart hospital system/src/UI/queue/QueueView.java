package com.careflow.ui.screen.queue;

import com.careflow.domain.scheduling.QueueEntry;
import java.util.List;
public interface QueueView {
    String getAppointmentId();
    String getDoctorId();
    void showQueue(List<QueueEntry> entries);
    void showMessage(String msg);
    void showError(String msg);
}
