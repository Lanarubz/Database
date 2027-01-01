import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Shows the production batches in a period, and adds, updates and deletes batches
public class ProductionScreen extends VBox {

    private final DatePicker fromPicker = new DatePicker(LocalDate.now().minusMonths(6));
    private final DatePicker toPicker = new DatePicker(LocalDate.now());
    private final TableView<ProductionBatch> table = new TableView<>();

    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final ComboBox<Option> doughTypeBox = new ComboBox<>();
    private final TextField quantityField = new TextField();
    private final ComboBox<Option> branchBox = new ComboBox<>();
    private final ComboBox<Option> staffBox = new ComboBox<>();

    public ProductionScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Production");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, createPeriod(), table, createForm());

        doughTypeBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT dough_type_id, name FROM Dough_Type ORDER BY name"));
        branchBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT branch_id, name FROM Branch ORDER BY branch_id"));
        branchBox.setOnAction(event -> loadStaff());
        loadBatches();
    }

    private HBox createPeriod() {
        fromPicker.setPrefWidth(150);
        toPicker.setPrefWidth(150);
        HBox period = new HBox(10, new Label("From"), fromPicker, new Label("To"), toPicker,
                ScreenHelper.createButton("Show", "main-button", this::loadBatches));
        period.setAlignment(Pos.CENTER_LEFT);
        return period;
    }

    private void createTable() {
        ScreenHelper.addColumn(table, "ID", "batchId", 50);
        ScreenHelper.addColumn(table, "Date", "batchDate", 110);
        ScreenHelper.addColumn(table, "Dough", "doughType", 170);
        ScreenHelper.addColumn(table, "Quantity", "quantityProduced", 90);
        ScreenHelper.addColumn(table, "Unit", "unit", 60);
        ScreenHelper.addColumn(table, "Branch", "branch", 185);
        ScreenHelper.addColumn(table, "Staff", "staff", 145);

        table.setPlaceholder(new Label("No batches in this period."));
        VBox.setVgrow(table, Priority.ALWAYS);
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldBatch, batch) -> showBatch(batch));
    }

    private VBox createForm() {
        HBox firstRow = new HBox(12,
                ScreenHelper.createField("Date *", datePicker, 160),
                ScreenHelper.createField("Dough type *", doughTypeBox, 220),
                ScreenHelper.createField("Quantity *", quantityField, 110));
        HBox secondRow = new HBox(12,
                ScreenHelper.createField("Branch *", branchBox, 230),
                ScreenHelper.createField("Staff member *", staffBox, 220));
        HBox buttons = new HBox(10,
                ScreenHelper.createButton("Add", "main-button", this::addBatch),
                ScreenHelper.createButton("Update", "main-button", this::updateBatch),
                ScreenHelper.createButton("Delete", "second-button", this::deleteBatch),
                ScreenHelper.createButton("Clear", "second-button", this::clearForm));
        return new VBox(10, firstRow, secondRow, buttons);
    }

    // Shows only the staff who work at the chosen branch
    private void loadStaff() {
        staffBox.getItems().clear();
        staffBox.setValue(null);
        if (branchBox.getValue() != null) {
            staffBox.getItems().addAll(ScreenHelper.loadOptions(
                    "SELECT s.staff_id, s.name FROM Staff s "
                            + "JOIN works w ON w.staff_id = s.staff_id "
                            + "WHERE w.branch_id = ? ORDER BY s.name",
                    branchBox.getValue().getId()));
        }
    }

    private void loadBatches() {
        if (fromPicker.getValue() == null || toPicker.getValue() == null) {
            ScreenHelper.showError("Choose the two dates.");
            return;
        }
        table.getItems().clear();

        String sql = "SELECT pb.batch_id, pb.batch_date, pb.quantity_produced, "
                + "d.dough_type_id, d.name AS dough_type, d.unit, "
                + "b.branch_id, b.name AS branch, s.staff_id, s.name AS staff "
                + "FROM Production_Batch pb "
                + "JOIN Dough_Type d ON d.dough_type_id = pb.dough_type_id "
                + "JOIN Branch b ON b.branch_id = pb.branch_id "
                + "JOIN Staff s ON s.staff_id = pb.staff_id "
                + "WHERE pb.batch_date BETWEEN ? AND ? "
                + "ORDER BY pb.batch_date DESC, pb.batch_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(fromPicker.getValue()));
            statement.setDate(2, Date.valueOf(toPicker.getValue()));

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    table.getItems().add(new ProductionBatch(
                            result.getInt("batch_id"),
                            result.getDate("batch_date").toLocalDate(),
                            result.getBigDecimal("quantity_produced"),
                            result.getInt("dough_type_id"),
                            result.getString("dough_type"),
                            result.getString("unit"),
                            result.getInt("branch_id"),
                            result.getString("branch"),
                            result.getInt("staff_id"),
                            result.getString("staff")));
                }
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not load the batches: " + e.getMessage());
        }
    }

    private void addBatch() {
        String sql = "INSERT INTO Production_Batch "
                + "(batch_date, quantity_produced, dough_type_id, branch_id, staff_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        saveBatch(sql, null, "Batch added.");
    }

    private void updateBatch() {
        ProductionBatch batch = getSelectedBatch();
        if (batch != null) {
            String sql = "UPDATE Production_Batch SET batch_date = ?, quantity_produced = ?, "
                    + "dough_type_id = ?, branch_id = ?, staff_id = ? WHERE batch_id = ?";
            saveBatch(sql, batch, "Batch updated.");
        }
    }

    // Used by add and update. "batch" is null when we add
    private void saveBatch(String sql, ProductionBatch batch, String message) {
        if (datePicker.getValue() == null || doughTypeBox.getValue() == null
                || branchBox.getValue() == null || staffBox.getValue() == null) {
            ScreenHelper.showError("Choose the date, dough type, branch and staff member.");
            return;
        }
        BigDecimal quantity = ScreenHelper.readDecimal(quantityField, "Quantity");
        if (quantity == null) {
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(datePicker.getValue()));
            statement.setBigDecimal(2, quantity);
            statement.setInt(3, doughTypeBox.getValue().getId());
            statement.setInt(4, branchBox.getValue().getId());
            statement.setInt(5, staffBox.getValue().getId());
            if (batch != null) {
                statement.setInt(6, batch.getBatchId());
            }
            statement.executeUpdate();
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not save the batch: " + e.getMessage());
            return;
        }
        refresh();
        ScreenHelper.showInfo(message);
    }

    private void deleteBatch() {
        ProductionBatch batch = getSelectedBatch();
        if (batch == null || !ScreenHelper.confirm("Delete batch " + batch.getBatchId() + "?")) {
            return;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM Production_Batch WHERE batch_id = ?")) {

            statement.setInt(1, batch.getBatchId());
            statement.executeUpdate();
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not delete the batch: " + e.getMessage());
            return;
        }
        refresh();
    }

    private ProductionBatch getSelectedBatch() {
        ProductionBatch batch = table.getSelectionModel().getSelectedItem();
        if (batch == null) {
            ScreenHelper.showError("Choose a batch from the table first.");
        }
        return batch;
    }

    // Copies the selected row to the form
    private void showBatch(ProductionBatch batch) {
        if (batch == null) {
            return;
        }
        datePicker.setValue(batch.getBatchDate());
        quantityField.setText(batch.getQuantityProduced().toString());
        ScreenHelper.selectOption(doughTypeBox, batch.getDoughTypeId());
        ScreenHelper.selectOption(branchBox, batch.getBranchId());
        loadStaff();
        ScreenHelper.selectOption(staffBox, batch.getStaffId());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        datePicker.setValue(LocalDate.now());
        quantityField.clear();
        doughTypeBox.setValue(null);
        branchBox.setValue(null);
        loadStaff();
    }

    private void refresh() {
        clearForm();
        loadBatches();
    }
}
