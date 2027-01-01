import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class NewOrderWindow extends Stage {

    private final ComboBox<Supplier> supplierBox = new ComboBox<>();
    private final ComboBox<Staff> managerBox = new ComboBox<>();
    private final ComboBox<Warehouse> warehouseBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());

    private final ComboBox<Ingredient> ingredientBox = new ComboBox<>();
    private final TextField quantityField = new TextField();
    private final TextField priceField = new TextField();

    private final TableView<OrderItem> itemsTable = new TableView<>();
    private final Label totalLabel = new Label();

    public NewOrderWindow() {
        Label title = new Label("New Purchase Order");
        title.getStyleClass().add("screen-title");

        Label itemsTitle = new Label("Ingredients");
        itemsTitle.getStyleClass().add("section-title");

        createItemsTable();

        VBox root = new VBox(title, createOrderForm(), itemsTitle, createItemForm(), itemsTable, createBottomBar());
        root.getStyleClass().add("screen");

        Scene scene = new Scene(root, 860, 660);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        setTitle("New Purchase Order");
        setScene(scene);
        initModality(Modality.APPLICATION_MODAL);

        loadSuppliers();
        loadManagers();
        loadWarehouses();
        loadIngredients();
        updateTotal();
    }

    private GridPane createOrderForm() {
        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(6);

        form.add(new Label("Supplier *"), 0, 0);
        form.add(supplierBox, 0, 1);
        form.add(new Label("Date *"), 1, 0);
        form.add(datePicker, 1, 1);
        form.add(new Label("Placed By *"), 0, 2);
        form.add(managerBox, 0, 3);
        form.add(new Label("Warehouse *"), 1, 2);
        form.add(warehouseBox, 1, 3);

        return form;
    }

    private HBox createItemForm() {
        quantityField.setPromptText("Quantity");
        quantityField.getStyleClass().add("small-field");
        quantityField.setOnAction(event -> addItem());

        priceField.setPromptText("Unit price");
        priceField.getStyleClass().add("small-field");
        priceField.setOnAction(event -> addItem());

        ingredientBox.setPromptText("Choose an ingredient");
        ingredientBox.setOnAction(event -> {
            if (ingredientBox.getValue() != null) {
                priceField.setText(ingredientBox.getValue().getUnitCost().toString());
            }
        });

        Button addButton = new Button("Add Item");
        addButton.getStyleClass().add("main-button");
        addButton.setOnAction(event -> addItem());

        Button removeButton = new Button("Remove Item");
        removeButton.getStyleClass().add("second-button");
        removeButton.setOnAction(event -> removeItem());

        HBox bar = new HBox(10, ingredientBox, quantityField, priceField, addButton, removeButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void createItemsTable() {
        addColumn("Ingredient", "ingredient", 250);
        addColumn("Quantity", "quantity", 130);
        addColumn("Unit", "unit", 110);
        addColumn("Unit Price", "unitPrice", 140);
        addColumn("Item Total", "total", 160);

        itemsTable.setPlaceholder(new Label("No ingredients yet."));
        VBox.setVgrow(itemsTable, Priority.ALWAYS);
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<OrderItem, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        itemsTable.getColumns().add(column);
    }

    private HBox createBottomBar() {
        totalLabel.getStyleClass().add("total-label");

        Button saveButton = new Button("Save Order");
        saveButton.getStyleClass().add("main-button");
        saveButton.setOnAction(event -> saveOrder());

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("second-button");
        cancelButton.setOnAction(event -> close());

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox bar = new HBox(10, totalLabel, space, cancelButton, saveButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void addItem() {
        Ingredient ingredient = ingredientBox.getValue();
        if (ingredient == null) {
            showError("Please choose an ingredient.");
            return;
        }

        for (OrderItem item : itemsTable.getItems()) {
            if (item.getIngredient().getIngredientId() == ingredient.getIngredientId()) {
                showError(ingredient.getName() + " is already in this order. Remove it first if you want to change it.");
                return;
            }
        }

        BigDecimal quantity = readNumber(quantityField);
        BigDecimal unitPrice = readNumber(priceField);

        if (quantity == null || unitPrice == null) {
            showError("The quantity and the unit price must be numbers greater than 0.");
            return;
        }

        itemsTable.getItems().add(new OrderItem(ingredient, quantity, unitPrice));
        updateTotal();

        ingredientBox.setValue(null);
        quantityField.clear();
        priceField.clear();
    }

    private void removeItem() {
        OrderItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click an item in the table first.");
            return;
        }

        itemsTable.getItems().remove(selected);
        updateTotal();
    }

    private void saveOrder() {
        if (supplierBox.getValue() == null || managerBox.getValue() == null
                || warehouseBox.getValue() == null || datePicker.getValue() == null) {
            showError("Please fill in all the boxes marked with *.");
            return;
        }
        if (itemsTable.getItems().isEmpty()) {
            showError("Please add at least one ingredient.");
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int orderId = insertOrder(connection);
                insertItems(connection, orderId);
                increaseQuantities(connection);

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

            close();
        } catch (SQLException | IOException e) {
            showError("The order was not saved: " + e.getMessage());
        }
    }

    private int insertOrder(Connection connection) throws SQLException {
        String sql = "INSERT INTO Purchase_Order (order_date, total_amount, supplier_id, staff_id, warehouse_id) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setObject(1, datePicker.getValue());
            statement.setBigDecimal(2, getOrderTotal());
            statement.setInt(3, supplierBox.getValue().getSupplierId());
            statement.setInt(4, managerBox.getValue().getStaffId());
            statement.setInt(5, warehouseBox.getValue().getWarehouseId());
            statement.executeUpdate();

            ResultSet keys = statement.getGeneratedKeys();
            keys.next();
            return keys.getInt(1);
        }
    }

    private void insertItems(Connection connection, int orderId) throws SQLException {
        String sql = "INSERT INTO Order_Item (order_id, order_item_id, ingredient_id, unit_price, quantity) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int itemNumber = 1;

            for (OrderItem item : itemsTable.getItems()) {
                statement.setInt(1, orderId);
                statement.setInt(2, itemNumber);
                statement.setInt(3, item.getIngredient().getIngredientId());
                statement.setBigDecimal(4, item.getUnitPrice());
                statement.setBigDecimal(5, item.getQuantity());
                statement.executeUpdate();
                itemNumber++;
            }
        }
    }

    private void increaseQuantities(Connection connection) throws SQLException {
        String sql = "UPDATE Ingredient SET quantity = quantity + ? WHERE ingredient_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (OrderItem item : itemsTable.getItems()) {
                statement.setBigDecimal(1, item.getQuantity());
                statement.setInt(2, item.getIngredient().getIngredientId());
                statement.executeUpdate();
            }
        }
    }

    private BigDecimal readNumber(TextField field) {
        try {
            BigDecimal number = new BigDecimal(field.getText().trim()).setScale(2, RoundingMode.HALF_UP);
            return number.signum() > 0 ? number : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal getOrderTotal() {
        BigDecimal total = new BigDecimal("0.00");
        for (OrderItem item : itemsTable.getItems()) {
            total = total.add(item.getTotal());
        }
        return total;
    }

    private void updateTotal() {
        totalLabel.setText("Total: " + getOrderTotal());
    }

    private void loadSuppliers() {
        String sql = "SELECT supplier_id, name, phone, email, address FROM Supplier ORDER BY name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();
            while (result.next()) {
                supplierBox.getItems().add(new Supplier(
                        result.getInt("supplier_id"),
                        result.getString("name"),
                        result.getString("phone"),
                        result.getString("email"),
                        result.getString("address")));
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the suppliers: " + e.getMessage());
        }
    }

    private void loadManagers() {
        String sql = "SELECT staff_id, name, position, salary, phone, hire_date "
                + "FROM Staff WHERE position = 'Manager' ORDER BY name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();
            while (result.next()) {
                managerBox.getItems().add(new Staff(
                        result.getInt("staff_id"),
                        result.getString("name"),
                        result.getString("position"),
                        result.getBigDecimal("salary"),
                        result.getString("phone"),
                        result.getObject("hire_date", LocalDate.class)));
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the manager: " + e.getMessage());
        }

        managerBox.getSelectionModel().selectFirst();
    }

    private void loadWarehouses() {
        String sql = "SELECT warehouse_id, name FROM Warehouse ORDER BY warehouse_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();
            while (result.next()) {
                warehouseBox.getItems().add(new Warehouse(result.getInt("warehouse_id"), result.getString("name")));
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the warehouses: " + e.getMessage());
        }

        warehouseBox.getSelectionModel().selectFirst();
    }

    private void loadIngredients() {
        String sql = "SELECT i.ingredient_id, i.name, i.unit, i.unit_cost, i.quantity, i.reorder_level, "
                + "w.warehouse_id, w.name AS warehouse_name "
                + "FROM Ingredient i "
                + "JOIN Warehouse w ON w.warehouse_id = i.warehouse_id "
                + "ORDER BY i.name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();
            while (result.next()) {
                Warehouse warehouse = new Warehouse(
                        result.getInt("warehouse_id"),
                        result.getString("warehouse_name"));

                ingredientBox.getItems().add(new Ingredient(
                        result.getInt("ingredient_id"),
                        result.getString("name"),
                        result.getString("unit"),
                        result.getBigDecimal("unit_cost"),
                        result.getBigDecimal("quantity"),
                        result.getBigDecimal("reorder_level"),
                        warehouse));
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the ingredients: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
