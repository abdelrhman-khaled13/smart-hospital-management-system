package UI.dashboard;

import service.DashboardService;
import java.util.Map;

/**
 */
public class DashboardPresenter {
    private final DashboardView view;
    private final DashboardService service;

    public DashboardPresenter(DashboardView view, DashboardService service) {
        this.view = view;
        this.service = service;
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
