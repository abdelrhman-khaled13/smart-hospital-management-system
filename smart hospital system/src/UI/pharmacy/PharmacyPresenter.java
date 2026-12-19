package UI.pharmacy;

import common.Result;
import common.Money;
import UI.component.MedicationOption;
import domain.pharmacy.Prescription;
import service.dto.PrescriptionSummary;
import service.dto.PrescriptionDetails;
import service.dto.PrescriptionItemView;
import service.dto.PrescriptionLine;
import service.dto.DispenseRequest;
import service.dto.DispenseLine;
import java.util.List;
import service.dto.MedicationDraft;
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
                rows[i] = new Object[]{item[0], item[1], item[2], item[3], item[4], item[5], item[6]};
            }
            view.setInventoryRows(rows);
        } catch (RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    public void loadPrescriptions() {
        try {
            Result result = pharmacyService.pendingPrescriptions();
            if (result.isSuccess()) view.setPendingPrescriptions(TypedLists.copyOf(result.getData(), PrescriptionSummary.class));
            else view.setStatusMessage(result.getMessage(), true);
        } catch (RuntimeException ex) { view.setStatusMessage(message(ex), true); }
    }

    public void onViewPrescription(String id) {
        view.clearPrescription();
        if (id == null || id.isBlank()) { view.setStatusMessage("Enter or select an Rx ID.", true); return; }
        try {
            Result result = pharmacyService.getPrescription(id.trim());
            if (result.isSuccess()) view.showPrescription((PrescriptionDetails) result.getData());
            else view.setStatusMessage(result.getMessage(), true);
        } catch (RuntimeException ex) { view.setStatusMessage(message(ex), true); }
    }

    public List<MedicationOption> medications() {
        try {
            Result result = pharmacyService.searchMedications("");
            if (result.isSuccess()) return MedicationOption.fromResult(result.getData());
            view.setStatusMessage(result.getMessage(), true);
        } catch (RuntimeException ex) { view.setStatusMessage(message(ex), true); }
        return List.of();
    }

    public void onResolveLegacy(String rxId, PrescriptionItemView item, Prescription.Item replacement) {
        try {
            PrescriptionLine line = new PrescriptionLine(replacement.medicationId(), replacement.dosage(),
                    replacement.frequency(), replacement.durationDays(), replacement.quantity(), replacement.instructions());
            Result result = pharmacyService.dispense(new DispenseRequest(rxId,
                    new DispenseLine[]{new DispenseLine(item.id(), replacement.quantity(), line)}));
            if (result.isSuccess()) {
                view.setStatusMessage("Linked and dispensed " + rxId + ".", false);
                loadInventory(); loadPrescriptions(); onViewPrescription(rxId);
            } else view.setStatusMessage(result.getMessage(), true);
        } catch (StorageException | RuntimeException ex) { view.setStatusMessage(message(ex), true); }
    }

    public void onDispensePart(String prescriptionId, PrescriptionItemView item, int quantity) {
        if (prescriptionId == null || prescriptionId.isBlank() || item == null || item.isLegacy()
                || quantity <= 0 || quantity > item.remaining()) {
            view.setStatusMessage("Choose a linked item and a quantity within its remaining amount.", true);
            return;
        }
        dispense(new DispenseRequest(prescriptionId, new DispenseLine[]{new DispenseLine(item.id(), quantity)}));
    }

    public void onDispense(String prescriptionId) {
        if (prescriptionId == null || prescriptionId.isBlank()) {
            view.setStatusMessage("Enter or select a prescription ID to dispense.", true);
            return;
        }
        dispense(new DispenseRequest(prescriptionId.trim(), null));
    }

    private void dispense(DispenseRequest request) {
        String id = request.prescriptionId();
        try {
            Result result = pharmacyService.dispense(request);
            if (result.isSuccess()) {
                view.setStatusMessage("Dispensed prescription: " + id, false);
                view.clearSelection();
                loadInventory(); loadPrescriptions(); onViewPrescription(id);
            } else {
                view.setStatusMessage(result.getMessage(), true);
            }
        } catch (StorageException | RuntimeException exception) {
            view.setStatusMessage(message(exception), true);
        }
    }

    public void onAddMedication(String name, String category, String stock, String reorder, String price) {
        if (name == null || name.isBlank() || category == null || category.isBlank()) {
            view.setStatusMessage("Medication name and category are required.", true);
            return;
        }
        try {
            int initialStock = Integer.parseInt(stock.trim());
            int reorderLevel = Integer.parseInt(reorder.trim());
            Money unitPrice = Money.parse(price);
            if (initialStock < 0 || reorderLevel < 0 || unitPrice.isNegative()) {
                view.setStatusMessage("Stock, reorder level and price cannot be negative.", true);
                return;
            }
            Result result = pharmacyService.addMedication(new MedicationDraft(
                    name.trim(), category.trim(), initialStock, reorderLevel, unitPrice));
            if (result.isSuccess()) {
                view.setStatusMessage("Medication added.", false);
                view.clearSelection();
                loadInventory();
            } else view.setStatusMessage(result.getMessage(), true);
        } catch (IllegalArgumentException | NullPointerException ex) {
            view.setStatusMessage("Enter valid stock and reorder quantities and a valid price.", true);
        } catch (StorageException | RuntimeException ex) {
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
