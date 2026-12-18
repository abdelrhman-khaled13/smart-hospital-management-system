package domain.billing;

import common.Money;
import data.Entity;
import java.time.LocalDateTime;

public class Payment implements Entity {
    private String id;
    private String invoiceId;
    private Money amount;
    private LocalDateTime paidAt;
    private String method; // CASH / CARD etc.

    public Payment() {
        this.paidAt = LocalDateTime.now();
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }

    public Money getAmount() { return amount; }
    public void setAmount(Money amount) { this.amount = amount; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}
