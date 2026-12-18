package UI.patients;

import common.Result;
import common.TypedLists;
import common.StorageException;
import common.ValidationResult;
import domain.people.Patient;
import domain.people.PatientValidator;
import service.PatientService;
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

            LocalDate dob = LocalDate.parse(dobText); // format: yyyy-MM-dd

            Patient patient = new Patient();
            patient.setId("P" + idCounter);
            patient.setName(name);
            patient.setPhone(phone);
            patient.setAddress(address);
            patient.setEmergencyContact(emergency);
            patient.setDateOfBirth(dob);

            ValidationResult validationResult = validator.validate(patient);
            if (!validationResult.isValid()) {
                view.showError(validationResult.getFirstError());
                return;
            }

            Result result = patientService.register(patient);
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

