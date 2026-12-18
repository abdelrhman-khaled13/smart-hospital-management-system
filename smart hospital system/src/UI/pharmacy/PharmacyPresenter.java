package UI.pharmacy;

import common.Result;
import domain.pharmacy.Prescription;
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
            java.util.List records = (java.util.List) result.getData();
            Object[][] rows = new Object[records.size()][];
            for (int i = 0; i < records.size(); i++) {
                Object[] item = (Object[]) records.get(i);
                rows[i] = new Object[]{item[1], item[2], item[3], item[4], item[5], item[6]};
            }
            view.setInventoryRows(rows);
        } catch (RuntimeException ex) {
            view.setStatusMessage(message(ex), true);
        }
    }

    public void onDispense(String prescriptionId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            view.setStatusMessage("Enter or select a prescription ID to dispense.", true);
            return;
        }
        try {
            Result result = pharmacyService.dispense(prescriptionId.trim());
            if (result.isSuccess()) {
                view.setStatusMessage("Dispensed prescription: " + prescriptionId, false);
                view.clearSelection();
                loadInventory();
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (RuntimeException ex) {
            view.setStatusMessage(message(ex), true);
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
        try {
            Result search = pharmacyService.searchMedications(medicationName.trim());
            if (!search.isSuccess()) {
                view.setStatusMessage(search.getMessage(), true);
                return;
            }
            java.util.List found = (java.util.List) search.getData();
            Object[] match = null;
            for (Object value : found) {
                Object[] row = (Object[]) value;
                if (medicationName.trim().equalsIgnoreCase(String.valueOf(row[1]))) match = row;
            }
            if (match == null) {
                view.setStatusMessage("Medication was not found. Add it before receiving stock.", true);
                return;
            }
            Result result = pharmacyService.addStock(String.valueOf(match[0]), qty);
            if (result.isSuccess()) {
                view.setStatusMessage("Stock updated: +" + qty + " for " + medicationName, false);
                view.clearSelection();
                loadInventory();
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (Exception ex) {
            view.setStatusMessage(message(ex), true);
        }
    }

    private static String message(Exception ex) {
        return ex.getMessage() == null ? "Pharmacy operation could not be completed." : ex.getMessage();
    }
}
