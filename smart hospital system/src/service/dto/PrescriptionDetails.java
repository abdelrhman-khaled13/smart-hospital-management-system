package service.dto;

import java.util.List;

public record PrescriptionDetails(PrescriptionSummary summary, List<PrescriptionItemView> items) {
    public PrescriptionDetails { items = List.copyOf(items); }
}
