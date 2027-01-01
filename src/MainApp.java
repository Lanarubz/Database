import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final BorderPane root = new BorderPane();
    private Button activeButton;

    @Override
    public void start(Stage stage) {
        root.setLeft(createMenu());
        openScreen("Home");

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

        stage.setTitle("Cookie Container");
        stage.setScene(scene);
        stage.show();
    }

    // Builds the menu on the left side
    private VBox createMenu() {
        VBox menu = new VBox();
        menu.getStyleClass().add("side-menu");

        menu.getChildren().add(createLogo());
        addMenuButton(menu, "Home", () -> showScreen(new WelcomeScreen(this::openScreen)));
        addMenuButton(menu, "Dashboard", () -> showScreen(new DashboardScreen()));

        // Student A screens
        addMenuHeading(menu, "STAFF & PURCHASING");
        addMenuButton(menu, "Branches", () -> showScreen(new BranchScreen()));
        addMenuButton(menu, "Staff", () -> showScreen(new StaffScreen()));
        addMenuButton(menu, "Suppliers", () -> showScreen(new SupplierScreen()));
        addMenuButton(menu, "Ingredients", () -> showScreen(new IngredientScreen()));
        addMenuButton(menu, "Purchase Orders", () -> showScreen(new PurchaseOrderScreen()));
        addMenuButton(menu, "Purchase Reports", () -> showScreen(new PurchaseReportScreen()));

        // Student B screens
        addMenuHeading(menu, "PRODUCTION & SALES");
        addMenuButton(menu, "Products", () -> showScreen(new ProductScreen()));
        addMenuButton(menu, "Production", () -> showScreen(new ProductionScreen()));
        addMenuButton(menu, "Branch Stock", () -> showScreen(new StockScreen()));
        addMenuButton(menu, "Customers", () -> showScreen(new CustomerScreen()));
        addMenuButton(menu, "New Sale", () -> showScreen(new SaleScreen()));
        addMenuButton(menu, "Sales Reports", () -> showScreen(new ReportScreen()));

        return menu;
    }

    // The red striped area with the logo at the top of the menu
    private VBox createLogo() {
        Image image = new Image(getClass().getResource("logo.png").toExternalForm());
        ImageView logo = new ImageView(image);
        logo.setFitWidth(96);
        logo.setFitHeight(96);

        // A cream circle behind the logo, so it stands out from the stripes
        StackPane circle = new StackPane(logo);
        circle.getStyleClass().add("logo-circle");

        VBox logoBox = new VBox(circle);
        logoBox.getStyleClass().add("logo-box");
        return logoBox;
    }

    private void addMenuHeading(VBox menu, String text) {
        Label heading = new Label(text);
        heading.getStyleClass().add("side-heading");
        menu.getChildren().add(heading);
    }

    // Adds one button. "action" is what happens when it is clicked
    private void addMenuButton(VBox menu, String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("side-button");
        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(event -> {
            if (activeButton != null) {
                activeButton.getStyleClass().remove("active");
            }
            button.getStyleClass().add("active");
            activeButton = button;
            action.run();
        });

        menu.getChildren().add(button);
    }

    // Puts a screen in the middle of the window
    private void showScreen(Node screen) {
        root.setCenter(screen);
    }

    // Opens a screen by clicking its menu button from the code
    private void openScreen(String name) {
        VBox menu = (VBox) root.getLeft();

        for (Node node : menu.getChildren()) {
            if (node instanceof Button button && button.getText().equals(name)) {
                button.fire();
            }
        }
    }

    // Used until the real screen is ready
    private void showComingSoon(String screenName) {
        showMessage(screenName, "This screen is not ready yet.");
    }

    private void showMessage(String titleText, String messageText) {
        Label title = new Label(titleText);
        title.getStyleClass().add("screen-title");
        Label message = new Label(messageText);

        VBox box = new VBox(10, title, message);
        box.setAlignment(Pos.CENTER);
        showScreen(box);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
