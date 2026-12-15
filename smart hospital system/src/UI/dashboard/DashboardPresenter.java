package com.careflow.ui.screen.dashboard;

import com.careflow.service.DashboardService;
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
        } catch (Exception ex) {
            view.showError("Could not load dashboard: " + ex.getMessage());
        }
    }
}
