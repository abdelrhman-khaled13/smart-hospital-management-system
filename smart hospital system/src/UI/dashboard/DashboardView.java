package com.careflow.ui.screen.dashboard;

import java.util.Map;

public interface DashboardView {
    void showCounters(Map<String, Integer> counters);
    void showError(String message);
}
