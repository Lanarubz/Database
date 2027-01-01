import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Runs the Student B queries: 4, 7, 12, 14, 15, 16, 17, 18, 19 and 20
public class ReportScreen extends VBox {

    private final ComboBox<Report> reportBox = new ComboBox<>();
    private final ComboBox<Option> branchBox = new ComboBox<>();
    private final DatePicker fromPicker = new DatePicker(LocalDate.now().minusMonths(6));
    private final DatePicker toPicker = new DatePicker(LocalDate.now());

    // Every row is a list of texts, because each report has different columns
    private final TableView<List<String>> table = new TableView<>();
    private final VBox chartBox = new VBox();

    public ReportScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Sales Reports");
        title.getStyleClass().add("screen-title");

        table.setPlaceholder(new Label("No results."));
        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().addAll(title, createFilters(), table, chartBox);

        branchBox.getItems().addAll(ScreenHelper.loadOptions(
                "SELECT branch_id, name FROM Branch ORDER BY branch_id"));
        branchBox.getSelectionModel().selectFirst();

        addReports();
        reportBox.setOnAction(event -> showReport());
        reportBox.getSelectionModel().selectFirst();
        showReport();
    }

    private HBox createFilters() {
        HBox filters = new HBox(12,
                ScreenHelper.createField("Report", reportBox, 265),
                ScreenHelper.createField("Branch", branchBox, 170),
                ScreenHelper.createField("From", fromPicker, 120),
                ScreenHelper.createField("To", toPicker, 120),
                ScreenHelper.createButton("Show", "main-button", this::showReport));
        filters.setAlignment(Pos.BOTTOM_LEFT);
        return filters;
    }

    // The last three values mean: needs a branch, needs dates, has a chart
    private void addReports() {
        // Query 4
        reportBox.getItems().add(new Report("Cookies in a branch", """
                SELECT p.name AS product, c.name AS category, st.quantity
                FROM stocks st
                JOIN Product p  ON p.product_id = st.product_id
                JOIN Category c ON c.category_id = p.category_id
                WHERE st.branch_id = ?
                ORDER BY c.name, p.name
                """,
                new String[]{"Product", "Category", "Quantity"}, true, false, false));

        // Query 7
        reportBox.getItems().add(new Report("Products in each category at a branch", """
                SELECT c.name AS category, COUNT(*) AS number_of_products
                FROM stocks st
                JOIN Product p  ON p.product_id = st.product_id
                JOIN Category c ON c.category_id = p.category_id
                WHERE st.branch_id = ?
                GROUP BY c.category_id, c.name
                ORDER BY number_of_products DESC, c.name
                """,
                new String[]{"Category", "Products"}, true, false, false));

        // Query 12
        reportBox.getItems().add(new Report("Production batches in a period", """
                SELECT pb.batch_id, pb.batch_date, d.name AS dough_type,
                       pb.quantity_produced, d.unit, s.name AS staff_member
                FROM Production_Batch pb
                JOIN Dough_Type d ON d.dough_type_id = pb.dough_type_id
                JOIN Staff s      ON s.staff_id = pb.staff_id
                WHERE pb.batch_date BETWEEN ? AND ?
                ORDER BY pb.batch_date
                """,
                new String[]{"Batch", "Date", "Dough", "Quantity", "Unit", "Staff"}, false, true, false));

        // Query 14
        reportBox.getItems().add(new Report("Sales of each staff member", """
                SELECT s.staff_id, s.name,
                       CASE
                         WHEN SUM(sa.total_amount) IS NOT NULL THEN SUM(sa.total_amount)
                         ELSE 0
                       END AS total_sales
                FROM Staff s
                LEFT OUTER JOIN Sale sa ON sa.staff_id = s.staff_id
                                       AND sa.sale_date BETWEEN ? AND ?
                GROUP BY s.staff_id, s.name
                ORDER BY total_sales DESC, s.name
                """,
                new String[]{"ID", "Staff", "Total sales"}, false, true, false));

        // Query 15
        reportBox.getItems().add(new Report("Average sale in each branch", """
                SELECT b.name AS branch, AVG(sa.total_amount) AS average_sale
                FROM Sale sa
                JOIN Branch b ON b.branch_id = sa.branch_id
                WHERE sa.sale_date BETWEEN ? AND ?
                GROUP BY b.branch_id, b.name
                """,
                new String[]{"Branch", "Average sale"}, false, true, false));

        // Query 16
        reportBox.getItems().add(new Report("Total sales in each branch", """
                SELECT b.name AS branch, SUM(sa.total_amount) AS total_sales
                FROM Sale sa
                JOIN Branch b ON b.branch_id = sa.branch_id
                WHERE sa.sale_date BETWEEN ? AND ?
                GROUP BY b.branch_id, b.name
                ORDER BY total_sales DESC
                """,
                new String[]{"Branch", "Total sales"}, false, true, true));

        // Query 17
        reportBox.getItems().add(new Report("Products sold in each category", """
                SELECT c.name AS category, SUM(si.quantity) AS products_sold
                FROM Sale sa
                JOIN Sale_Item si ON si.sale_id = sa.sale_id
                JOIN Product p    ON p.product_id = si.product_id
                JOIN Category c   ON c.category_id = p.category_id
                WHERE sa.sale_date BETWEEN ? AND ?
                GROUP BY c.category_id, c.name
                ORDER BY products_sold DESC
                """,
                new String[]{"Category", "Products sold"}, false, true, true));

        // Query 18
        reportBox.getItems().add(new Report("Top 5 products in each branch", """
                WITH product_sales AS
                     (SELECT sa.branch_id, si.product_id, SUM(si.quantity) AS quantity_sold
                      FROM Sale sa
                      JOIN Sale_Item si ON si.sale_id = sa.sale_id
                      GROUP BY sa.branch_id, si.product_id)
                SELECT b.name AS branch, p.name AS product, ps.quantity_sold
                FROM product_sales ps
                JOIN Branch b  ON b.branch_id = ps.branch_id
                JOIN Product p ON p.product_id = ps.product_id
                WHERE (SELECT COUNT(*)
                       FROM product_sales other
                       WHERE other.branch_id = ps.branch_id
                         AND other.quantity_sold > ps.quantity_sold) < 5
                ORDER BY b.branch_id, ps.quantity_sold DESC, p.name
                """,
                new String[]{"Branch", "Product", "Quantity sold"}, false, false, true));

        // Query 19
        reportBox.getItems().add(new Report("Staff above the average sales", """
                WITH staff_total AS
                     (SELECT s.staff_id,
                             CASE
                               WHEN SUM(sa.total_amount) IS NOT NULL THEN SUM(sa.total_amount)
                               ELSE 0
                             END AS total
                      FROM Staff s
                      LEFT OUTER JOIN Sale sa ON sa.staff_id = s.staff_id
                      GROUP BY s.staff_id)
                SELECT s.staff_id, s.name, SUM(sa.total_amount) AS total_sales
                FROM Staff s
                JOIN Sale sa ON sa.staff_id = s.staff_id
                GROUP BY s.staff_id, s.name
                HAVING SUM(sa.total_amount) > (SELECT AVG(total) FROM staff_total)
                ORDER BY total_sales DESC
                """,
                new String[]{"ID", "Staff", "Total sales"}, false, false, false));

        // Query 20
        reportBox.getItems().add(new Report("Products never sold in a branch", """
                SELECT p.product_id, p.name AS product
                FROM Product p
                WHERE NOT EXISTS (SELECT *
                                  FROM Sale sa
                                  JOIN Sale_Item si ON si.sale_id = sa.sale_id
                                  WHERE si.product_id = p.product_id
                                    AND sa.branch_id = ?)
                ORDER BY p.name
                """,
                new String[]{"ID", "Product"}, true, false, false));
    }

    private void showReport() {
        Report report = reportBox.getValue();

        // Only the filters that this report uses are open
        branchBox.setDisable(!report.needsBranch());
        fromPicker.setDisable(!report.needsDates());
        toPicker.setDisable(!report.needsDates());

        if (report.needsBranch() && branchBox.getValue() == null) {
            ScreenHelper.showError("Choose a branch.");
            return;
        }
        if (report.needsDates() && (fromPicker.getValue() == null || toPicker.getValue() == null)) {
            ScreenHelper.showError("Choose the two dates.");
            return;
        }

        createColumns(report);
        table.getItems().setAll(runReport(report));
        showChart(report);
    }

    private void createColumns(Report report) {
        table.getColumns().clear();
        String[] names = report.getColumns();
        for (int i = 0; i < names.length; i++) {
            int index = i;
            TableColumn<List<String>, String> column = new TableColumn<>(names[i]);
            column.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().get(index)));
            column.setPrefWidth(800.0 / names.length);
            column.setSortable(false);
            table.getColumns().add(column);
        }
    }

    private List<List<String>> runReport(Report report) {
        List<List<String>> rows = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(report.getSql())) {

            if (report.needsBranch()) {
                statement.setInt(1, branchBox.getValue().getId());
            }
            if (report.needsDates()) {
                statement.setDate(1, Date.valueOf(fromPicker.getValue()));
                statement.setDate(2, Date.valueOf(toPicker.getValue()));
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    List<String> row = new ArrayList<>();
                    for (int i = 1; i <= report.getColumns().length; i++) {
                        row.add(formatValue(report.getColumns()[i - 1], result, i));
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException | IOException e) {
            ScreenHelper.showError("Could not run the report: " + e.getMessage());
        }
        return rows;
    }

    // Money is shown with 2 decimal places
    private String formatValue(String column, ResultSet result, int index) throws SQLException {
        if (column.equals("Total sales") || column.equals("Average sale")) {
            return String.format(Locale.US, "%.2f", result.getBigDecimal(index));
        }
        return result.getString(index);
    }

    private void showChart(Report report) {
        chartBox.getChildren().clear();
        if (!report.hasChart() || table.getItems().isEmpty()) {
            return;
        }
        Node chart;
        if (report.getColumns()[0].equals("Category")) {
            chart = createPieChart();
        } else {
            chart = createBarChart(report);
        }
        chartBox.getChildren().add(chart);
    }

    // Each slice is one category
    private PieChart createPieChart() {
        PieChart chart = new PieChart();
        for (List<String> row : table.getItems()) {
            chart.getData().add(new PieChart.Data(
                    row.get(0) + " (" + row.get(1) + ")", Double.parseDouble(row.get(1))));
        }
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(310);
        return chart;
    }

    // With 2 columns there is one bar for each row.
    // With 3 columns the first column (branch) gives the color of the bars.
    private BarChart<String, Number> createBarChart(Report report) {
        int last = report.getColumns().length - 1;
        CategoryAxis nameAxis = new CategoryAxis();
        if (last == 2) {
            // Many long names, so they are turned to fit
            nameAxis.setTickLabelRotation(20);
        }
        NumberAxis valueAxis = new NumberAxis();
        valueAxis.setLabel(report.getColumns()[last]);
        BarChart<String, Number> chart = new BarChart<>(nameAxis, valueAxis);

        XYChart.Series<String, Number> series = null;
        for (List<String> row : table.getItems()) {
            String seriesName = last == 2 ? row.get(0) : report.getColumns()[last];
            if (series == null || !series.getName().equals(seriesName)) {
                series = new XYChart.Series<>();
                series.setName(seriesName);
                chart.getData().add(series);
            }
            series.getData().add(new XYChart.Data<>(
                    row.get(last - 1), Double.parseDouble(row.get(last))));
        }
        chart.setLegendVisible(last == 2);
        chart.setAnimated(false);
        chart.setPrefHeight(310);
        return chart;
    }
}
