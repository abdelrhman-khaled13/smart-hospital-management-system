package UI.reports;

import org.junit.jupiter.api.Test;
import service.dto.Report;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import static org.junit.jupiter.api.Assertions.*;

class ReportsPanelTest {
    @Test void rendersPartialPaymentsInAReadOnlyTable() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ReportsPanel panel = new ReportsPanel();
            panel.showReport(new Report("Unpaid Balances", LocalDate.of(2026, 12, 1), null,
                    new String[]{"Invoice", "Patient", "Status", "Remaining (EGP)"},
                    new String[][]{{"INV-1", "Example", "PARTIALLY_PAID", "80.00"}},
                    new String[][]{{"Outstanding", "80.00"}}));
            JTable table = find(panel, JTable.class);
            assertNotNull(table);
            assertEquals("PARTIALLY PAID", table.getValueAt(0, 2));
            assertFalse(table.isCellEditable(0, 2));
            assertNotNull(findLabel(panel, "2026-12-01 to No end date"));
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container container) {
                T found = find(container, type);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JLabel findLabel(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JLabel label && label.getText().contains(text)) return label;
            if (child instanceof Container container) {
                JLabel found = findLabel(container, text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
