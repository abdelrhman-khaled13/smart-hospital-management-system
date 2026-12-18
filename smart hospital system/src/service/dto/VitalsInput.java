package service.dto;

public record VitalsInput(
        int systolic,
        int diastolic,
        int heartRateBpm,
        double temperatureCelsius,
        int oxygenSaturationPercent) {
}
