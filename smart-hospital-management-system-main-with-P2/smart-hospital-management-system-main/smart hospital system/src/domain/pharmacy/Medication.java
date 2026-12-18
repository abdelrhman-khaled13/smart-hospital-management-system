package domain.pharmacy;

import common.Money;
import data.Entity;

public class Medication implements Entity {
    private String id;
    private String name;
    private int stockQty;
    private int reorderLevel;
    private Money price;

    public Medication() {
        this.price = Money.zero();
    }

    public Medication(String id, String name, int stockQty, int reorderLevel, Money price) {
        this.id = id;
        this.name = name;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
        this.price = price;
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public Money getPrice() { return price; }
    public void setPrice(Money price) { this.price = price; }

    public boolean isLowStock() {
        return stockQty <= reorderLevel;
    }

    // Returns false when the operation is not valid.
    public boolean reduceStock(int qty) {
        if (qty < 0) {
            return false;
        }
        if (qty > stockQty) {
            return false;
        }
        this.stockQty = this.stockQty - qty;
        return true;
    }

    public boolean addStock(int qty) {
        if (qty < 0) {
            return false;
        }
        this.stockQty = this.stockQty + qty;
        return true;
    }
}
