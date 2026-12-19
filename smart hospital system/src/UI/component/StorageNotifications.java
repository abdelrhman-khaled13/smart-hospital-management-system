package UI.component;

import common.StorageException;
import data.Store;
import java.awt.Component;
import javax.swing.JOptionPane;

public final class StorageNotifications {
    private StorageNotifications() {}

    public static void show(Component parent, Store store, String warning) {
        if (warning != null) JOptionPane.showMessageDialog(parent, warning, "CSV data", JOptionPane.WARNING_MESSAGE);
        offerClean(parent, store);
    }

    public static void offerClean(Component parent, Store store) {
        if (!store.needsRepair()) return;
        int choice = JOptionPane.showConfirmDialog(parent,
                "Clean " + store.name() + " CSV? Skipped records will be removed from the active file. "
                        + "A copy of the original will be kept.",
                "Clean CSV", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try { store.repairAndSave(); }
        catch (StorageException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Could not clean CSV", JOptionPane.ERROR_MESSAGE);
        }
    }
}
