package service.dto;

import domain.billing.InvoiceStatus;
import java.time.LocalDate;

public record InvoiceQuery(String patientId, InvoiceStatus status, LocalDate from, LocalDate to) {

    public static InvoiceQuery all() {
        return new InvoiceQuery(null, null, null, null);
    }
}
