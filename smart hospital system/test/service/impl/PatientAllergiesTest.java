package service.impl;

import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.PatientCodec;
import domain.people.Patient;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.dto.PatientDraft;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class PatientAllergiesTest {
    @TempDir Path dir;

    @Test void readsLegacyPatientsAndPersistsAllergiesAcrossUpdatesAndReloads() throws Exception {
        Path file = dir.resolve("patients.csv");
        Files.writeString(file, "id,name,phone,address,dateOfBirth,emergencyContact,active\n"
                + "PAT-1,Example Patient,01012345678,Address,2000-01-01,Contact,true\n");
        Store store = new Store("patients", file, dir.resolve("backup.csv"), new PatientCodec());
        var service = new PatientServiceImpl(store, new UnitOfWork(store), new EventBus(), new IdGenerator());
        Patient old = (Patient) service.getById("PAT-1").getData();
        assertEquals("", old.getAllergies());
        var draft = new PatientDraft(old.getName(), old.getPhone(), old.getAddress(), old.getDateOfBirth(),
                old.getEmergencyContact(), null, "Example allergy, recorded");
        assertTrue(service.update(old.getId(), draft).isSuccess());
        assertTrue(service.setActive(old.getId(), false).isSuccess());
        Store reopened = new Store("patients", file, dir.resolve("backup.csv"), new PatientCodec());
        Patient saved = (Patient) reopened.findById(old.getId()).orElseThrow();
        assertEquals("Example allergy, recorded", saved.getAllergies());
        assertEquals("Contact", saved.getEmergencyContact());
        assertFalse(saved.isActive());
        assertTrue(Files.readString(file).startsWith("id,name,phone,address,dateOfBirth,emergencyContact,active,allergies"));
    }

    @Test void savesAllergiesAtRegistration() throws Exception {
        Store store = new Store("patients", dir.resolve("new.csv"), dir.resolve("new.bak"), new PatientCodec());
        var service = new PatientServiceImpl(store, new UnitOfWork(store), new EventBus(), new IdGenerator());
        var result = service.register(new PatientDraft("Example Patient", "01012345678", "Address",
                LocalDate.of(2000, 1, 1), "", null, "Recorded allergy"));
        assertTrue(result.isSuccess(), result.getMessage());
        assertEquals("Recorded allergy", ((Patient) result.getData()).getAllergies());
    }
}
