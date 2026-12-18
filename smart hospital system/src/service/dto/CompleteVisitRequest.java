package service.dto;

import java.util.Arrays;
import java.util.Objects;

public record CompleteVisitRequest(
        ConsultationDraft consultation,
        TestRequestDraft[] tests,
        PrescriptionLine[] prescriptionLines) {

    public CompleteVisitRequest {
        tests = copyTests(tests);
        prescriptionLines = copyLines(prescriptionLines);
    }

    @Override
    public TestRequestDraft[] tests() {
        return tests.clone();
    }

    @Override
    public PrescriptionLine[] prescriptionLines() {
        return prescriptionLines.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CompleteVisitRequest)) {
            return false;
        }
        CompleteVisitRequest other = (CompleteVisitRequest) o;
        return Objects.equals(consultation, other.consultation)
                && Arrays.equals(tests, other.tests)
                && Arrays.equals(prescriptionLines, other.prescriptionLines);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(consultation);
        result = 31 * result + Arrays.hashCode(tests);
        result = 31 * result + Arrays.hashCode(prescriptionLines);
        return result;
    }

    @Override
    public String toString() {
        return "CompleteVisitRequest[consultation=" + consultation
                + ", tests=" + Arrays.toString(tests)
                + ", prescriptionLines=" + Arrays.toString(prescriptionLines)
                + "]";
    }

    private static TestRequestDraft[] copyTests(TestRequestDraft[] source) {
        if (source == null) {
            return new TestRequestDraft[0];
        }
        TestRequestDraft[] copy = new TestRequestDraft[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Objects.requireNonNull(source[i], "tests element");
        }
        return copy;
    }

    private static PrescriptionLine[] copyLines(PrescriptionLine[] source) {
        if (source == null) {
            return new PrescriptionLine[0];
        }
        PrescriptionLine[] copy = new PrescriptionLine[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = Objects.requireNonNull(source[i], "prescriptionLines element");
        }
        return copy;
    }
}
