package UI.queue;

import common.Result;
import domain.scheduling.Priority;
import domain.scheduling.QueueEntry;
import org.junit.jupiter.api.Test;
import service.QueueService;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QueuePresenterTest {
    @Test void reopensAnActiveConsultationFromTheQueue() {
        QueueEntry entry = new QueueEntry();
        entry.setId("Q-1");
        entry.setAppointmentId("APT-1");
        entry.setStatus("IN_CONSULTATION");
        QueueService service = new QueueService() {
            public Result currentQueue() { return Result.ok(new QueueEntry[]{entry}); }
            public Result currentQueueFor(String id) { return currentQueue(); }
            public Result startConsultationForAppointment(String id) { throw new AssertionError("Already started"); }
            public Result checkIn(String id, Priority priority) { throw new UnsupportedOperationException(); }
            public Result callNext(String id) { throw new UnsupportedOperationException(); }
            public Result startConsultation(String id) { throw new UnsupportedOperationException(); }
            public Result markNoResponse(String id) { throw new UnsupportedOperationException(); }
            public Result changePriority(String id, Priority priority) { throw new UnsupportedOperationException(); }
            public Result closeToken(String id) { throw new UnsupportedOperationException(); }
            public Result stats() { throw new UnsupportedOperationException(); }
        };
        class View implements QueueView {
            List<QueueEntry> shown;
            public String getAppointmentId() { return "APT-1"; }
            public String getDoctorId() { return ""; }
            public void showQueue(List<QueueEntry> entries) { shown = entries; }
            public void showMessage(String msg) {}
            public void showError(String msg) { fail(msg); }
        }
        View view = new View();
        QueuePresenter presenter = new QueuePresenter(view, service);
        String[] opened = {null};
        presenter.setOnConsultationRequested(id -> opened[0] = id);
        presenter.load();
        assertEquals(1, view.shown.size());
        presenter.onStartConsultation();
        assertEquals("APT-1", opened[0]);
    }
}
