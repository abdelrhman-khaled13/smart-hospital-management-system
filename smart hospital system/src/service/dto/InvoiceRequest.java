package service.dto;

import common.Money;
import java.util.Arrays;
import java.util.Objects;


public record InvoiceRequest(String appointmentId, InvoiceItemDraft[] additionalItems, Money discount, boolean syncExisting) {
    public InvoiceRequest(String appointmentId, InvoiceItemDraft[] additionalItems, Money discount) {
        this(appointmentId, additionalItems, discount, false);
    }

    public static InvoiceRequest syncMedicines(String appointmentId) {
        return new InvoiceRequest(appointmentId, null, Money.ZERO, true);
    }


    public InvoiceRequest {
        additionalItems = copyItems(additionalItems);
    }

    @Override
    public InvoiceItemDraft[] additionalItems() {
        return additionalItems.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InvoiceRequest)) {
            return false;
        }
        InvoiceRequest other = (InvoiceRequest) o;
        return Objects.equals(appointmentId, other.appointmentId)
                && Arrays.equals(additionalItems, other.additionalItems)
                && Objects.equals(discount, other.discount)
                && syncExisting == other.syncExisting;
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(appointmentId, discount);
        result = 31 * result + Arrays.hashCode(additionalItems);
        return 31 * result + Boolean.hashCode(syncExisting);
    }

    @Override
    public String toString() {
        return "InvoiceRequest[appointmentId=" + appointmentId
                + ", additionalItems=" + Arrays.toString(additionalItems)
                + ", discount=" + discount
                + ", syncExisting=" + syncExisting
                + "]";
    }

    private static InvoiceItemDraft[] copyItems(InvoiceItemDraft[] source) {
        if (source == null) {
            return new InvoiceItemDraft[0];
        }
        InvoiceItemDraft[] copy = new InvoiceItemDraft[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Objects.requireNonNull(source[i], "additionalItems element");
        }
        return copy;
    }
}
