package UI.queue;

import common.Result;
import common.StorageException;
import common.TypedLists;
import domain.scheduling.QueueEntry;
import service.QueueService;
import events.EventBus;
import events.Subscription;
import events.types.QueueChanged;
import javax.swing.SwingUtilities;

public class QueuePresenter {
    public interface ConsultationNavigator {
        void open(String appointmentId);
    }

    private final QueueView view;
    private final QueueService service;
    private ConsultationNavigator onConsultationRequested;
    private final EventBus events;
    private Subscription subscription;
    private java.util.List<QueueEntry> entries = java.util.List.of();

    public QueuePresenter(QueueView view, QueueService service) {
        this(view, service, null);
    }

    public QueuePresenter(QueueView view, QueueService service, EventBus events) {
        this.events = events;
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
                load();
                view.selectAppointment(entry.getAppointmentId());
                view.showMessage("Calling token: " + entry.getTokenNumber());
            } else {
                view.showError(result.getMessage());
            }
        } catch (StorageException exception) {
            view.showError(message(exception, "Could not call the next patient."));
        } catch (RuntimeException exception) {
            view.showError(message(exception, "Could not call the next patient."));
        }
    }

    public String patientIdForAppointment(String appointmentId) {
        for (QueueEntry entry : entries) {
            if (java.util.Objects.equals(appointmentId, entry.getAppointmentId())) return entry.getPatientId();
        }
        return null;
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
            for (QueueEntry entry : entries) {
                if (id.equals(entry.getAppointmentId()) && "IN_CONSULTATION".equals(entry.getStatus())) {
                    if (onConsultationRequested != null) onConsultationRequested.open(id);
                    return;
                }
            }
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

    public void activate() {
        if (events != null && subscription == null) {
            subscription = events.subscribe(QueueChanged.class, event -> {
                if (SwingUtilities.isEventDispatchThread()) load();
                else SwingUtilities.invokeLater(() -> { if (subscription != null) load(); });
            });
        }
        load();
    }

    public void dispose() {
        if (subscription != null) { subscription.cancel(); subscription = null; }
    }

    public void load() {
        try {
            Result result = service.currentQueue();
            if (result.isSuccess()) {
                entries = TypedLists.copyOf(result.getData(), QueueEntry.class);
                view.showQueue(entries);
                if (entries.isEmpty()) view.showMessage("Queue is empty. Check in a booked appointment from Appointments.");
            } else view.showError(result.getMessage());
        } catch (RuntimeException ex) {
            view.showError(message(ex, "Could not load the queue."));
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}
