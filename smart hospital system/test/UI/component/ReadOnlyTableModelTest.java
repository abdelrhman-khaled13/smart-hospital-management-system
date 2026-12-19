package UI.component;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadOnlyTableModelTest {
    @Test void cellsCannotBeEdited() {
        ReadOnlyTableModel model = new ReadOnlyTableModel(new Object[]{"Name"});
        model.addRow(new Object[]{"Ali"});
        assertFalse(model.isCellEditable(0, 0));
    }
}
