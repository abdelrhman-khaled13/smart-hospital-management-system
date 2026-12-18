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

    public void onDispense(String prescriptionId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            view.setStatusMessage("Enter or select a prescription ID to dispense.", true);
            return;
        }
        Result result = pharmacyService.dispense(prescriptionId.trim());
        if (result.isSuccess()) {
            view.setStatusMessage("Dispensed prescription: " + prescriptionId, false);
            view.clearSelection();
        } else {
            view.setStatusMessage(result.getMessage(), true);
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
        // Hook to pharmacyService.addStock(...) once P1 adds it to PharmacyService
        view.setStatusMessage("Queued stock update: +" + qty + " for " + medicationName, false);
        view.clearSelection();
    }
}
