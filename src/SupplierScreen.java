import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class SupplierScreen extends VBox {

    private final TableView<Supplier> table = new TableView<>();
    private final TextField searchField = new TextField();

    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField addressField = new TextField();

    public SupplierScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Suppliers");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createSearchBar(), table, createForm(), createFormButtons());

        loadSuppliers();
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Type a supplier name");
        searchField.setOnAction(event -> loadSuppliers());

        Button searchButton = new Button("Search");
        searchButton.getStyleClass().add("main-button");
        searchButton.setOnAction(event -> loadSuppliers());

        Button showAllButton = new Button("Show All");
        showAllButton.getStyleClass().add("second-button");
        showAllButton.setOnAction(event -> {
            searchField.clear();
            loadSuppliers();
        });

        return new HBox(10, searchField, searchButton, showAllButton);
    }

    private void createTable() {
        addColumn("ID", "supplierId", 40);
        addColumn("Name", "name", 220);
        addColumn("Phone", "phone", 120);
        addColumn("Email", "email", 220);
        addColumn("Address", "address", 214);

        table.setPlaceholder(new Label("No suppliers found."));
        VBox.setVgrow(table, Priority.ALWAYS);

        table.getSelectionModel().selectedItemProperty().addListener((observable, oldSupplier, newSupplier) -> {
            if (newSupplier != null) {
                fillForm(newSupplier);
            }
        });
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<Supplier, Object> column = new TableColumn<>(title);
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
        form.add(new Label("Phone"), 1, 0);
        form.add(phoneField, 1, 1);
        form.add(new Label("Email"), 0, 2);
        form.add(emailField, 0, 3);
        form.add(new Label("Address"), 1, 2);
        form.add(addressField, 1, 3);

        return form;
    }

    private HBox createFormButtons() {
        Button addButton = new Button("Add New");
        addButton.getStyleClass().add("main-button");
        addButton.setOnAction(event -> addSupplier());

        Button saveButton = new Button("Save Changes");
        saveButton.getStyleClass().add("main-button");
        saveButton.setOnAction(event -> updateSupplier());

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("second-button");
        deleteButton.setOnAction(event -> deleteSupplier());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("second-button");
        clearButton.setOnAction(event -> clearForm());

        Button ordersButton = new Button("View Orders");
        ordersButton.getStyleClass().add("second-button");
        ordersButton.setOnAction(event -> showOrders());

        return new HBox(10, addButton, saveButton, deleteButton, clearButton, ordersButton);
    }

    private void showOrders() {
        Supplier selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a supplier in the table first.");
            return;
        }
        new SupplierOrdersWindow(selected).show();
    }

    private void fillForm(Supplier supplier) {
        nameField.setText(supplier.getName());
        phoneField.setText(textOrEmpty(supplier.getPhone()));
        emailField.setText(textOrEmpty(supplier.getEmail()));
        addressField.setText(textOrEmpty(supplier.getAddress()));
    }

    private String textOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String textOrNull(TextField field) {
        String text = field.getText().trim();
        return text.isEmpty() ? null : text;
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();
    }

    private boolean isFormValid() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Please type the supplier's name.");
            return false;
        }
        return true;
    }

    private void setFormValues(PreparedStatement statement) throws SQLException {
        statement.setString(1, nameField.getText().trim());
        statement.setString(2, textOrNull(phoneField));
        statement.setString(3, textOrNull(emailField));
        statement.setString(4, textOrNull(addressField));
    }

    private void addSupplier() {
        if (!isFormValid()) {
            return;
        }

        String sql = "INSERT INTO Supplier (name, phone, email, address) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.executeUpdate();

            clearForm();
            loadSuppliers();
        } catch (SQLException | IOException e) {
            showError("Could not add the supplier: " + e.getMessage());
        }
    }

    private void updateSupplier() {
        Supplier selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a supplier in the table first.");
            return;
        }
        if (!isFormValid()) {
            return;
        }

        String sql = "UPDATE Supplier SET name = ?, phone = ?, email = ?, address = ? WHERE supplier_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.setInt(5, selected.getSupplierId());
            statement.executeUpdate();

            clearForm();
            loadSuppliers();
        } catch (SQLException | IOException e) {
            showError("Could not save the changes: " + e.getMessage());
        }
    }

    private void deleteSupplier() {
        Supplier selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a supplier in the table first.");
            return;
        }

        Alert question = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + selected.getName() + "?");
        question.setHeaderText(null);
        if (question.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM Supplier WHERE supplier_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, selected.getSupplierId());
            statement.executeUpdate();

            clearForm();
            loadSuppliers();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("This supplier can't be deleted, because it has purchase orders.");
        } catch (SQLException | IOException e) {
            showError("Could not delete the supplier: " + e.getMessage());
        }
    }

    private void loadSuppliers() {
        table.getItems().clear();

        String sql = "SELECT supplier_id, name, phone, email, address "
                + "FROM Supplier "
                + "WHERE name LIKE ? "
                + "ORDER BY supplier_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + searchField.getText().trim() + "%");
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                Supplier supplier = new Supplier(
                        result.getInt("supplier_id"),
                        result.getString("name"),
                        result.getString("phone"),
                        result.getString("email"),
                        result.getString("address"));
                table.getItems().add(supplier);
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the suppliers: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
