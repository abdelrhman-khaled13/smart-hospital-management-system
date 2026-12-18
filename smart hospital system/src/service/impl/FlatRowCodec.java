package service.impl;

import data.Entity;
import data.codecs.RowCodec;
import java.util.ArrayList;
import java.util.List;

/** Fixed-column CSV codec for P1-owned service records. */
public final class FlatRowCodec implements RowCodec {
    private final String[] columns;
    private final List<String> header;

    public FlatRowCodec(String... columns) {
        if (columns == null || columns.length == 0) throw new IllegalArgumentException("Columns are required.");
        this.columns = columns.clone();
        this.header = new ArrayList<>();
        for (String column : columns) this.header.add(column);
    }

    @Override public List<String> header() { return header; }

    @Override public String[] toRow(Entity entity) {
        if (!(entity instanceof StoredRow)) throw new IllegalArgumentException("Expected a service row.");
        StoredRow row = (StoredRow) entity;
        if (row.size() != columns.length) throw new IllegalArgumentException("Stored row has an invalid column count.");
        return row.values();
    }

    @Override public Entity fromRow(String[] row) {
        RowCodec.requireColumns(row, columns.length);
        if (row[0] == null || row[0].isBlank()) throw new IllegalArgumentException("Stored row id is blank.");
        for (int i = 1; i < columns.length; i++) validate(columns[i], row[i]);
        return new StoredRow(row);
    }

    private void validate(String column, String value) {
        if (value == null) throw new IllegalArgumentException("Null value in column " + column + ".");
        if ("createdAt".equals(column) || "recordedAt".equals(column)) {
            try { java.time.LocalDateTime.parse(value); }
            catch (RuntimeException ex) { throw new IllegalArgumentException("Invalid timestamp in column " + column + ".", ex); }
        } else if ("active".equals(column)) {
            if (!"true".equals(value) && !"false".equals(value)) throw new IllegalArgumentException("Invalid boolean in column " + column + ".");
        } else if ("systolic".equals(column) || "diastolic".equals(column) || "heartRate".equals(column)
                || "oxygen".equals(column) || "stock".equals(column) || "reorderLevel".equals(column)
                || "quantity".equals(column) || "dispensed".equals(column) || "durationDays".equals(column)) {
            try {
                int number = Integer.parseInt(value);
                if (number < 0) throw new IllegalArgumentException("Negative value in column " + column + ".");
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid integer in column " + column + ".", ex);
            }
        } else if ("temperature".equals(column)) {
            try {
                double number = Double.parseDouble(value);
                if (!Double.isFinite(number) || number < 0 || number > 50) throw new IllegalArgumentException("Invalid temperature.");
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid temperature in stored data.", ex);
            }
        } else if ("subtotal".equals(column) || "discount".equals(column) || "total".equals(column)
                || "paid".equals(column) || "unitPrice".equals(column) || "amount".equals(column)) {
            try {
                common.Money amount = common.Money.parse(value);
                if (amount.isNegative()) throw new IllegalArgumentException("Negative amount in column " + column + ".");
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException("Invalid money value in column " + column + ".", ex);
            }
        } else if ("method".equals(column)) {
            try { domain.billing.PaymentMethod.valueOf(value); }
            catch (RuntimeException ex) { throw new IllegalArgumentException("Invalid payment method in stored data.", ex); }
        } else if ("status".equals(column)) {
            String[] allowed = {"REQUESTED", "PENDING", "PARTIALLY_DISPENSED", "DISPENSED", "REJECTED",
                    "UNPAID", "PARTIALLY_PAID", "PAID", "WAITING", "CALLED", "IN_CONSULTATION",
                    "COMPLETED", "NO_RESPONSE", "CANCELLED", "NO_SHOW", "BOOKED", "CHECKED_IN", "IN_PROGRESS"};
            boolean found = false;
            for (String candidate : allowed) if (candidate.equals(value)) found = true;
            if (!found) throw new IllegalArgumentException("Invalid status in stored data.");
        }
    }
}
