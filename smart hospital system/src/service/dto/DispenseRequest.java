package service.dto;

import java.util.Arrays;
import java.util.Objects;

public record DispenseRequest(String prescriptionId, DispenseLine[] lines) {

    public DispenseRequest {
        lines = copyLines(lines);
    }

    @Override
    public DispenseLine[] lines() {
        return lines.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DispenseRequest)) {
            return false;
        }
        DispenseRequest other = (DispenseRequest) o;
        return Objects.equals(prescriptionId, other.prescriptionId)
                && Arrays.equals(lines, other.lines);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(prescriptionId);
        result = 31 * result + Arrays.hashCode(lines);
        return result;
    }

    @Override
    public String toString() {
        return "DispenseRequest[prescriptionId=" + prescriptionId
                + ", lines=" + Arrays.toString(lines)
                + "]";
    }

    private static DispenseLine[] copyLines(DispenseLine[] source) {
        if (source == null) {
            return new DispenseLine[0];
        }
        DispenseLine[] copy = new DispenseLine[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Objects.requireNonNull(source[i], "lines element");
        }
        return copy;
    }
}
