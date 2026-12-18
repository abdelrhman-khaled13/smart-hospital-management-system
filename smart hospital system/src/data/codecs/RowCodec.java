package data.codecs;

import common.Money;
import data.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public interface RowCodec<T extends Entity> {

    
    List<String> header();

    String[] toRow(T entity);

    T fromRow(String[] row);

    // ---- helpers shared by every codec ----

    
    static void requireColumns(String[] row, int expected) {
        if (row.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " columns but found " + row.length);
        }
    }

    static String text(String[] row, int index) {
        return row[index];
    }

    static LocalDate date(String[] row, int index) {
        try {
            return LocalDate.parse(row[index]);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Bad date in column " + index + ": '" + row[index] + "'", e);
        }
    }

    static LocalDateTime dateTime(String[] row, int index) {
        try {
            return LocalDateTime.parse(row[index]);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Bad date-time in column " + index + ": '" + row[index] + "'", e);
        }
    }

    static boolean bool(String[] row, int index) {
        String v = row[index];
        if ("true".equals(v)) {
            return true;
        }
        if ("false".equals(v)) {
            return false;
        }
        throw new IllegalArgumentException("Bad boolean in column " + index + ": '" + v + "'");
    }

    static int integer(String[] row, int index) {
        try {
            return Integer.parseInt(row[index]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad integer in column " + index + ": '" + row[index] + "'", e);
        }
    }

    static Money money(String[] row, int index) {
        return Money.parse(row[index]);
    }

    static <E extends Enum<E>> E enumValue(Class<E> type, String[] row, int index) {
        try {
            return Enum.valueOf(type, row[index]);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Bad " + type.getSimpleName() + " in column " + index + ": '" + row[index] + "'", e);
        }
    }

    // ---- writing counterparts (null-safe) ----

    static String write(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    static String write(LocalDateTime value) {
        return value == null ? "" : value.toString();
    }

    static String write(boolean value) {
        return Boolean.toString(value);
    }

    static String write(Money value) {
        return value == null ? "" : value.toPlainString();
    }

    static String write(Enum<?> value) {
        return value == null ? "" : value.name();
    }
}
