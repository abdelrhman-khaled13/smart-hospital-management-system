package UI.screen.dashboard;

import java.util.Map;

public interface DashboardView {
    void showCounters(Map counters);
    void showError(String message);
}
