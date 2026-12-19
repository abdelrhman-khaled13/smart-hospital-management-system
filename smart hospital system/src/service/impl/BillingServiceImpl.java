package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Money;
import common.Result;
import common.StorageException;
import data.Entity;
import data.Store;
import data.UnitOfWork;
import domain.billing.InvoiceStatus;
import domain.billing.PaymentMethod;
import domain.people.Doctor;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import events.EventBus;
import events.types.PaymentRecorded;
import service.BillingService;
import service.dto.InvoiceItemDraft;
import service.dto.InvoiceItemView;
import service.dto.InvoiceQuery;
import service.dto.InvoiceRequest;
import service.dto.InvoiceSnapshot;
import service.dto.PaymentRequest;
import service.dto.PaymentView;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BillingServiceImpl implements BillingService {
    public static final FlatRowCodec INVOICE_CODEC = new FlatRowCodec("id", "appointmentId", "patientId", "subtotal", "discount", "total", "paid", "status", "createdAt");
    public static final FlatRowCodec ITEM_CODEC = new FlatRowCodec("id", "invoiceId", "description", "quantity", "unitPrice", "amount");
    public static final FlatRowCodec PAYMENT_CODEC = new FlatRowCodec("id", "invoiceId", "amount", "method", "recordedAt");

    private final Store invoices;
    private final Store items;
    private final Store payments;
    private final Store appointments;
    private final Store doctors;
    private final UnitOfWork unitOfWork;
    private final EventBus events;
    private final IdGenerator ids;
    private final MedicationChargeLedger charges;

    public BillingServiceImpl(Store invoices, Store items, Store payments, Store appointments, Store doctors,
                              UnitOfWork unitOfWork, EventBus events, IdGenerator ids) {
        this(invoices, items, payments, appointments, doctors, null, unitOfWork, events, ids);
    }

    public BillingServiceImpl(Store invoices, Store items, Store payments, Store appointments, Store doctors,
                              MedicationChargeLedger charges, UnitOfWork unitOfWork, EventBus events, IdGenerator ids) {
        if (invoices == null || items == null || payments == null || appointments == null || doctors == null
                || unitOfWork == null || events == null || ids == null)
            throw new IllegalArgumentException("Billing service dependencies are required.");
        this.invoices = invoices; this.items = items; this.payments = payments; this.appointments = appointments;
        this.doctors = doctors; this.unitOfWork = unitOfWork; this.events = events; this.ids = ids; this.charges = charges;
    }

    @Override public Result createInvoice(InvoiceRequest request) throws StorageException {
        if (request == null || request.appointmentId() == null || request.appointmentId().isBlank())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Appointment id is required to create an invoice.");
        Appointment appointment = findAppointment(request.appointmentId());
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "Appointment was not found.");
        if (appointment.getStatus() != AppointmentStatus.COMPLETED)
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "An invoice can be created only after the visit is completed.");
        StoredRow existing = invoiceForAppointment(appointment.getId());
        if (existing != null) {
            if (request.syncExisting()) return syncMedicines(existing);
            return Result.fail(ErrorCode.DUPLICATE_ENTRY, "This appointment already has an invoice.");
        }
        if (request.syncExisting()) return Result.fail(ErrorCode.NOT_FOUND, "Create an invoice for this visit first.");
        List<StoredRow> medicineCharges;
        try { medicineCharges = charges == null ? List.of() : charges.unbilled(appointment.getId()); }
        catch (IllegalArgumentException | ArithmeticException ex) { return Result.fail(ErrorCode.VALIDATION_FAILED, ex.getMessage()); }

        List<StoredRow> newItems = new ArrayList<>();
        Doctor doctor = findDoctor(appointment.getDoctorId());
        if (doctor != null && doctor.getConsultationFee() != null && doctor.getConsultationFee().isPositive())
            newItems.add(newItem("Consultation fee", 1, doctor.getConsultationFee()));
        for (InvoiceItemDraft draft : request.additionalItems()) {
            String invalid = validateItem(draft);
            if (invalid != null) return Result.fail(ErrorCode.VALIDATION_FAILED, invalid);
            newItems.add(newItem(draft.description().trim(), draft.quantity(), draft.unitPrice()));
        }
        for (StoredRow charge : medicineCharges)
            newItems.add(newItem(MedicationChargeLedger.description(charge), Integer.parseInt(charge.get(6)), Money.parse(charge.get(7))));
        Money subtotal = sumItems(newItems);
        Money discount = request.discount() == null ? Money.ZERO : request.discount();
        if (discount.isNegative() || discount.isGreaterThan(subtotal))
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Discount must be non-negative and cannot exceed the invoice subtotal.");
        Money total;
        try { total = subtotal.subtract(discount); }
        catch (ArithmeticException e) { return Result.fail(ErrorCode.VALIDATION_FAILED, "Invoice amount is outside the supported range."); }

        String invoiceId = ids.next("INV");
        for (int i = 0; i < newItems.size(); i++) {
            StoredRow item = newItems.get(i);
            newItems.set(i, new StoredRow(ids.next("ITM"), invoiceId, item.get(2), item.get(3), item.get(4), item.get(5)));
        }
        StoredRow invoice = new StoredRow(invoiceId, appointment.getId(), appointment.getPatientId(), subtotal.toPlainString(),
                discount.toPlainString(), total.toPlainString(), Money.ZERO.toPlainString(),
                InvoiceStatus.UNPAID.name(), LocalDateTime.now().toString());
        unitOfWork.execute(() -> {
            invoices.save(invoice);
            for (Object item : newItems) items.save((StoredRow) item);
            for (StoredRow charge : medicineCharges) charges.markBilled(charge, invoiceId);
        });
        return Result.ok(snapshot(invoice));
    }

    private StoredRow invoiceForAppointment(String appointmentId) {
        for (Entity value : invoices.findAll()) {
            StoredRow row = (StoredRow) value;
            if (appointmentId.equals(row.get(1))) return row;
        }
        return null;
    }

    private Result syncMedicines(StoredRow invoice) throws StorageException {
        if (charges == null) return Result.fail(ErrorCode.VALIDATION_FAILED, "Medicine charges are unavailable.");
        List<StoredRow> unbilled;
        try { unbilled = charges.unbilled(invoice.get(1)); }
        catch (IllegalArgumentException | ArithmeticException ex) { return Result.fail(ErrorCode.VALIDATION_FAILED, ex.getMessage()); }
        if (unbilled.isEmpty()) return Result.ok(snapshot(invoice));
        StoredRow[] updated = {invoice};
        unitOfWork.execute(() -> {
            for (StoredRow charge : unbilled) updated[0] = attachCharge(updated[0], charge);
        });
        return Result.ok(snapshot(updated[0]));
    }

    // Called inside the dispensing transaction so stock, charges and invoice stay together.
    void recordDispense(String appointmentId, String prescriptionId, String itemId, String medicationId,
                        String name, int quantity, Money price) {
        if (charges == null) return;
        StoredRow charge = charges.record(appointmentId, prescriptionId, itemId, medicationId, name, quantity, price, "DISPENSE_PRICE");
        StoredRow invoice = invoiceForAppointment(appointmentId);
        if (invoice != null) attachCharge(invoice, charge);
    }

    private StoredRow attachCharge(StoredRow invoice, StoredRow charge) {
        int quantity = Integer.parseInt(charge.get(6));
        Money price = money(charge.get(7));
        Money amount = MedicationChargeLedger.amount(charge);
        StoredRow item = new StoredRow(ids.next("ITM"), invoice.getId(), MedicationChargeLedger.description(charge),
                String.valueOf(quantity), price.toPlainString(), amount.toPlainString());
        Money subtotal = money(invoice.get(3)).add(amount);
        Money total = subtotal.subtract(money(invoice.get(4)));
        StoredRow updated = invoice.with(3, subtotal.toPlainString()).with(5, total.toPlainString())
                .with(7, status(total, money(invoice.get(6))).name());
        items.save(item);
        invoices.save(updated);
        charges.markBilled(charge, invoice.getId());
        return updated;
    }

    @Override public Result addItem(String invoiceId, InvoiceItemDraft draft) throws StorageException {
        StoredRow invoice = findInvoice(invoiceId);
        if (invoice == null) return Result.fail(ErrorCode.NOT_FOUND, "Invoice was not found.");
        if (InvoiceStatus.PAID.name().equals(invoice.get(7))) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "A paid invoice cannot be changed.");
        String invalid = validateItem(draft);
        if (invalid != null) return Result.fail(ErrorCode.VALIDATION_FAILED, invalid);
        StoredRow item = newItem(draft.description().trim(), draft.quantity(), draft.unitPrice());
        item = new StoredRow(ids.next("ITM"), invoice.getId(), item.get(2), item.get(3), item.get(4), item.get(5));
        Money subtotal = money(invoice.get(3)).add(money(item.get(5)));
        Money total = subtotal.subtract(money(invoice.get(4)));
        if (total.isLessThan(money(invoice.get(6)))) return Result.fail(ErrorCode.INVALID_PAYMENT, "The new invoice total cannot be less than the amount already paid.");
        StoredRow updated = invoice.with(3, subtotal.toPlainString()).with(5, total.toPlainString())
                .with(7, status(total, money(invoice.get(6))).name());
        StoredRow added = item;
        unitOfWork.execute(() -> { items.save(added); invoices.save(updated); });
        return Result.ok(snapshot(updated));
    }

    @Override public Result applyDiscount(String invoiceId, Money discount) throws StorageException {
        StoredRow invoice = findInvoice(invoiceId);
        if (invoice == null) return Result.fail(ErrorCode.NOT_FOUND, "Invoice was not found.");
        if (InvoiceStatus.PAID.name().equals(invoice.get(7))) return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "A paid invoice cannot be changed.");
        if (discount == null || discount.isNegative() || discount.isGreaterThan(money(invoice.get(3))))
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Discount must be non-negative and cannot exceed the subtotal.");
        Money total = money(invoice.get(3)).subtract(discount);
        Money paid = money(invoice.get(6));
        if (total.isLessThan(paid)) return Result.fail(ErrorCode.INVALID_PAYMENT, "Discount cannot reduce the total below payments already recorded.");
        StoredRow updated = invoice.with(4, discount.toPlainString()).with(5, total.toPlainString())
                .with(7, status(total, paid).name());
        unitOfWork.execute(() -> invoices.save(updated));
        return Result.ok(snapshot(updated));
    }

    @Override public Result recordPayment(PaymentRequest request) throws StorageException {
        if (request == null || request.invoiceId() == null || request.invoiceId().isBlank()
                || request.amount() == null || request.method() == null)
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Invoice, amount and payment method are required.");
        if (!request.amount().isPositive()) return Result.fail(ErrorCode.INVALID_PAYMENT, "Payment amount must be greater than zero.");
        StoredRow invoice = findInvoice(request.invoiceId());
        if (invoice == null) return Result.fail(ErrorCode.NOT_FOUND, "Invoice was not found.");
        Money total = money(invoice.get(5));
        Money paid = money(invoice.get(6));
        Money remaining = total.subtract(paid);
        if (!request.amount().isPositive() || request.amount().isGreaterThan(remaining))
            return Result.fail(ErrorCode.INVALID_PAYMENT, "Payment exceeds the outstanding balance of " + remaining + ".");
        Money updatedPaid = paid.add(request.amount());
        StoredRow updatedInvoice = invoice.with(6, updatedPaid.toPlainString()).with(7, status(total, updatedPaid).name());
        String paymentId = ids.next("PAY");
        StoredRow payment = new StoredRow(paymentId, invoice.getId(), request.amount().toPlainString(),
                request.method().name(), LocalDateTime.now().toString());
        unitOfWork.execute(() -> { payments.save(payment); invoices.save(updatedInvoice); });
        events.publish(new PaymentRecorded(invoice.getId(), paymentId, request.amount()));
        return Result.ok(new PaymentView(paymentId, invoice.getId(), request.amount(), request.method(), LocalDateTime.parse(payment.get(4))));
    }

    @Override public Result getInvoice(String invoiceId) {
        StoredRow row = findInvoice(invoiceId);
        return row == null ? Result.fail(ErrorCode.NOT_FOUND, "Invoice was not found.") : Result.ok(snapshot(row));
    }

    @Override public Result invoicesForPatient(String patientId) {
        if (patientId == null || patientId.isBlank()) return Result.fail(ErrorCode.VALIDATION_FAILED, "Patient id is required.");
        List<InvoiceSnapshot> result = new ArrayList<>();
        for (Object value : invoices.findAll()) {
            StoredRow row = (StoredRow) value;
            if (patientId.equals(row.get(2))) result.add(snapshot(row));
        }
        return Result.ok(result);
    }

    @Override public Result search(InvoiceQuery query) {
        InvoiceQuery actual = query == null ? InvoiceQuery.all() : query;
        if (actual.from() != null && actual.to() != null && actual.from().isAfter(actual.to()))
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Start date must not be after end date.");
        List<InvoiceSnapshot> result = new ArrayList<>();
        for (Object value : invoices.findAll()) {
            StoredRow row = (StoredRow) value;
            if (actual.patientId() != null && !actual.patientId().equals(row.get(2))) continue;
            if (actual.status() != null && !actual.status().name().equals(row.get(7))) continue;
            LocalDateTime created = LocalDateTime.parse(row.get(8));
            if (actual.from() != null && created.toLocalDate().isBefore(actual.from())) continue;
            if (actual.to() != null && created.toLocalDate().isAfter(actual.to())) continue;
            result.add(snapshot(row));
        }
        return Result.ok(result);
    }

    @Override public Result paymentHistory(String invoiceId) {
        if (findInvoice(invoiceId) == null) return Result.fail(ErrorCode.NOT_FOUND, "Invoice was not found.");
        List<PaymentView> result = new ArrayList<>();
        for (Object value : payments.findAll()) {
            StoredRow row = (StoredRow) value;
            if (invoiceId.equals(row.get(1))) result.add(toPayment(row));
        }
        return Result.ok(result);
    }

    @Override public Result outstandingBalance(String patientId) {
        if (patientId == null || patientId.isBlank()) return Result.fail(ErrorCode.VALIDATION_FAILED, "Patient id is required.");
        Money balance = Money.ZERO;
        for (Object value : invoices.findAll()) {
            StoredRow invoice = (StoredRow) value;
            if (patientId.equals(invoice.get(2))) balance = balance.add(money(invoice.get(5)).subtract(money(invoice.get(6))));
        }
        return Result.ok(balance);
    }

    private InvoiceSnapshot snapshot(StoredRow row) {
        List<InvoiceItemView> found = new ArrayList<>();
        for (Object value : items.findAll()) {
            StoredRow item = (StoredRow) value;
            if (row.getId().equals(item.get(1))) found.add(new InvoiceItemView(item.getId(), item.get(2),
                    intValue(item.get(3)), money(item.get(4)), money(item.get(5))));
        }
        InvoiceItemView[] itemViews = found.toArray(new InvoiceItemView[0]);
        return new InvoiceSnapshot(row.getId(), row.get(1), row.get(2), InvoiceStatus.valueOf(row.get(7)),
                money(row.get(3)), money(row.get(4)), money(row.get(5)), money(row.get(6)),
                LocalDateTime.parse(row.get(8)), itemViews);
    }
    private PaymentView toPayment(StoredRow row) {
        return new PaymentView(row.getId(), row.get(1), money(row.get(2)), PaymentMethod.valueOf(row.get(3)), LocalDateTime.parse(row.get(4)));
    }
    private StoredRow newItem(String description, int quantity, Money unitPrice) {
        Money amount = unitPrice.multiply(quantity);
        return new StoredRow("TEMP", "", description, String.valueOf(quantity), unitPrice.toPlainString(), amount.toPlainString());
    }
    private String validateItem(InvoiceItemDraft item) {
        if (item == null || item.description() == null || item.description().isBlank() || item.quantity() <= 0
                || item.unitPrice() == null || item.unitPrice().isNegative()) return "Each invoice item needs a description, positive quantity and non-negative price.";
        try { item.unitPrice().multiply(item.quantity()); }
        catch (ArithmeticException e) { return "Invoice item amount is outside the supported range."; }
        return null;
    }
    private Money sumItems(List<StoredRow> rows) {
        Money subtotal = Money.ZERO;
        for (StoredRow row : rows) subtotal = subtotal.add(money(row.get(5)));
        return subtotal;
    }
    private StoredRow findInvoice(String id) {
        if (id == null || id.isBlank()) return null;
        Optional<Entity> value = invoices.findById(id.trim());
        return value.isPresent() ? (StoredRow) value.get() : null;
    }
    private Appointment findAppointment(String id) {
        Optional<Entity> value = appointments.findById(id.trim());
        return value.isPresent() ? (Appointment) value.get() : null;
    }
    private Doctor findDoctor(String id) {
        Optional<Entity> value = doctors.findById(id);
        return value.isPresent() ? (Doctor) value.get() : null;
    }
    private static InvoiceStatus status(Money total, Money paid) {
        if (paid.isGreaterThan(total) || paid.equals(total)) return InvoiceStatus.PAID;
        return paid.isPositive() ? InvoiceStatus.PARTIALLY_PAID : InvoiceStatus.UNPAID;
    }
    private static Money money(String value) { return Money.parse(value); }
    private static int intValue(String value) { return Integer.parseInt(value); }
}
