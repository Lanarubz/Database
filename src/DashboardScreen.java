import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

public class DashboardScreen extends VBox {

    private static final String RECEIPT_ICON = "M6 3H18V21L15 19L12 21L9 19L6 21Z M9 8H15V10H9Z M9 12H15V14H9Z";
    private static final String BARS_ICON = "M4 20V12H8V20Z M10 20V5H14V20Z M16 20V9H20V20Z";
    private static final String BOX_ICON = "M3 4H21V9H3Z M4 11H20V20H4Z M9 13H15V15H9Z";
    private static final String WARNING_ICON = "M12 3L22 21H2Z M11 10H13V15H11Z M11 17H13V19H11Z";

    private final LocalDate today = LocalDate.now();
    private final LocalDate monthStart = today.withDayOfMonth(1);
    private final LocalDate chartStart = monthStart.minusMonths(5);

    public DashboardScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Dashboard");
        title.getStyleClass().add("screen-title");

        HBox topRow = createRow(createMonthChart(), 410, createBranchChart(), 410);
        HBox bottomRow = createRow(createBestSellersChart(), 340, createLowStockPanel(), 480);

        getChildren().addAll(title, createCards(), topRow, bottomRow);
    }

    private HBox createRow(Region left, double leftWidth, Region right, double rightWidth) {
        left.setPrefSize(leftWidth, 240);
        right.setPrefSize(rightWidth, 240);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);

        HBox row = new HBox(16, left, right);
        VBox.setVgrow(row, Priority.ALWAYS);
        return row;
    }

    private HBox createCards() {
        String salesSql = "SELECT SUM(total_amount) FROM Sale WHERE sale_date BETWEEN ? AND ?";
        String purchasesSql = "SELECT SUM(total_amount) FROM Purchase_Order WHERE order_date BETWEEN ? AND ?";
        String lowSql = "SELECT (SELECT COUNT(*) FROM Ingredient WHERE quantity < reorder_level) "
                + "+ (SELECT COUNT(*) FROM stocks WHERE quantity < reorder_level)";

        return new HBox(16,
                createCard("Sales today", getValue(salesSql, today, today), RECEIPT_ICON),
                createCard("Monthly sales", getValue(salesSql, monthStart, today), BARS_ICON),
                createCard("Monthly purchases", getValue(purchasesSql, monthStart, today), BOX_ICON),
                createCard("Low stock items", getValue(lowSql), WARNING_ICON));
    }

    private HBox createCard(String name, String value, String iconPath) {
        Circle circle = new Circle(20);
        circle.getStyleClass().add("card-circle");

        SVGPath icon = new SVGPath();
        icon.setContent(iconPath);
        icon.setFillRule(FillRule.EVEN_ODD);
        icon.getStyleClass().add("card-icon");

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("card-name");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value");

        HBox card = new HBox(10, new StackPane(circle, icon), new VBox(nameLabel, valueLabel));
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private LineChart<String, Number> createMonthChart() {
        String sql = "SELECT SUM(total_amount) FROM Sale WHERE sale_date BETWEEN ? AND ?";
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (int i = 0; i < 6; i++) {
            LocalDate start = chartStart.plusMonths(i);
            LocalDate end = start.plusMonths(1).minusDays(1);
            double total = Double.parseDouble(getValue(sql, start, end));
            series.getData().add(new XYChart.Data<>(start.format(format), total));
        }

        LineChart<String, Number> chart = new LineChart<>(new CategoryAxis(), new NumberAxis());
        chart.setTitle("Sales per month (last 6 months)");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setVerticalGridLinesVisible(false);
        chart.getData().add(series);
        return chart;
    }

    private PieChart createBranchChart() {
        String sql = "SELECT b.name, SUM(sa.total_amount) "
                + "FROM Sale sa "
                + "JOIN Branch b ON b.branch_id = sa.branch_id "
                + "WHERE sa.sale_date BETWEEN ? AND ? "
                + "GROUP BY b.branch_id, b.name "
                + "ORDER BY b.branch_id";

        QueryTable data = new QueryTable();
        data.run(sql, chartStart, today);

        PieChart chart = new PieChart();
        for (Object[] row : data.getItems()) {
            double value = ((Number) row[1]).doubleValue();
            chart.getData().add(new PieChart.Data(row[0] + " (" + row[1] + ")", value));
        }

        chart.setTitle("Sales per branch (last 6 months)");
        chart.setLabelsVisible(false);
        chart.setAnimated(false);
        return chart;
    }

    private ReportChart createBestSellersChart() {
        String sql = "SELECT p.name, SUM(si.quantity) "
                + "FROM Sale sa "
                + "JOIN Sale_Item si ON si.sale_id = sa.sale_id "
                + "JOIN Product p ON p.product_id = si.product_id "
                + "WHERE sa.sale_date BETWEEN ? AND ? "
                + "GROUP BY p.product_id, p.name "
                + "ORDER BY SUM(si.quantity) DESC, p.name "
                + "LIMIT 5";

        QueryTable data = new QueryTable();
        data.run(sql, chartStart, today);
        return new ReportChart("Best sellers (last 6 months)", data, 0, 1);
    }

    private VBox createLowStockPanel() {
        String sql = "SELECT i.name AS 'Low Stock', w.name AS 'Place', i.quantity AS 'Quantity' "
                + "FROM Ingredient i "
                + "JOIN Warehouse w ON w.warehouse_id = i.warehouse_id "
                + "WHERE i.quantity < i.reorder_level "
                + "UNION ALL "
                + "SELECT p.name, b.name, st.quantity "
                + "FROM stocks st "
                + "JOIN Product p ON p.product_id = st.product_id "
                + "JOIN Branch b ON b.branch_id = st.branch_id "
                + "WHERE st.quantity < st.reorder_level";

        QueryTable table = new QueryTable();
        table.run(sql);
        VBox.setVgrow(table, Priority.ALWAYS);
        return new VBox(table);
    }

    private String getValue(String sql, Object... values) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }

            ResultSet result = statement.executeQuery();
            result.next();
            String value = result.getString(1);
            return value == null ? "0.00" : value;
        } catch (SQLException | IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not load the dashboard: " + e.getMessage());
            alert.setHeaderText(null);
            alert.showAndWait();
            return "0";
        }
    }
}