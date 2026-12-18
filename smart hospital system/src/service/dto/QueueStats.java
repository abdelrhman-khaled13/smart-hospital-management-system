package service.dto;

public record QueueStats(int waiting, int called, int inConsultation, double averageWaitMinutes) {
}
