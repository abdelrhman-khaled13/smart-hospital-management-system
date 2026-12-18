package service.impl;

import common.ErrorCode;
import common.IdGenerator;
import common.Money;
import common.Result;
import common.StorageException;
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

    public PharmacyServiceImpl(Store medications, Store prescriptions, Store items, Store consultations,
                               Store appointments, UnitOfWork unitOfWork, EventBus events, IdGenerator ids) {
        if (medications == null || prescriptions == null || items == null || consultations == null
                || appointments == null || unitOfWork == null || events == null || ids == null)
            throw new IllegalArgumentException("Pharmacy service dependencies are required.");
        this.medications = medications; this.prescriptions = prescriptions; this.items = items;
        this.consultations = consultations; this.appointments = appointments; this.unitOfWork = unitOfWork;
        this.events = events; this.ids = ids;
    }

    @Override public synchronized Result createPrescription(PrescriptionDraft draft) throws StorageException {
        if (draft == null || draft.consultationId() == null || draft.consultationId().isBlank())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Consultation is required for a prescription.");
        StoredRow consultation = findConsultation(draft.consultationId().trim());
        if (consultation == null) return Result.fail(ErrorCode.NOT_FOUND, "Consultation was not found.");
        PrescriptionLine[] lines = draft.lines();
        if (lines.length == 0) return Result.fail(ErrorCode.VALIDATION_FAILED, "Add at least one prescription item.");
        Appointment appointment = findAppointment(consultation.get(1));
        if (appointment == null) return Result.fail(ErrorCode.NOT_FOUND, "The consultation appointment was not found.");

        String prescriptionId = ids.next("RX");
        List rows = new ArrayList();
        StringBuilder reason = new StringBuilder();
        for (PrescriptionLine line : lines) {
            if (line == null || line.medicationId() == null || line.medicationId().isBlank()
                    || line.quantity() <= 0 || line.durationDays() <= 0
                    || clean(line.dosage()).isEmpty() || clean(line.frequency()).isEmpty())
                return Result.fail(ErrorCode.VALIDATION_FAILED, "Each prescription item needs a medicine, dosage, frequency, duration and positive quantity.");
            boolean freeText = "FREE_TEXT".equalsIgnoreCase(line.medicationId().trim());
            for (Object prior : rows) {
                StoredRow priorRow = (StoredRow) prior;
                if (priorRow.get(2).equalsIgnoreCase(line.medicationId().trim()))
                    return Result.fail(ErrorCode.VALIDATION_FAILED, "A medication can appear only once in a prescription.");
            }
            if (!freeText && findMedication(line.medicationId()) == null)
                return Result.fail(ErrorCode.NOT_FOUND, "Medication " + line.medicationId() + " was not found.");
            rows.add(new StoredRow(ids.next("RXI"), prescriptionId, line.medicationId().trim(), clean(line.dosage()),
                    clean(line.frequency()), String.valueOf(line.durationDays()), String.valueOf(line.quantity()),
                    clean(line.instructions()), "0"));
            if (reason.length() > 0) reason.append("; ");
            reason.append(freeText ? clean(line.instructions()) : line.medicationId().trim());
        }
        StoredRow prescription = new StoredRow(prescriptionId, consultation.getId(), appointment.getId(),
                appointment.getPatientId(), "PENDING", reason.toString(), LocalDateTime.now().toString());
        unitOfWork.execute(() -> {
            prescriptions.save(prescription);
            for (Object row : rows) items.save((StoredRow) row);
        });
        events.publish(new PrescriptionCreated(prescriptionId, appointment.getPatientId()));
        return Result.ok(new PrescriptionReceipt(prescriptionId, appointment.getPatientId(), appointment.getId(), "PENDING"));
    }

    @Override public Result getPrescription(String prescriptionId) {
        StoredRow row = findPrescription(prescriptionId);
        return row == null ? Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.") : Result.ok(row);
    }

    @Override public Result pendingPrescriptions() {
        List result = new ArrayList();
        for (Object value : prescriptions.findAll()) {
            StoredRow row = (StoredRow) value;
            if ("PENDING".equals(row.get(4)) || "PARTIALLY_DISPENSED".equals(row.get(4))) result.add(row);
        }
        return Result.ok(result);
    }

    @Override public Result prescriptionsFor(String patientId) {
        if (patientId == null || patientId.isBlank()) return Result.fail(ErrorCode.VALIDATION_FAILED, "Patient id is required.");
        List result = new ArrayList();
        for (Object value : prescriptions.findAll()) {
            StoredRow row = (StoredRow) value;
            if (patientId.equals(row.get(3))) result.add(row);
        }
        return Result.ok(result);
    }

    @Override public Result checkAvailability(String prescriptionId) {
        StoredRow prescription = findPrescription(prescriptionId);
        if (prescription == null) return Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.");
        List result = new ArrayList();
        for (Object value : items.findAll()) {
            StoredRow item = (StoredRow) value;
            if (!prescription.getId().equals(item.get(1))) continue;
            StoredRow medication = findMedication(item.get(2));
            int quantity = intValue(item.get(6), 0) - intValue(item.get(8), 0);
            if (medication == null) result.add(new StockCheck(item.get(2), "Unknown medication", quantity, 0));
            else result.add(new StockCheck(medication.getId(), medication.get(1), quantity, intValue(medication.get(3), 0)));
        }
        return Result.ok(result);
    }

    @Override public synchronized Result dispense(DispenseRequest request) throws StorageException {
        if (request == null || request.prescriptionId() == null || request.prescriptionId().isBlank())
            return Result.fail(ErrorCode.VALIDATION_FAILED, "Prescription id is required.");
        StoredRow prescription = findPrescription(request.prescriptionId().trim());
        if (prescription == null) return Result.fail(ErrorCode.NOT_FOUND, "Prescription was not found.");
        if (!("PENDING".equals(prescription.get(4)) || "PARTIALLY_DISPENSED".equals(prescription.get(4))))
            return Result.fail(ErrorCode.INVALID_STATE_TRANSITION, "Only pending prescriptions can be dispensed.");

        List prescribedItems = itemsFor(prescription.getId());
        List requestedItems = requestedItems(request, prescribedItems);
        if (requestedItems == null) return Result.fail(ErrorCode.VALIDATION_FAILED, "The dispense request contains an invalid or duplicate item.");
        if (requestedItems.isEmpty()) return Result.fail(ErrorCode.VALIDATION_FAILED, "There are no remaining items to dispense.");

        List medicationUpdates = new ArrayList();
        List itemUpdates = new ArrayList();
        boolean fullyDispensed = true;
        for (Object requested : requestedItems) {
            StoredRow item = (StoredRow) requested;
            int prescribed = intValue(item.get(6), 0);
            int already = intValue(item.get(8), 0);
            int quantity = quantityFor(request, item, prescribed - already);
            if ("FREE_TEXT".equalsIgnoreCase(item.get(2)))
                return Result.fail(ErrorCode.NOT_FOUND, "This free-text prescription has no linked medicine in inventory.");
            StoredRow medication = findMedication(item.get(2));
            if (medication == null) return Result.fail(ErrorCode.NOT_FOUND, "A prescribed medication is no longer in the inventory.");
            int stock = intValue(medication.get(3), 0);
            if (quantity <= 0 || quantity > prescribed - already)
                return Result.fail(ErrorCode.VALIDATION_FAILED, "Requested quantity exceeds the remaining prescription quantity.");
            if (stock < quantity) return Result.fail(ErrorCode.INSUFFICIENT_STOCK, "Not enough stock for " + medication.get(1) + ". Available: " + stock + ".");
            medicationUpdates.add(medication.with(3, String.valueOf(stock - quantity)));
            itemUpdates.add(item.with(8, String.valueOf(already + quantity)));
        }

        for (Object value : prescribedItems) {
            StoredRow item = (StoredRow) value;
            int dispensed = intValue(item.get(8), 0);
            for (Object update : itemUpdates) {
                StoredRow changed = (StoredRow) update;
                if (changed.getId().equals(item.getId())) dispensed = intValue(changed.get(8), 0);
            }
            if (dispensed < intValue(item.get(6), 0)) fullyDispensed = false;
        }
        String status = fullyDispensed ? "DISPENSED" : "PARTIALLY_DISPENSED";
        StoredRow updatedPrescription = prescription.with(4, status);
        final boolean complete = fullyDispensed;
        unitOfWork.execute(() -> {
            for (Object value : medicationUpdates) medications.save((StoredRow) value);
            for (Object value : itemUpdates) items.save((StoredRow) value);
            prescriptions.save(updatedPrescription);
        });
        for (Object value : medicationUpdates) {
            StoredRow medication = (StoredRow) value;
            if (intValue(medication.get(3), 0) <= intValue(medication.get(4), 0))
                events.publish(new StockLow(medication.getId(), medication.get(1), intValue(medication.get(3), 0), intValue(medication.get(4), 0)));
        }
        events.publish(new PrescriptionDispensed(prescription.getId(), complete));
        return Result.ok(updatedPrescription);
    }

    @Override public synchronized Result reject(String prescriptionId, String reason) throws StorageException {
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
        List result = new ArrayList();
        for (Object value : medications.findAll()) {
            StoredRow row = (StoredRow) value;
            if (!"true".equals(row.get(6))) continue;
            String all = row.get(0) + " " + row.get(1) + " " + row.get(2);
            if (needle.isEmpty() || all.toLowerCase().contains(needle)) result.add(medicationView(row));
        }
        return Result.ok(result);
    }

    @Override public Result lowStock() {
        List result = new ArrayList();
        for (Object value : medications.findAll()) {
            StoredRow row = (StoredRow) value;
            if (intValue(row.get(3), 0) <= intValue(row.get(4), 0)) result.add(medicationView(row));
        }
        return Result.ok(result);
    }

    @Override public synchronized Result addMedication(MedicationDraft draft) throws StorageException {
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

    @Override public synchronized Result addStock(String medicationId, int quantity) throws StorageException {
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

    private List requestedItems(DispenseRequest request, List prescribedItems) {
        DispenseLine[] lines = request.lines();
        List selected = new ArrayList();
        if (lines.length == 0) {
            for (Object value : prescribedItems) {
                StoredRow item = (StoredRow) value;
                if (intValue(item.get(6), 0) > intValue(item.get(8), 0)) selected.add(item);
            }
            return selected;
        }
        for (DispenseLine line : lines) {
            if (line == null || line.prescriptionItemId() == null || line.quantity() <= 0) return null;
            StoredRow match = null;
            for (Object value : prescribedItems) {
                StoredRow item = (StoredRow) value;
                if (line.prescriptionItemId().equals(item.getId())) match = item;
            }
            if (match == null || containsId(selected, match.getId())) return null;
            selected.add(match);
        }
        return selected;
    }

    private int quantityFor(DispenseRequest request, StoredRow selected, int defaultQuantity) {
        if (request.lines().length == 0) return defaultQuantity;
        for (DispenseLine line : request.lines())
            if (line.prescriptionItemId().equals(selected.getId())) return line.quantity();
        return 0;
    }
    private List itemsFor(String id) {
        List result = new ArrayList();
        for (Object value : items.findAll()) if (id.equals(((StoredRow) value).get(1))) result.add(value);
        return result;
    }
    private boolean containsId(List rows, String id) {
        for (Object value : rows) if (id.equals(((StoredRow) value).getId())) return true;
        return false;
    }
    private StoredRow findMedication(String id) {
        if (id == null || id.isBlank()) return null;
        Optional value = medications.findById(id.trim());
        return value.isPresent() ? (StoredRow) value.get() : null;
    }
    private StoredRow findPrescription(String id) {
        if (id == null || id.isBlank()) return null;
        Optional value = prescriptions.findById(id.trim());
        return value.isPresent() ? (StoredRow) value.get() : null;
    }
    private StoredRow findConsultation(String id) {
        Optional value = consultations.findById(id);
        if (value.isPresent()) return (StoredRow) value.get();
        for (Object item : consultations.findAll()) {
            StoredRow row = (StoredRow) item;
            if (id.equals(row.get(1))) return row;
        }
        return null;
    }
    private Appointment findAppointment(String id) {
        Optional value = appointments.findById(id);
        return value.isPresent() ? (Appointment) value.get() : null;
    }
    private Object[] medicationView(StoredRow row) {
        return new Object[]{row.get(0), row.get(1), row.get(2), intValue(row.get(3), 0), intValue(row.get(4), 0),
                Money.parse(row.get(5)).toPlainString(), intValue(row.get(3), 0) <= intValue(row.get(4), 0) ? "LOW" : "IN STOCK"};
    }
    private static int intValue(String value, int fallback) { try { return Integer.parseInt(value); } catch (RuntimeException e) { return fallback; } }
    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
