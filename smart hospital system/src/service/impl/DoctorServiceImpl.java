package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Result;
import common.PersonInputValidator;
import common.StorageException;
import data.Entity;
import data.Store;
import data.UnitOfWork;
import domain.people.Doctor;
import domain.scheduling.Department;
import service.DoctorService;
import service.dto.ActiveFilter;
import service.dto.DepartmentDraft;
import service.dto.DoctorDraft;
import service.dto.DoctorQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class DoctorServiceImpl implements DoctorService {
    private final Store doctors;
    private final Store departments;
    private final UnitOfWork unitOfWork;
    private final IdGenerator ids;

    public DoctorServiceImpl(Store doctors, Store departments, UnitOfWork unitOfWork, IdGenerator ids) {
        if (doctors == null || departments == null || unitOfWork == null || ids == null) throw new IllegalArgumentException("Doctor service dependencies are required");
        this.doctors = doctors; this.departments = departments; this.unitOfWork = unitOfWork; this.ids = ids;
    }

    @Override public Result addDoctor(DoctorDraft draft) throws StorageException {
        String problem = validate(draft);
        if (problem != null) return Result.fail(ErrorCode.VALIDATION_FAILED, problem);
        if (findPhone(draft.phone(), null) != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "A doctor with this phone number already exists.");
        Doctor doctor = fromDraft(ids.next("DOC"), draft, true);
        unitOfWork.execute(() -> { doctors.save(doctor); });
        return Result.ok(doctor);
    }

    @Override public Result updateDoctor(String doctorId, DoctorDraft draft) throws StorageException {
        Doctor existing = findDoctor(doctorId);
        if (existing == null) return Result.fail(ErrorCode.NOT_FOUND, "Doctor was not found.");
        String problem = validate(draft);
        if (problem != null) return Result.fail(ErrorCode.VALIDATION_FAILED, problem);
        Doctor duplicate = findPhone(draft.phone(), doctorId);
        if (duplicate != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "A doctor with this phone number already exists.");
        Doctor updated = fromDraft(doctorId, draft, existing.isActive());
        unitOfWork.execute(() -> { doctors.save(updated); });
        return Result.ok(updated);
    }

    @Override public Result setActive(String doctorId, boolean active) throws StorageException {
        Doctor old = findDoctor(doctorId);
        if (old == null) return Result.fail(ErrorCode.NOT_FOUND, "Doctor was not found.");
        Doctor updated = new Doctor();
        updated.setId(old.getId()); updated.setName(old.getName()); updated.setPhone(old.getPhone());
        updated.setSpecialty(old.getSpecialty()); updated.setDepartmentId(old.getDepartmentId());
        updated.setConsultationFee(old.getConsultationFee()); updated.setActive(active);
        unitOfWork.execute(() -> { doctors.save(updated); });
        return Result.ok(updated);
    }

    @Override public Result getById(String doctorId) {
        Doctor doctor = findDoctor(doctorId);
        return doctor == null ? Result.fail(ErrorCode.NOT_FOUND, "Doctor was not found.") : Result.ok(doctor);
    }

    @Override public Result search(DoctorQuery query) {
        DoctorQuery actual = query == null ? DoctorQuery.all() : query;
        String text = actual.text().toLowerCase();
        List<Doctor> found = new ArrayList<>();
        for (Entity value : doctors.findAll()) {
            Doctor doctor = (Doctor) value;
            if (actual.status() == ActiveFilter.ACTIVE && !doctor.isActive()) continue;
            if (actual.status() == ActiveFilter.INACTIVE && doctor.isActive()) continue;
            if (actual.departmentId() != null && !actual.departmentId().equals(doctor.getDepartmentId())) continue;
            String match = doctor.getName() + " " + doctor.getSpecialty() + " " + doctor.getPhone();
            if (text.isEmpty() || match.toLowerCase().contains(text)) found.add(doctor);
        }
        return Result.ok(found);
    }

    @Override public Result addDepartment(DepartmentDraft draft) throws StorageException {
        if (draft == null || blank(draft.name())) return Result.fail(ErrorCode.VALIDATION_FAILED, "Department name is required.");
        if (findDepartmentByName(draft.name(), null) != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "Department already exists.");
        Department department = new Department();
        department.setId(ids.next("DEP")); department.setName(draft.name().trim());
        department.setDescription(clean(draft.description())); department.setActive(true);
        unitOfWork.execute(() -> { departments.save(department); });
        return Result.ok(department);
    }

    @Override public Result updateDepartment(String departmentId, DepartmentDraft draft) throws StorageException {
        Department current = findDepartment(departmentId);
        if (current == null) return Result.fail(ErrorCode.NOT_FOUND, "Department was not found.");
        if (draft == null || blank(draft.name())) return Result.fail(ErrorCode.VALIDATION_FAILED, "Department name is required.");
        if (findDepartmentByName(draft.name(), departmentId) != null) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "Department already exists.");
        Department updated = new Department();
        updated.setId(current.getId()); updated.setName(draft.name().trim());
        updated.setDescription(clean(draft.description())); updated.setActive(current.isActive());
        unitOfWork.execute(() -> { departments.save(updated); });
        return Result.ok(updated);
    }

    @Override public Result listDepartments() { return Result.ok(departments.findAll()); }

    private String validate(DoctorDraft draft) {
        if (draft == null) return "Doctor details are required.";
        List<String> errors = new ArrayList<>();
        PersonInputValidator.check(errors, "Doctor", draft.fullName(), draft.phone());
        if (blank(draft.specialty())) errors.add("Doctor specialty is required.");
        if (!blank(draft.departmentId())) {
            Department department = findDepartment(draft.departmentId());
            if (department == null || !department.isActive()) errors.add("Select an active department.");
        }
        if (draft.consultationFee() == null || draft.consultationFee().isNegative())
            errors.add("Consultation fee cannot be negative.");
        if (!errors.isEmpty()) return String.join(" ", errors);
        return null;
    }

    private Doctor findDoctor(String id) {
        if (blank(id)) return null;
        Optional<Entity> found = doctors.findById(id.trim());
        return found.isPresent() ? (Doctor) found.get() : null;
    }
    private Department findDepartment(String id) {
        if (blank(id)) return null;
        Optional<Entity> found = departments.findById(id.trim());
        return found.isPresent() ? (Department) found.get() : null;
    }
    private Doctor findPhone(String phone, String exceptId) {
        for (Entity value : doctors.findAll()) {
            Doctor doctor = (Doctor) value;
            if (!doctor.getId().equals(exceptId) && doctor.getPhone().equalsIgnoreCase(phone.trim())) return doctor;
        }
        return null;
    }
    private Department findDepartmentByName(String name, String exceptId) {
        for (Entity value : departments.findAll()) {
            Department d = (Department) value;
            if (!d.getId().equals(exceptId) && d.getName().equalsIgnoreCase(name.trim())) return d;
        }
        return null;
    }
    private static Doctor fromDraft(String id, DoctorDraft draft, boolean active) {
        Doctor d = new Doctor(); d.setId(id); d.setName(draft.fullName().trim()); d.setPhone(draft.phone().trim());
        d.setSpecialty(draft.specialty().trim()); d.setDepartmentId(draft.departmentId()); d.setConsultationFee(draft.consultationFee()); d.setActive(active);
        return d;
    }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
