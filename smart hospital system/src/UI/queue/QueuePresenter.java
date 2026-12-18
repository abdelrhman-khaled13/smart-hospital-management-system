package UI.screen.queue;

import common.Result;
import domain.scheduling.QueueEntry;
import service.QueueService;
import java.util.List;

public class QueuePresenter {
    public interface ConsultationNavigator { void open(String appointmentId); }
    private final QueueView view;
    private final QueueService service;
    private ConsultationNavigator onConsultationRequested;

    public QueuePresenter(QueueView view, QueueService service) {
        this.view = view;
        this.service = service;
    }

    public void onCheckIn() {
        try {
            String appointmentId = view.getAppointmentId();
            Result result = service.checkInPatient(appointmentId);
            if (result.isSuccess()) {
                QueueEntry entry = (QueueEntry) result.getData();
                view.showMessage("Checked in. Token: " + entry.getTokenNumber());
                load();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError(ex.getMessage());
        }
    }

    public void onCallNext() {
        try {
            String doctorId = view.getDoctorId();
            Result result = service.callNext(doctorId);
            if (result.isSuccess()) {
                QueueEntry entry = (QueueEntry) result.getData();
                view.showMessage("Calling token: " + entry.getTokenNumber());
                load();
            } else {
                view.showError(result.getMessage());
            }
        } catch (Exception ex) {
            view.showError(ex.getMessage());
        }
    }

    public void setOnConsultationRequested(ConsultationNavigator callback) {
        onConsultationRequested = callback;
    }

    public void onStartConsultation() {
        String appointmentId = view.getAppointmentId();
        if (appointmentId == null || appointmentId.isBlank()) {
            view.showError("Enter the appointment id of the called patient.");
            return;
        }
        try {
            Result result = service.startConsultationForAppointment(appointmentId.trim());
            if (!result.isSuccess()) {
                view.showError(result.getMessage());
                return;
            }
            view.showMessage("Consultation started for appointment " + appointmentId.trim() + ".");
            load();
            if (onConsultationRequested != null) onConsultationRequested.open(appointmentId.trim());
        } catch (Exception ex) {
            view.showError(ex.getMessage() == null ? "Could not start the consultation." : ex.getMessage());
        }
    }

    public void load() {
        Result result = service.getWaitingQueue();
        if (result.isSuccess()) {
            view.showQueue((List) result.getData());
        } else {
            view.showError(result.getMessage());
        }
    }
}
