package service.impl;

import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import data.codecs.PatientCodec;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.value.TimeSlot;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.rules.BookingRuleChain;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AppointmentListTest {
    @TempDir Path dir;
    @Test void listsAppointmentsOnDifferentDates() throws Exception {
        Store appointments = new Store("appointments", dir.resolve("apt.csv"), dir.resolve("apt.bak"), new AppointmentCodec());
        Store patients = new Store("patients", dir.resolve("pat.csv"), dir.resolve("pat.bak"), new PatientCodec());
        UnitOfWork uow = new UnitOfWork(appointments, patients);
        uow.execute(() -> {
            for (int i = 0; i < 2; i++) {
                Appointment appointment = new Appointment();
                appointment.setId("APT-" + i);
                appointment.setPatientId("PAT-1");
                appointment.setDoctorId("DOC-1");
                appointment.setSlot(new TimeSlot(LocalDate.now().plusDays(i), LocalTime.of(9, 0), LocalTime.of(9, 30)));
                appointment.setStatus(AppointmentStatus.BOOKED);
                appointments.save(appointment);
            }
        });
        var service = new AppointmentServiceImpl(appointments, patients, patients, null, uow, new EventBus(),
                new IdGenerator(), BookingRuleChain.standard());
        assertEquals(2, ((List<?>) service.getAll().getData()).size());
        assertEquals(1, ((List<?>) service.onDate(LocalDate.now()).getData()).size());
    }
}
