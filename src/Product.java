import java.math.BigDecimal;

public class Product {

    private int productId;
    private String name;
    private String description;
    private BigDecimal price;
    private int categoryId;
    private String category;
    private int doughTypeId;
    private String doughType;

    public Product(int productId, String name, String description, BigDecimal price,
                   int categoryId, String category, int doughTypeId, String doughType) {
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.categoryId = categoryId;
        this.category = category;
        this.doughTypeId = doughTypeId;
        this.doughType = doughType;
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getCategory() {
        return category;
    }

    public int getDoughTypeId() {
        return doughTypeId;
    }

    public String getDoughType() {
        return doughType;
    }
}
