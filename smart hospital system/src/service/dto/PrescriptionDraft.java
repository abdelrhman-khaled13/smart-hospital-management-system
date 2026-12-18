package service.dto;

import java.util.Arrays;
import java.util.Objects;

public record PrescriptionDraft(String consultationId, PrescriptionLine[] lines) {

    public PrescriptionDraft {
        lines = copyLines(lines);
    }

    @Override
    public PrescriptionLine[] lines() {
        return lines.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PrescriptionDraft)) {
            return false;
        }
        PrescriptionDraft other = (PrescriptionDraft) o;
        return Objects.equals(consultationId, other.consultationId)
                && Arrays.equals(lines, other.lines);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(consultationId);
        result = 31 * result + Arrays.hashCode(lines);
        return result;
    }

    @Override
    public String toString() {
        return "PrescriptionDraft[consultationId=" + consultationId
                + ", lines=" + Arrays.toString(lines)
                + "]";
    }

    private static PrescriptionLine[] copyLines(PrescriptionLine[] source) {
        if (source == null) {
            return new PrescriptionLine[0];
        }
        PrescriptionLine[] copy = new PrescriptionLine[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Objects.requireNonNull(source[i], "lines element");
        }
        return copy;
    }
}
