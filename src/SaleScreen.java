import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// Records a new sale: saves the sale and its items, and takes the items out of the stock
public class SaleScreen extends VBox {

    private final ComboBox<Option> branchBox = new ComboBox<>();
    private final ComboBox<Option> staffBox = new ComboBox<>();
    private final ComboBox<Option> customerBox = new ComboBox<>();
    private final ComboBox<String> paymentBox = new ComboBox<>();

    private final ComboBox<StockItem> productBox = new ComboBox<>();
    private final TextField quantityField = new TextField("1");

    private final TableView<SaleItem> table = new TableView<>();
    private final Label totalLabel = new Label();

    public SaleScreen() {
        getStyleClass().add("screen");

        Label title = new Label("New Sale");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createSaleFields(), createItemFields(), table, createBottom());

        customerBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT customer_id, name FROM Customer ORDER BY customer_id"));
        paymentBox.getItems().addAll("Cash", "Card");
        branchBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT branch_id, name FROM Branch ORDER BY branch_id"));
        branchBox.setOnAction(event -> loadBranchData());
        // The products come from one branch, so the branch is locked after the first item
        branchBox.disableProperty().bind(Bindings.isNotEmpty(table.getItems()));

        branchBox.getSelectionModel().selectFirst();
        loadBranchData();
        clearSale();
    }

    private HBox createSaleFields() {
        return new HBox(12,
                ScreenHelper.createField("Branch *", branchBox, 220),
                ScreenHelper.createField("Staff member *", staffBox, 190),
                ScreenHelper.createField("Customer *", customerBox, 200),
                ScreenHelper.createField("Payment *", paymentBox, 110));
    }

    private HBox createItemFields() {
        HBox fields = new HBox(12,
                ScreenHelper.createField("Product", productBox, 360),
                ScreenHelper.createField("Quantity", quantityField, 90),
                ScreenHelper.createButton("Add item", "main-button", this::addItem),
                ScreenHelper.createButton("Remove item", "second-button", this::removeItem));
        fields.setAlignment(Pos.BOTTOM_LEFT);
        quantityField.setOnAction(event -> addItem());
        return fields;
    }

    private void createTable() {
        ScreenHelper.addColumn(table, "Product", "product", 360);
        ScreenHelper.addColumn(table, "Unit price", "unitPrice", 140);
        ScreenHelper.addColumn(table, "Quantity", "quantity", 140);
        ScreenHelper.addColumn(table, "Total", "total", 160);

        table.setPlaceholder(new Label("Add the first item."));
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private HBox createBottom() {
        totalLabel.getStyleClass().add("total-label");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox bottom = new HBox(10, totalLabel, space,
                ScreenHelper.createButton("Cancel sale", "second-button", this::clearSale),
                ScreenHelper.createButton("Complete sale", "main-button", this::completeSale));
        bottom.setAlignment(Pos.CENTER_LEFT);
        return bottom;
    }

    // Loads the staff and the products of the chosen branch
    private void loadBranchData() {
        staffBox.getItems().clear();
        staffBox.setValue(null);
        if (branchBox.getValue() == null) {
            return;
        }
        staffBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT s.staff_id, s.name FROM Staff s "
                        + "JOIN works w ON w.staff_id = s.staff_id "
                        + "WHERE w.branch_id = ? ORDER BY s.name",
                branchBox.getValue().getId()));
        loadProducts();
    }

    private void loadProducts() {
        productBox.getItems().clear();
        productBox.setValue(null);

        String sql = "SELECT p.product_id, p.name, p.price, st.quantity, st.reorder_level "
                + "FROM stocks st JOIN Product p ON p.product_id = st.product_id "
                + "WHERE st.branch_id = ? AND st.quantity > 0 ORDER BY p.name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, branchBox.getValue().getId());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    productBox.getItems().add(new StockItem(
                            result.getInt("product_id"),
                            result.getString("name"),
                            result.getBigDecimal("price"),
                            result.getInt("quantity"),
                            result.getInt("reorder_level"),
                            null));
                }
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not load the products: " + e.getMessage());
        }
    }

    private void addItem() {
        StockItem product = productBox.getValue();
        if (product == null) {
            ScreenHelper.showError("Choose a product.");
            return;
        }
        int quantity = ScreenHelper.readInteger(quantityField, "Quantity", 1);
        if (quantity == -1) {
            return;
        }

        // If the product is already in the sale, the two quantities become one line
        SaleItem oldItem = null;
        for (SaleItem item : table.getItems()) {
            if (item.getProductId() == product.getProductId()) {
                oldItem = item;
            }
        }
        int inSale = oldItem == null ? 0 : oldItem.getQuantity();
        if (quantity > product.getQuantity() - inSale) {
            ScreenHelper.showError("Only " + product.getQuantity() + " of "
                    + product.getProduct() + " are in stock.");
            return;
        }

        if (oldItem != null) {
            table.getItems().remove(oldItem);
        }
        table.getItems().add(new SaleItem(product.getProductId(), product.getProduct(),
                product.getPrice(), inSale + quantity));

        productBox.setValue(null);
        quantityField.setText("1");
        showTotal();
    }

    private void removeItem() {
        SaleItem item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            ScreenHelper.showError("Choose an item from the table first.");
            return;
        }
        table.getItems().remove(item);
        showTotal();
    }

    private BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : table.getItems()) {
            total = total.add(item.getTotal());
        }
        return total;
    }

    private void showTotal() {
        totalLabel.setText("Total: " + getTotal());
    }

    private void completeSale() {
        if (branchBox.getValue() == null || staffBox.getValue() == null
                || customerBox.getValue() == null || paymentBox.getValue() == null) {
            ScreenHelper.showError("Choose the branch, staff member, customer and payment method.");
            return;
        }
        if (table.getItems().isEmpty()) {
            ScreenHelper.showError("Add at least one item.");
            return;
        }

        int saleId;
        BigDecimal total = getTotal();

        try (Connection connection = DatabaseConnection.getConnection()) {
            // A transaction: everything below is saved together, or nothing is saved
            connection.setAutoCommit(false);
            try {
                saleId = getNextSaleId(connection);
                insertSale(connection, saleId, total);

                int itemNumber = 1;
                for (SaleItem item : table.getItems()) {
                    insertItem(connection, saleId, itemNumber, item);
                    reduceStock(connection, item);
                    itemNumber++;
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("The sale was not saved: " + e.getMessage());
            return;
        }

        clearSale();
        ScreenHelper.showInfo("Sale " + saleId + " saved. Total: " + total);
    }

    // The items need the sale number, so we get it before the insert
    private int getNextSaleId(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT MAX(sale_id) FROM Sale");
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1) + 1;
        }
    }

    private void insertSale(Connection connection, int saleId, BigDecimal total) throws SQLException {
        String sql = "INSERT INTO Sale "
                + "(sale_id, sale_date, payment_method, total_amount, customer_id, staff_id, branch_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, saleId);
            statement.setDate(2, Date.valueOf(LocalDate.now()));
            statement.setString(3, paymentBox.getValue());
            statement.setBigDecimal(4, total);
            statement.setInt(5, customerBox.getValue().getId());
            statement.setInt(6, staffBox.getValue().getId());
            statement.setInt(7, branchBox.getValue().getId());
            statement.executeUpdate();
        }
    }

    private void insertItem(Connection connection, int saleId, int itemNumber, SaleItem item)
            throws SQLException {
        String sql = "INSERT INTO Sale_Item (sale_id, sale_item_id, product_id, unit_price, quantity) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, saleId);
            statement.setInt(2, itemNumber);
            statement.setInt(3, item.getProductId());
            statement.setBigDecimal(4, item.getUnitPrice());
            statement.setInt(5, item.getQuantity());
            statement.executeUpdate();
        }
    }

    // "quantity >= ?" stops the stock from becoming negative
    private void reduceStock(Connection connection, SaleItem item) throws SQLException {
        String sql = "UPDATE stocks SET quantity = quantity - ?, last_updated = ? "
                + "WHERE branch_id = ? AND product_id = ? AND quantity >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getQuantity());
            statement.setDate(2, Date.valueOf(LocalDate.now()));
            statement.setInt(3, branchBox.getValue().getId());
            statement.setInt(4, item.getProductId());
            statement.setInt(5, item.getQuantity());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("There is not enough " + item.getProduct() + " in stock.");
            }
        }
    }

    // Starts a new empty sale
    private void clearSale() {
        table.getItems().clear();
        quantityField.setText("1");
        paymentBox.setValue("Cash");
        ScreenHelper.selectOption(customerBox, CustomerScreen.WALK_IN_ID);
        if (branchBox.getValue() != null) {
            loadProducts();
        }
        showTotal();
    }
}
