package UI.component;

import UI.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;


public class DataTable extends JPanel {

    
    public interface ValueGetter {
        Object get(Object row);
    }

    
    public interface RowListener {
        void rowSelected(Object row);
    }

    
    public static final class Column {
        private final String name;
        private final ValueGetter getter;
        private int width = 120;
        private boolean badge;
        private TableCellRenderer renderer;

        private Column(String name, ValueGetter getter) {
            this.name = Objects.requireNonNull(name, "name");
            this.getter = Objects.requireNonNull(getter, "getter");
        }

        public static Column of(String name, ValueGetter getter) {
            return new Column(name, getter);
        }

        public Column width(int preferredWidth) {
            this.width = preferredWidth;
            return this;
        }

        
        public Column badge() {
            this.badge = true;
            return this;
        }

        public Column renderer(TableCellRenderer cellRenderer) {
            this.renderer = cellRenderer;
            return this;
        }
    }

    private static final String CARD_TABLE = "table";
    private static final String CARD_EMPTY = "empty";

    private final List<Column> columns;
    private final List<Object> rows = new ArrayList<>();
    private final RowModel model = new RowModel();
    
    private final JTable table;
    private final TableRowSorter<RowModel> sorter;
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);

    private String emptyMessage = "Nothing to show yet.";
    private String filterText = "";
    private Predicate<Object> rowPredicate = row -> true;

    public DataTable(List<Column> columns) {
        this.columns = List.copyOf(columns);
        this.table = new JTable(model);
        this.sorter = new TableRowSorter<>(model);
        setLayout(new BorderLayout());
        setOpaque(false);

        table.setRowSorter(sorter);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.ROW_SELECTED);
        table.setSelectionForeground(Theme.TEXT);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.SURFACE);
        table.getAccessibleContext().setAccessibleName("Data table");

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setFont(Theme.FONT_SMALL.deriveFont(java.awt.Font.BOLD));
        header.setForeground(Theme.TEXT_MUTED);
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        for (int i = 0; i < this.columns.size(); i++) {
            Column column = this.columns.get(i);
            var tableColumn = table.getColumnModel().getColumn(i);
            tableColumn.setPreferredWidth(column.width);
            if (column.badge) {
                tableColumn.setCellRenderer(new BadgeRenderer());
            } else if (column.renderer != null) {
                tableColumn.setCellRenderer(column.renderer);
            } else {
                tableColumn.setCellRenderer(new TextRenderer());
            }
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);

        emptyLabel.setFont(Theme.FONT_BODY);
        emptyLabel.setForeground(Theme.TEXT_MUTED);
        JPanel emptyPanel = new JPanel(new BorderLayout());
        emptyPanel.setBackground(Theme.SURFACE);
        emptyPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        emptyPanel.add(emptyLabel, BorderLayout.CENTER);

        body.setOpaque(false);
        body.add(scroll, CARD_TABLE);
        body.add(emptyPanel, CARD_EMPTY);
        add(body, BorderLayout.CENTER);

        refreshEmptyState();
    }

    // ---- data ----

    @SuppressWarnings("rawtypes") 
    public void setRows(List newRows) {
        Object previous = getSelectedRow();
        rows.clear();
        rows.addAll(newRows);
        model.fireTableDataChanged();
        applyFilter();
        if (previous != null) {
            select(previous);
        }
    }

    public List<Object> getRows() {
        return List.copyOf(rows);
    }

    public int getRowCount() {
        return rows.size();
    }

   
    public int getVisibleRowCount() {
        return table.getRowCount();
    }

    // ---- filtering ----

    
    public void setFilterText(String text) {
        this.filterText = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        applyFilter();
    }

    
    public void setRowPredicate(Predicate<Object> predicate) {
        this.rowPredicate = predicate == null ? row -> true : predicate;
        applyFilter();
    }

    public void setEmptyMessage(String message) {
        this.emptyMessage = message;
        refreshEmptyState();
    }

    // ---- selection ----

    
    public Object getSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    public void clearSelection() {
        table.clearSelection();
    }

    public void addSelectionListener(RowListener listener) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                listener.rowSelected(getSelectedRow());
            }
        });
    }

    public void addDoubleClickListener(RowListener listener) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Object row = getSelectedRow();
                    if (row != null) {
                        listener.rowSelected(row);
                    }
                }
            }
        });
    }

    
    public JTable getTable() {
        return table;
    }

    // ---- internals ----

    private void select(Object row) {
        int modelIndex = rows.indexOf(row);
        if (modelIndex < 0) {
            return;
        }
        int viewIndex = table.convertRowIndexToView(modelIndex);
        if (viewIndex >= 0) {
            table.setRowSelectionInterval(viewIndex, viewIndex);
        }
    }

    private void applyFilter() {
        sorter.setRowFilter(new RowFilter<RowModel, Integer>() {
            @Override
            public boolean include(Entry<? extends RowModel, ? extends Integer> entry) {
                Object row = rows.get(entry.getIdentifier());
                if (!rowPredicate.test(row)) {
                    return false;
                }
                if (filterText.isEmpty()) {
                    return true;
                }
                for (int i = 0; i < columns.size(); i++) {
                    if (String.valueOf(entry.getValue(i)).toLowerCase(Locale.ROOT).contains(filterText)) {
                        return true;
                    }
                }
                return false;
            }
        });
        refreshEmptyState();
    }

    private void refreshEmptyState() {
        if (table.getRowCount() > 0) {
            cards.show(body, CARD_TABLE);
            return;
        }
        boolean filtered = !rows.isEmpty();
        emptyLabel.setText(filtered ? "No results match your search or filter." : emptyMessage);
        cards.show(body, CARD_EMPTY);
    }

    //@SuppressWarnings("rawtypes")
    private final class RowModel extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.size();
        }

        @Override
        public String getColumnName(int column) {
            return columns.get(column).name;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Object value = columns.get(columnIndex).getter.get(rows.get(rowIndex));
            return value == null ? "" : value;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return Object.class;
        }
    }

    
    private static final class TextRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (!selected) {
                setBackground(row % 2 == 0 ? Theme.SURFACE : Theme.ROW_ALT);
            }
            setForeground(Theme.TEXT);
            return this;
        }
    }

    
    private static final class BadgeRenderer implements TableCellRenderer {
        private final JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        private final StatusBadge badge = new StatusBadge();

        BadgeRenderer() {
            holder.add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            badge.setStatus(String.valueOf(value));
            holder.setBackground(selected ? Theme.ROW_SELECTED : (row % 2 == 0 ? Theme.SURFACE : Theme.ROW_ALT));
            return holder;
        }
    }
}
