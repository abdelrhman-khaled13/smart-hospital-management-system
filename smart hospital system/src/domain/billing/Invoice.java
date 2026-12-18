package domain.billing;

public class Invoice {
    private String id;

    public Invoice() {
    }

    public Invoice(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
