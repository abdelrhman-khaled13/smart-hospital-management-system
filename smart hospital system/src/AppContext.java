import data.UnitOfWork;
import events.EventBus;
import security.AuthorizationGuard;
import security.SecuredBillingService;
import security.SecuredConsultationService;
import security.SecuredPharmacyService;
import security.SecuredReportService;
import service.AppointmentService;
import service.BillingService;
import service.ConsultationService;
import service.PharmacyService;
import service.QueueService;
import service.ReportService;
import UI.billing.BillingPanel;
import UI.billing.BillingPresenter;
import UI.consultation.ConsultationPanel;
import UI.consultation.ConsultationPresenter;
import UI.pharmacy.PharmacyPanel;
import UI.pharmacy.PharmacyPresenter;
import UI.reports.ReportsPanel;
import UI.reports.ReportsPresenter;
import UI.mainframe.Navigator;
import workflow.VisitWorkflowFacade;
import common.Result;

public final class AppContext {
    private final VisitWorkflowFacade visitWorkflowFacade;
    private final SecuredConsultationService securedConsultationService;
    private final SecuredPharmacyService securedPharmacyService;
    private final SecuredBillingService securedBillingService;
    private final SecuredReportService securedReportService;
    private final ConsultationPresenter consultationPresenter;
    private final PharmacyPresenter pharmacyPresenter;
    private final BillingPresenter billingPresenter;
    private final ReportsPresenter reportsPresenter;
    private final ConsultationPanel consultationPanel;
    private final PharmacyPanel pharmacyPanel;
    private final BillingPanel billingPanel;
    private final ReportsPanel reportsPanel;

    public AppContext() {
        UnitOfWork unitOfWork = new UnitOfWork();
        AuthorizationGuard guard = new AuthorizationGuard();
        AppointmentService appointmentService = appointmentId -> Result.ok();
        QueueService queueService = tokenId -> Result.ok();
        EventBus eventBus = new EventBus();

        ConsultationService consultationService = consultation -> Result.ok(consultation);
        PharmacyService pharmacyService = new PharmacyService() {
            @Override
            public Result createPrescription(domain.pharmacy.Prescription prescription) {
                return Result.ok(prescription);
            }

            @Override
            public Result dispense(String prescriptionId) {
                return Result.ok();
            }
        };
        BillingService billingService = payment -> Result.ok(payment);
        ReportService reportService = () -> Result.ok("No report data.");

        this.visitWorkflowFacade = new VisitWorkflowFacade(
                unitOfWork,
                consultationService,
                pharmacyService,
                appointmentService,
                queueService,
                eventBus);
        this.securedConsultationService = new SecuredConsultationService(
                consultationService, visitWorkflowFacade, guard);
        this.securedPharmacyService = new SecuredPharmacyService(pharmacyService, guard);
        this.securedBillingService = new SecuredBillingService(billingService, guard);
        this.securedReportService = new SecuredReportService(reportService, guard);

        this.consultationPanel = new ConsultationPanel();
        this.pharmacyPanel = new PharmacyPanel();
        this.billingPanel = new BillingPanel();
        this.reportsPanel = new ReportsPanel();

        this.consultationPresenter = new ConsultationPresenter(
                consultationPanel, securedConsultationService);
        this.pharmacyPresenter = new PharmacyPresenter(
                pharmacyPanel, securedPharmacyService);
        this.billingPresenter = new BillingPresenter(
                billingPanel, securedBillingService);
        this.reportsPresenter = new ReportsPresenter(
                reportsPanel, securedReportService);

        consultationPanel.setPresenter(consultationPresenter);
        pharmacyPanel.setPresenter(pharmacyPresenter);
        billingPanel.setPresenter(billingPresenter);
        reportsPanel.setPresenter(reportsPresenter);
    }

    public void configureNavigator(Navigator navigator) {
        navigator.replaceFactory("consultation", () -> consultationPanel);
        navigator.replaceFactory("pharmacy", () -> pharmacyPanel);
        navigator.replaceFactory("billing", () -> billingPanel);
        navigator.replaceFactory("reports", () -> reportsPanel);
    }

    public void registerPanels(Navigator navigator) {
        configureNavigator(navigator);
    }

    public VisitWorkflowFacade visitWorkflowFacade() { return visitWorkflowFacade; }
    public SecuredConsultationService securedConsultationService() { return securedConsultationService; }
    public SecuredPharmacyService securedPharmacyService() { return securedPharmacyService; }
    public SecuredBillingService securedBillingService() { return securedBillingService; }
    public SecuredReportService securedReportService() { return securedReportService; }
    public ConsultationPresenter consultationPresenter() { return consultationPresenter; }
    public PharmacyPresenter pharmacyPresenter() { return pharmacyPresenter; }
    public BillingPresenter billingPresenter() { return billingPresenter; }
    public ReportsPresenter reportsPresenter() { return reportsPresenter; }
    public ConsultationPanel consultationPanel() { return consultationPanel; }
    public PharmacyPanel pharmacyPanel() { return pharmacyPanel; }
    public BillingPanel billingPanel() { return billingPanel; }
    public ReportsPanel reportsPanel() { return reportsPanel; }
}
