import java.math.BigDecimal;

// One line in the sale, before it is saved
public class SaleItem {

    private int productId;
    private String product;
    private BigDecimal unitPrice;
    private int quantity;

    public SaleItem(int productId, String product, BigDecimal unitPrice, int quantity) {
        this.productId = productId;
        this.product = product;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getProductId() {
        return productId;
    }

    public String getProduct() {
        return product;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
