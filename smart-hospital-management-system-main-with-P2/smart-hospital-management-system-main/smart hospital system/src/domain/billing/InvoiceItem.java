package domain.billing;

import common.Money;

public class InvoiceItem {
    private String description;
    private Money amount;

    public InvoiceItem() {}

    public InvoiceItem(String description, Money amount) {
        this.description = description;
        this.amount = amount;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Money getAmount() { return amount; }
    public void setAmount(Money amount) { this.amount = amount; }
}
