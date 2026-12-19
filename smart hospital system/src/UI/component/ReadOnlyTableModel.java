package UI.component;

import javax.swing.table.DefaultTableModel;

public final class ReadOnlyTableModel extends DefaultTableModel {
    public ReadOnlyTableModel(Object[] columns) { super(columns, 0); }
    @Override public boolean isCellEditable(int row, int column) { return false; }
}
