package UI.queue;

import common.Result;
import common.StorageException;
import common.TypedLists;
import domain.scheduling.QueueEntry;
import service.QueueService;

public class QueuePresenter {
    public interface ConsultationNavigator {
        void open(String appointmentId);
    }

    private final QueueView view;
    private final QueueService service;
    private ConsultationNavigator onConsultationRequested;

    public QueuePresenter(QueueView view, QueueService service) {
        this.view = view;
        this.service = service;
    }

    public void onCheckIn() {
        try {
            Result result = service.checkInPatient(view.getAppointmentId());
            if (result.isSuccess()) {
                QueueEntry entry = (QueueEntry) result.getData();
                view.showMessage("Checked in. Token: " + entry.getTokenNumber());
                load();
            } else {
                view.showError(result.getMessage());
            }
        } catch (StorageException exception) {
            view.showError(message(exception, "Could not check in the patient."));
        } catch (RuntimeException exception) {
            view.showError(message(exception, "Could not check in the patient."));
        }
    }

    public void onCallNext() {
        try {
            Result result = service.callNext(view.getDoctorId());
            if (result.isSuccess()) {
                QueueEntry entry = (QueueEntry) result.getData();
                view.showMessage("Calling token: " + entry.getTokenNumber());
                load();
            } else {
                view.showError(result.getMessage());
            }
        } catch (StorageException exception) {
            view.showError(message(exception, "Could not call the next patient."));
        } catch (RuntimeException exception) {
            view.showError(message(exception, "Could not call the next patient."));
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
        String id = appointmentId.trim();
        try {
            Result result = service.startConsultationForAppointment(id);
            if (!result.isSuccess()) {
                view.showError(result.getMessage());
                return;
            }
            view.showMessage("Consultation started for appointment " + id + ".");
            load();
            if (onConsultationRequested != null) onConsultationRequested.open(id);
        } catch (StorageException exception) {
            view.showError(message(exception, "Could not start the consultation."));
        } catch (RuntimeException exception) {
            view.showError(message(exception, "Could not start the consultation."));
        }
    }

    public void load() {
        Result result = service.getWaitingQueue();
        if (result.isSuccess()) {
            view.showQueue(TypedLists.copyOf(result.getData(), QueueEntry.class));
        } else {
            view.showError(result.getMessage());
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}
