package com.careflow.ui.screen.queue;

import com.careflow.common.Result;
import com.careflow.domain.scheduling.QueueEntry;
import com.careflow.service.QueueService;
import java.util.List;

public class QueuePresenter {
    private final QueueView view;
    private final QueueService service;

    public QueuePresenter(QueueView view, QueueService service) {
        this.view = view;
        this.service = service;
    }

    public void onCheckIn() {
        String appointmentId = view.getAppointmentId();

        Result<QueueEntry> result = service.checkInPatient(appointmentId);

        if (result.isSuccess()) {
            QueueEntry entry = result.getData();
            view.showMessage("Checked in. Token: " + entry.getTokenNumber());
            load();
        } else {
            view.showError(result.getMessage());
        }
    }

    public void onCallNext() {
        String doctorId = view.getDoctorId();
        Result<QueueEntry> result = service.callNext(doctorId);

        if (result.isSuccess()) {
            QueueEntry entry = result.getData();
            view.showMessage("Calling token: " + entry.getTokenNumber());
            load();
        } else {
            view.showError(result.getMessage());
        }
    }

    public void load() {
        Result<List<QueueEntry>> result = service.getWaitingQueue();
        if (result.isSuccess()) {
            view.showQueue(result.getData());
        } else {
            view.showError(result.getMessage());
        }
    }
}
