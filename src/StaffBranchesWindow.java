import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class StaffBranchesWindow extends Stage {

    private final Staff staff;
    private final QueryTable table = new QueryTable();
    private final ComboBox<Branch> branchBox = new ComboBox<>();
    private final DatePicker startDatePicker = new DatePicker(LocalDate.now());

    public StaffBranchesWindow(Staff staff, List<Branch> branches) {
        this.staff = staff;

        Label title = new Label(staff.getName());
        title.getStyleClass().add("screen-title");

        Label subtitle = new Label("Works at");
        subtitle.getStyleClass().add("section-title");

        branchBox.getItems().addAll(branches);
        branchBox.getSelectionModel().selectFirst();

        Button removeButton = new Button("Remove Selected Branch");
        removeButton.getStyleClass().add("second-button");
        removeButton.setOnAction(event -> removeBranch());

        VBox root = new VBox(title, subtitle, table, removeButton, createAddBar());
        root.getStyleClass().add("screen");

        Scene scene = new Scene(root, 720, 460);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        setTitle("Staff Branches");
        setScene(scene);
        initModality(Modality.APPLICATION_MODAL);

        loadBranches();
    }

    private HBox createAddBar() {
        Button addButton = new Button("Add Branch");
        addButton.getStyleClass().add("main-button");
        addButton.setOnAction(event -> addBranch());

        HBox bar = new HBox(10, branchBox, new Label("Start date"), startDatePicker, addButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void loadBranches() {
        String sql = "SELECT b.branch_id AS 'ID', b.name AS 'Branch', b.city AS 'City', w.start_date AS 'Start Date' "
                + "FROM works w "
                + "JOIN Branch b ON b.branch_id = w.branch_id "
                + "WHERE w.staff_id = ? "
                + "ORDER BY b.branch_id";

        table.run(sql, staff.getStaffId());
    }

    private void addBranch() {
        Branch branch = branchBox.getValue();
        LocalDate startDate = startDatePicker.getValue();

        if (branch == null || startDate == null) {
            showError("Please choose a branch and a start date.");
            return;
        }

        String sql = "INSERT INTO works (staff_id, branch_id, start_date) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, staff.getStaffId());
            statement.setInt(2, branch.getBranchId());
            statement.setObject(3, startDate);
            statement.executeUpdate();

            loadBranches();
        } catch (SQLIntegrityConstraintViolationException e) {
            showError(staff.getName() + " already works at " + branch.getName() + ".");
        } catch (SQLException | IOException e) {
            showError("Could not add the branch: " + e.getMessage());
        }
    }

    private void removeBranch() {
        Object[] row = table.getSelectionModel().getSelectedItem();
        if (row == null) {
            showError("Please click a branch in the table first.");
            return;
        }

        int branchId = ((Number) row[0]).intValue();
        String sql = "DELETE FROM works WHERE staff_id = ? AND branch_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, staff.getStaffId());
            statement.setInt(2, branchId);
            statement.executeUpdate();

            loadBranches();
        } catch (SQLException | IOException e) {
            showError("Could not remove the branch: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}