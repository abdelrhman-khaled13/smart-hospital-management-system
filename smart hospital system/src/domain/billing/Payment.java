package domain.billing;

public class Payment {
    private String invoiceId;
    private double amount;

    public Payment() {
    }

    public Payment(String invoiceId, double amount) {
        this.invoiceId = invoiceId;
        this.amount = amount;
    }

    public String getInvoiceId() { return invoiceId; }
    public double getAmount() { return amount; }
}
