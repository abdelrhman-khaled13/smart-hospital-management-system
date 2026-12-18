import events.ActivityLog;
import events.EventBus;
import common.Clock;
import common.IdGenerator;
import data.Store;
import data.UnitOfWork;
import data.codecs.AppointmentCodec;
import data.codecs.DepartmentCodec;
import data.codecs.DoctorCodec;
import data.codecs.PatientCodec;
import data.codecs.QueueEntryCodec;
import data.codecs.UserAccountCodec;
import security.Role;
import security.SecuredAppointmentService;
import security.SecuredDashboardService;
import security.SecuredDoctorService;
import security.SecuredPatientService;
import security.SecuredQueueService;
import security.AuthService;
import security.AuthorizationGuard;
import security.SecuredConsultationService;
import security.SecuredPharmacyService;
import security.SecuredBillingService;
import security.SecuredReportService;
import UI.mainframe.Navigator;
import UI.appointments.AppointmentsPanel;
import UI.appointments.AppointmentsPresenter;
import UI.dashboard.DashboardPanel;
import UI.dashboard.DashboardPresenter;
import UI.doctors.DoctorsPanel;
import UI.doctors.DoctorsPresenter;
import UI.patients.PatientsPanel;
import UI.patients.PatientsPresenter;
import UI.queue.QueuePanel;
import UI.queue.QueuePresenter;
import UI.users.UsersPanel;
import UI.users.UsersPresenter;
import UI.consultation.ConsultationPanel;
import UI.consultation.ConsultationPresenter;
import UI.pharmacy.PharmacyPanel;
import UI.pharmacy.PharmacyPresenter;
import UI.billing.BillingPanel;
import UI.billing.BillingPresenter;
import UI.reports.ReportsPanel;
import UI.reports.ReportsPresenter;
import service.impl.AppointmentServiceImpl;
import service.impl.BillingServiceImpl;
import service.impl.ConsultationServiceImpl;
import service.impl.DashboardServiceImpl;
import service.impl.DoctorServiceImpl;
import service.impl.PatientServiceImpl;
import service.impl.PharmacyServiceImpl;
import service.impl.QueueServiceImpl;
import service.impl.ReportServiceImpl;
import service.impl.UserAccountRepositoryImpl;
import service.UserAccountRepository;
import service.rules.BookingRuleChain;
import service.rules.PriorityFifoPolicy;
import workflow.VisitWorkflowFacade;
import common.Result;
import domain.people.Patient;
import common.StorageException;
import domain.scheduling.Appointment;


public final class AppContext {
    private final EventBus eventBus;
    private final ActivityLog activityLog;
    private final AuthorizationGuard authorizationGuard;
    private final AuthService authService;
    private final Store userStore;
    private final Store patientStore;
    private final Store doctorStore;
    private final Store departmentStore;
    private final Store appointmentStore;
    private final Store queueStore;
    private final Store consultationStore;
    private final Store testStore;
    private final Store medicationStore;
    private final Store prescriptionStore;
    private final Store prescriptionItemStore;
    private final Store invoiceStore;
    private final Store invoiceItemStore;
    private final Store paymentStore;
    private final UnitOfWork unitOfWork;
    private final IdGenerator ids;
    private final SecuredPatientService patientService;
    private final SecuredDoctorService doctorService;
    private final SecuredAppointmentService appointmentService;
    private final SecuredQueueService queueService;
    private final SecuredDashboardService dashboardService;
    private final SecuredConsultationService consultationService;
    private final SecuredPharmacyService pharmacyService;
    private final SecuredBillingService billingService;
    private final SecuredReportService reportService;

