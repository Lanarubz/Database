import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Search, add, update and delete customers
public class CustomerScreen extends VBox {

    // Sales without customer details use this customer, so it must not change
    public static final int WALK_IN_ID = 1;

    private final TextField searchField = new TextField();
    private final TableView<Customer> table = new TableView<>();

    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();

    public CustomerScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Customers");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createSearch(), table, createForm());
        loadCustomers();
    }

    private HBox createSearch() {
        searchField.setPromptText("Name or phone");
        searchField.setPrefWidth(280);
        searchField.setOnAction(event -> loadCustomers());
        return new HBox(10, searchField,
                ScreenHelper.createButton("Search", "main-button", this::loadCustomers));
    }

    private void createTable() {
        ScreenHelper.addColumn(table, "ID", "customerId", 60);
        ScreenHelper.addColumn(table, "Name", "name", 260);
        ScreenHelper.addColumn(table, "Phone", "phone", 180);
        ScreenHelper.addColumn(table, "Email", "email", 300);

        table.setPlaceholder(new Label("No customers found."));
        VBox.setVgrow(table, Priority.ALWAYS);
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldCustomer, customer) -> showCustomer(customer));
    }

    private VBox createForm() {
        HBox fields = new HBox(12,
                ScreenHelper.createField("Name *", nameField, 260),
                ScreenHelper.createField("Phone", phoneField, 180),
                ScreenHelper.createField("Email", emailField, 300));
        HBox buttons = new HBox(10,
                ScreenHelper.createButton("Add", "main-button", this::addCustomer),
                ScreenHelper.createButton("Update", "main-button", this::updateCustomer),
                ScreenHelper.createButton("Delete", "second-button", this::deleteCustomer),
                ScreenHelper.createButton("Clear", "second-button", this::clearForm));
        return new VBox(10, fields, buttons);
    }

    private void loadCustomers() {
        table.getItems().clear();

        String sql = "SELECT customer_id, name, phone, email FROM Customer "
                + "WHERE name LIKE ? OR phone LIKE ? ORDER BY customer_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String search = "%" + searchField.getText().trim() + "%";
            statement.setString(1, search);
            statement.setString(2, search);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    table.getItems().add(new Customer(
                            result.getInt("customer_id"),
                            result.getString("name"),
                            result.getString("phone"),
                            result.getString("email")));
                }
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not load the customers: " + e.getMessage());
        }
    }

    private void addCustomer() {
        saveCustomer("INSERT INTO Customer (name, phone, email) VALUES (?, ?, ?)",
                null, "Customer added.");
    }

    private void updateCustomer() {
        Customer customer = getSelectedCustomer();
        if (customer != null) {
            saveCustomer("UPDATE Customer SET name = ?, phone = ?, email = ? WHERE customer_id = ?",
                    customer, "Customer updated.");
        }
    }

    // Used by add and update. "customer" is null when we add
    private void saveCustomer(String sql, Customer customer, String message) {
        if (nameField.getText().trim().isEmpty()) {
            ScreenHelper.showError("Enter the customer name.");
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, nameField.getText().trim());
            statement.setString(2, ScreenHelper.textOrNull(phoneField));
            statement.setString(3, ScreenHelper.textOrNull(emailField));
            if (customer != null) {
                statement.setInt(4, customer.getCustomerId());
            }
            statement.executeUpdate();
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not save the customer: " + e.getMessage());
            return;
        }
        refresh();
        ScreenHelper.showInfo(message);
    }

    private void deleteCustomer() {
        Customer customer = getSelectedCustomer();
        if (customer == null || !ScreenHelper.confirm("Delete " + customer.getName() + "?")) {
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM Customer WHERE customer_id = ?")) {

            statement.setInt(1, customer.getCustomerId());
            statement.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            // The foreign key in Sale stops the delete
            ScreenHelper.showError("This customer has sales, so it cannot be deleted.");
            return;
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not delete the customer: " + e.getMessage());
            return;
        }
        refresh();
    }

    // Returns null if nothing is selected or the walk-in customer is selected
    private Customer getSelectedCustomer() {
        Customer customer = table.getSelectionModel().getSelectedItem();
        if (customer == null) {
            ScreenHelper.showError("Choose a customer from the table first.");
            return null;
        }
        if (customer.getCustomerId() == WALK_IN_ID) {
            ScreenHelper.showError("The walk-in customer cannot be changed.");
            return null;
        }
        return customer;
    }

    // Copies the selected row to the form
    private void showCustomer(Customer customer) {
        if (customer == null) {
            return;
        }
        nameField.setText(customer.getName());
        phoneField.setText(customer.getPhone() == null ? "" : customer.getPhone());
        emailField.setText(customer.getEmail() == null ? "" : customer.getEmail());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        phoneField.clear();
        emailField.clear();
    }

    private void refresh() {
        clearForm();
        loadCustomers();
    }
}
