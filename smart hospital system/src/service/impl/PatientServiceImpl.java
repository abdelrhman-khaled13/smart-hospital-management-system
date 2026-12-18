package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Result;
import common.StorageException;
import common.ValidationResult;
import data.Store;
import data.UnitOfWork;
import domain.people.Patient;
import domain.people.PatientValidator;
import events.EventBus;
import events.types.PatientRegistered;
import service.PatientService;
import service.dto.ActiveFilter;
import service.dto.PatientDraft;
import service.dto.PatientQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PatientServiceImpl implements PatientService {
    private final Store patients;
    private final UnitOfWork unitOfWork;
    private final EventBus events;
    private final IdGenerator ids;
    private final PatientValidator validator = new PatientValidator();

    public PatientServiceImpl(Store patients, UnitOfWork unitOfWork, EventBus events, IdGenerator ids) {
        if (patients == null || unitOfWork == null || events == null || ids == null) {
            throw new IllegalArgumentException("Patient service dependencies are required");
        }
        this.patients = patients;
        this.unitOfWork = unitOfWork;
        this.events = events;
        this.ids = ids;
    }

    @Override public Result register(PatientDraft draft) throws StorageException {
        Patient patient = fromDraft(ids.next("PAT"), draft, true);
        ValidationResult validation = validator.validate(patient);
        if (!validation.isValid()) return Result.fail(ErrorCode.VALIDATION_FAILED, validation.joined());
        if (findByPhone(patient.getPhone(), null) != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "A patient with this phone number already exists.");
        unitOfWork.execute(() -> { patients.save(patient); });
        events.publish(new PatientRegistered(patient.getId()));
        return Result.ok(patient);
    }

    @Override public Result update(String patientId, PatientDraft draft) throws StorageException {
        Patient current = get(patientId);
        if (current == null) return Result.fail(ErrorCode.NOT_FOUND, "Patient was not found.");
        Patient updated = fromDraft(patientId, draft, current.isActive());
        ValidationResult validation = validator.validate(updated);
        if (!validation.isValid()) return Result.fail(ErrorCode.VALIDATION_FAILED, validation.joined());
        Patient duplicate = findByPhone(updated.getPhone(), patientId);
        if (duplicate != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "A patient with this phone number already exists.");
        unitOfWork.execute(() -> { patients.save(updated); });
        return Result.ok(updated);
    }

    @Override public Result setActive(String patientId, boolean active) throws StorageException {
        Patient current = get(patientId);
        if (current == null) return Result.fail(ErrorCode.NOT_FOUND, "Patient was not found.");
        Patient updated = new Patient(current.getId(), current.getName(), current.getPhone(), current.getAddress(),
                current.getDateOfBirth(), current.getEmergencyContact(), active);
        unitOfWork.execute(() -> { patients.save(updated); });
        return Result.ok(updated);
    }

    @Override public Result getById(String patientId) {
        Patient patient = get(patientId);
        return patient == null ? Result.fail(ErrorCode.NOT_FOUND, "Patient was not found.") : Result.ok(patient);
    }

    @Override public Result search(PatientQuery query) {
        PatientQuery actual = query == null ? PatientQuery.all() : query;
        String needle = actual.text().toLowerCase();
        List records = patients.findAll();
        List matches = new ArrayList();
        for (Object value : records) {
            Patient patient = (Patient) value;
            if (actual.status() == ActiveFilter.ACTIVE && !patient.isActive()) continue;
            if (actual.status() == ActiveFilter.INACTIVE && patient.isActive()) continue;
            String haystack = patient.getName() + " " + patient.getPhone() + " " + patient.getId();
            if (needle.isEmpty() || haystack.toLowerCase().contains(needle)) matches.add(patient);
        }
        Object[] rows = matches.toArray();
        for (int i = 1; i < rows.length; i++) {
            Patient current = (Patient) rows[i];
            int j = i - 1;
            while (j >= 0 && compare((Patient) rows[j], current, actual.sort()) > 0) {
                rows[j + 1] = rows[j--];
            }
            rows[j + 1] = current;
        }
        List sorted = new ArrayList();
        for (Object row : rows) sorted.add(row);
        return Result.ok(sorted);
    }

    private Patient get(String id) {
        if (id == null || id.isBlank()) return null;
        Optional found = patients.findById(id.trim());
        return found.isPresent() ? (Patient) found.get() : null;
    }

    private Patient findByPhone(String phone, String exceptId) {
        List records = patients.findAll();
        for (Object value : records) {
            Patient patient = (Patient) value;
            if (!patient.getId().equals(exceptId) && patient.getPhone().equals(phone)) return patient;
        }
        return null;
    }

    private static Patient fromDraft(String id, PatientDraft draft, boolean active) {
        if (draft == null) return new Patient(id, "", "", "", null, "", active);
        String emergency = join(draft.emergencyContactName(), draft.emergencyContactPhone());
        return new Patient(id, clean(draft.fullName()), clean(draft.phone()), clean(draft.address()),
                draft.dateOfBirth(), emergency, active);
    }

    private static String join(String first, String second) {
        String a = clean(first); String b = clean(second);
        if (a.isEmpty()) return b;
        return b.isEmpty() ? a : a + " / " + b;
    }
    private static String clean(String text) { return text == null ? "" : text.trim(); }

    private static int compare(Patient left, Patient right, PatientQuery.Sort sort) {
        if (sort == PatientQuery.Sort.ID) return left.getId().compareToIgnoreCase(right.getId());
        if (sort == PatientQuery.Sort.DATE_OF_BIRTH) {
            if (left.getDateOfBirth() == null) return right.getDateOfBirth() == null ? 0 : 1;
            if (right.getDateOfBirth() == null) return -1;
            return left.getDateOfBirth().compareTo(right.getDateOfBirth());
        }
        return left.getName().compareToIgnoreCase(right.getName());
    }
}
