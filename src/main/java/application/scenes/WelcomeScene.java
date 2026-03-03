package application.scenes;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class WelcomeScene {
    private static final double BASE_WIDTH = 960;
    private static final double BASE_HEIGHT = 540;

    public static Scene create(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #1B263B;");

        Label title = new Label("Welcome Aboard!");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;"); // white text

        Label subtitle = new Label("Enjoy the game!");
        subtitle.setStyle("-fx-font-size: 18px; -fx-text-fill: white;"); // white text

        Button startButton = new Button("Start Game");
        startButton.setStyle(
                "-fx-font-size: 16px; -fx-padding: 10px 20px; -fx-background-color: #ffffff; -fx-text-fill: #1B263B; -fx-font-weight: bold;"
        );
        startButton.setOnAction(e -> {
            System.out.println("Start button clicked!");
            stage.setScene(GameScene.create(stage, stage.getScene().getWidth(), stage.getScene().getHeight()));
        });

        root.getChildren().addAll(title, subtitle, startButton);

        Scene scene = new Scene(root, BASE_WIDTH, BASE_HEIGHT);

        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());

        return scene;
    }
}