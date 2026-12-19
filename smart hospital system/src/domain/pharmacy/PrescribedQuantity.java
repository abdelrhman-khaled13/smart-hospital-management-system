package domain.pharmacy;

/** Calculates stock units for a fixed schedule supplied by the prescriber. */
public final class PrescribedQuantity {
    private PrescribedQuantity() {}

    public static int forFixedSchedule(int unitsPerDose, int dosesPerDay, int days) {
        if (unitsPerDose <= 0 || dosesPerDay <= 0 || days <= 0)
            throw new IllegalArgumentException("Units, doses per day and days must be positive.");
        return Math.multiplyExact(Math.multiplyExact(unitsPerDose, dosesPerDay), days);
    }
}
