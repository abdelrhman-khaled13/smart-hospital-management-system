package UI.reports;

import org.junit.jupiter.api.Test;
import service.dto.ReportType;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import static org.junit.jupiter.api.Assertions.*;

class ReportsRefreshTest {
    @Test void refreshRegeneratesTheCurrentReportAndDateRange() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ReportsPanel panel = new ReportsPanel();
            int[] calls = new int[1];
            panel.setPresenter(new ReportsPresenter(panel, null) {
                @Override public void onGenerateReport(ReportType type, String from, String to) {
                    assertEquals(ReportType.FINANCIAL_SUMMARY, type);
                    assertEquals("2026-12-01", from);
                    assertEquals("2026-12-19", to);
                    calls[0]++;
                }
            });
            var fields = new java.util.ArrayList<JTextField>();
            fields(panel, fields);
            assertEquals(2, fields.size());
            fields.get(0).setText("2026-12-01");
            fields.get(1).setText("2026-12-19");
            JButton refresh = button(panel, "Refresh");
            assertNotNull(refresh);
            refresh.doClick();
            assertEquals(1, calls[0]);
        });
    }

    private static void fields(Container parent, java.util.List<JTextField> result) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JTextField field) result.add(field);
            else if (child instanceof Container c) fields(c, result);
        }
    }

    private static JButton button(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton b && name.equals(b.getText())) return b;
            if (child instanceof Container c) {
                JButton found = button(c, name);
                if (found != null) return found;
            }
        }
        return null;
    }
}