    public AppContext() throws StorageException {
        data.FileLogging.initialize();
        eventBus = new EventBus();
        activityLog = ActivityLog.attachTo(eventBus, 200);
        authorizationGuard = new AuthorizationGuard();
        ids = new IdGenerator();
        userStore = store("users", "users.csv", new UserAccountCodec());
        patientStore = store("patients", "patients.csv", new PatientCodec());
        doctorStore = store("doctors", "doctors.csv", new DoctorCodec());
        departmentStore = store("departments", "departments.csv", new DepartmentCodec());
        appointmentStore = store("appointments", "appointments.csv", new AppointmentCodec());
        queueStore = store("queue", "queue.csv", new QueueEntryCodec());
        consultationStore = store("consultations", "consultations.csv", ConsultationServiceImpl.CONSULTATION_CODEC);
        testStore = store("tests", "tests.csv", ConsultationServiceImpl.TEST_CODEC);
        medicationStore = store("medications", "medications.csv", PharmacyServiceImpl.MEDICATION_CODEC);
        prescriptionStore = store("prescriptions", "prescriptions.csv", PharmacyServiceImpl.PRESCRIPTION_CODEC);
        prescriptionItemStore = store("prescription items", "prescription-items.csv", PharmacyServiceImpl.ITEM_CODEC);
        invoiceStore = store("invoices", "invoices.csv", BillingServiceImpl.INVOICE_CODEC);
        invoiceItemStore = store("invoice items", "invoice-items.csv", BillingServiceImpl.ITEM_CODEC);
        paymentStore = store("payments", "payments.csv", BillingServiceImpl.PAYMENT_CODEC);
        unitOfWork = new UnitOfWork(userStore, patientStore, doctorStore, departmentStore, appointmentStore, queueStore,
                consultationStore, testStore, medicationStore, prescriptionStore, prescriptionItemStore,
                invoiceStore, invoiceItemStore, paymentStore);
        UserAccountRepository userAccounts = new UserAccountRepositoryImpl(userStore, unitOfWork);
        authService = new AuthService(authorizationGuard, userAccounts);
        ids.sync("PAT", patientStore.count()); ids.sync("DOC", doctorStore.count());
        ids.sync("DEP", departmentStore.count()); ids.sync("APT", appointmentStore.count());
        ids.sync("CON", consultationStore.count()); ids.sync("TST", testStore.count()); ids.sync("MED", medicationStore.count());
        ids.sync("RX", prescriptionStore.count()); ids.sync("RXI", prescriptionItemStore.count());
        ids.sync("INV", invoiceStore.count()); ids.sync("ITM", invoiceItemStore.count()); ids.sync("PAY", paymentStore.count());
        PatientServiceImpl patients = new PatientServiceImpl(patientStore, unitOfWork, eventBus, ids);
        DoctorServiceImpl doctors = new DoctorServiceImpl(doctorStore, departmentStore, unitOfWork, ids);
        AppointmentServiceImpl appointments = new AppointmentServiceImpl(appointmentStore, patientStore, doctorStore,
                departmentStore, unitOfWork, eventBus, ids, BookingRuleChain.standard(Clock.system()));
        QueueServiceImpl queue = new QueueServiceImpl(queueStore, appointmentStore, appointments, unitOfWork,
                eventBus, ids, new PriorityFifoPolicy());
        ConsultationServiceImpl consultations = new ConsultationServiceImpl(consultationStore, testStore, appointmentStore, unitOfWork, ids);
        PharmacyServiceImpl pharmacy = new PharmacyServiceImpl(medicationStore, prescriptionStore, prescriptionItemStore,
                consultationStore, appointmentStore, unitOfWork, eventBus, ids);
        BillingServiceImpl billing = new BillingServiceImpl(invoiceStore, invoiceItemStore, paymentStore,
                appointmentStore, doctorStore, unitOfWork, eventBus, ids);
        ReportServiceImpl reports = new ReportServiceImpl(patientStore, appointmentStore, invoiceStore, medicationStore,
                prescriptionStore, doctorStore, departmentStore);
        DashboardServiceImpl dashboard = new DashboardServiceImpl(patientStore, doctorStore, departmentStore,
                appointmentStore, queueStore, activityLog, paymentStore, medicationStore);
        patientService = new SecuredPatientService(patients, authorizationGuard);
        doctorService = new SecuredDoctorService(doctors, authorizationGuard);
        appointmentService = new SecuredAppointmentService(appointments, authorizationGuard);
        queueService = new SecuredQueueService(queue, authorizationGuard);
        dashboardService = new SecuredDashboardService(dashboard, authorizationGuard);
        VisitWorkflowFacade workflow = new VisitWorkflowFacade(unitOfWork, consultations, pharmacy, appointments, queue, eventBus);
        consultationService = new SecuredConsultationService(consultations, workflow, authorizationGuard);
        pharmacyService = new SecuredPharmacyService(pharmacy, authorizationGuard);
        billingService = new SecuredBillingService(billing, authorizationGuard);
        reportService = new SecuredReportService(reports, authorizationGuard);

        Result bootstrap = authService.bootstrapFirstAccount(
                new domain.people.UserAccount("USR-ADMIN", "admin", "System Administrator", "", Role.ADMINISTRATOR),
                "Admin123!");
        if (!bootstrap.isSuccess()) throw new IllegalStateException(bootstrap.getMessage());
    }

