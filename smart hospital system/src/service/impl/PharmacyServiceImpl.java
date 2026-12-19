package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Money;
import common.Result;
import common.StorageException;
import data.Entity;
import data.Store;
import data.UnitOfWork;
import domain.scheduling.Appointment;
import events.EventBus;
import events.types.PrescriptionCreated;
import events.types.PrescriptionDispensed;
import events.types.StockLow;
import service.PharmacyService;
import service.dto.DispenseLine;
import service.dto.DispenseRequest;
import service.dto.MedicationDraft;
import service.dto.PrescriptionDraft;
import service.dto.PrescriptionLine;
import service.dto.PrescriptionReceipt;
import service.dto.PrescriptionDetails;
import service.dto.PrescriptionItemView;
import service.dto.PrescriptionSummary;
import service.dto.StockCheck;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PharmacyServiceImpl implements PharmacyService {
    public static final FlatRowCodec MEDICATION_CODEC = new FlatRowCodec("id", "name", "category", "stock", "reorderLevel", "unitPrice", "active");
    public static final FlatRowCodec PRESCRIPTION_CODEC = new FlatRowCodec("id", "consultationId", "appointmentId", "patientId", "status", "reason", "createdAt");
    public static final FlatRowCodec ITEM_CODEC = new FlatRowCodec("id", "prescriptionId", "medicationId", "dosage", "frequency", "durationDays", "quantity", "instructions", "dispensed");

    private final Store medications;
    private final Store prescriptions;
    private final Store items;
    private final Store consultations;
    private final Store appointments;
    private final UnitOfWork unitOfWork;
    private final EventBus events;
    private final IdGenerator ids;
    private final BillingServiceImpl billing;

    public PharmacyServiceImpl(Store medications, Store prescriptions, Store items, Store consultations,
                               Store appointments, UnitOfWork unitOfWork, EventBus events, IdGenerator ids) {
        this(medications, prescriptions, items, consultations, appointments, unitOfWork, events, ids, null);
    }

    public PharmacyServiceImpl(Store medications, Store prescriptions, Store items, Store consultations,
                               Store appointments, UnitOfWork unitOfWork, EventBus events, IdGenerator ids,
                               BillingServiceImpl billing) {
        if (medications == null || prescriptions == null || items == null || consultations == null
                || appointments == null || unitOfWork == null || events == null || ids == null)
            throw new IllegalArgumentException("Pharmacy service dependencies are required.");
        this.medications = medications; this.prescriptions = prescriptions; this.items = items;
        this.consultations = consultations; this.appointments = appointments; this.unitOfWork = unitOfWork;
        this.events = events; this.ids = ids; this.billing = billing;
    }

    @Override public Result createPrescription(PrescriptionDraft draft) throws StorageException {
        if (draft == null || draft.consultationId() == null || draft.consultationId().isBlank())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Consultation is required for a prescription.");
        StoredRow consultation = findConsultation(draft.consultationId().trim());
        if (consultation == null) return Result.fail(ErrorCode.NOT_FOUND, "Consultation was not found.");
        PrescriptionLine[] lines = draft.lines();
        if (lines.length == 0) return Result.fail(ErrorCode.VALIDATION_FAILED, "Add at least one prescription item.");
        Appointment appointment = findAppointment(consultation.get(1));
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "The consultation appointment was not found.");

        String prescriptionId = ids.next("RX");
        List<StoredRow> rows = new ArrayList<>();
        StringBuilder reason = new StringBuilder();
        for (PrescriptionLine line : lines) {
            if (line == null || line.medicationId() == null || line.medicationId().isBlank()
                    || line.quantity() <= 0 || line.durationDays() <= 0
                    || clean(line.dosage()).isEmpty() || clean(line.frequency()).isEmpty())
                return Result.fail(ErrorCode.VALIDATION_FAILED, "Each prescription item needs a medicine, dosage, frequency, duration and positive quantity.");
            boolean freeText = "FREE_TEXT".equalsIgnoreCase(line.medicationId().trim());
            String medicationId = "FREE_TEXT";
            if (!freeText) {
                StoredRow medication = resolveMedication(line.medicationId());
                if (medication == null || !"true".equals(medication.get(6)))
                    return Result.fail(ErrorCode.NOT_FOUND, "Active medication was not found. Enter its exact name or ID.");
                medicationId = medication.getId();
            }
            for (StoredRow priorRow : rows) {
                if (priorRow.get(2).equalsIgnoreCase(medicationId))
                    return Result.fail(ErrorCode.VALIDATION_FAILED, "A medication can appear only once in a prescription.");
            }
            rows.add(new StoredRow(ids.next("RXI"), prescriptionId, medicationId, clean(line.dosage()),
                    clean(line.frequency()), String.valueOf(line.durationDays()), String.valueOf(line.quantity()),
                    clean(line.instructions()), "0"));
            if (reason.length() > 0) reason.append("; ");
            reason.append(freeText ? clean(line.instructions()) : medicationId);
        }
        StoredRow prescription = new StoredRow(prescriptionId, consultation.getId(), appointment.getId(),
                appointment.getPatientId(), "PENDING", reason.toString(), LocalDateTime.now().toString());
        unitOfWork.execute(() -> {
            prescriptions.save(prescription);
            for (StoredRow row : rows) items.save(row);
        });
        events.publish(new PrescriptionCreated(prescriptionId, appointment.getPatientId()));
        return Result.ok(new PrescriptionReceipt(prescriptionId, appointment.getPatientId(), appointment.getId(), "PENDING"));
    }

    @Override public Result getPrescription(String prescriptionId) {
        StoredRow row = findPrescription(prescriptionId);
        if (row == null) return Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.");
        List<PrescriptionItemView> details = new ArrayList<>();
        for (StoredRow item : itemsFor(row.getId())) {
            StoredRow medication = findMedication(item.get(2));
            String name = "FREE_TEXT".equalsIgnoreCase(item.get(2)) ? "Unlinked text"
                    : medication == null ? "Unknown medication" : medication.get(1);
            details.add(new PrescriptionItemView(item.getId(), item.get(2), name, item.get(3), item.get(4),
                    intValue(item.get(5), 0), intValue(item.get(6), 0), item.get(7), intValue(item.get(8), 0)));
        }
        return Result.ok(new PrescriptionDetails(summary(row), details));
    }

    @Override public Result pendingPrescriptions() {
        List<PrescriptionSummary> result = new ArrayList<>();
        for (Entity value : prescriptions.findAll()) {
            StoredRow row = (StoredRow) value;
            if ("PENDING".equals(row.get(4)) || "PARTIALLY_DISPENSED".equals(row.get(4))) result.add(summary(row));
        }
        return Result.ok(result);
    }

    @Override public Result prescriptionsFor(String patientId) {
        if (patientId == null || patientId.isBlank()) return Result.fail(ErrorCode.VALIDATION_FAILED, "Patient id is required.");
        List<StoredRow> result = new ArrayList<>();
        for (Entity value : prescriptions.findAll()) {
            StoredRow row = (StoredRow) value;
            if (patientId.equals(row.get(3))) result.add(row);
        }
        return Result.ok(result);
    }

    @Override public Result checkAvailability(String prescriptionId) {
        StoredRow prescription = findPrescription(prescriptionId);
        if (prescription == null) return Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.");
        List<StockCheck> result = new ArrayList<>();
        for (Entity value : items.findAll()) {
            StoredRow item = (StoredRow) value;
            if (!prescription.getId().equals(item.get(1))) continue;
            StoredRow medication = findMedication(item.get(2));
            int quantity = intValue(item.get(6), 0) - intValue(item.get(8), 0);
            if (medication == null) result.add(new StockCheck(item.get(2), "Unknown medication", quantity, 0));
            else result.add(new StockCheck(medication.getId(), medication.get(1), quantity, intValue(medication.get(3), 0)));
        }
        return Result.ok(result);
    }

    @Override public Result dispense(DispenseRequest request) throws StorageException {
        if (request == null || request.prescriptionId() == null || request.prescriptionId().isBlank())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Prescription id is required.");
        StoredRow prescription = findPrescription(request.prescriptionId().trim());
        if (prescription == null) return Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.");
        if (!("PENDING".equals(prescription.get(4)) || "PARTIALLY_DISPENSED".equals(prescription.get(4))))
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Only pending prescriptions can be dispensed.");

        List<StoredRow> prescribedItems = itemsFor(prescription.getId());
        List<StoredRow> requestedItems = requestedItems(request, prescribedItems);
        if (requestedItems == null) return Result.fail(ErrorCode.VALIDATION_FAILED, "The dispense request contains an invalid or duplicate item.");
        if (requestedItems.isEmpty()) return Result.fail(ErrorCode.VALIDATION_FAILED, "There are no remaining items to dispense.");

        List<StoredRow> medicationUpdates = new ArrayList<>();
        List<StoredRow> itemUpdates = new ArrayList<>();
        List<DispensedCharge> charges = new ArrayList<>();
        boolean fullyDispensed = true;
        java.util.Set<String> selectedMedications = new java.util.HashSet<>();
        for (StoredRow item : requestedItems) {
            if ("FREE_TEXT".equalsIgnoreCase(item.get(2))) {
                PrescriptionLine replacement = legacyReplacement(request, item.getId());
                if (replacement == null)
                    return Result.fail(ErrorCode.VALIDATION_FAILED, "Link this text to an inventory medication and enter the prescribed details first.");
                if (replacement.medicationId() == null || "FREE_TEXT".equalsIgnoreCase(replacement.medicationId())
                        || replacement.quantity() <= 0 || replacement.durationDays() <= 0
                        || clean(replacement.dosage()).isEmpty() || clean(replacement.frequency()).isEmpty()
                        || intValue(item.get(8), 0) != 0)
                    return Result.fail(ErrorCode.VALIDATION_FAILED, "Enter a medication, dosage, frequency, duration and quantity for the unlinked item.");
                StoredRow linked = resolveMedication(replacement.medicationId());
                if (linked == null || !"true".equals(linked.get(6)))
                    return Result.fail(ErrorCode.NOT_FOUND, "Active medication was not found. Enter its exact name or ID.");
                for (StoredRow other : prescribedItems) {
                    if (!other.getId().equals(item.getId()) && linked.getId().equalsIgnoreCase(other.get(2)))
                        return Result.fail(ErrorCode.VALIDATION_FAILED, "This medication is already on the prescription.");
                }
                item = item.with(2, linked.getId()).with(3, clean(replacement.dosage()))
                        .with(4, clean(replacement.frequency())).with(5, String.valueOf(replacement.durationDays()))
                        .with(6, String.valueOf(replacement.quantity())).with(7, clean(replacement.instructions()));
            }
            int prescribed = intValue(item.get(6), 0);
            int already = intValue(item.get(8), 0);
            int quantity = quantityFor(request, item, prescribed - already);
            StoredRow medication = findMedication(item.get(2));
            if (medication == null || !"true".equals(medication.get(6)))
                return Result.fail(ErrorCode.NOT_FOUND, "A prescribed medication is no longer active in inventory.");
            if (!selectedMedications.add(medication.getId()))
                return Result.fail(ErrorCode.VALIDATION_FAILED, "A medication can be dispensed only once per prescription.");
            int stock = intValue(medication.get(3), 0);
            if (quantity <= 0 || quantity > prescribed - already)
                return Result.fail(ErrorCode.VALIDATION_FAILED, "Requested quantity exceeds the remaining prescription quantity.");
            if (stock < quantity) return Result.fail(ErrorCode.INSUFFICIENT_STOCK, "Not enough stock for " + medication.get(1) + ". Available: " + stock + ".");
            medicationUpdates.add(medication.with(3, String.valueOf(stock - quantity)));
            itemUpdates.add(item.with(8, String.valueOf(already + quantity)));
            charges.add(new DispensedCharge(item.getId(), medication.getId(), medication.get(1), quantity,
                    Money.parse(medication.get(5))));
        }

        for (StoredRow item : prescribedItems) {
            StoredRow effective = item;
            for (StoredRow changed : itemUpdates) {
                if (changed.getId().equals(item.getId())) effective = changed;
            }
            if (intValue(effective.get(8), 0) < intValue(effective.get(6), 0)) fullyDispensed = false;
        }
        String status = fullyDispensed ? "DISPENSED" : "PARTIALLY_DISPENSED";
        StoredRow updatedPrescription = prescription.with(4, status);
        final boolean complete = fullyDispensed;
        unitOfWork.execute(() -> {
            for (StoredRow value : medicationUpdates) medications.save(value);
            for (StoredRow value : itemUpdates) items.save(value);
            prescriptions.save(updatedPrescription);
            if (billing != null) for (DispensedCharge charge : charges)
                billing.recordDispense(prescription.get(2), prescription.getId(), charge.itemId(), charge.medicationId(),
                        charge.name(), charge.quantity(), charge.price());
        });
        for (StoredRow medication : medicationUpdates) {
            if (intValue(medication.get(3), 0) <= intValue(medication.get(4), 0))
                events.publish(new StockLow(medication.getId(), medication.get(1), intValue(medication.get(3), 0), intValue(medication.get(4), 0)));
        }
        events.publish(new PrescriptionDispensed(prescription.getId(), complete));
        return Result.ok(updatedPrescription);
    }

    @Override public Result reject(String prescriptionId, String reason) throws StorageException {
        StoredRow prescription = findPrescription(prescriptionId);
        if (prescription == null) return Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.");
        if (!"PENDING".equals(prescription.get(4)) && !"PARTIALLY_DISPENSED".equals(prescription.get(4)))
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "This prescription is already closed.");
        if (clean(reason).isEmpty()) return Result.fail(ErrorCode.VALIDATION_FAILED, "A rejection reason is required.");
        StoredRow updated = prescription.with(4, "REJECTED").with(5, clean(reason));
        unitOfWork.execute(() -> prescriptions.save(updated));
        return Result.ok(updated);
    }

    @Override public Result searchMedications(String text) {
        String needle = clean(text).toLowerCase();
        List<Object[]> result = new ArrayList<>();
        for (Entity value : medications.findAll()) {
            StoredRow row = (StoredRow) value;
            if (!"true".equals(row.get(6))) continue;
            String all = row.get(0) + " " + row.get(1) + " " + row.get(2);
            if (needle.isEmpty() || all.toLowerCase().contains(needle)) result.add(medicationView(row));
        }
        return Result.ok(result);
    }

    @Override public Result lowStock() {
        List<Object[]> result = new ArrayList<>();
        for (Entity value : medications.findAll()) {
            StoredRow row = (StoredRow) value;
            if (intValue(row.get(3), 0) <= intValue(row.get(4), 0)) result.add(medicationView(row));
        }
        return Result.ok(result);
    }

    @Override public Result addMedication(MedicationDraft draft) throws StorageException {
        if (draft == null || clean(draft.name()).isEmpty() || clean(draft.category()).isEmpty()
                || draft.initialStock() < 0 || draft.reorderLevel() < 0 || draft.unitPrice() == null || draft.unitPrice().isNegative())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Provide a medication name, category, non-negative stock and price.");
        for (Object value : medications.findAll()) {
            StoredRow existing = (StoredRow) value;
            if (existing.get(1).equalsIgnoreCase(draft.name().trim())) return Result.fail(ErrorCode.DUPLICATE_ENTRY, "That medication already exists.");
        }
        StoredRow row = new StoredRow(ids.next("MED"), clean(draft.name()), clean(draft.category()),
                String.valueOf(draft.initialStock()), String.valueOf(draft.reorderLevel()), draft.unitPrice().toPlainString(), "true");
        unitOfWork.execute(() -> medications.save(row));
        if (draft.initialStock() <= draft.reorderLevel()) events.publish(new StockLow(row.getId(), row.get(1), draft.initialStock(), draft.reorderLevel()));
        return Result.ok(medicationView(row));
    }

    @Override public Result addStock(String medicationId, int quantity) throws StorageException {
        if (quantity <= 0) return Result.fail(ErrorCode.VALIDATION_FAILED, "Stock quantity must be greater than zero.");
        StoredRow medication = findMedication(medicationId);
        if (medication == null) return Result.fail(ErrorCode.NOT_FOUND, "Medication was not found.");
        int newStock;
        try { newStock = Math.addExact(intValue(medication.get(3), 0), quantity); }
        catch (ArithmeticException e) { return Result.fail(ErrorCode.VALIDATION_FAILED, "Stock quantity is too large."); }
        StoredRow updated = medication.with(3, String.valueOf(newStock));
        unitOfWork.execute(() -> medications.save(updated));
        return Result.ok(medicationView(updated));
    }

    private record DispensedCharge(String itemId, String medicationId, String name, int quantity, Money price) {}

    private static PrescriptionSummary summary(StoredRow row) {
        return new PrescriptionSummary(row.getId(), row.get(1), row.get(2), row.get(3),
                row.get(4), row.get(5), row.get(6));
    }

    private List<StoredRow> requestedItems(DispenseRequest request, List<StoredRow> prescribedItems) {
        DispenseLine[] lines = request.lines();
        List<StoredRow> selected = new ArrayList<>();
        if (lines.length == 0) {
            for (StoredRow item : prescribedItems) {
                if (intValue(item.get(6), 0) > intValue(item.get(8), 0)) selected.add(item);
            }
            return selected;
        }
        for (DispenseLine line : lines) {
            if (line == null || line.prescriptionItemId() == null || line.quantity() <= 0) return null;
            StoredRow match = null;
            for (StoredRow item : prescribedItems) {
                if (line.prescriptionItemId().equals(item.getId())) match = item;
            }
            if (match == null || containsId(selected, match.getId())) return null;
            selected.add(match);
        }
        return selected;
    }

    private PrescriptionLine legacyReplacement(DispenseRequest request, String itemId) {
        for (DispenseLine line : request.lines())
            if (itemId.equals(line.prescriptionItemId())) return line.legacyReplacement();
        return null;
    }

    private int quantityFor(DispenseRequest request, StoredRow selected, int defaultQuantity) {
        if (request.lines().length == 0) return defaultQuantity;
        for (DispenseLine line : request.lines())
            if (line.prescriptionItemId().equals(selected.getId())) return line.quantity();
        return 0;
    }
    private List<StoredRow> itemsFor(String id) {
        List<StoredRow> result = new ArrayList<>();
        for (Entity value : items.findAll()) {
            StoredRow row = (StoredRow) value;
            if (id.equals(row.get(1))) result.add(row);
        }
        return result;
    }
    private boolean containsId(List<StoredRow> rows, String id) {
        for (StoredRow row : rows) if (id.equals(row.getId())) return true;
        return false;
    }
    private StoredRow findMedication(String id) {
        if (id == null || id.isBlank()) return null;
        Optional<Entity> value = medications.findById(id.trim());
        return value.isPresent() ? (StoredRow) value.get() : null;
    }
    private StoredRow resolveMedication(String identifier) {
        if (identifier == null || identifier.isBlank()) return null;
        StoredRow byId = findMedication(identifier);
        if (byId != null) return byId;
        StoredRow match = null;
        for (Entity value : medications.findAll()) {
            StoredRow row = (StoredRow) value;
            if (!identifier.trim().equalsIgnoreCase(row.get(1))) continue;
            if (match != null) return null;
            match = row;
        }
        return match;
    }
    private StoredRow findPrescription(String id) {
        if (id == null || id.isBlank()) return null;
        Optional<Entity> value = prescriptions.findById(id.trim());
        return value.isPresent() ? (StoredRow) value.get() : null;
    }
    private StoredRow findConsultation(String id) {
        Optional<Entity> value = consultations.findById(id);
        if (value.isPresent()) return (StoredRow) value.get();
        for (Entity item : consultations.findAll()) {
            StoredRow row = (StoredRow) item;
            if (id.equals(row.get(1))) return row;
        }
        return null;
    }
    private Appointment findAppointment(String id) {
        Optional<Entity> value = appointments.findById(id);
        return value.isPresent() ? (Appointment) value.get() : null;
    }
    private Object[] medicationView(StoredRow row) {
        return new Object[]{row.get(0), row.get(1), row.get(2), intValue(row.get(3), 0), intValue(row.get(4), 0),
                Money.parse(row.get(5)).toPlainString(), intValue(row.get(3), 0) <= intValue(row.get(4), 0) ? "LOW" : "IN STOCK"};
    }
    private static int intValue(String value, int fallback) { try { return Integer.parseInt(value); } catch (RuntimeException e) { return fallback; } }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
