package service.impl;

import common.IdGenerator;
import common.Money;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import data.codecs.DepartmentCodec;
import data.codecs.DoctorCodec;
import data.codecs.PatientCodec;
import domain.billing.InvoiceStatus;
import domain.billing.PaymentMethod;
import domain.people.Doctor;
import domain.scheduling.Appointment;
import domain.scheduling.AppointmentStatus;
import domain.value.TimeSlot;
import events.EventBus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.dto.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

class BillingMedicationTest {
    @TempDir Path dir;

    private Store store(String name, data.codecs.RowCodec codec) {
        return new Store(name, dir.resolve(name + ".csv"), dir.resolve(name + ".bak"), codec);
    }

    private class Fixture {
        Store appointments = store("appointments", new AppointmentCodec());
        Store doctors = store("doctors", new DoctorCodec());
        Store patients = store("patients", new PatientCodec());
        Store departments = store("departments", new DepartmentCodec());
        Store meds = store("medications", PharmacyServiceImpl.MEDICATION_CODEC);
        Store rx = store("prescriptions", PharmacyServiceImpl.PRESCRIPTION_CODEC);
        Store rxItems = store("rx-items", PharmacyServiceImpl.ITEM_CODEC);
        Store consultations = store("consultations", ConsultationServiceImpl.CONSULTATION_CODEC);
        Store invoices = store("invoices", BillingServiceImpl.INVOICE_CODEC);
        Store invoiceItems = store("invoice-items", BillingServiceImpl.ITEM_CODEC);
        Store payments = store("payments", BillingServiceImpl.PAYMENT_CODEC);
        Store charges = store("charges", MedicationChargeLedger.CODEC);
        UnitOfWork uow = new UnitOfWork(appointments, doctors, patients, departments, meds, rx, rxItems,
                consultations, invoices, invoiceItems, payments, charges);
        IdGenerator ids = new IdGenerator();
        EventBus events = new EventBus();
        MedicationChargeLedger ledger = new MedicationChargeLedger(charges, rx, rxItems, meds, ids);
        BillingServiceImpl billing = new BillingServiceImpl(invoices, invoiceItems, payments, appointments,
                doctors, ledger, uow, events, ids);
        PharmacyServiceImpl pharmacy = new PharmacyServiceImpl(meds, rx, rxItems, consultations,
                appointments, uow, events, ids, billing);
        ReportServiceImpl reports = new ReportServiceImpl(patients, appointments, invoices, meds, rx, doctors, departments);

        void seed(int alreadyDispensed) throws Exception {
            Appointment appointment = new Appointment();
            appointment.setId("APT-1"); appointment.setPatientId("PAT-1"); appointment.setDoctorId("DOC-1");
            appointment.setSlot(new TimeSlot(LocalDate.of(2030, 1, 1), LocalTime.of(9, 0), LocalTime.of(9, 30)));
            appointment.setStatus(AppointmentStatus.COMPLETED);
            Doctor doctor = new Doctor();
            doctor.setId("DOC-1"); doctor.setName("Doctor"); doctor.setPhone("01012345678");
            doctor.setSpecialty("General"); doctor.setConsultationFee(Money.parse("100"));
            uow.execute(() -> {
                appointments.save(appointment); doctors.save(doctor);
                meds.save(new StoredRow("MED-1", "Example", "Category", "20", "2", "20.00", "true"));
                rx.save(new StoredRow("RX-1", "CON-1", "APT-1", "PAT-1",
                        alreadyDispensed == 0 ? "PENDING" : "PARTIALLY_DISPENSED", "", "2030-01-01T09:30:00"));
                rxItems.save(new StoredRow("RXI-1", "RX-1", "MED-1", "Dose", "Frequency", "2", "4", "", String.valueOf(alreadyDispensed)));
            });
        }
        InvoiceSnapshot invoice() {
            return (InvoiceSnapshot) billing.getInvoice("INV-0001").getData();
        }
    }

    @Test void chargesDispensedQuantitiesAndTracksPartialPayments() throws Exception {
        Fixture f = new Fixture(); f.seed(0);
        assertTrue(f.pharmacy.dispense(new DispenseRequest("RX-1", new DispenseLine[]{new DispenseLine("RXI-1", 2)})).isSuccess());
        var created = f.billing.createInvoice(new InvoiceRequest("APT-1", null, Money.ZERO));
        assertTrue(created.isSuccess(), created.getMessage());
        assertEquals(Money.parse("140"), f.invoice().total());
        assertEquals(2, f.invoice().items().length);
        assertTrue(f.billing.recordPayment(new PaymentRequest("INV-0001", Money.parse("60"), PaymentMethod.CASH)).isSuccess());
        assertEquals(InvoiceStatus.PARTIALLY_PAID, f.invoice().status());
        assertEquals(Money.parse("80"), f.invoice().remaining());

        var report = (Report) f.reports.generate(ReportType.FINANCIAL_SUMMARY, null, null).getData();
        assertEquals("1", report.rows()[0][2]);
        assertEquals("80.00", report.rows()[0][6]);
        var unpaid = (Report) f.reports.generate(ReportType.UNPAID_BALANCES, null, null).getData();
        assertEquals("PARTIALLY_PAID", unpaid.rows()[0][2]);
        assertEquals("80.00", unpaid.rows()[0][3]);

        f.uow.execute(() -> {
            StoredRow med = (StoredRow) f.meds.findById("MED-1").orElseThrow();
            f.meds.save(med.with(5, "30.00"));
        });
        assertTrue(f.pharmacy.dispense(new DispenseRequest("RX-1", null)).isSuccess());
        assertEquals(Money.parse("200"), f.invoice().total());
        assertEquals(Money.parse("140"), f.invoice().remaining());
        assertEquals(3, f.invoice().items().length);
        assertTrue(f.billing.createInvoice(InvoiceRequest.syncMedicines("APT-1")).isSuccess());
        assertEquals(3, f.invoice().items().length);
        assertTrue(f.billing.recordPayment(new PaymentRequest("INV-0001", Money.parse("140"), PaymentMethod.CARD)).isSuccess());
        assertEquals(InvoiceStatus.PAID, f.invoice().status());
    }

    @Test void importsEarlierDispensesOnceAndLabelsCurrentPrice() throws Exception {
        Fixture f = new Fixture(); f.seed(2);
        f.uow.execute(() -> f.invoices.save(new StoredRow("INV-0001", "APT-1", "PAT-1", "100.00",
                "0.00", "100.00", "0.00", "UNPAID", "2030-01-01T10:00:00")));
        assertTrue(f.billing.createInvoice(InvoiceRequest.syncMedicines("APT-1")).isSuccess());
        assertEquals(Money.parse("140"), f.invoice().total());
        assertTrue(f.invoice().items()[0].description().contains("current price"));
        assertTrue(f.billing.createInvoice(InvoiceRequest.syncMedicines("APT-1")).isSuccess());
        assertEquals(1, f.invoice().items().length);
        assertEquals(1, f.charges.count());
    }
}
