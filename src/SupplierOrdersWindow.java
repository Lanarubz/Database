import java.time.LocalDate;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class SupplierOrdersWindow extends Stage {

    private final Supplier supplier;
    private final DatePicker fromDate = new DatePicker(LocalDate.now().minusMonths(6));
    private final DatePicker toDate = new DatePicker(LocalDate.now());
    private final QueryTable ordersTable = new QueryTable();
    private final QueryTable ingredientsTable = new QueryTable();

    public SupplierOrdersWindow(Supplier supplier) {
        this.supplier = supplier;

        Label title = new Label(supplier.getName());
        title.getStyleClass().add("screen-title");

        Label ordersTitle = new Label("Purchase orders");
        ordersTitle.getStyleClass().add("section-title");

        Label ingredientsTitle = new Label("All ingredients ordered from this supplier");
        ingredientsTitle.getStyleClass().add("section-title");

        VBox root = new VBox(title, ordersTitle, createDateBar(), ordersTable, ingredientsTitle, ingredientsTable);
        root.getStyleClass().add("screen");

        Scene scene = new Scene(root, 760, 620);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        setTitle("Supplier Orders");
        setScene(scene);
        initModality(Modality.APPLICATION_MODAL);

        loadOrders();
        loadIngredients();
    }

    private HBox createDateBar() {
        Button showButton = new Button("Show");
        showButton.getStyleClass().add("main-button");
        showButton.setOnAction(event -> loadOrders());

        HBox bar = new HBox(10, new Label("From"), fromDate, new Label("To"), toDate, showButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void loadOrders() {
        LocalDate from = fromDate.getValue();
        LocalDate to = toDate.getValue();

        if (from == null || to == null || from.isAfter(to)) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Please choose two dates. \"From\" must be before \"To\".");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }

        String sql = "SELECT po.order_id AS 'Order', po.order_date AS 'Date', "
                   + "s.name AS 'Placed By', po.total_amount AS 'Total' "
                   + "FROM Purchase_Order po "
                   + "JOIN Staff s ON s.staff_id = po.staff_id "
                   + "WHERE po.supplier_id = ? AND po.order_date BETWEEN ? AND ? "
                   + "ORDER BY po.order_date";

        ordersTable.run(sql, supplier.getSupplierId(), from, to);
    }

    private void loadIngredients() {
        String sql = "SELECT i.name AS 'Ingredient', i.unit AS 'Unit', "
                   + "SUM(oi.quantity) AS 'Total Ordered', MAX(po.order_date) AS 'Last Order' "
                   + "FROM Purchase_Order po "
                   + "JOIN Order_Item oi ON oi.order_id = po.order_id "
                   + "JOIN Ingredient i ON i.ingredient_id = oi.ingredient_id "
                   + "WHERE po.supplier_id = ? "
                   + "GROUP BY i.ingredient_id, i.name, i.unit "
                   + "ORDER BY i.name";

        ingredientsTable.run(sql, supplier.getSupplierId());
    }
}
