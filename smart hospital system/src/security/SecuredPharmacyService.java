package security;

import common.Result;
import common.StorageException;
import service.PharmacyService;
import service.dto.DispenseRequest;
import service.dto.MedicationDraft;
import service.dto.PrescriptionDraft;

public final class SecuredPharmacyService implements PharmacyService {
    private final PharmacyService target;
    private final AuthorizationGuard guard;

    public SecuredPharmacyService(PharmacyService target, AuthorizationGuard guard) {
        if (target == null || guard == null) throw new IllegalArgumentException("Target and guard are required");
        this.target = target;
        this.guard = guard;
    }

    @Override public Result createPrescription(PrescriptionDraft draft) throws StorageException {
        guard.require(Permission.PRESCRIPTION_CREATE); return target.createPrescription(draft);
    }
    @Override public Result getPrescription(String id) {
        guard.require(Permission.PRESCRIPTION_VIEW); return target.getPrescription(id);
    }
    @Override public Result pendingPrescriptions() {
        guard.require(Permission.PRESCRIPTION_VIEW); return target.pendingPrescriptions();
    }
    @Override public Result prescriptionsFor(String patientId) {
        guard.require(Permission.PRESCRIPTION_VIEW); return target.prescriptionsFor(patientId);
    }
    @Override public Result checkAvailability(String id) {
        guard.require(Permission.INVENTORY_VIEW); return target.checkAvailability(id);
    }
    @Override public Result dispense(DispenseRequest request) throws StorageException {
        guard.require(Permission.MEDICATION_DISPENSE); return target.dispense(request);
    }
    @Override public Result dispense(String prescriptionId) {
        guard.require(Permission.MEDICATION_DISPENSE);
        try {
            return target.dispense(new DispenseRequest(prescriptionId, new service.dto.DispenseLine[0]));
        } catch (StorageException ex) {
            return Result.fail(common.ErrorCode.STORAGE_ERROR, ex.getMessage());
        }
    }
    @Override public Result reject(String id, String reason) throws StorageException {
        guard.require(Permission.MEDICATION_DISPENSE); return target.reject(id, reason);
    }
    @Override public Result searchMedications(String text) {
        guard.require(Permission.INVENTORY_VIEW); return target.searchMedications(text);
    }
    @Override public Result lowStock() {
        guard.require(Permission.INVENTORY_VIEW); return target.lowStock();
    }
    @Override public Result addMedication(MedicationDraft draft) throws StorageException {
        guard.require(Permission.INVENTORY_MANAGE); return target.addMedication(draft);
    }
    @Override public Result addStock(String id, int quantity) throws StorageException {
        guard.require(Permission.INVENTORY_MANAGE); return target.addStock(id, quantity);
    }
}
