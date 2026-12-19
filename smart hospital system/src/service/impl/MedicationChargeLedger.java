package service.impl;

import common.IdGenerator;
import common.Money;
import data.Entity;
import data.Store;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class MedicationChargeLedger {
    public static final FlatRowCodec CODEC = new FlatRowCodec("id", "appointmentId", "prescriptionId",
            "prescriptionItemId", "medicationId", "description", "quantity", "unitPrice", "priceSource", "invoiceId", "createdAt");
    private final Store charges, prescriptions, items, medications;
    private final IdGenerator ids;

    public MedicationChargeLedger(Store charges, Store prescriptions, Store items, Store medications, IdGenerator ids) {
        this.charges = charges; this.prescriptions = prescriptions; this.items = items;
        this.medications = medications; this.ids = ids;
    }

    StoredRow record(String appointmentId, String prescriptionId, String itemId, String medicationId,
                     String name, int quantity, Money unitPrice, String source) {
        if (quantity <= 0 || unitPrice == null || unitPrice.isNegative())
            throw new IllegalArgumentException("A medication charge needs a positive quantity and valid price.");
        unitPrice.multiply(quantity);
        StoredRow row = new StoredRow(ids.next("CHG"), appointmentId, prescriptionId, itemId, medicationId,
                name, String.valueOf(quantity), unitPrice.toPlainString(), source, "", LocalDateTime.now().toString());
        charges.save(row);
        return row;
    }

    void markBilled(StoredRow charge, String invoiceId) { charges.save(charge.with(9, invoiceId)); }

    // Older dispenses have no price snapshot. Identify only quantities not already in the ledger.
    List<StoredRow> unbilled(String appointmentId) {
        List<StoredRow> result = new ArrayList<>();
        java.util.Map<String, Integer> recorded = new java.util.HashMap<>();
        for (Entity value : charges.findAll()) {
            StoredRow charge = (StoredRow) value;
            if (!appointmentId.equals(charge.get(1))) continue;
            recorded.merge(charge.get(3), Integer.parseInt(charge.get(6)), Math::addExact);
            if (charge.get(9).isBlank()) result.add(charge);
        }
        for (Entity value : prescriptions.findAll()) {
            StoredRow prescription = (StoredRow) value;
            if (!appointmentId.equals(prescription.get(2))) continue;
            for (Entity itemValue : items.findAll()) {
                StoredRow item = (StoredRow) itemValue;
                if (!prescription.getId().equals(item.get(1))) continue;
                int missing = Integer.parseInt(item.get(8)) - recorded.getOrDefault(item.getId(), 0);
                if (missing <= 0) continue;
                Entity found = medications.findById(item.get(2)).orElse(null);
                if (!(found instanceof StoredRow medication))
                    throw new IllegalArgumentException("Cannot price dispensed item " + item.getId() + ". Link it to an inventory medication first.");
                Money price = Money.parse(medication.get(5));
                if (price.isNegative()) throw new IllegalArgumentException("Medication price cannot be negative.");
                price.multiply(missing);
                result.add(new StoredRow(ids.next("CHG"), appointmentId, prescription.getId(), item.getId(),
                        medication.getId(), medication.get(1), String.valueOf(missing), price.toPlainString(),
                        "CURRENT_PRICE", "", LocalDateTime.now().toString()));
            }
        }
        return result;
    }

    static Money amount(StoredRow charge) { return Money.parse(charge.get(7)).multiply(Integer.parseInt(charge.get(6))); }
    static String description(StoredRow charge) {
        return "Medicine: " + charge.get(5) + ("CURRENT_PRICE".equals(charge.get(8)) ? " (earlier dispense, current price)" : "");
    }
}
