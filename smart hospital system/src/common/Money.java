package com.careflow.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable amount of Egyptian pounds, stored as a whole number of piasters
 * (1 EGP = 100 piasters) so that invoice arithmetic never suffers from
 * floating-point error.
 *
 * <p>Money is a value object: two instances with the same amount are equal.
 * Parsing and arithmetic problems are programming/format errors and surface as
 * {@link IllegalArgumentException} / {@link ArithmeticException}; user-facing
 * validation (e.g. "payment must be positive") belongs to the services and is
 * reported through ValidationResult, not exceptions.
 */
public final class Money implements Comparable<Money> {

    public static final String CURRENCY = "EGP";
    public static final Money ZERO = new Money(0L);

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final long minor;

    private Money(long minor) {
        this.minor = minor;
    }

    // ---- factories ----

    public static Money ofMinor(long piasters) {
        return piasters == 0 ? ZERO : new Money(piasters);
    }

    public static Money ofMajor(long pounds) {
        return ofMinor(Math.multiplyExact(pounds, 100L));
    }

    /** Rounds to 2 decimals, half-up. */
    public static Money of(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        return ofMinor(amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact());
    }

    /** Parses plain numbers such as "940", "940.5" or "940.50"; an optional "EGP" prefix is accepted. */
    public static Money parse(String text) {
        Objects.requireNonNull(text, "text");
        String t = text.trim();
        if (t.regionMatches(true, 0, CURRENCY, 0, CURRENCY.length())) {
            t = t.substring(CURRENCY.length()).trim();
        }
        t = t.replace(",", "");
        if (t.isEmpty()) {
            throw new IllegalArgumentException("Empty money value");
        }
        try {
            return of(new BigDecimal(t));
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalArgumentException("Invalid money value: '" + text + "'", e);
        }
    }

    // ---- arithmetic ----

    public Money add(Money other) {
        return ofMinor(Math.addExact(minor, other.minor));
    }

    public Money subtract(Money other) {
        return ofMinor(Math.subtractExact(minor, other.minor));
    }

    public Money multiply(long quantity) {
        return ofMinor(Math.multiplyExact(minor, quantity));
    }

    /** {@code percent} is 0-100, e.g. 10 for a 10% discount. Rounded half-up to the piaster. */
    public Money percentOf(BigDecimal percent) {
        Objects.requireNonNull(percent, "percent");
        BigDecimal result = BigDecimal.valueOf(minor).multiply(percent).divide(HUNDRED, 0, RoundingMode.HALF_UP);
        return ofMinor(result.longValueExact());
    }

    public Money negate() {
        return ofMinor(Math.negateExact(minor));
    }

    public Money min(Money other) {
        return compareTo(other) <= 0 ? this : other;
    }

    public Money max(Money other) {
        return compareTo(other) >= 0 ? this : other;
    }

    // ---- queries ----

    public long toMinor() {
        return minor;
    }

    public BigDecimal toBigDecimal() {
        return BigDecimal.valueOf(minor, 2);
    }

    public boolean isZero() {
        return minor == 0;
    }

    public boolean isPositive() {
        return minor > 0;
    }

    public boolean isNegative() {
        return minor < 0;
    }

    public boolean isGreaterThan(Money other) {
        return compareTo(other) > 0;
    }

    public boolean isLessThan(Money other) {
        return compareTo(other) < 0;
    }

    /** "940.00" - the form written into CSV files. */
    public String toPlainString() {
        return toBigDecimal().toPlainString();
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(minor, other.minor);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Money m && m.minor == minor;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(minor);
    }

    /** "EGP 940.00" - the form shown in the GUI. */
    @Override
    public String toString() {
        return CURRENCY + " " + toPlainString();
    }
}
