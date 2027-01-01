import java.math.BigDecimal;
import java.time.LocalDate;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class PurchaseReportScreen extends VBox {

    private static final String SPENDING = "Spending per supplier";
    private static final String ABOVE_AMOUNT = "Suppliers above an amount";
    private static final String QUANTITY = "Quantity bought per ingredient";
    private static final String ABOVE_AVERAGE = "Suppliers above the average";
    private static final String LARGEST_ORDER = "Largest order from each supplier";
    private static final String NEVER_ORDERED = "Ingredients never ordered";

    private final ComboBox<String> reportBox = new ComboBox<>();
    private final DatePicker fromDate = new DatePicker(LocalDate.now().minusMonths(6));
    private final DatePicker toDate = new DatePicker(LocalDate.now());
    private final TextField amountField = new TextField("1000");
    private final HBox amountBar = new HBox(10, new Label("Amount"), amountField);
    private final HBox dateBar = new HBox(10);

    private final QueryTable table = new QueryTable();
    private final StackPane chartBox = new StackPane();

    public PurchaseReportScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Purchase Reports");
        title.getStyleClass().add("screen-title");

        reportBox.getItems().addAll(SPENDING, ABOVE_AMOUNT, QUANTITY, ABOVE_AVERAGE, LARGEST_ORDER, NEVER_ORDERED);
        reportBox.getSelectionModel().selectFirst();
        reportBox.setOnAction(event -> showReport());
        reportBox.getStyleClass().add("wide-box");

        amountField.getStyleClass().add("small-field");
        amountField.setOnAction(event -> showReport());
        amountBar.setAlignment(Pos.CENTER_LEFT);

        createDateBar();

        VBox.setVgrow(table, Priority.ALWAYS);
        chartBox.setMinHeight(310);
        getChildren().addAll(title, createReportBar(), dateBar, table, chartBox);

        showReport();
    }

    private HBox createReportBar() {
        HBox bar = new HBox(10, new Label("Report"), reportBox, amountBar);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void createDateBar() {
        Button showButton = new Button("Show");
        showButton.getStyleClass().add("main-button");
        showButton.setOnAction(event -> showReport());

        dateBar.getChildren().addAll(new Label("From"), fromDate, new Label("To"), toDate, showButton);
        dateBar.setAlignment(Pos.CENTER_LEFT);
    }

    private void showReport() {
        String report = reportBox.getValue();
        amountBar.setVisible(report.equals(ABOVE_AMOUNT));
        dateBar.setDisable(report.equals(NEVER_ORDERED));
        hideChart();

        if (report.equals(NEVER_ORDERED)) {
            showNeverOrdered();
            return;
        }

        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();

        if (from == null || to == null || from.isAfter(to)) {
            showError("Please choose two dates. \"From\" must be before \"To\".");
            return;
        }

        if (report.equals(SPENDING)) {
            showSpending(from, to);
        } else if (report.equals(ABOVE_AMOUNT)) {
            showAboveAmount(from, to);
        } else if (report.equals(QUANTITY)) {
            showQuantity(from, to);
        } else if (report.equals(ABOVE_AVERAGE)) {
            showAboveAverage(from, to);
        } else if (report.equals(LARGEST_ORDER)) {
            showLargestOrder(from, to);
        }
    }

    private void showChart(ReportChart chart) {
        chartBox.getChildren().setAll(chart);
        chartBox.setManaged(true);
    }

    private void hideChart() {
        chartBox.getChildren().clear();
        chartBox.setManaged(false);
    }

    private void showSpending(LocalDate from, LocalDate to) {
        String sql = "SELECT su.name AS 'Supplier', COUNT(*) AS 'Orders', SUM(po.total_amount) AS 'Total Spent' "
                + "FROM Supplier su "
                + "JOIN Purchase_Order po ON po.supplier_id = su.supplier_id "
                + "WHERE po.order_date BETWEEN ? AND ? "
                + "GROUP BY su.supplier_id, su.name "
                + "ORDER BY SUM(po.total_amount) DESC";

        table.run(sql, from, to);
        showChart(new ReportChart("Total spent per supplier", table, 0, 2));
    }

    private void showAboveAmount(LocalDate from, LocalDate to) {
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException e) {
            showError("The amount must be a number, like 1000.");
            return;
        }

        String sql = "SELECT su.name AS 'Supplier', su.phone AS 'Phone', SUM(po.total_amount) AS 'Total Spent' "
                + "FROM Supplier su "
                + "JOIN Purchase_Order po ON po.supplier_id = su.supplier_id "
                + "WHERE po.order_date BETWEEN ? AND ? "
                + "GROUP BY su.supplier_id, su.name, su.phone "
                + "HAVING SUM(po.total_amount) > ? "
                + "ORDER BY SUM(po.total_amount) DESC";

        table.run(sql, from, to, amount);
    }

    private void showQuantity(LocalDate from, LocalDate to) {
        String sql = "SELECT i.name AS 'Ingredient', SUM(oi.quantity) AS 'Quantity Bought', i.unit AS 'Unit', "
                + "ROUND(SUM(oi.quantity * oi.unit_price), 2) AS 'Total Cost' "
                + "FROM Purchase_Order po "
                + "JOIN Order_Item oi ON oi.order_id = po.order_id "
                + "JOIN Ingredient i ON i.ingredient_id = oi.ingredient_id "
                + "WHERE po.order_date BETWEEN ? AND ? "
                + "GROUP BY i.ingredient_id, i.name, i.unit "
                + "ORDER BY i.name";

        table.run(sql, from, to);
        showChart(new ReportChart("Total cost per ingredient", table, 0, 3));
    }

    private void showAboveAverage(LocalDate from, LocalDate to) {
        String sql = "SELECT su.name AS 'Supplier', COUNT(*) AS 'Orders', SUM(po.total_amount) AS 'Total Spent' "
                + "FROM Supplier su "
                + "JOIN Purchase_Order po ON po.supplier_id = su.supplier_id "
                + "WHERE po.order_date BETWEEN ? AND ? "
                + "GROUP BY su.supplier_id, su.name "
                + "HAVING SUM(po.total_amount) > "
                + "    (SELECT AVG(supplier_total) "
                + "     FROM (SELECT SUM(total_amount) AS supplier_total "
                + "           FROM Purchase_Order "
                + "           WHERE order_date BETWEEN ? AND ? "
                + "           GROUP BY supplier_id) AS totals) "
                + "ORDER BY SUM(po.total_amount) DESC";

        table.run(sql, from, to, from, to);
    }

    private void showLargestOrder(LocalDate from, LocalDate to) {
        String sql = "SELECT su.name AS 'Supplier', po.order_id AS 'Order', po.order_date AS 'Date', "
                + "po.total_amount AS 'Total' "
                + "FROM Purchase_Order po "
                + "JOIN Supplier su ON su.supplier_id = po.supplier_id "
                + "WHERE po.order_date BETWEEN ? AND ? "
                + "AND po.total_amount = "
                + "    (SELECT MAX(po2.total_amount) "
                + "     FROM Purchase_Order po2 "
                + "     WHERE po2.supplier_id = po.supplier_id "
                + "     AND po2.order_date BETWEEN ? AND ?) "
                + "ORDER BY su.name";

        table.run(sql, from, to, from, to);
    }

    private void showNeverOrdered() {
        String sql = "SELECT i.name AS 'Ingredient', i.quantity AS 'Quantity', i.unit AS 'Unit', "
                + "i.unit_cost AS 'Unit Cost' "
                + "FROM Ingredient i "
                + "WHERE i.ingredient_id NOT IN (SELECT oi.ingredient_id FROM Order_Item oi) "
                + "ORDER BY i.name";

        table.run(sql);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}