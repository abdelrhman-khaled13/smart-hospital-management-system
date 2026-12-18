package service;

import common.Result;
import domain.billing.Payment;

public interface BillingService {
    Result recordPayment(Payment payment);
}
