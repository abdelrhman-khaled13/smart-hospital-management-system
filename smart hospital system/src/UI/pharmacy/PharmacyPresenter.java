package UI.pharmacy;

import common.Result;
import common.TypedLists;
import common.StorageException;
import security.SecuredPharmacyService;

public class PharmacyPresenter {
    private final PharmacyView view;
    private final SecuredPharmacyService pharmacyService;

    public PharmacyPresenter(PharmacyView view, SecuredPharmacyService pharmacyService) {
        this.view = view;
        this.pharmacyService = pharmacyService;
    }

    public void loadInventory() {
        try {
            Result result = pharmacyService.searchMedications("");
            if (!result.isSuccess()) {
                view.setStatusMessage(result.getMessage(), true);
                return;
            }
            java.util.List<Object[]> records = TypedLists.copyOf(result.getData(), Object[].class);
            Object[][] rows = new Object[records.size()][];
            for (int i = 0; i < records.size(); i++) {
                Object[] item = records.get(i);
                rows[i] = new Object[]{item[1], item[2], item[3], item[4], item[5], item[6]};
            }
            view.setInventoryRows(rows);
        } catch (RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    public void onDispense(String prescriptionId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            view.setStatusMessage("Enter or select a prescription ID to dispense.", true);
            return;
        }
        String id = prescriptionId.trim();
        try {
            Result result = pharmacyService.dispense(id);
            if (result.isSuccess()) {
                view.setStatusMessage("Dispensed prescription: " + id, false);
                view.clearSelection();
                loadInventory();
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    public void onAddStock(String medicationName, String quantityText) {
        if (medicationName == null || medicationName.isBlank()) {
            view.setStatusMessage("Medication name is required.", true);
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(quantityText.trim());
        } catch (NumberFormatException e) {
            view.setStatusMessage("Quantity must be a valid integer.", true);
            return;
        }
        if (qty <= 0) {
            view.setStatusMessage("Quantity must be greater than zero.", true);
            return;
        }
        String name = medicationName.trim();
        Result search = pharmacyService.searchMedications(name);
        if (!search.isSuccess()) {
            view.setStatusMessage(search.getMessage(), true);
            return;
        }
        java.util.List<Object[]> found = TypedLists.copyOf(search.getData(), Object[].class);
        String medicationId = null;
        for (Object[] row : found) {
            if (row.length > 1 && name.equalsIgnoreCase(String.valueOf(row[1]))) {
                medicationId = String.valueOf(row[0]);
                break;
            }
        }
        if (medicationId == null) {
            view.setStatusMessage("Medication was not found. Add it before receiving stock.", true);
            return;
        }
        try {
            Result result = pharmacyService.addStock(medicationId, qty);
            if (result.isSuccess()) {
                view.setStatusMessage("Stock updated: +" + qty + " for " + name, false);
                view.clearSelection();
                loadInventory();
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (StorageException exception) {
            view.setStatusMessage(message(exception), true);
        } catch (RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    private static String message(Exception ex) {
        return ex.getMessage() == null ? "Pharmacy operation could not be completed." : ex.getMessage();
    }
}
