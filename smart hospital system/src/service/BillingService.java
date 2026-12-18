package service;

import common.Money;
import common.Result;
import common.StorageException;
import service.dto.InvoiceItemDraft;
import service.dto.InvoiceQuery;
import service.dto.InvoiceRequest;
import service.dto.PaymentRequest;

public interface BillingService {


    Result createInvoice(InvoiceRequest request) throws StorageException;

    Result addItem(String invoiceId, InvoiceItemDraft item) throws StorageException;

    Result applyDiscount(String invoiceId, Money discount) throws StorageException;


    Result recordPayment(PaymentRequest request) throws StorageException;

    Result getInvoice(String invoiceId);

    Result invoicesForPatient(String patientId);


    Result search(InvoiceQuery query);
    Result paymentHistory(String invoiceId);

    Result outstandingBalance(String patientId);
}
