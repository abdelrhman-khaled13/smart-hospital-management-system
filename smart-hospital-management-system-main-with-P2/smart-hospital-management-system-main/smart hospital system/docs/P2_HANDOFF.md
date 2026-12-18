# Person 2 (P2) — what is in the repo and what P2 expects from P1 / P3

## Layout
Source root is `src/` (IntelliJ module). Package names follow the repo, i.e. **no `com.careflow.` prefix** and the UI package stays `UI` (as already used by `src/UI/theme.java`).

| P2 package / folder | Contents |
|---|---|
| `domain.people` | Person, Patient, Staff, UserAccount, Doctor, Receptionist, Pharmacist, Accountant, Administrator, PatientValidator, AccountFactory |
| `domain.scheduling` | Department, WorkingHours, Appointment, AppointmentState + 6 states, QueueEntry, Priority |
| `domain.clinical` | Consultation, VitalsSigns, TestRequest |
| `domain.pharmacy` | Medication, Prescription, PrescriptionItem |
| `domain.billing` | Invoice, InvoiceItem, Payment, InvoiceBuilder |
| `domain.value` | TimeSlot, ContactInfo |
| `security` | AuthService, AuthServiceImpl, SessionContext (P2) — next to P1's `Role` |
| `UI.screen.{login,users,patients,dashboard,doctors,appointments,queue}` | View + Panel + Presenter per screen (+ `PatientTableAdapter`) |
| `test/` (project root) | JUnit 5 tests: AppointmentStateTest, InvoiceBuilderTest, PatientValidatorTest |
| `docs/uml/` | Patient-registration use-case diagram |

The old one-file placeholders `src/domain/{people,scheduling,clinical,pharmacy,billing,value}.java` were deleted: a class `domain.people` cannot coexist with a package `domain.people`.

## Contracts P2 compiles against (owned by P1 / P3 — NOT included)
The placeholders currently in the repo (`common/Result`, `data/Entity`, `security/Role`, `service/PatientService`) are empty classes, so the project will not compile until their owners fill them in with at least:

**P1 — `common`**
- `Result<T>`: `static <T> Result<T> ok(T)`, `static <T> Result<T> fail(ErrorCode, String)`, `isSuccess()`, `getData()`, `getMessage()`
- `ErrorCode` enum: `VALIDATION_ERROR`, `INVALID_STATE`, `UNAUTHORIZED`, `DUPLICATE`
- `ValidationResult`: `addError(String)`, `isValid()`, `getFirstError()`
- `BaseValidator<T>` (Template Method used by `PatientValidator`): public `validate(T) -> ValidationResult`, protected abstract `validateFields(T, ValidationResult)` and `validateBusinessRules(T, ValidationResult)`. **Not listed in the architecture PDF — P1 must add it (or tell P2 to).**

**P1 — `security`**: `Role` enum with at least `RECEPTIONIST` (used by name via `Role.valueOf`).

**P1 — `service` (must be interfaces)**
- `PatientService`: `Result<Patient> register(Patient)`, `Result<List<Patient>> search(String)`, `Result<List<Patient>> getAll()`
- `DoctorService`: `Result<Doctor> addDoctor(Doctor)`, `Result<Department> addDepartment(Department)`, `Result<List<Doctor>> getAllDoctors()`, `Result<List<Department>> getAllDepartments()`
- `AppointmentService`: `Result<Appointment> book(Appointment)`, `Result<List<Appointment>> getAll()`
- `QueueService`: `Result<QueueEntry> checkInPatient(String appointmentId)`, `Result<QueueEntry> callNext(String doctorId)`, `Result<List<QueueEntry>> getWaitingQueue()`
- `DashboardService`: `Map<String,Integer> getCounters()`

**P3**
- `data.Entity` interface with `String getId()` (all P2 entities implement it)
- `common.Money`: `new Money(double)`, `Money.zero()`, `getAmount()` → `double`, `isNegative()`, `add(Money)`, `subtract(Money)`

If P1/P3 change any of these signatures, tell P2 (see "Boundaries & Escalation" in the architecture document).

## Known leftovers for the team
- `src/events/types.java` (P1) has the same clash: class `events.types` vs. the planned package `events.types`.
- `src/UI/theme.java` (P3): the architecture document plans `ui/theme/Theme.java`. P2 followed the repo (`UI`), so if the team renames to lowercase `ui`, it is a package rename for `UI.screen.*` only.
- Tests live in `test/` and need JUnit 5 on the test classpath (no `pom.xml`/Gradle yet — P3 owns the build file). `src/` itself needs no external library.

## Verification done
All P2 sources compile with `javac` (Java 21) and the 42 tests pass, against temporary stubs of the contracts above kept outside the repo.
