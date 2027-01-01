import java.math.BigDecimal;
import java.time.LocalDate;

// One product in the stock of one branch
public class StockItem {

    private int productId;
    private String product;
    private BigDecimal price;
    private int quantity;
    private int reorderLevel;
    private LocalDate lastUpdated;

    public StockItem(int productId, String product, BigDecimal price,
                     int quantity, int reorderLevel, LocalDate lastUpdated) {
        this.productId = productId;
        this.product = product;
        this.price = price;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.lastUpdated = lastUpdated;
    }

    public int getProductId() {
        return productId;
    }

    public String getProduct() {
        return product;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public String getStatus() {
        return quantity < reorderLevel ? "Low stock" : "OK";
    }

    // Shown in the product list of the New Sale screen
    @Override
    public String toString() {
        return product + "  |  " + price + "  |  " + quantity + " left";
    }
}
