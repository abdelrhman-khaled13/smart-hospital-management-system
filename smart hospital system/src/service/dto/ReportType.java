package service.dto;

import common.NamedValue;

public final class ReportType extends NamedValue {
    public static final ReportType FINANCIAL_SUMMARY = new ReportType("FINANCIAL_SUMMARY");
    public static final ReportType UNPAID_BALANCES = new ReportType("UNPAID_BALANCES");
    public static final ReportType APPOINTMENTS_BY_DOCTOR = new ReportType("APPOINTMENTS_BY_DOCTOR");
    public static final ReportType APPOINTMENTS_BY_DEPARTMENT = new ReportType("APPOINTMENTS_BY_DEPARTMENT");
    public static final ReportType CANCELLATIONS_AND_NO_SHOWS = new ReportType("CANCELLATIONS_AND_NO_SHOWS");
    public static final ReportType LOW_STOCK = new ReportType("LOW_STOCK");
    public static final ReportType DISPENSING_SUMMARY = new ReportType("DISPENSING_SUMMARY");

    private static final ReportType[] VALUES = {
        FINANCIAL_SUMMARY, UNPAID_BALANCES, APPOINTMENTS_BY_DOCTOR, APPOINTMENTS_BY_DEPARTMENT,
        CANCELLATIONS_AND_NO_SHOWS, LOW_STOCK, DISPENSING_SUMMARY
    };

    private ReportType(String name) {
        super(name);
    }

    public static ReportType[] values() {
        return VALUES.clone();
    }

    public static ReportType valueOf(String name) {
        return (ReportType) NamedValue.valueOf(name, VALUES, "ReportType");
    }
}
