import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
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
import javafx.scene.layout.VBox;

public class StaffScreen extends VBox {

    private final TableView<Staff> table = new TableView<>();
    private final ComboBox<Branch> branchBox = new ComboBox<>();
    private final Label ownerLabel = new Label();

    private final TextField nameField = new TextField();
    private final TextField positionField = new TextField();
    private final TextField salaryField = new TextField();
    private final TextField phoneField = new TextField();
    private final DatePicker hireDatePicker = new DatePicker();

    public StaffScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Staff");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, ownerLabel, createFilterBar(), table, createForm(), createFormButtons());

        loadBranches();
        loadStaff();
        loadOwner();
    }

    private HBox createFilterBar() {
        branchBox.setOnAction(event -> loadStaff());

        HBox bar = new HBox(10, new Label("Show staff of"), branchBox);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void createTable() {
        addColumn("ID", "staffId", 40);
        addColumn("Name", "name", 210);
        addColumn("Position", "position", 150);
        addColumn("Salary", "salary", 120);
        addColumn("Phone", "phone", 140);
        addColumn("Hire Date", "hireDate", 154);

        table.setPlaceholder(new Label("No staff found."));
        VBox.setVgrow(table, Priority.ALWAYS);

        table.getSelectionModel().selectedItemProperty().addListener((observable, oldStaff, newStaff) -> {
            if (newStaff != null) {
                fillForm(newStaff);
            }
        });
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<Staff, Object> column = new TableColumn<>(title);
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
        form.add(new Label("Position *"), 1, 0);
        form.add(positionField, 1, 1);
        form.add(new Label("Salary *"), 2, 0);
        form.add(salaryField, 2, 1);
        form.add(new Label("Phone"), 0, 2);
        form.add(phoneField, 0, 3);
        form.add(new Label("Hire Date"), 1, 2);
        form.add(hireDatePicker, 1, 3);

        return form;
    }

    private HBox createFormButtons() {
        Button addButton = new Button("Add New");
        addButton.getStyleClass().add("main-button");
        addButton.setOnAction(event -> addStaff());

        Button saveButton = new Button("Save Changes");
        saveButton.getStyleClass().add("main-button");
        saveButton.setOnAction(event -> updateStaff());

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("second-button");
        deleteButton.setOnAction(event -> deleteStaff());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("second-button");
        clearButton.setOnAction(event -> clearForm());

        Button branchesButton = new Button("Manage Branches");
        branchesButton.getStyleClass().add("second-button");
        branchesButton.setOnAction(event -> manageBranches());

        return new HBox(10, addButton, saveButton, deleteButton, clearButton, branchesButton);
    }

    private void manageBranches() {
        Staff selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a staff member in the table first.");
            return;
        }

        List<Branch> branches = branchBox.getItems().subList(1, branchBox.getItems().size());
        new StaffBranchesWindow(selected, branches).showAndWait();

        clearForm();
        loadStaff();
        loadOwner();
    }

    private void fillForm(Staff staff) {
        nameField.setText(staff.getName());
        positionField.setText(staff.getPosition());
        salaryField.setText(staff.getSalary().toString());
        phoneField.setText(staff.getPhone() == null ? "" : staff.getPhone());
        hireDatePicker.setValue(staff.getHireDate());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        positionField.clear();
        salaryField.clear();
        phoneField.clear();
        hireDatePicker.setValue(null);
    }

    private boolean isFormValid() {
        if (nameField.getText().trim().isEmpty() || positionField.getText().trim().isEmpty()) {
            showError("Please fill in all the boxes marked with *.");
            return false;
        }

        try {
            BigDecimal salary = new BigDecimal(salaryField.getText().trim());
            if (salary.signum() < 0) {
                showError("The salary can't be less than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("The salary must be a number, like 2500 or 2500.50.");
            return false;
        }

        return true;
    }

    private void setFormValues(PreparedStatement statement) throws SQLException {
        String phone = phoneField.getText().trim();

        statement.setString(1, nameField.getText().trim());
        statement.setString(2, positionField.getText().trim());
        statement.setBigDecimal(3, new BigDecimal(salaryField.getText().trim()));
        statement.setString(4, phone.isEmpty() ? null : phone);
        statement.setObject(5, hireDatePicker.getValue());
    }

    private void addStaff() {
        if (!isFormValid()) {
            return;
        }

        String sql = "INSERT INTO Staff (name, position, salary, phone, hire_date) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.executeUpdate();

            clearForm();
            branchBox.getSelectionModel().selectFirst();
            loadStaff();
        } catch (SQLException | IOException e) {
            showError("Could not add the staff member: " + e.getMessage());
        }
    }

    private void updateStaff() {
        Staff selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a staff member in the table first.");
            return;
        }
        if (!isFormValid()) {
            return;
        }

        String sql = "UPDATE Staff SET name = ?, position = ?, salary = ?, phone = ?, hire_date = ? WHERE staff_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setFormValues(statement);
            statement.setInt(6, selected.getStaffId());
            statement.executeUpdate();

            clearForm();
            loadStaff();
            loadOwner();
        } catch (SQLException | IOException e) {
            showError("Could not save the changes: " + e.getMessage());
        }
    }

    private void deleteStaff() {
        Staff selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please click a staff member in the table first.");
            return;
        }

        Alert question = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + selected.getName() + "?");
        question.setHeaderText(null);
        if (question.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM Staff WHERE staff_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, selected.getStaffId());
            statement.executeUpdate();

            clearForm();
            loadStaff();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError("This staff member can't be deleted, because they have purchase orders, sales or production.");
        } catch (SQLException | IOException e) {
            showError("Could not delete the staff member: " + e.getMessage());
        }
    }

    private void loadBranches() {
        branchBox.getItems().add(new Branch(0, "All branches", "", "", "", ""));

        String sql = "SELECT branch_id, name, city, address, phone, type FROM Branch ORDER BY branch_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();

            while (result.next()) {
                branchBox.getItems().add(new Branch(
                        result.getInt("branch_id"),
                        result.getString("name"),
                        result.getString("city"),
                        result.getString("address"),
                        result.getString("phone"),
                        result.getString("type")));
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the branches: " + e.getMessage());
        }

        branchBox.getSelectionModel().selectFirst();
    }

    private void loadStaff() {
        table.getItems().clear();

        int branchId = branchBox.getValue().getBranchId();

        String sql;
        if (branchId == 0) {
            sql = "SELECT s.staff_id, s.name, s.position, s.salary, s.phone, s.hire_date "
                    + "FROM Staff s "
                    + "ORDER BY s.name";
        } else {
            sql = "SELECT s.staff_id, s.name, s.position, s.salary, s.phone, s.hire_date "
                    + "FROM Staff s "
                    + "JOIN works w ON w.staff_id = s.staff_id "
                    + "WHERE w.branch_id = ? "
                    + "ORDER BY s.name";
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (branchId != 0) {
                statement.setInt(1, branchId);
            }
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                Staff staff = new Staff(
                        result.getInt("staff_id"),
                        result.getString("name"),
                        result.getString("position"),
                        result.getBigDecimal("salary"),
                        result.getString("phone"),
                        result.getObject("hire_date", LocalDate.class));
                table.getItems().add(staff);
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the staff: " + e.getMessage());
        }
    }

    private void loadOwner() {
        String sql = "SELECT s.name AS owner_name, b.name AS branch_name "
                + "FROM Staff s "
                + "JOIN works w ON w.staff_id = s.staff_id "
                + "JOIN Branch b ON b.branch_id = w.branch_id "
                + "WHERE s.position = 'Manager' "
                + "ORDER BY s.name, b.branch_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet result = statement.executeQuery();
            String text = "";
            String lastName = "";

            while (result.next()) {
                String name = result.getString("owner_name");
                String branch = result.getString("branch_name");

                if (name.equals(lastName)) {
                    text = text + ", " + branch;
                } else {
                    if (!text.isEmpty()) {
                        text = text + "   |   ";
                    }
                    text = text + "Owner: " + name + " - " + branch;
                }
                lastName = name;
            }

            ownerLabel.setText(text);
        } catch (SQLException | IOException e) {
            showError("Could not load the owner: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}