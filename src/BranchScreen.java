import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class BranchScreen extends VBox {

    private final TableView<Branch> table = new TableView<>();

    public BranchScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Branches");
        title.getStyleClass().add("screen-title");

        createTable();
        getChildren().addAll(title, table);

        loadBranches();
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
    }

    private void addColumn(String title, String property, double width) {
        TableColumn<Branch, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    // Reads all branches from MySQL and puts them in the table
    private void loadBranches() {
        table.getItems().clear();

        String sql = "SELECT branch_id, name, city, address, phone, type FROM Branch ORDER BY branch_id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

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