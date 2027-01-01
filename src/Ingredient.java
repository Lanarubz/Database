import java.math.BigDecimal;

public class Ingredient {

    private int ingredientId;
    private String name;
    private String unit;
    private BigDecimal unitCost;
    private BigDecimal quantity;
    private BigDecimal reorderLevel;
    private Warehouse warehouse;

    public Ingredient(int ingredientId, String name, String unit, BigDecimal unitCost,
                      BigDecimal quantity, BigDecimal reorderLevel, Warehouse warehouse) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.unit = unit;
        this.unitCost = unitCost;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.warehouse = warehouse;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public boolean isLow() {
        return quantity.compareTo(reorderLevel) < 0;
    }

    public String getStatus() {
        return isLow() ? "Low stock" : "OK";
    }

    @Override
    public String toString() {
        return name;
    }
}
