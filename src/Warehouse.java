public class Warehouse {

    private int warehouseId;
    private String name;

    public Warehouse(int warehouseId, String name) {
        this.warehouseId = warehouseId;
        this.name = name;
    }

    public int getWarehouseId() {
        return warehouseId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
