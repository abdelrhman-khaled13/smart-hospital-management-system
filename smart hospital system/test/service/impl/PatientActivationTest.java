package service.impl;

import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import data.codecs.DoctorCodec;
import data.codecs.PatientCodec;
import domain.people.Doctor;
import domain.people.Patient;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.dto.BookingRequest;
import service.dto.PatientDraft;
import service.dto.PatientQuery;
import service.dto.ActiveFilter;
import service.rules.BookingRuleChain;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PatientActivationTest {
    @TempDir Path dir;

    @Test void deactivationPersistsAndPreventsNewBookingsUntilReactivated() throws Exception {
        Store patients = new Store("patients", dir.resolve("patients.csv"), dir.resolve("patients.bak"), new PatientCodec());
        Store doctors = new Store("doctors", dir.resolve("doctors.csv"), dir.resolve("doctors.bak"), new DoctorCodec());
        Store appointments = new Store("appointments", dir.resolve("appointments.csv"), dir.resolve("appointments.bak"), new AppointmentCodec());
        UnitOfWork uow = new UnitOfWork(patients, doctors, appointments);
        IdGenerator ids = new IdGenerator();
        EventBus events = new EventBus();
        PatientServiceImpl service = new PatientServiceImpl(patients, uow, events, ids);
        AppointmentServiceImpl booking = new AppointmentServiceImpl(appointments, patients, doctors, null,
                uow, events, ids, BookingRuleChain.standard());
        Doctor doctor = new Doctor();
        doctor.setId("DOC-1"); doctor.setName("Doctor"); doctor.setPhone("01012345678"); doctor.setSpecialty("General");
        uow.execute(() -> doctors.save(doctor));

        var registered = service.register(new PatientDraft("Example Patient", "01012345678", "Address",
                LocalDate.of(2000, 1, 1), "", "", ""));
        assertTrue(registered.isSuccess(), registered.getMessage());
        String id = ((Patient) registered.getData()).getId();
        assertTrue(service.setActive(id, false).isSuccess());
        assertFalse(((Patient) service.getById(id).getData()).isActive());
        var inactive = service.search(new PatientQuery("", ActiveFilter.INACTIVE, null));
        assertEquals(1, ((List<?>) inactive.getData()).size());

        Store reopened = new Store("patients", dir.resolve("patients.csv"), dir.resolve("patients.bak"), new PatientCodec());
        assertFalse(((Patient) reopened.findById(id).orElseThrow()).isActive());
        BookingRequest request = new BookingRequest(id, "DOC-1", null, LocalDate.now().plusDays(7).atTime(10, 0), "Visit");
        assertFalse(booking.book(request).isSuccess());
        assertTrue(service.setActive(id, true).isSuccess());
        assertTrue(booking.book(request).isSuccess());
        assertTrue(service.setActive(id, false).isSuccess());
        assertEquals(1, appointments.count());
    }
}
