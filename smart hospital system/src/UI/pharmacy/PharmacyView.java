package UI.pharmacy;

public interface PharmacyView {
    void setInventoryRows(Object[][] rows);
    void setStatusMessage(String message, boolean isError);
    void clearSelection();
}