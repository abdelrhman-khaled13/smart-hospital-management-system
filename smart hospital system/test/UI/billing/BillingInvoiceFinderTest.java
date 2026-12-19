package UI.billing;

import common.Money;
import domain.billing.InvoiceStatus;
import org.junit.jupiter.api.Test;
import service.dto.InvoiceSnapshot;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.SwingUtilities;
import static org.junit.jupiter.api.Assertions.*;

class BillingInvoiceFinderTest {
    @Test void listsInvoicesAndOpensTheSelectedId() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BillingPanel panel = new BillingPanel();
            String[] opened = new String[1];
            panel.setPresenter(new BillingPresenter(panel, null) {
                @Override public void onLoadInvoice(String id) { opened[0] = id; }
            });
            panel.setInvoiceChoices(List.of(new InvoiceSnapshot("INV-9", "APT-2", "PAT-1",
                    InvoiceStatus.PARTIALLY_PAID, Money.parse("100"), Money.ZERO, Money.parse("100"),
                    Money.parse("20"), LocalDateTime.of(2026, 12, 1, 9, 0), null)));
            JComboBox<?> choices = find(panel, JComboBox.class);
            assertNotNull(choices);
            assertTrue(choices.getSelectedItem().toString().contains("PAT-1"));
            JButton open = button(panel, "Open Selected");
            assertNotNull(open);
            open.doClick();
            assertEquals("INV-9", opened[0]);
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container c) {
                T found = find(c, type);
                if (found != null) return found;
            }
        }
        return null;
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
