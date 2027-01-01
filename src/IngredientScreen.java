import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class IngredientScreen extends VBox {

    private final TableView<Ingredient> table = new TableView<>();
    private final TextField searchField = new TextField();
    private final CheckBox lowStockBox = new CheckBox("Low stock only");

    private final TextField nameField = new TextField();
    private final TextField unitField = new TextField();
    private final TextField unitCostField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField reorderLevelField = new TextField();
    private final ComboBox<Warehouse> warehouseBox = new ComboBox<>();

    public IngredientScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Ingredients");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createSearchBar(), table, createForm(), createFormButtons());

        loadWarehouses();
        loadIngredients();
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Type an ingredient name");
        searchField.setOnAction(event -> loadIngredients());
        lowStockBox.setOnAction(event -> loadIngredients());

        Button searchButton = new Button("Search");
        searchButton.getStyleClass().add("main-button");
        searchButton.setOnAction(event -> loadIngredients());

        Button showAllButton = new Button("Show All");
        showAllButton.getStyleClass().add("second-button");
        showAllButton.setOnAction(event -> {
            searchField.clear();
            lowStockBox.setSelected(false);
            loadIngredients();
        });

        HBox bar = new HBox(10, searchField, searchButton, showAllButton, lowStockBox);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void createTable() {
        addColumn("ID", "ingredientId", 40);
        addColumn("Name", "name", 137);
        addColumn("Unit", "unit", 70);
        addColumn("Unit Cost", "unitCost", 90);
        addColumn("Quantity", "quantity", 90);
        addColumn("Reorder Level", "reorderLevel", 120);
        addColumn("Warehouse", "warehouse", 146);
        addColumn("Status", "status", 98);

        table.setPlaceholder(new Label("No ingredients found."));
        VBox.setVgrow(table, Priority.ALWAYS);

        table.setRowFactory(view -> new TableRow<>() {
            @Override
            protected void updateItem(Ingredient ingredient, boolean empty) {
                super.updateItem(ingredient, empty);
                getStyleClass().remove("low-stock");
                if (ingredient != null && !empty && ingredient.isLow()) {
                    getStyleClass().add("low-stock");
                }
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((observable, oldIngredient, newIngredient) -> {
            if (newIngredient != null) {
                fillForm(newIngredient);
            }
        });
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<Ingredient, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(6);

        form.add(new Label("Name *"), 0, 0);
        form.add(nameField, 0, 1);
        form.add(new Label("Unit *"), 1, 0);
        form.add(unitField, 1, 1);
        form.add(new Label("Unit Cost *"), 2, 0);
        form.add(unitCostField, 2, 1);
        form.add(new Label("Quantity *"), 0, 2);
        form.add(quantityField, 0, 3);
        form.add(new Label("Reorder Level *"), 1, 2);
        form.add(reorderLevelField, 1, 3);
        form.add(new Label("Warehouse *"), 2, 2);
        form.add(warehouseBox, 2, 3);

        return form;
    }

    private HBox createFormButtons() {
        Button addButton = new Button("Add New");
        addButton.getStyleClass().add("main-button");
        addButton.setOnAction(event -> addIngredient());

        Button saveButton = new Button("Save Changes");
        saveButton.getStyleClass().add("main-button");
        saveButton.setOnAction(event -> updateIngredient());

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("second-button");
        deleteButton.setOnAction(event -> deleteIngredient());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("second-button");
        clearButton.setOnAction(event -> clearForm());

        return new HBox(10, addButton, saveButton, deleteButton, clearButton);
    }

    private void fillForm(Ingredient ingredient) {
        nameField.setText(ingredient.getName());
        unitField.setText(ingredient.getUnit());
        unitCostField.setText(ingredient.getUnitCost().toString());
        quantityField.setText(ingredient.getQuantity().toString());
        reorderLevelField.setText(ingredient.getReorderLevel().toString());

        for (Warehouse warehouse : warehouseBox.getItems()) {
            if (warehouse.getWarehouseId() == ingredient.getWarehouse().getWarehouseId()) {
                warehouseBox.setValue(warehouse);
            }
        }
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        unitField.clear();
        unitCostField.clear();
        quantityField.clear();
        reorderLevelField.clear();
        warehouseBox.getSelectionModel().selectFirst();
    }

    private boolean isFormValid() {
        if (nameField.getText().trim().isEmpty()
                || unitField.getText().trim().isEmpty()
                || warehouseBox.getValue() == null) {
            showError("Please fill in all the boxes marked with *.");
            return false;
        }

        return isNumberValid(unitCostField, "unit cost")
                && isNumberValid(quantityField, "quantity")
                && isNumberValid(reorderLevelField, "reorder level");
    }

    private boolean isNumberValid(TextField field, String fieldName) {
        try {
            BigDecimal number = new BigDecimal(field.getText().trim());
            if (number.signum() < 0) {
                showError("The " + fieldName + " can't be less than 0.");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            showError("The " + fieldName + " must be a number, like 20 or 12.50.");
            return false;
        }
    }

    private void setFormValues(PreparedStatement statement) throws SQLException {
        statement.setString(1, nameField.getText().trim());
        statement.setString(2, unitField.getText().trim());
        statement.setBigDecimal(3, new BigDecimal(unitCostField.getText().trim()));
        statement.setBigDecimal(4, new BigDecimal(quantityField.getText().trim()));
        statement.setBigDecimal(5, new BigDecimal(reorderLevelField.getText().trim()));
        statement.setInt(6, warehouseBox.getValue().getWarehouseId());
    }

    private void addIngredient() {
        if (!isFormValid()) {
            return;
        }

        String sql = "INSERT INTO Ingredient (name, unit, unit_cost, quantity, reorder_level, warehouse_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.executeUpdate();

            clearForm();
            loadIngredients();
        } catch (SQLException | IOException e) {
            showError("Could not add the ingredient: " + e.getMessage());
        }
    }

    private void updateIngredient() {
        Ingredient selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click an ingredient in the table first.");
            return;
        }
        if (!isFormValid()) {
            return;
        }

        String sql = "UPDATE Ingredient SET name = ?, unit = ?, unit_cost = ?, quantity = ?, "
                + "reorder_level = ?, warehouse_id = ? WHERE ingredient_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.setInt(7, selected.getIngredientId());
            statement.executeUpdate();

            clearForm();
            loadIngredients();
        } catch (SQLException | IOException e) {
            showError("Could not save the changes: " + e.getMessage());
        }
    }

    private void deleteIngredient() {
        Ingredient selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click an ingredient in the table first.");
            return;
        }

        Alert question = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + selected.getName() + "?");
        question.setHeaderText(null);
        if (question.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM Ingredient WHERE ingredient_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, selected.getIngredientId());
            statement.executeUpdate();

            clearForm();
            loadIngredients();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("This ingredient can't be deleted, because it is in purchase orders.");
        } catch (SQLException | IOException e) {
            showError("Could not delete the ingredient: " + e.getMessage());
        }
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
        table.getItems().clear();

        String sql = "SELECT i.ingredient_id, i.name, i.unit, i.unit_cost, i.quantity, i.reorder_level, "
                + "w.warehouse_id, w.name AS warehouse_name "
                + "FROM Ingredient i "
                + "JOIN Warehouse w ON w.warehouse_id = i.warehouse_id "
                + "WHERE i.name LIKE ? ";

        if (lowStockBox.isSelected()) {
            sql = sql + "AND i.quantity < i.reorder_level ";
        }
        sql = sql + "ORDER BY i.name";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + searchField.getText().trim() + "%");
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                Warehouse warehouse = new Warehouse(
                        result.getInt("warehouse_id"),
                        result.getString("warehouse_name"));

                Ingredient ingredient = new Ingredient(
                        result.getInt("ingredient_id"),
                        result.getString("name"),
                        result.getString("unit"),
                        result.getBigDecimal("unit_cost"),
                        result.getBigDecimal("quantity"),
                        result.getBigDecimal("reorder_level"),
                        warehouse);
                table.getItems().add(ingredient);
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