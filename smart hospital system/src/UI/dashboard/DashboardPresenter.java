package UI.dashboard;

import service.DashboardService;
import events.EventBus;
import events.DomainEvent;
import events.Subscription;
import javax.swing.SwingUtilities;
import java.util.Map;

/**
 */
public class DashboardPresenter {
    private final DashboardView view;
    private final DashboardService service;

    private final EventBus events;
    private Subscription subscription;

    public DashboardPresenter(DashboardView view, DashboardService service) {
        this(view, service, null);
    }

    public DashboardPresenter(DashboardView view, DashboardService service, EventBus events) {
        this.view = view;
        this.service = service;
        this.events = events;
    }

    public void activate() {
        if (events != null && subscription == null) {
            subscription = events.subscribe(DomainEvent.class, event -> {
                if (SwingUtilities.isEventDispatchThread()) load();
                else SwingUtilities.invokeLater(() -> { if (subscription != null) load(); });
            });
        }
        load();
    }

    public void dispose() {
        if (subscription != null) { subscription.cancel(); subscription = null; }
    }

    public void load() {
        try {
            Map<String, Integer> counters = service.getCounters();
            view.showCounters(counters);
        } catch (RuntimeException exception) {
            view.showError("Could not load dashboard: "
                    + (exception.getMessage() == null ? "unknown error" : exception.getMessage()));
        }
    }
}
