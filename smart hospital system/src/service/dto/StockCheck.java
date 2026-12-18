package service.dto;

public record StockCheck(String medicationId, String medicationName, int requested, int inStock) {

    public boolean isSufficient() {
        return inStock >= requested;
    }
}
