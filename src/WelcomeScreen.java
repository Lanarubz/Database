import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class WelcomeScreen extends VBox {

    private final Consumer<String> openScreen;

    public WelcomeScreen(Consumer<String> openScreen) {
        this.openScreen = openScreen;
        getChildren().addAll(createBanner(), createContent());
    }

    private StackPane createBanner() {
        ImageView logo = new ImageView(new Image(getClass().getResource("logo.png").toExternalForm()));
        logo.setFitWidth(120);
        logo.setFitHeight(120);

        Label name = new Label("Cookie Container");
        name.getStyleClass().add("home-name");
        Label slogan = new Label("Loaded with happiness :)");
        slogan.getStyleClass().add("home-slogan");

        VBox texts = new VBox(4, name, slogan);
        texts.setAlignment(Pos.CENTER_LEFT);

        HBox panel = new HBox(24, logo, texts);
        panel.getStyleClass().add("home-panel");

        StackPane banner = new StackPane(panel);
        banner.getStyleClass().add("home-banner");
        return banner;
    }

    private VBox createContent() {
        Label greeting = new Label(getGreeting());
        greeting.getStyleClass().add("screen-title");

        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
        Label date = new Label(LocalDate.now().format(format));

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        grid.add(createButton("Dashboard", "See a summary of the shop"), 0, 0);
        grid.add(createButton("New Sale", "Sell cookies to a customer"), 1, 0);
        grid.add(createButton("Purchase Orders", "Order from a supplier"), 2, 0);
        grid.add(createButton("Ingredients", "Check the warehouse stock"), 0, 1);
        grid.add(createButton("Branch Stock", "Check the cookies in a branch"), 1, 1);
        grid.add(createButton("Purchase Reports", "See spending and charts"), 2, 1);

        VBox texts = new VBox(4, greeting, date);
        VBox content = new VBox(texts, grid);
        content.getStyleClass().add("home-content");
        return content;
    }

    private Button createButton(String screenName, String description) {
        Label title = new Label(screenName);
        title.getStyleClass().add("home-button-title");
        Label text = new Label(description);
        text.getStyleClass().add("home-button-text");

        Button button = new Button();
        button.setGraphic(new VBox(6, title, text));
        button.getStyleClass().add("home-button");
        button.setOnAction(event -> openScreen.accept(screenName));
        return button;
    }

    private String getGreeting() {
        int hour = LocalTime.now().getHour();

        if (hour < 12) {
            return "Good morning!";
        } else if (hour < 17) {
            return "Good afternoon!";
        } else {
            return "Good evening!";
        }
    }
}