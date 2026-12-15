package com.careflow.ui.screen.patients;

import com.careflow.domain.people.Patient;

/**
 * BONUS PATTERN (Adapter).
 *
 */
public class PatientTableAdapter {

    public Object[] toRow(Patient patient) {
        Object[] row = new Object[6];
        row[0] = patient.getId();
        row[1] = patient.getName();
        row[2] = patient.getPhone();
        row[3] = patient.getDateOfBirth();
        row[4] = patient.getAddress();

        if (patient.isActive()) {
            row[5] = "Active";
        } else {
            row[5] = "Inactive";
        }

        return row;
    }
}
