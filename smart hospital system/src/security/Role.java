package security;

import common.NamedValue;

import java.util.ArrayList;
import java.util.List;

import static security.Permission.*;


public final class Role extends NamedValue {

    public static final Role ADMINISTRATOR =
            new Role("ADMINISTRATOR", "Administrator", Permission.values());

    public static final Role RECEPTIONIST = new Role("RECEPTIONIST", "Receptionist",
            PATIENT_VIEW, PATIENT_REGISTER, PATIENT_EDIT, DOCTOR_VIEW,
            APPOINTMENT_VIEW, APPOINTMENT_BOOK, APPOINTMENT_RESCHEDULE, APPOINTMENT_CANCEL,
            APPOINTMENT_MARK_NO_SHOW, CHECK_IN, QUEUE_VIEW, QUEUE_MANAGE, DASHBOARD_VIEW);

    public static final Role DOCTOR = new Role("DOCTOR", "Doctor",
            include(RECEPTIONIST.permissions(), QUEUE_CALL_NEXT, CONSULTATION_VIEW,
                    CONSULTATION_RECORD, TEST_REQUEST, PRESCRIPTION_CREATE,
                    PRESCRIPTION_VIEW, INVENTORY_VIEW, VISIT_COMPLETE, DASHBOARD_VIEW));

    public static final Role PHARMACIST = new Role("PHARMACIST", "Pharmacist",
            PATIENT_VIEW, PRESCRIPTION_VIEW, MEDICATION_DISPENSE, INVENTORY_VIEW,
            INVENTORY_MANAGE, DASHBOARD_VIEW);

    public static final Role ACCOUNTANT = new Role("ACCOUNTANT", "Accountant",
            PATIENT_VIEW, APPOINTMENT_VIEW, INVOICE_VIEW, INVOICE_CREATE, PAYMENT_RECORD,
            BILLING_REPORT_VIEW, DASHBOARD_VIEW);

    private static final Role[] VALUES = {ADMINISTRATOR, RECEPTIONIST, DOCTOR, PHARMACIST, ACCOUNTANT};

    private final String displayName;
    private final Permission[] permissions;

    private Role(String name, String displayName, Permission... permissions) {
        super(name);
        this.displayName = displayName;
        this.permissions = permissions.clone();
    }

    public static Role[] values() {
        return VALUES.clone();
    }

    public static Role valueOf(String name) {
        return (Role) NamedValue.valueOf(name, VALUES, "Role");
    }

    public String displayName() {
        return displayName;
    }

    public Permission[] permissions() {
        return permissions.clone();
    }

    public boolean can(Permission permission) {
        if (permission == null) {
            return false;
        }
        for (Permission granted : permissions) {
            if (granted.equals(permission)) {
                return true;
            }
        }
        return false;
    }

    private static Permission[] include(Permission[] existing, Permission... additional) {
        List<Permission> permissions = new ArrayList<>(List.of(existing));
        for (Permission permission : additional) {
            if (!permissions.contains(permission)) permissions.add(permission);
        }
        return permissions.toArray(new Permission[0]);
    }
}
