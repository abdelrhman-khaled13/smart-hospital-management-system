package UI.patients;

import common.Result;
import common.TypedLists;
import common.StorageException;
import common.ValidationResult;
import domain.people.Patient;
import domain.people.PatientValidator;
import service.PatientService;
import service.dto.PatientDraft;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;

/**
 * Presenter for Patients screen.
 * Beginner note: presenter talks to service and updates the view.
 */
public class PatientsPresenter {
    private final PatientsView view;
    private final PatientService patientService;
    private final PatientValidator validator = new PatientValidator();
    private int idCounter = 1;

    public PatientsPresenter(PatientsView view, PatientService patientService) {
        this.view = view;
        this.patientService = patientService;
    }

    public void onRegister() {
        try {
            String name = view.getPatientName();
            String phone = view.getPhone();
            String address = view.getAddress();
            String emergency = view.getEmergencyContact();
            String dobText = view.getDobText();

            LocalDate dob = null;
            try { dob = LocalDate.parse(dobText); } catch (DateTimeParseException ignored) { }
            PatientDraft draft = new PatientDraft(name, phone, address, dob, emergency, null, view.getAllergies());
            ValidationResult validation = validator.validateDraft(draft);
            if (!validation.isValid()) {
                String errors = validation.joined();
                if (dob == null && dobText != null && !dobText.isBlank())
                    errors = errors.replace("Date of birth is required (yyyy-MM-dd).", "Date of birth must use yyyy-MM-dd.");
                view.showError(errors);
                return;
            }
            Result result = patientService.register(draft);
            if (result.isSuccess()) {
                idCounter++;
                view.showMessage("Patient saved: " + ((Patient) result.getData()).getId());
                view.clearForm();
                loadPatients();
            } else {
                view.showError(result.getMessage());
            }
        } catch (java.time.format.DateTimeParseException ex) {
            view.showError("Invalid date. Use yyyy-MM-dd.");
        } catch (StorageException ex) {
            view.showError(message(ex, "Could not save the patient."));
        } catch (RuntimeException ex) {
            view.showError(message(ex, "Could not save the patient."));
        }
    }

    public void onEditAllergies() {
        String id = view.getSelectedPatientId();
        if (id == null || id.isBlank()) { view.showError("Select a patient first."); return; }
        try {
            Result found = patientService.getById(id);
            if (!found.isSuccess()) { view.showError(found.getMessage()); return; }
            Patient patient = (Patient) found.getData();
            String allergies = view.promptAllergies(patient.getAllergies());
            if (allergies == null) return;
            PatientDraft draft = new PatientDraft(patient.getName(), patient.getPhone(), patient.getAddress(),
                    patient.getDateOfBirth(), patient.getEmergencyContact(), null, allergies);
            Result result = patientService.update(id, draft);
            if (!result.isSuccess()) { view.showError(result.getMessage()); return; }
            loadPatients();
            view.showMessage("Allergies updated for " + id + ".");
        } catch (StorageException | RuntimeException ex) {
            view.showError(message(ex, "Could not update allergies."));
        }
    }

    public void onSetActive(boolean active) {
        String id = view.getSelectedPatientId();
        if (id == null || id.isBlank()) { view.showError("Select a patient first."); return; }
        try {
            Result result = patientService.setActive(id, active);
            if (!result.isSuccess()) { view.showError(result.getMessage()); return; }
            loadPatients();
            view.showMessage("Patient " + id + (active ? " activated." : " deactivated."));
        } catch (StorageException | RuntimeException ex) {
            view.showError(message(ex, "Could not update the patient."));
        }
    }

    public void onSearch() {
        Result result = patientService.search(view.getSearchKeyword());
        if (result.isSuccess()) {
            view.showPatients(TypedLists.copyOf(result.getData(), Patient.class));
        } else {
            view.showError(result.getMessage());
        }
    }

    public void loadPatients() {
        Result result = patientService.getAll();
        if (result.isSuccess()) {
            view.showPatients(TypedLists.copyOf(result.getData(), Patient.class));
        } else {
            view.showError(result.getMessage());
        }
    }

    private static String message(Exception exception, String fallback) {
        return exception.getMessage() == null ? fallback : exception.getMessage();
    }
}

