import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Shows the products in the stock of a branch and changes their quantities
public class StockScreen extends VBox {

    private final ComboBox<Option> branchBox = new ComboBox<>();
    private final CheckBox lowOnlyBox = new CheckBox("Only low stock");
    private final TableView<StockItem> table = new TableView<>();

    private final ComboBox<Option> productBox = new ComboBox<>();
    private final TextField quantityField = new TextField();
    private final TextField reorderField = new TextField();

    public StockScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Branch Stock");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createFilter(), table, createForm());

        productBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT product_id, name FROM Product ORDER BY name"));
        branchBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT branch_id, name FROM Branch ORDER BY branch_id"));
        branchBox.setOnAction(event -> refresh());
        lowOnlyBox.setOnAction(event -> refresh());
        branchBox.getSelectionModel().selectFirst();
        loadStock();
    }

    private HBox createFilter() {
        branchBox.setPrefWidth(240);
        HBox filter = new HBox(12, new Label("Branch"), branchBox, lowOnlyBox);
        filter.setAlignment(Pos.CENTER_LEFT);
        return filter;
    }

    private void createTable() {
        ScreenHelper.addColumn(table, "Product", "product", 250);
        ScreenHelper.addColumn(table, "Price", "price", 90);
        ScreenHelper.addColumn(table, "Quantity", "quantity", 100);
        ScreenHelper.addColumn(table, "Reorder level", "reorderLevel", 125);
        ScreenHelper.addColumn(table, "Last updated", "lastUpdated", 130);
        ScreenHelper.addColumn(table, "Status", "status", 110);

        // Rows with low stock get the "low-stock" color from style.css
        table.setRowFactory(view -> new TableRow<>() {
            @Override
            protected void updateItem(StockItem item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("low-stock");
                if (!empty && item != null && item.getQuantity() < item.getReorderLevel()) {
                    getStyleClass().add("low-stock");
                }
            }
        });

        table.setPlaceholder(new Label("No products to show."));
        VBox.setVgrow(table, Priority.ALWAYS);
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldItem, item) -> showItem(item));
    }

    private VBox createForm() {
        HBox fields = new HBox(12,
                ScreenHelper.createField("Product *", productBox, 260),
                ScreenHelper.createField("Quantity *", quantityField, 120),
                ScreenHelper.createField("Reorder level *", reorderField, 120));
        HBox buttons = new HBox(10,
                ScreenHelper.createButton("Save", "main-button", this::saveStock),
                ScreenHelper.createButton("Clear", "second-button", this::clearForm));
        return new VBox(10, fields, buttons);
    }

    private void loadStock() {
        table.getItems().clear();
        if (branchBox.getValue() == null) {
            return;
        }

        String sql = "SELECT p.product_id, p.name, p.price, "
                + "st.quantity, st.reorder_level, st.last_updated "
                + "FROM stocks st JOIN Product p ON p.product_id = st.product_id "
                + "WHERE st.branch_id = ? ";
        if (lowOnlyBox.isSelected()) {
            sql += "AND st.quantity < st.reorder_level ";
        }
        sql += "ORDER BY p.name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, branchBox.getValue().getId());

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Date lastUpdated = result.getDate("last_updated");
                    table.getItems().add(new StockItem(
                            result.getInt("product_id"),
                            result.getString("name"),
                            result.getBigDecimal("price"),
                            result.getInt("quantity"),
                            result.getInt("reorder_level"),
                            lastUpdated == null ? null : lastUpdated.toLocalDate()));
                }
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not load the stock: " + e.getMessage());
        }
    }

    // Updates the product in this branch. If the branch does not have it yet, it is inserted
    private void saveStock() {
        if (branchBox.getValue() == null || productBox.getValue() == null) {
            ScreenHelper.showError("Choose the branch and the product.");
            return;
        }
        int quantity = ScreenHelper.readInteger(quantityField, "Quantity", 0);
        if (quantity == -1) {
            return;
        }
        int reorderLevel = ScreenHelper.readInteger(reorderField, "Reorder level", 0);
        if (reorderLevel == -1) {
            return;
        }

        String updateSql = "UPDATE stocks SET quantity = ?, reorder_level = ?, last_updated = ? "
                + "WHERE branch_id = ? AND product_id = ?";
        String insertSql = "INSERT INTO stocks "
                + "(quantity, reorder_level, last_updated, branch_id, product_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            int rows = runSave(connection, updateSql, quantity, reorderLevel);
            if (rows == 0) {
                runSave(connection, insertSql, quantity, reorderLevel);
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not save the stock: " + e.getMessage());
            return;
        }
        refresh();
        ScreenHelper.showInfo("Stock saved.");
    }

    // The two statements have the same ? marks in the same order
    private int runSave(Connection connection, String sql, int quantity, int reorderLevel)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setInt(2, reorderLevel);
            statement.setDate(3, Date.valueOf(LocalDate.now()));
            statement.setInt(4, branchBox.getValue().getId());
            statement.setInt(5, productBox.getValue().getId());
            return statement.executeUpdate();
        }
    }

    // Copies the selected row to the form
    private void showItem(StockItem item) {
        if (item == null) {
            return;
        }
        ScreenHelper.selectOption(productBox, item.getProductId());
        quantityField.setText(String.valueOf(item.getQuantity()));
        reorderField.setText(String.valueOf(item.getReorderLevel()));
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        productBox.setValue(null);
        quantityField.clear();
        reorderField.clear();
    }

    private void refresh() {
        clearForm();
        loadStock();
    }
}
