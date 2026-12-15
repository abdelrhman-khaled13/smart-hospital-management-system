package com.careflow.ui.screen.patients;

import com.careflow.common.Result;
import com.careflow.common.ValidationResult;
import com.careflow.domain.people.Patient;
import com.careflow.domain.people.PatientValidator;
import com.careflow.service.PatientService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

            Result<Patient> result = patientService.register(patient);

            if (result.isSuccess()) {
                idCounter = idCounter + 1; //
                view.showMessage("Patient saved: " + result.getData().getId());
                view.clearForm();
                loadPatients();
            } else {
                view.showError(result.getMessage());
            }

        } catch (Exception ex) {
            view.showError("Invalid input. Check date format (yyyy-MM-dd).");
        }
    }

    public void onSearch() {
        Result<List<Patient>> result = patientService.search(view.getSearchKeyword());
        if (result.isSuccess()) {
            view.showPatients(result.getData());
        } else {
            view.showError(result.getMessage());
        }
    }

    public void loadPatients() {
        Result<List<Patient>> result = patientService.getAll();
        if (result.isSuccess()) {
            view.showPatients(result.getData());
        } else {
            view.showError(result.getMessage());
            view.showPatients(new ArrayList<Patient>());
        }
    }
}

