package com.careflow.security;

/**
 * Every operation the system can refuse. One constant per user-visible capability, so a
 * Secured*Service proxy can guard each method with exactly one permission.
 * Owner: P1. Add a constant here, then grant it in {@link Role}; nothing else changes (OCP).
 */
public enum Permission {

    // Patients
    PATIENT_VIEW,
    PATIENT_REGISTER,
    PATIENT_EDIT,                // edit details and activate / deactivate

    // Doctors and departments
    DOCTOR_VIEW,
    DOCTOR_MANAGE,               // add / edit / deactivate doctors, schedules, fees
    DEPARTMENT_MANAGE,

    // Appointments
    APPOINTMENT_VIEW,
    APPOINTMENT_BOOK,
    APPOINTMENT_RESCHEDULE,
    APPOINTMENT_CANCEL,
    APPOINTMENT_MARK_NO_SHOW,

    // Check-in and queue
    CHECK_IN,
    QUEUE_VIEW,
    QUEUE_MANAGE,                // change priority, handle no-response
    QUEUE_CALL_NEXT,

    // Consultation
    CONSULTATION_VIEW,           // includes medical history
    CONSULTATION_RECORD,
    TEST_REQUEST,
    PRESCRIPTION_CREATE,
    VISIT_COMPLETE,

    // Pharmacy
    PRESCRIPTION_VIEW,
    MEDICATION_DISPENSE,
    INVENTORY_VIEW,
    INVENTORY_MANAGE,

    // Billing
    INVOICE_VIEW,
    INVOICE_CREATE,
    PAYMENT_RECORD,

    // Dashboard and reports
    DASHBOARD_VIEW,
    REPORT_VIEW,                 // operational reports
    BILLING_REPORT_VIEW,         // financial reports

    // Administration
    USER_MANAGE,
    SYSTEM_CONFIGURE
}
