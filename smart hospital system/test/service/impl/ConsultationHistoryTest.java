package service.impl;

import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.value.TimeSlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.dto.ConsultationDraft;
import service.dto.ConsultationRecord;
import service.dto.VitalsInput;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ConsultationHistoryTest {
    @TempDir Path dir;

    @Test void historyContainsOnlyVisitsLinkedToTheRequestedPatient() throws Exception {
        Store appointments = new Store("appointments", dir.resolve("apt.csv"), dir.resolve("apt.bak"), new AppointmentCodec());
        Store consultations = new Store("consultations", dir.resolve("con.csv"), dir.resolve("con.bak"),
                ConsultationServiceImpl.CONSULTATION_CODEC);
        Store tests = new Store("tests", dir.resolve("test.csv"), dir.resolve("test.bak"), ConsultationServiceImpl.TEST_CODEC);
        UnitOfWork uow = new UnitOfWork(appointments, consultations, tests);
        var service = new ConsultationServiceImpl(consultations, tests, appointments, uow, new IdGenerator());
        uow.execute(() -> {
            for (int i = 1; i <= 3; i++) {
                Appointment a = new Appointment();
                a.setId("APT-" + i); a.setPatientId(i == 3 ? "PAT-2" : "PAT-1"); a.setDoctorId("DOC-1");
                a.setSlot(new TimeSlot(LocalDate.of(2026, 12, i), LocalTime.of(9, 0), LocalTime.of(9, 30)));
                a.setStatus(AppointmentStatus.IN_PROGRESS);
                appointments.save(a);
            }
        });
        for (int i = 1; i <= 3; i++) {
            var result = service.save(new ConsultationDraft("APT-" + i, "Symptoms", new VitalsInput(0, 0, 0, 0, 0),
                    "Diagnosis " + i, "Notes " + i));
            assertTrue(result.isSuccess(), result.getMessage());
        }
        List<?> history = (List<?>) service.historyFor("PAT-1").getData();
        assertEquals(2, history.size());
        assertTrue(history.stream().map(ConsultationRecord.class::cast).allMatch(r -> !r.appointmentId().equals("APT-3")));
        assertTrue(((List<?>) service.historyFor("PAT-unknown").getData()).isEmpty());
    }
}
