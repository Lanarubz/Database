import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Search, add, update and delete products
public class ProductScreen extends VBox {

    private final TextField searchField = new TextField();
    private final TableView<Product> table = new TableView<>();

    private final TextField nameField = new TextField();
    private final TextField descriptionField = new TextField();
    private final TextField priceField = new TextField();
    private final ComboBox<Option> categoryBox = new ComboBox<>();
    private final ComboBox<Option> doughTypeBox = new ComboBox<>();

    public ProductScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Products");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createSearch(), table, createForm());

        categoryBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT category_id, name FROM Category ORDER BY name"));
        doughTypeBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT dough_type_id, name FROM Dough_Type ORDER BY name"));
        loadProducts();
    }

    private HBox createSearch() {
        searchField.setPromptText("Product or category name");
        searchField.setPrefWidth(280);
        searchField.setOnAction(event -> loadProducts());
        return new HBox(10, searchField,
                ScreenHelper.createButton("Search", "main-button", this::loadProducts));
    }

    private void createTable() {
        ScreenHelper.addColumn(table, "ID", "productId", 45);
        ScreenHelper.addColumn(table, "Name", "name", 190);
        ScreenHelper.addColumn(table, "Description", "description", 250);
        ScreenHelper.addColumn(table, "Price", "price", 65);
        ScreenHelper.addColumn(table, "Category", "category", 125);
        ScreenHelper.addColumn(table, "Dough", "doughType", 140);

        table.setPlaceholder(new Label("No products found."));
        VBox.setVgrow(table, Priority.ALWAYS);
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldProduct, product) -> showProduct(product));
    }

    private VBox createForm() {
        HBox firstRow = new HBox(12,
                ScreenHelper.createField("Name *", nameField, 230),
                ScreenHelper.createField("Description", descriptionField, 440),
                ScreenHelper.createField("Price *", priceField, 110));
        HBox secondRow = new HBox(12,
                ScreenHelper.createField("Category *", categoryBox, 230),
                ScreenHelper.createField("Dough type *", doughTypeBox, 230));
        HBox buttons = new HBox(10,
                ScreenHelper.createButton("Add", "main-button", this::addProduct),
                ScreenHelper.createButton("Update", "main-button", this::updateProduct),
                ScreenHelper.createButton("Delete", "second-button", this::deleteProduct),
                ScreenHelper.createButton("Clear", "second-button", this::clearForm));
        return new VBox(10, firstRow, secondRow, buttons);
    }

    private void loadProducts() {
        table.getItems().clear();

        String sql = "SELECT p.product_id, p.name, p.description, p.price, "
                + "c.category_id, c.name AS category, d.dough_type_id, d.name AS dough_type "
                + "FROM Product p "
                + "JOIN Category c ON c.category_id = p.category_id "
                + "JOIN Dough_Type d ON d.dough_type_id = p.dough_type_id "
                + "WHERE p.name LIKE ? OR c.name LIKE ? "
                + "ORDER BY p.product_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String search = "%" + searchField.getText().trim() + "%";
            statement.setString(1, search);
            statement.setString(2, search);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    table.getItems().add(new Product(
                            result.getInt("product_id"),
                            result.getString("name"),
                            result.getString("description"),
                            result.getBigDecimal("price"),
                            result.getInt("category_id"),
                            result.getString("category"),
                            result.getInt("dough_type_id"),
                            result.getString("dough_type")));
                }
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not load the products: " + e.getMessage());
        }
    }

    private void addProduct() {
        String sql = "INSERT INTO Product (name, description, price, category_id, dough_type_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        saveProduct(sql, null, "Product added. Use Branch Stock to add its quantity.");
    }

    private void updateProduct() {
        Product product = getSelectedProduct();
        if (product != null) {
            String sql = "UPDATE Product SET name = ?, description = ?, price = ?, "
                    + "category_id = ?, dough_type_id = ? WHERE product_id = ?";
            saveProduct(sql, product, "Product updated.");
        }
    }

    // Used by add and update. "product" is null when we add
    private void saveProduct(String sql, Product product, String message) {
        if (nameField.getText().trim().isEmpty()
                || categoryBox.getValue() == null || doughTypeBox.getValue() == null) {
            ScreenHelper.showError("Enter the name and choose the category and the dough type.");
            return;
        }
        BigDecimal price = ScreenHelper.readDecimal(priceField, "Price");
        if (price == null) {
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, nameField.getText().trim());
            statement.setString(2, ScreenHelper.textOrNull(descriptionField));
            statement.setBigDecimal(3, price);
            statement.setInt(4, categoryBox.getValue().getId());
            statement.setInt(5, doughTypeBox.getValue().getId());
            if (product != null) {
                statement.setInt(6, product.getProductId());
            }
            statement.executeUpdate();
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not save the product: " + e.getMessage());
            return;
        }
        refresh();
        ScreenHelper.showInfo(message);
    }

    private void deleteProduct() {
        Product product = getSelectedProduct();
        if (product == null || !ScreenHelper.confirm(
                "Delete " + product.getName() + "? Its stock in the branches is deleted too.")) {
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM Product WHERE product_id = ?")) {

            statement.setInt(1, product.getProductId());
            statement.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            // The foreign key in Sale_Item stops the delete
            ScreenHelper.showError("This product was sold before, so it cannot be deleted.");
            return;
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not delete the product: " + e.getMessage());
            return;
        }
        refresh();
    }

    private Product getSelectedProduct() {
        Product product = table.getSelectionModel().getSelectedItem();
        if (product == null) {
            ScreenHelper.showError("Choose a product from the table first.");
        }
        return product;
    }

    // Copies the selected row to the form
    private void showProduct(Product product) {
        if (product == null) {
            return;
        }
        nameField.setText(product.getName());
        descriptionField.setText(product.getDescription() == null ? "" : product.getDescription());
        priceField.setText(product.getPrice().toString());
        ScreenHelper.selectOption(categoryBox, product.getCategoryId());
        ScreenHelper.selectOption(doughTypeBox, product.getDoughTypeId());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        descriptionField.clear();
        priceField.clear();
        categoryBox.setValue(null);
        doughTypeBox.setValue(null);
    }

    private void refresh() {
        clearForm();
        loadProducts();
    }
}
