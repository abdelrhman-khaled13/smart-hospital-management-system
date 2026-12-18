package security;

import common.Result;
import domain.billing.Payment;
import service.BillingService;

public class SecuredBillingService implements BillingService {
    private final BillingService target;
    private final AuthorizationGuard guard;

    public SecuredBillingService(BillingService target, AuthorizationGuard guard) {
        this.target = target;
        this.guard = guard;
    }

    @Override
    public Result recordPayment(Payment payment) {
        guard.require(Permission.RECORD_PAYMENT);
        return target.recordPayment(payment);
    }
}
