package security;

import common.NamedValue;

public final class Permission extends NamedValue {

    // Patients
    public static final Permission PATIENT_VIEW = new Permission("PATIENT_VIEW");
    public static final Permission PATIENT_REGISTER = new Permission("PATIENT_REGISTER");
    public static final Permission PATIENT_EDIT = new Permission("PATIENT_EDIT");

    // Doctors and departments
    public static final Permission DOCTOR_VIEW = new Permission("DOCTOR_VIEW");
    public static final Permission DOCTOR_MANAGE = new Permission("DOCTOR_MANAGE");
    public static final Permission DEPARTMENT_MANAGE = new Permission("DEPARTMENT_MANAGE");

    // Appointments
    public static final Permission APPOINTMENT_VIEW = new Permission("APPOINTMENT_VIEW");
    public static final Permission APPOINTMENT_BOOK = new Permission("APPOINTMENT_BOOK");
    public static final Permission APPOINTMENT_RESCHEDULE = new Permission("APPOINTMENT_RESCHEDULE");
    public static final Permission APPOINTMENT_CANCEL = new Permission("APPOINTMENT_CANCEL");
    public static final Permission APPOINTMENT_MARK_NO_SHOW = new Permission("APPOINTMENT_MARK_NO_SHOW");

    // Check-in and queue
    public static final Permission CHECK_IN = new Permission("CHECK_IN");
    public static final Permission QUEUE_VIEW = new Permission("QUEUE_VIEW");
    public static final Permission QUEUE_MANAGE = new Permission("QUEUE_MANAGE");
    public static final Permission QUEUE_CALL_NEXT = new Permission("QUEUE_CALL_NEXT");

    // Consultation
    public static final Permission CONSULTATION_VIEW = new Permission("CONSULTATION_VIEW");
    public static final Permission CONSULTATION_RECORD = new Permission("CONSULTATION_RECORD");
    public static final Permission TEST_REQUEST = new Permission("TEST_REQUEST");
    public static final Permission PRESCRIPTION_CREATE = new Permission("PRESCRIPTION_CREATE");
    public static final Permission VISIT_COMPLETE = new Permission("VISIT_COMPLETE");

    // Pharmacy
    public static final Permission PRESCRIPTION_VIEW = new Permission("PRESCRIPTION_VIEW");
    public static final Permission MEDICATION_DISPENSE = new Permission("MEDICATION_DISPENSE");
    public static final Permission INVENTORY_VIEW = new Permission("INVENTORY_VIEW");
    public static final Permission INVENTORY_MANAGE = new Permission("INVENTORY_MANAGE");

    // Billing
    public static final Permission INVOICE_VIEW = new Permission("INVOICE_VIEW");
    public static final Permission INVOICE_CREATE = new Permission("INVOICE_CREATE");
    public static final Permission PAYMENT_RECORD = new Permission("PAYMENT_RECORD");

    // Dashboard and reports
    public static final Permission DASHBOARD_VIEW = new Permission("DASHBOARD_VIEW");
    public static final Permission REPORT_VIEW = new Permission("REPORT_VIEW");
    public static final Permission BILLING_REPORT_VIEW = new Permission("BILLING_REPORT_VIEW");

    // Administration
    public static final Permission USER_MANAGE = new Permission("USER_MANAGE");
    public static final Permission SYSTEM_CONFIGURE = new Permission("SYSTEM_CONFIGURE");

    private static final Permission[] VALUES = {
        PATIENT_VIEW, PATIENT_REGISTER, PATIENT_EDIT, DOCTOR_VIEW, DOCTOR_MANAGE, DEPARTMENT_MANAGE,
        APPOINTMENT_VIEW, APPOINTMENT_BOOK, APPOINTMENT_RESCHEDULE, APPOINTMENT_CANCEL,
        APPOINTMENT_MARK_NO_SHOW, CHECK_IN, QUEUE_VIEW, QUEUE_MANAGE, QUEUE_CALL_NEXT,
        CONSULTATION_VIEW, CONSULTATION_RECORD, TEST_REQUEST, PRESCRIPTION_CREATE, VISIT_COMPLETE,
        PRESCRIPTION_VIEW, MEDICATION_DISPENSE, INVENTORY_VIEW, INVENTORY_MANAGE, INVOICE_VIEW,
        INVOICE_CREATE, PAYMENT_RECORD, DASHBOARD_VIEW, REPORT_VIEW, BILLING_REPORT_VIEW,
        USER_MANAGE, SYSTEM_CONFIGURE
    };

    private Permission(String name) {
        super(name);
    }

    public static Permission[] values() {
        return VALUES.clone();
    }

    public static Permission valueOf(String name) {
        return (Permission) NamedValue.valueOf(name, VALUES, "Permission");
    }
}
