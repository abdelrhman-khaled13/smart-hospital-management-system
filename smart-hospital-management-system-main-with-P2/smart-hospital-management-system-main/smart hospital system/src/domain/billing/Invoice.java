package domain.billing;

import common.Money;
import data.Entity;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Invoice implements Entity {
    public enum InvoiceStatus {
        UNPAID,
        PARTIALLY_PAID,
        PAID
    }

    private String id;
    private String patientId;
    private String appointmentId;
    private LocalDateTime createdAt;
    private List<InvoiceItem> items = new ArrayList<InvoiceItem>();
    private Money discount = Money.zero();
    private Money total = Money.zero();
    private Money paidAmount = Money.zero();
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    public Invoice() {
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<InvoiceItem> getItems() { return items; }
    public void addItem(InvoiceItem item) { this.items.add(item); }

    public Money getDiscount() { return discount; }
    public void setDiscount(Money discount) { this.discount = discount; }

    public Money getTotal() { return total; }
    public void setTotal(Money total) { this.total = total; }

    public Money getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Money paidAmount) { this.paidAmount = paidAmount; }

    public InvoiceStatus getStatus() { return status; }
    public void setStatus(InvoiceStatus status) { this.status = status; }

    public Money getRemainingAmount() {
        return total.subtract(paidAmount);
    }

    // Returns false when payment is not valid.
    public boolean applyPayment(Money amount) {
        if (amount == null) {
            return false;
        }
        if (amount.isNegative()) {
            return false;
        }
        if (amount.getAmount() == 0) {
            return false;
        }

        double remaining = getRemainingAmount().getAmount();
        if (amount.getAmount() > remaining) {
            return false;
        }

        this.paidAmount = this.paidAmount.add(amount);

        double newRemaining = getRemainingAmount().getAmount();
        if (newRemaining <= 0.0001) {
            this.status = InvoiceStatus.PAID;
            this.paidAmount = this.total;
        } else {
            this.status = InvoiceStatus.PARTIALLY_PAID;
        }

        return true;
    }
}
