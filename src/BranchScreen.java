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

public class BranchScreen extends VBox {

    private final TableView<Branch> table = new TableView<>();
    private final TextField searchField = new TextField();

    // The boxes in the form under the table
    private final TextField nameField = new TextField();
    private final TextField cityField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField typeField = new TextField();

    public BranchScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Branches");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createSearchBar(), table, createForm(), createFormButtons());

        loadBranches();
    }

    // The city box and the two buttons above the table
    private HBox createSearchBar() {
        searchField.setPromptText("Type a city");
        searchField.setOnAction(event -> loadBranches());

        Button searchButton = new Button("Search");
        searchButton.getStyleClass().add("main-button");
        searchButton.setOnAction(event -> loadBranches());

        Button showAllButton = new Button("Show All");
        showAllButton.getStyleClass().add("second-button");
        showAllButton.setOnAction(event -> {
            searchField.clear();
            loadBranches();
        });

        return new HBox(10, searchField, searchButton, showAllButton);
    }

    // Creates the columns. The second word must match a getter in Branch
    private void createTable() {
        addColumn("ID", "branchId", 40);
        addColumn("Name", "name", 185);
        addColumn("City", "city", 95);
        addColumn("Address", "address", 150);
        addColumn("Phone", "phone", 110);
        addColumn("Type", "type", 234);

        table.setPlaceholder(new Label("No branches found."));
        VBox.setVgrow(table, Priority.ALWAYS);

        // When the user clicks a row, copy it into the form
        table.getSelectionModel().selectedItemProperty().addListener((observable, oldBranch, newBranch) -> {
            if (newBranch != null) {
                fillForm(newBranch);
            }
        });
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<Branch, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    private GridPane createForm() {
        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(6);

        // Each label is above its box: column, row
        form.add(new Label("Name *"), 0, 0);
        form.add(nameField, 0, 1);
        form.add(new Label("City *"), 1, 0);
        form.add(cityField, 1, 1);
        form.add(new Label("Phone"), 2, 0);
        form.add(phoneField, 2, 1);
        form.add(new Label("Address *"), 0, 2);
        form.add(addressField, 0, 3);
        form.add(new Label("Type *"), 1, 2);
        form.add(typeField, 1, 3);

        return form;
    }

    private HBox createFormButtons() {
        Button addButton = new Button("Add New");
        addButton.getStyleClass().add("main-button");
        addButton.setOnAction(event -> addBranch());

        Button saveButton = new Button("Save Changes");
        saveButton.getStyleClass().add("main-button");
        saveButton.setOnAction(event -> updateBranch());

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("second-button");
        deleteButton.setOnAction(event -> deleteBranch());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("second-button");
        clearButton.setOnAction(event -> clearForm());

        return new HBox(10, addButton, saveButton, deleteButton, clearButton);
    }

    private void fillForm(Branch branch) {
        nameField.setText(branch.getName());
        cityField.setText(branch.getCity());
        addressField.setText(branch.getAddress());
        typeField.setText(branch.getType());

        if (branch.getPhone() == null) {
            phoneField.clear();
        } else {
            phoneField.setText(branch.getPhone());
        }
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        cityField.clear();
        addressField.clear();
        phoneField.clear();
        typeField.clear();
    }

    // Returns false if a required box is empty
    private boolean isFormValid() {
        if (nameField.getText().trim().isEmpty()
                || cityField.getText().trim().isEmpty()
                || addressField.getText().trim().isEmpty()
                || typeField.getText().trim().isEmpty()) {
            showError("Please fill in all the boxes marked with *.");
            return false;
        }
        return true;
    }

    // Puts the 5 form values in the first 5 question marks
    private void setFormValues(PreparedStatement statement) throws SQLException {
        String phone = phoneField.getText().trim();

        statement.setString(1, nameField.getText().trim());
        statement.setString(2, cityField.getText().trim());
        statement.setString(3, addressField.getText().trim());
        statement.setString(4, phone.isEmpty() ? null : phone);
        statement.setString(5, typeField.getText().trim());
    }

    private void addBranch() {
        if (!isFormValid()) {
            return;
        }

        String sql = "INSERT INTO Branch (name, city, address, phone, type) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.executeUpdate();

            clearForm();
            loadBranches();
        } catch (SQLException | IOException e) {
            showError("Could not add the branch: " + e.getMessage());
        }
    }

    private void updateBranch() {
        Branch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a branch in the table first.");
            return;
        }
        if (!isFormValid()) {
            return;
        }

        String sql = "UPDATE Branch SET name = ?, city = ?, address = ?, phone = ?, type = ? WHERE branch_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.setInt(6, selected.getBranchId());
            statement.executeUpdate();

            clearForm();
            loadBranches();
        } catch (SQLException | IOException e) {
            showError("Could not save the changes: " + e.getMessage());
        }
    }

    private void deleteBranch() {
        Branch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a branch in the table first.");
            return;
        }

        Alert question = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + selected.getName() + "?");
        question.setHeaderText(null);
        if (question.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM Branch WHERE branch_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, selected.getBranchId());
            statement.executeUpdate();

            clearForm();
            loadBranches();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("This branch can't be deleted, because it has a warehouse, sales or production.");
        } catch (SQLException | IOException e) {
            showError("Could not delete the branch: " + e.getMessage());
        }
    }

    // Query 1: branches in a city. An empty city box shows all branches
    private void loadBranches() {
        table.getItems().clear();

        String sql = "SELECT branch_id, name, city, address, phone, type "
                + "FROM Branch "
                + "WHERE city LIKE ? "
                + "ORDER BY branch_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + searchField.getText().trim() + "%");
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                Branch branch = new Branch(
                        result.getInt("branch_id"),
                        result.getString("name"),
                        result.getString("city"),
                        result.getString("address"),
                        result.getString("phone"),
                        result.getString("type"));
                table.getItems().add(branch);
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the branches: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
