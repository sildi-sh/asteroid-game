package application.scenes;

import application.entities.Asteroid;
import application.entities.Entity;
import application.entities.Player;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import java.util.HashSet;
import java.util.Set;

import java.util.ArrayList;
import java.util.List;

public class GameScene {
    private static final double BASE_WIDTH = 960;
    private static final double BASE_HEIGHT = 540;

    private static Set<KeyCode> activeKeys = new HashSet<>();

    public static Scene create(Stage stage) {
        Pane root = new Pane();
        root.setStyle("-fx-background-color: #1B263B;");

        // Keep all entities in a list
        List<Entity> entities = new ArrayList<>();
        final List<javafx.geometry.Point2D> initialPositions = new ArrayList<>();
        final List<Double> initialSpeeds = new ArrayList<>();
        final List<Double> initialSizes = new ArrayList<>();


        Player player = new Player(300, 250, 25, Color.WHITE, 10.0);
        Asteroid a1 = new Asteroid(200.0, 400.0, 50.0, 2.0, Color.GRAY, 7);
        Asteroid a2 = new Asteroid(300.0, 200.0, 70.0, 2.0, Color.GRAY, 6);
        Asteroid a3 = new Asteroid(400.0, 500.0, 30.0, 2.0, Color.GRAY, 4);

        entities.add(player);
        entities.add(a1);
        entities.add(a2);
        entities.add(a3);

        // Add all shapes to scene in one loop
        for (Entity e : entities) {
            root.getChildren().add(e.getShape());
            initialPositions.add(e.getPosition());
            initialSpeeds.add(e.getSpeed());
            initialSizes.add(e.getSize());
        }

        Scene scene = new Scene(root, BASE_WIDTH, BASE_HEIGHT);
        stage.setScene(scene);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());

        final double initialWidth = scene.getWidth();
        final double initialHeight = scene.getHeight();

        scene.setOnKeyPressed(e -> activeKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> activeKeys.remove(e.getCode()));

        stage.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) activeKeys.clear();
        });

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                player.move(activeKeys);
                player.rotate(activeKeys);

                // update all entities in one loop
                for (Entity e : entities) {
                    e.move();
                    e.wrapAround(scene.getWidth(), scene.getHeight());
                }
            }
        };
        timer.start();

        // Resize all entities in one loop
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            double wRatio = newVal.doubleValue() / initialWidth;
            double hRatio = scene.getHeight() / initialHeight;

            resizeEntities(entities, initialPositions, initialSizes, wRatio, hRatio);
            rescaleSpeed(entities, initialSpeeds, wRatio, hRatio);
        });

        scene.heightProperty().addListener((obs, oldVal, newVal) -> {
            double wRatio = scene.getWidth() / initialWidth; // ← fix
            double hRatio = newVal.doubleValue() / initialHeight;

            resizeEntities(entities, initialPositions, initialSizes, wRatio,hRatio);
            rescaleSpeed(entities, initialSpeeds, wRatio, hRatio);
        });

        return scene;
    }

    private static void resizeEntities(List<Entity> entities, List<javafx.geometry.Point2D> initialPositions, List<Double> initialSizes, double wRatio, double hRatio) {
        double scale = Math.min(wRatio, hRatio);
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            javafx.geometry.Point2D initPos = initialPositions.get(i);
            e.setPosition(initPos.getX() * wRatio, initPos.getY() * hRatio);
            e.setSize(initialSizes.get(i) * scale);
        }
    }

    private static void rescaleSpeed(List<Entity> entities, List<Double> initialSpeeds, double wRatio, double hRatio) {
        double scale = Math.min(wRatio, hRatio);
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).setSpeed(initialSpeeds.get(i) * scale);
        }
    }

}