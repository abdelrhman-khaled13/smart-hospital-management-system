package service.impl;

import common.IdGenerator;
import common.TypedLists;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import data.codecs.PatientCodec;
import data.codecs.QueueEntryCodec;
import domain.scheduling.QueueEntry;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.rules.BookingRuleChain;
import service.rules.PriorityFifoPolicy;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QueueVisibilityTest {
    @TempDir Path dir;

    @Test void showsCalledAndConsultingEntriesButWaitingQueryRemainsWaitingOnly() throws Exception {
        Store queue = new Store("queue", dir.resolve("queue.csv"), dir.resolve("queue.bak"), new QueueEntryCodec());
        Store appointments = new Store("appointments", dir.resolve("appointments.csv"), dir.resolve("appointments.bak"), new AppointmentCodec());
        Store patients = new Store("patients", dir.resolve("patients.csv"), dir.resolve("patients.bak"), new PatientCodec());
        UnitOfWork uow = new UnitOfWork(queue, appointments, patients);
        EventBus events = new EventBus();
        IdGenerator ids = new IdGenerator();
        AppointmentServiceImpl appointmentService = new AppointmentServiceImpl(appointments, patients, patients, null,
                uow, events, ids, BookingRuleChain.standard());
        QueueServiceImpl service = new QueueServiceImpl(queue, appointments, appointmentService, uow, events, ids, new PriorityFifoPolicy());
        int token = 0;
        for (String status : new String[]{"WAITING", "CALLED", "IN_CONSULTATION", "COMPLETED"}) {
            QueueEntry entry = new QueueEntry();
            entry.setId("Q-" + ++token);
            entry.setAppointmentId("APT-" + token);
            entry.setDoctorId("DOC-1");
            entry.setTokenNumber(token);
            entry.setStatus(status);
            queue.save(entry);
        }
        List<QueueEntry> active = TypedLists.copyOf(service.currentQueue().getData(), QueueEntry.class);
        assertEquals(List.of("WAITING", "CALLED", "IN_CONSULTATION"), active.stream().map(QueueEntry::getStatus).toList());
        assertEquals(1, TypedLists.copyOf(service.getWaitingQueue().getData(), QueueEntry.class).size());
    }
}
