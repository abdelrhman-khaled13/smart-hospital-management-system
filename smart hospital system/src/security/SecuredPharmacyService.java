package security;

import common.Result;
import domain.pharmacy.Prescription;
import service.PharmacyService;

public class SecuredPharmacyService implements PharmacyService {
    private final PharmacyService target;
    private final AuthorizationGuard guard;

    public SecuredPharmacyService(PharmacyService target, AuthorizationGuard guard) {
        this.target = target;
        this.guard = guard;
    }

    @Override
    public Result createPrescription(Prescription prescription) {
        guard.require(Permission.CREATE_PRESCRIPTION);
        return target.createPrescription(prescription);
    }

    @Override
    public Result dispense(String prescriptionId) {
        guard.require(Permission.DISPENSE_MEDICATION);
        return target.dispense(prescriptionId);
    }
}
