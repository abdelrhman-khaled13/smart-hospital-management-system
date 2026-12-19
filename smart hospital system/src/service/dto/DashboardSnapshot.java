package service.dto;

import common.Money;

public record DashboardSnapshot(
        int registeredPatients,
        int patientsToday,
        int appointmentsToday,
        int waitingPatients,
        int completedConsultations,
        int cancellations,
        Money revenueToday,
        int lowStockMedications,
        int registeredUsers) {
    public DashboardSnapshot(int registeredPatients, int patientsToday, int appointmentsToday,
                             int waitingPatients, int completedConsultations, int cancellations,
                             Money revenueToday, int lowStockMedications) {
        this(registeredPatients, patientsToday, appointmentsToday, waitingPatients, completedConsultations,
                cancellations, revenueToday, lowStockMedications, 0);
    }
}
