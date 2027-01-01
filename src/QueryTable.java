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

public class QueryTable extends TableView<Object[]> {

    public QueryTable() {
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        setPlaceholder(new Label("No results."));
    }

    public void run(String sql, Object... values) {
        getItems().clear();
        getColumns().clear();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }

            ResultSet result = statement.executeQuery();
            ResultSetMetaData info = result.getMetaData();
            int columnCount = info.getColumnCount();

            for (int i = 0; i < columnCount; i++) {
                addColumn(info.getColumnLabel(i + 1), i);
            }

            while (result.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = result.getObject(i + 1);
                }
                getItems().add(row);
            }
        } catch (SQLException | IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not run the query: " + e.getMessage());
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    private void addColumn(String title, int index) {
        TableColumn<Object[], Object> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue()[index]));
        getColumns().add(column);
    }
}