    public void configureNavigator(Navigator navigator) {
        if (navigator == null) throw new IllegalArgumentException("Navigator is required");
        navigator.setVisibleWhen("overview", () -> authorizationGuard.allows(security.Permission.DASHBOARD_VIEW));
        navigator.setVisibleWhen("patients", () -> authorizationGuard.allows(security.Permission.PATIENT_VIEW));
        navigator.setVisibleWhen("appointments", () -> authorizationGuard.allows(security.Permission.APPOINTMENT_VIEW));
        navigator.setVisibleWhen("queue", () -> authorizationGuard.allows(security.Permission.QUEUE_VIEW));
        navigator.setVisibleWhen("doctors", () -> authorizationGuard.allows(security.Permission.DOCTOR_VIEW));
        navigator.setVisibleWhen("users", () -> authorizationGuard.allows(security.Permission.USER_MANAGE));
        navigator.setVisibleWhen("consultation", () -> authorizationGuard.allows(security.Permission.CONSULTATION_VIEW));
        navigator.setVisibleWhen("pharmacy", () -> authorizationGuard.allows(security.Permission.INVENTORY_VIEW)
                || authorizationGuard.allows(security.Permission.PRESCRIPTION_VIEW));
        navigator.setVisibleWhen("billing", () -> authorizationGuard.allows(security.Permission.INVOICE_VIEW));
        navigator.setVisibleWhen("reports", () -> authorizationGuard.allows(security.Permission.BILLING_REPORT_VIEW));
        final ConsultationPresenter[] consultationPresenter = new ConsultationPresenter[1];
        final String[] pendingAppointmentId = new String[1];
        final String[] pendingPatientName = new String[1];
        final String[] pendingPatientDetails = new String[1];
        navigator.replaceFactory("overview", () -> {
            DashboardPanel panel = new DashboardPanel();
            DashboardPresenter presenter = new DashboardPresenter(panel, dashboardService);
            panel.setPresenter(presenter); presenter.load(); return panel;
        });
        navigator.replaceFactory("patients", () -> {
            PatientsPanel panel = new PatientsPanel();
            PatientsPresenter presenter = new PatientsPresenter(panel, patientService);
            panel.setPresenter(presenter); presenter.loadPatients(); return panel;
        });
        navigator.replaceFactory("appointments", () -> {
            AppointmentsPanel panel = new AppointmentsPanel();
            AppointmentsPresenter presenter = new AppointmentsPresenter(panel, appointmentService);
            panel.setPresenter(presenter); presenter.load(); return panel;
        });
        navigator.replaceFactory("queue", () -> {
            QueuePanel panel = new QueuePanel();
            QueuePresenter presenter = new QueuePresenter(panel, queueService);
            presenter.setOnConsultationRequested(appointmentId -> {
                try {
                    Result appointmentResult = appointmentService.getById(appointmentId);
                    if (!appointmentResult.isSuccess()) {
                        panel.showError(appointmentResult.getMessage());
                        return;
                    }
                    Appointment appointment = (Appointment) appointmentResult.getData();
                    Result patientResult = patientService.getById(appointment.getPatientId());
                    if (!patientResult.isSuccess()) {
                        panel.showError(patientResult.getMessage());
                        return;
                    }
                    Patient patient = (Patient) patientResult.getData();
                    String details = patient.getId() + " · " + patient.getPhone();
                    if (consultationPresenter[0] == null) {
                        pendingAppointmentId[0] = appointmentId;
                        pendingPatientName[0] = patient.getName();
                        pendingPatientDetails[0] = details;
                    } else {
                        consultationPresenter[0].loadVisit(
                                appointmentId, patient.getName(), details, "", "");
                    }
                    navigator.navigateTo("consultation");
                } catch (RuntimeException exception) {
                    panel.showError(exception.getMessage() == null
                            ? "Could not load consultation details." : exception.getMessage());
                }
            });
            panel.setPresenter(presenter); presenter.load(); return panel;
        });
        navigator.replaceFactory("doctors", () -> {
            DoctorsPanel panel = new DoctorsPanel();
            DoctorsPresenter presenter = new DoctorsPresenter(panel, doctorService);
            panel.setPresenter(presenter); presenter.refresh(); return panel;
        });
        navigator.replaceFactory("users", () -> {
            UsersPanel panel = new UsersPanel();
            UsersPresenter presenter = new UsersPresenter(panel, authService, authorizationGuard);
            panel.setPresenter(presenter); presenter.refresh(); return panel;
        });
        navigator.replaceFactory("consultation", () -> {
            ConsultationPanel panel = new ConsultationPanel();
            ConsultationPresenter presenter = new ConsultationPresenter(panel, consultationService);
            consultationPresenter[0] = presenter;
            if (pendingAppointmentId[0] != null) {
                presenter.loadVisit(pendingAppointmentId[0], pendingPatientName[0], pendingPatientDetails[0], "", "");
                pendingAppointmentId[0] = null; pendingPatientName[0] = null; pendingPatientDetails[0] = null;
            } else {
                presenter.loadVisit(null, "No patient selected", "Start from the Patient Queue.", "", "");
            }
            panel.setPresenter(presenter); return panel;
        });
        navigator.replaceFactory("pharmacy", () -> {
            PharmacyPanel panel = new PharmacyPanel();
            PharmacyPresenter presenter = new PharmacyPresenter(panel, pharmacyService);
            panel.setPresenter(presenter); presenter.loadInventory(); return panel;
        });
        navigator.replaceFactory("billing", () -> {
            BillingPanel panel = new BillingPanel();
            BillingPresenter presenter = new BillingPresenter(panel, billingService);
            panel.setPresenter(presenter); return panel;
        });
        navigator.replaceFactory("reports", () -> {
            ReportsPanel panel = new ReportsPanel();
            ReportsPresenter presenter = new ReportsPresenter(panel, reportService, dashboardService);
            panel.setPresenter(presenter); return panel;
        });
    }

