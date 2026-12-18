package domain.billing;

import common.NamedValue;

public final class InvoiceStatus extends NamedValue {
    public static final InvoiceStatus UNPAID = new InvoiceStatus("UNPAID");
    public static final InvoiceStatus PARTIALLY_PAID = new InvoiceStatus("PARTIALLY_PAID");
    public static final InvoiceStatus PAID = new InvoiceStatus("PAID");

    private static final InvoiceStatus[] VALUES = {UNPAID, PARTIALLY_PAID, PAID};

    private InvoiceStatus(String name) {
        super(name);
    }

    public static InvoiceStatus[] values() {
        return VALUES.clone();
    }

    public static InvoiceStatus valueOf(String name) {
        return (InvoiceStatus) NamedValue.valueOf(name, VALUES, "InvoiceStatus");
    }
}
