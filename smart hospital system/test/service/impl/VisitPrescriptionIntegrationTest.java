package service.impl;

import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import data.codecs.QueueEntryCodec;
import domain.clinical.Consultation;
import domain.pharmacy.Prescription;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.scheduling.QueueEntry;
import domain.value.TimeSlot;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.dto.PrescriptionDetails;
import service.dto.VisitSummary;
import service.rules.BookingRuleChain;
import service.rules.PriorityFifoPolicy;
import workflow.VisitWorkflowFacade;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class VisitPrescriptionIntegrationTest {
    @TempDir Path dir;

    @Test void completedVisitLinksPrescriptionToSavedConsultation() throws Exception {
        Store appointments = new Store("appointments", dir.resolve("apt.csv"), dir.resolve("apt.bak"), new AppointmentCodec());
        Store queue = new Store("queue", dir.resolve("q.csv"), dir.resolve("q.bak"), new QueueEntryCodec());
        Store consultations = new Store("consultations", dir.resolve("con.csv"), dir.resolve("con.bak"), ConsultationServiceImpl.CONSULTATION_CODEC);
        Store tests = new Store("tests", dir.resolve("test.csv"), dir.resolve("test.bak"), ConsultationServiceImpl.TEST_CODEC);
        Store meds = new Store("medications", dir.resolve("med.csv"), dir.resolve("med.bak"), PharmacyServiceImpl.MEDICATION_CODEC);
        Store rx = new Store("prescriptions", dir.resolve("rx.csv"), dir.resolve("rx.bak"), PharmacyServiceImpl.PRESCRIPTION_CODEC);
        Store items = new Store("items", dir.resolve("items.csv"), dir.resolve("items.bak"), PharmacyServiceImpl.ITEM_CODEC);
        UnitOfWork uow = new UnitOfWork(appointments, queue, consultations, tests, meds, rx, items);
        EventBus events = new EventBus();
        IdGenerator ids = new IdGenerator();
        Appointment appointment = new Appointment();
        appointment.setId("APT-1"); appointment.setPatientId("PAT-1"); appointment.setDoctorId("DOC-1");
        appointment.setSlot(new TimeSlot(LocalDate.of(2030, 1, 1), LocalTime.of(9, 0), LocalTime.of(9, 30)));
        appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        QueueEntry token = new QueueEntry();
        token.setId("Q-1"); token.setAppointmentId("APT-1"); token.setPatientId("PAT-1"); token.setDoctorId("DOC-1");
        token.setTokenNumber(1); token.setStatus("IN_CONSULTATION");
        uow.execute(() -> {
            appointments.save(appointment); queue.save(token);
            meds.save(new StoredRow("MED-1", "Example medication", "Example", "20", "2", "10.00", "true"));
        });
        var appointmentService = new AppointmentServiceImpl(appointments, appointments, appointments, null, uow, events, ids, BookingRuleChain.standard());
        var queueService = new QueueServiceImpl(queue, appointments, appointmentService, uow, events, ids, new PriorityFifoPolicy());
        var consultationService = new ConsultationServiceImpl(consultations, tests, appointments, uow, ids);
        var pharmacy = new PharmacyServiceImpl(meds, rx, items, consultations, appointments, uow, events, ids);
        var workflow = new VisitWorkflowFacade(uow, consultationService, pharmacy, appointmentService, queueService, events);
        var result = workflow.completeVisit("APT-1", new Consultation("APT-1", "", "", "", "", "Entered diagnosis", ""),
                new Prescription("APT-1", new Prescription.Item[]{
                        new Prescription.Item("MED-1", "Entered dose", "Entered frequency", 4, 8, "Instructions")
                }));
        assertTrue(result.isSuccess(), result.getMessage());
        VisitSummary visit = (VisitSummary) result.getData();
        assertNotNull(visit.prescriptionId());
        PrescriptionDetails details = (PrescriptionDetails) pharmacy.getPrescription(visit.prescriptionId()).getData();
        assertEquals(visit.consultationId(), details.summary().consultationId());
        assertEquals("MED-1", details.items().get(0).medicationId());
        assertEquals("Entered frequency", details.items().get(0).frequency());
        assertEquals(AppointmentStatus.COMPLETED, ((Appointment) appointments.findById("APT-1").orElseThrow()).getStatus());
    }
}
