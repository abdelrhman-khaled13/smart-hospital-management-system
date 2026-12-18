package domain.billing;

import common.NamedValue;

public final class PaymentMethod extends NamedValue {
    public static final PaymentMethod CASH = new PaymentMethod("CASH");
    public static final PaymentMethod CARD = new PaymentMethod("CARD");
    public static final PaymentMethod INSURANCE = new PaymentMethod("INSURANCE");
    public static final PaymentMethod BANK_TRANSFER = new PaymentMethod("BANK_TRANSFER");

    private static final PaymentMethod[] VALUES = {CASH, CARD, INSURANCE, BANK_TRANSFER};

    private PaymentMethod(String name) {
        super(name);
    }

    public static PaymentMethod[] values() {
        return VALUES.clone();
    }

    public static PaymentMethod valueOf(String name) {
        return (PaymentMethod) NamedValue.valueOf(name, VALUES, "PaymentMethod");
    }
}
