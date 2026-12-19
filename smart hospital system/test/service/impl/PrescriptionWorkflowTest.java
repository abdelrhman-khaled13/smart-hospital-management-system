package service.impl;

import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.value.TimeSlot;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.dto.DispenseLine;
import service.dto.DispenseRequest;
import service.dto.PrescriptionDetails;
import service.dto.PrescriptionDraft;
import service.dto.PrescriptionLine;
import service.dto.PrescriptionReceipt;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class PrescriptionWorkflowTest {
    @TempDir Path dir;

    @Test void structuredAndLegacyPrescriptionsKeepTheirDetails() throws Exception {
        Store meds = new Store("medications", dir.resolve("med.csv"), dir.resolve("med.bak"), PharmacyServiceImpl.MEDICATION_CODEC);
        Store rx = new Store("prescriptions", dir.resolve("rx.csv"), dir.resolve("rx.bak"), PharmacyServiceImpl.PRESCRIPTION_CODEC);
        Store items = new Store("items", dir.resolve("items.csv"), dir.resolve("items.bak"), PharmacyServiceImpl.ITEM_CODEC);
        Store consultations = new Store("consultations", dir.resolve("con.csv"), dir.resolve("con.bak"),
                new FlatRowCodec("id", "appointmentId"));
        Store appointments = new Store("appointments", dir.resolve("apt.csv"), dir.resolve("apt.bak"), new AppointmentCodec());
        UnitOfWork uow = new UnitOfWork(meds, rx, items, consultations, appointments);
        Appointment appointment = new Appointment();
        appointment.setId("APT-1");
        appointment.setPatientId("PAT-1");
        appointment.setDoctorId("DOC-1");
        appointment.setSlot(new TimeSlot(LocalDate.of(2030, 1, 1), LocalTime.of(9, 0), LocalTime.of(9, 30)));
        appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        uow.execute(() -> {
            appointments.save(appointment);
            consultations.save(new StoredRow("CON-1", "APT-1"));
            meds.save(new StoredRow("MED-1", "Example medication", "Example", "20", "2", "10.00", "true"));
        });
        PharmacyServiceImpl service = new PharmacyServiceImpl(meds, rx, items, consultations, appointments, uow, new EventBus(), new IdGenerator());
        var created = service.createPrescription(new PrescriptionDraft("CON-1", new PrescriptionLine[]{
                new PrescriptionLine("Example medication", "Entered dose", "Entered frequency", 5, 10, "Entered instructions")
        }));
        assertTrue(created.isSuccess());
        String id = ((PrescriptionReceipt) created.getData()).id();
        PrescriptionDetails details = (PrescriptionDetails) service.getPrescription(id).getData();
        assertEquals("CON-1", details.summary().consultationId());
        assertEquals("APT-1", details.summary().appointmentId());
        assertEquals("Entered frequency", details.items().get(0).frequency());
        assertEquals("MED-1", details.items().get(0).medicationId());
        assertTrue(service.dispense(new DispenseRequest(id, null)).isSuccess());
        assertEquals("DISPENSED", ((PrescriptionDetails) service.getPrescription(id).getData()).summary().status());

        var legacy = service.createPrescription(new PrescriptionDraft("CON-1", new PrescriptionLine[]{
                new PrescriptionLine("FREE_TEXT", "As written", "As directed", 1, 1, "Original text")
        }));
        String legacyId = ((PrescriptionReceipt) legacy.getData()).id();
        PrescriptionDetails old = (PrescriptionDetails) service.getPrescription(legacyId).getData();
        assertTrue(old.items().get(0).isLegacy());
        assertTrue(service.dispense(new DispenseRequest(legacyId, null)).isFailure());
        var replacement = new PrescriptionLine("MED-1", "Confirmed dose", "Confirmed frequency", 2, 3, "Confirmed instructions");
        assertTrue(service.dispense(new DispenseRequest(legacyId, new DispenseLine[]{
                new DispenseLine(old.items().get(0).id(), 3, replacement)
        })).isSuccess());
        PrescriptionDetails linked = (PrescriptionDetails) service.getPrescription(legacyId).getData();
        assertFalse(linked.items().get(0).isLegacy());
        assertEquals("Confirmed frequency", linked.items().get(0).frequency());
        assertEquals(3, linked.items().get(0).dispensed());
        assertEquals("DISPENSED", linked.summary().status());
    }
}
