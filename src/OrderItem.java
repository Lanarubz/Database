import java.math.BigDecimal;
import java.math.RoundingMode;

public class OrderItem {

    private Ingredient ingredient;
    private BigDecimal quantity;
    private BigDecimal unitPrice;

    public OrderItem(Ingredient ingredient, BigDecimal quantity, BigDecimal unitPrice) {
        this.ingredient = ingredient;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public String getUnit() {
        return ingredient.getUnit();
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotal() {
        return quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
    }
}