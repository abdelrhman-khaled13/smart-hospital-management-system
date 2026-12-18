package security;

import static security.Permission.*;


public enum Role {

    ADMINISTRATOR("Administrator",
            USER_MANAGE, SYSTEM_CONFIGURE, DOCTOR_MANAGE, DEPARTMENT_MANAGE, DOCTOR_VIEW,
            PATIENT_VIEW, APPOINTMENT_VIEW, QUEUE_VIEW, CONSULTATION_VIEW, PRESCRIPTION_VIEW,
            INVENTORY_VIEW, INVOICE_VIEW, DASHBOARD_VIEW, REPORT_VIEW, BILLING_REPORT_VIEW),

    RECEPTIONIST("Receptionist",
            PATIENT_VIEW, PATIENT_REGISTER, PATIENT_EDIT, DOCTOR_VIEW,
            APPOINTMENT_VIEW, APPOINTMENT_BOOK, APPOINTMENT_RESCHEDULE, APPOINTMENT_CANCEL,
            APPOINTMENT_MARK_NO_SHOW, CHECK_IN, QUEUE_VIEW, QUEUE_MANAGE, DASHBOARD_VIEW),

    DOCTOR("Doctor",
            PATIENT_VIEW, DOCTOR_VIEW, APPOINTMENT_VIEW, QUEUE_VIEW, QUEUE_CALL_NEXT,
            CONSULTATION_VIEW, CONSULTATION_RECORD, TEST_REQUEST, PRESCRIPTION_CREATE,
            PRESCRIPTION_VIEW, INVENTORY_VIEW, VISIT_COMPLETE, DASHBOARD_VIEW),

    PHARMACIST("Pharmacist",
            PATIENT_VIEW, PRESCRIPTION_VIEW, MEDICATION_DISPENSE, INVENTORY_VIEW,
            INVENTORY_MANAGE, DASHBOARD_VIEW),

    ACCOUNTANT("Accountant",
            PATIENT_VIEW, APPOINTMENT_VIEW, INVOICE_VIEW, INVOICE_CREATE, PAYMENT_RECORD,
            BILLING_REPORT_VIEW, DASHBOARD_VIEW);

    private final String displayName;
    private final Permission[] permissions;
    private final boolean[] allowed;

    Role(String displayName, Permission first, Permission... rest) {
        this.displayName = displayName;
        Permission[] allPermissions = Permission.values();
        boolean[] flags = new boolean[allPermissions.length];
        flags[first.ordinal()] = true;
        if (rest != null) {
            for (Permission permission : rest) {
                flags[permission.ordinal()] = true;
            }
        }
        int count = 0;
        for (boolean flag : flags) {
            if (flag) {
                count++;
            }
        }
        Permission[] unique = new Permission[count];
        int idx = 0;
        for (Permission permission : allPermissions) {
            if (flags[permission.ordinal()]) {
                unique[idx++] = permission;
            }
        }
        this.permissions = unique;
        this.allowed = flags;
    }

    public String displayName() {
        return displayName;
    }

    public Permission[] permissions() {
        return permissions.clone();
    }

    public boolean can(Permission permission) {
        return permission != null && allowed[permission.ordinal()];
    }
}
