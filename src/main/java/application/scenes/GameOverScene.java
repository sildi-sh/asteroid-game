package application.scenes;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GameOverScene {
    private static final double BASE_WIDTH = 960;
    private static final double BASE_HEIGHT = 540;

    public static Scene create(Stage stage, double width, double height) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #1B263B;");

        Label title = new Label("Game OVER !");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button startButton = new Button("Play Again");
        startButton.setStyle("-fx-font-size: 16px; -fx-padding: 10px 20px; -fx-background-color: #ffffff; -fx-text-fill: #1B263B; -fx-font-weight: bold;");
        startButton.setOnAction(e -> {
            stage.setScene(GameScene.create(stage, stage.getScene().getWidth(), stage.getScene().getHeight()));
        });

        root.getChildren().addAll(title, startButton);

        Scene scene = new Scene(root, width, height);

        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());

        return scene;
    }}
