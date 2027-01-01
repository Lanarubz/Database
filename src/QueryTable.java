import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

// A table that can show the result of any SELECT.
// It makes its columns by itself, so many screens can use it.
// Each row is an Object[]: a list with one value for each column
public class QueryTable extends TableView<Object[]> {

    public QueryTable() {
        // This text shows when the query finds nothing
        setPlaceholder(new Label("No results."));
    }

    // Runs a SELECT and shows its rows.
    // "Object... values" means we can send as many values as there are ? in the SQL
    public void run(String sql, Object... values) {
        // Remove the old rows and columns first
        getItems().clear();
        getColumns().clear();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Fill the ? one by one.
            // Java counts from 0 but SQL counts from 1, so we write i + 1
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }

            ResultSet result = statement.executeQuery();
            // Information about the result, such as how many columns it has
            ResultSetMetaData info = result.getMetaData();
            int columnCount = info.getColumnCount();

            // Make one column for each column in the result.
            // The title comes from AS in the SQL
            for (int i = 0; i < columnCount; i++) {
                addColumn(info.getColumnLabel(i + 1), i);
            }

            // Copy every row from MySQL into the table
            while (result.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = result.getObject(i + 1);
                }
                getItems().add(row);
            }

            setColumnWidths();
        } catch (SQLException | IOException e) {
            // Show a message instead of crashing
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not run the query: " + e.getMessage());
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Adds one column that shows the value at the given place in the row
    private void addColumn(String title, int index) {
        TableColumn<Object[], Object> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue()[index]));
        getColumns().add(column);
    }

    // Gives each column a part of the table's width. Columns with longer text get more space
    private void setColumnWidths() {
        int columnCount = getColumns().size();
        int[] lengths = new int[columnCount];
        int total = 0;

        // Find the longest text in each column: the title or one of the values
        for (int i = 0; i < columnCount; i++) {
            lengths[i] = getColumns().get(i).getText().length() + 3;
            for (Object[] row : getItems()) {
                lengths[i] = Math.max(lengths[i], String.valueOf(row[i]).length() + 3);
            }
            total = total + lengths[i];
        }

        // Example: if a column has 20 of 100 letters, it gets 20% of the width.
        // 26 pixels are left free for the scroll bar
        for (int i = 0; i < columnCount; i++) {
            double part = (double) lengths[i] / total;
            getColumns().get(i).prefWidthProperty().bind(widthProperty().subtract(26).multiply(part));
        }
    }
}
