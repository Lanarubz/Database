import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// Small methods that are used by all the Student B screens
public class ScreenHelper {

    public static void showError(String message) {
        showAlert(Alert.AlertType.ERROR, message);
    }

    public static void showInfo(String message) {
        showAlert(Alert.AlertType.INFORMATION, message);
    }

    private static void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    // Returns true if the user clicked Yes
    public static boolean confirm(String question) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    // "style" is a class name from style.css
    public static Button createButton(String text, String style, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setOnAction(event -> action.run());
        return button;
    }

    // Puts a label above a field
    public static VBox createField(String text, Region field, double width) {
        // style.css gives all the boxes one width, so min and max are needed here
        field.setMinWidth(width);
        field.setMaxWidth(width);
        return new VBox(4, new Label(text), field);
    }

    // "property" must match a getter in the class of the rows
    public static <T> void addColumn(TableView<T> table, String title, String property, double width) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        table.getColumns().add(column);
    }

    // Runs a SELECT that returns an id and a name. "values" replace the ? marks
    public static List<Option> loadOptions(String sql, Object... values) {
        List<Option> options = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    options.add(new Option(result.getInt(1), result.getString(2)));
                }
            }
        } catch (SQLException | IOException e) {
            showError("Could not load the list: " + e.getMessage());
        }
        return options;
    }

    // Selects the option that has this id
    public static void selectOption(ComboBox<Option> box, int id) {
        for (Option option : box.getItems()) {
            if (option.getId() == id) {
                box.setValue(option);
            }
        }
    }

    // An empty text is saved as NULL
    public static String textOrNull(TextField field) {
        String text = field.getText().trim();
        return text.isEmpty() ? null : text;
    }

    // Reads a price or a quantity like 12.50. Returns null if it is not valid
    public static BigDecimal readDecimal(TextField field, String name) {
        try {
            BigDecimal number = new BigDecimal(field.getText().trim());
            if (number.signum() > 0 && number.scale() <= 2
                    && number.compareTo(new BigDecimal("999999.99")) <= 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // The message below is shown
        }
        showError(name + " must be a number greater than 0, with at most 2 decimal places.");
        return null;
    }

    // Reads a whole number. Returns -1 if it is not valid
    public static int readInteger(TextField field, String name, int minimum) {
        try {
            int number = Integer.parseInt(field.getText().trim());
            if (number >= minimum) {
                return number;
            }
        } catch (NumberFormatException e) {
            // The message below is shown
        }
        showError(name + " must be a whole number, " + minimum + " or more.");
        return -1;
    }
}
