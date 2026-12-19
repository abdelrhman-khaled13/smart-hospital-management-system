package data.codecs;

import java.util.ArrayList;
import java.util.List;


public final class Csv {

    private Csv() {
    }


    public static String formatRow(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    
    public static String format(List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        for (String[] row : rows) {
            sb.append(formatRow(row)).append('\n');
        }
        return sb.toString();
    }

  
    public static List<String[]> parse(String content) {
        List<String[]> rows = new ArrayList<>();
        if (content == null || content.isEmpty()) return rows;
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false, closed = false;
        int start = content.charAt(0) == '\uFEFF' ? 1 : 0;
        for (int i = start; i < content.length(); i++) {
            char c = content.charAt(i);
            if (quoted) {
                if (c != '"') field.append(c);
                else if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                    field.append('"'); i++;
                } else { quoted = false; closed = true; }
            } else if (c == ',' || c == '\n' || c == '\r') {
                row.add(field.toString()); field.setLength(0); closed = false;
                if (c != ',') {
                    if (c == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') i++;
                    rows.add(row.toArray(new String[0])); row.clear();
                }
            } else if (closed) {
                throw new IllegalArgumentException("Unexpected character after closing quote at index " + i);
            } else if (c == '"') {
                if (field.length() != 0) throw new IllegalArgumentException("Unexpected quote at index " + i);
                quoted = true;
            } else field.append(c);
        }
        if (quoted) throw new IllegalArgumentException("Unterminated quoted field");
        if (field.length() > 0 || !row.isEmpty() || closed) {
            row.add(field.toString()); rows.add(row.toArray(new String[0]));
        }
        return rows;
    }

    private static String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        boolean needsQuotes = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == ',' || c == '"' || c == '\n' || c == '\r') {
                needsQuotes = true;
                break;
            }
        }
        if (!needsQuotes) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
