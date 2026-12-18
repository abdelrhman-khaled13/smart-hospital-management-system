package domain.billing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import common.Result;
import org.junit.jupiter.api.Test;

/**
 * Tests for the InvoiceBuilder.
 * Wrong cases must return Result.fail (no exceptions).
 */
public class InvoiceBuilderTest {

    // a builder with correct data, and we start from it in every test
    private InvoiceBuilder validBuilder() {
        return new InvoiceBuilder()
                .invoiceId("INV1")
                .forPatient("P1")
                .addItem("Consultation Fee", 500)
                .addItem("ECG", 250);
    }

    @Test
    public void validInvoiceIsBuilt() {
        Result<Invoice> result = validBuilder().discount(50).build();

        assertTrue(result.isSuccess());
        Invoice invoice = result.getData();
        assertEquals("P1", invoice.getPatientId());
        assertEquals(2, invoice.getItems().size());
        // 500 + 250 - 50 = 700
        assertEquals(700.0, invoice.getTotal().getAmount(), 0.001);
        assertEquals(0.0, invoice.getPaidAmount().getAmount(), 0.001);
        assertEquals(Invoice.InvoiceStatus.UNPAID, invoice.getStatus());
    }

    @Test
    public void invoiceWithoutDiscountKeepsFullTotal() {
        Result<Invoice> result = validBuilder().build();

        assertTrue(result.isSuccess());
        assertEquals(750.0, result.getData().getTotal().getAmount(), 0.001);
    }

    @Test
    public void missingPatientIsRejected() {
        Result<Invoice> result = new InvoiceBuilder()
                .addItem("Consultation Fee", 500)
                .build();

        assertFalse(result.isSuccess());
        assertEquals("Patient ID is required for invoice.", result.getMessage());
    }

    @Test
    public void blankPatientIsRejected() {
        Result<Invoice> result = new InvoiceBuilder()
                .forPatient("   ")
                .addItem("Consultation Fee", 500)
                .build();

        assertFalse(result.isSuccess());
    }

    @Test
    public void invoiceWithoutItemsIsRejected() {
        Result<Invoice> result = new InvoiceBuilder()
                .forPatient("P1")
                .build();

        assertFalse(result.isSuccess());
        assertEquals("Invoice must have at least one item.", result.getMessage());
    }

    @Test
    public void negativeDiscountIsRejected() {
        Result<Invoice> result = validBuilder().discount(-10).build();

        assertFalse(result.isSuccess());
        assertEquals("Discount cannot be negative.", result.getMessage());
    }

    @Test
    public void negativeItemAmountIsRejected() {
        Result<Invoice> result = validBuilder().addItem("Wrong item", -20).build();

        assertFalse(result.isSuccess());
        assertEquals("Invoice item amount is invalid.", result.getMessage());
    }

    // ---------- boundary cases ----------

    @Test
    public void discountEqualToSubtotalGivesZeroTotal() {
        // discount equals the subtotal exactly, so the total is zero (allowed)
        Result<Invoice> result = validBuilder().discount(750).build();

        assertTrue(result.isSuccess());
        assertEquals(0.0, result.getData().getTotal().getAmount(), 0.001);
    }

    @Test
    public void discountBiggerThanSubtotalIsRejected() {
        // discount is bigger than the subtotal by one pound, must be rejected
        Result<Invoice> result = validBuilder().discount(751).build();

        assertFalse(result.isSuccess());
        assertEquals("Total cannot be negative.", result.getMessage());
    }

    @Test
    public void zeroAmountItemIsAllowed() {
        // an item with zero amount (for example a free service) is allowed
        Result<Invoice> result = new InvoiceBuilder()
                .forPatient("P1")
                .addItem("Free check", 0)
                .build();

        assertTrue(result.isSuccess());
    }
}