    private static Store store(String name, String file, data.codecs.RowCodec codec) {
        return new Store(name, file, codec);
    }

    public EventBus eventBus() { return eventBus; }
    public ActivityLog activityLog() { return activityLog; }
    public AuthorizationGuard authorizationGuard() { return authorizationGuard; }
    public AuthService authService() { return authService; }
    public UnitOfWork unitOfWork() { return unitOfWork; }
    public SecuredPatientService patientService() { return patientService; }
    public SecuredDoctorService doctorService() { return doctorService; }
    public SecuredAppointmentService appointmentService() { return appointmentService; }
    public SecuredQueueService queueService() { return queueService; }
    public SecuredDashboardService dashboardService() { return dashboardService; }
    public SecuredConsultationService consultationService() { return consultationService; }
    public SecuredPharmacyService pharmacyService() { return pharmacyService; }
    public SecuredBillingService billingService() { return billingService; }
    public SecuredReportService reportService() { return reportService; }

    public String[] storageWarnings() {
        Store[] stores = {userStore, patientStore, doctorStore, departmentStore, appointmentStore, queueStore, consultationStore,
                testStore, medicationStore, prescriptionStore, prescriptionItemStore, invoiceStore, invoiceItemStore, paymentStore};
        java.util.List<String> warnings = new java.util.ArrayList<>();
        for (Store store : stores) if (store.getLoadWarning() != null) warnings.add(store.getLoadWarning());
        String[] result = new String[warnings.size()];
        for (int i = 0; i < result.length; i++) result[i] = warnings.get(i);
        return result;
    }

}
