package service.dto;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;


public record Report(
        String title,
        LocalDate from,
        LocalDate to,
        String[] columns,
        String[][] rows,
        String[][] totals) {

    public Report {
        columns = columns == null ? new String[0] : columns.clone();
        rows = copyRows(rows);
        totals = copyPairs(totals);
    }

    @Override
    public String[] columns() {
        return columns.clone();
    }

    @Override
    public String[][] rows() {
        return copyRows(rows);
    }

    @Override
    public String[][] totals() {
        return copyPairs(totals);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Report)) {
            return false;
        }
        Report other = (Report) o;
        return Objects.equals(title, other.title)
                && Objects.equals(from, other.from)
                && Objects.equals(to, other.to)
                && Arrays.equals(columns, other.columns)
                && Arrays.deepEquals(rows, other.rows)
                && Arrays.deepEquals(totals, other.totals);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(title, from, to);
        result = 31 * result + Arrays.hashCode(columns);
        result = 31 * result + Arrays.deepHashCode(rows);
        result = 31 * result + Arrays.deepHashCode(totals);
        return result;
    }

    @Override
    public String toString() {
        return "Report[title=" + title
                + ", from=" + from
                + ", to=" + to
                + ", columns=" + Arrays.toString(columns)
                + ", rows=" + Arrays.deepToString(rows)
                + ", totals=" + Arrays.deepToString(totals)
                + "]";
    }

    private static String[][] copyRows(String[][] source) {
        if (source == null) {
            return new String[0][];
        }
        String[][] copy = new String[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i] == null ? new String[0] : source[i].clone();
        }
        return copy;
    }

    private static String[][] copyPairs(String[][] source) {
        if (source == null) {
            return new String[0][];
        }
        String[][] copy = new String[source.length][2];
        for (int i = 0; i < source.length; i++) {
            if (source[i] == null || source[i].length != 2) {
                throw new IllegalArgumentException("Each total entry must be a {label, value} pair");
            }
            copy[i] = new String[]{source[i][0], source[i][1]};
        }
        return copy;
    }
}
