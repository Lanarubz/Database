import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PurchaseOrderScreen extends VBox {

    private final QueryTable ordersTable = new QueryTable();
    private final QueryTable itemsTable = new QueryTable();
    private final Label itemsTitle = new Label();

    public PurchaseOrderScreen() {
        getStyleClass().add("screen");

        Label title = new Label("Purchase Orders");
        title.getStyleClass().add("screen-title");

        itemsTitle.getStyleClass().add("section-title");

        VBox.setVgrow(ordersTable, Priority.ALWAYS);
        itemsTable.setPrefHeight(200);

        ordersTable.getSelectionModel().selectedItemProperty().addListener((observable, oldRow, newRow) -> {
            if (newRow != null) {
                loadItems(newRow[0]);
            }
        });

        Button newOrderButton = new Button("New Order");
        newOrderButton.getStyleClass().add("main-button");
        newOrderButton.setOnAction(event -> {
            new NewOrderWindow().showAndWait();
            loadOrders();
        });

        getChildren().addAll(title, newOrderButton, ordersTable, itemsTitle, itemsTable);

        loadOrders();
    }

    private void loadOrders() {
        String sql = "SELECT po.order_id AS 'Order', po.order_date AS 'Date', su.name AS 'Supplier', "
                + "st.name AS 'Placed By', po.total_amount AS 'Total' "
                + "FROM Purchase_Order po "
                + "JOIN Supplier su ON su.supplier_id = po.supplier_id "
                + "JOIN Staff st ON st.staff_id = po.staff_id "
                + "ORDER BY po.order_date DESC, po.order_id DESC";

        ordersTable.run(sql);
        ordersTable.getSelectionModel().selectFirst();
    }

    private void loadItems(Object orderId) {
        itemsTitle.setText("Items of order " + orderId);

        String sql = "SELECT i.name AS 'Ingredient', oi.quantity AS 'Quantity', i.unit AS 'Unit', "
                + "oi.unit_price AS 'Unit Price', ROUND(oi.quantity * oi.unit_price, 2) AS 'Item Total' "
                + "FROM Order_Item oi "
                + "JOIN Ingredient i ON i.ingredient_id = oi.ingredient_id "
                + "WHERE oi.order_id = ? "
                + "ORDER BY oi.order_item_id";

        itemsTable.run(sql, orderId);
    }
}