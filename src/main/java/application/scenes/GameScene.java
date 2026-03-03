package application.scenes;

import application.entities.Asteroid;
import application.entities.Bullet;
import application.entities.Entity;
import application.entities.Player;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;

import java.util.*;

public class GameScene {
    private static final Set<KeyCode> activeKeys = new HashSet<>();
    private static final List<Entity> entities = new ArrayList<>();
    private static final List<Point2D> initialPositions = new ArrayList<>();
    private static final List<Double> initialSpeeds = new ArrayList<>();
    private static final List<Double> initialSizes = new ArrayList<>();
    private static final List<Bullet> bullets = new ArrayList<>();


    public static Scene create(Stage stage, double width, double height) {
        Pane root = new Pane();
        root.setStyle("-fx-background-color: #1B263B;");

        Scene scene = new Scene(root, width, height);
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

        //Start game
        startGame(width, height, root, scene, stage);

        // Event Listeners for resizing
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            double wRatio = newVal.doubleValue() / initialWidth;
            double hRatio = scene.getHeight() / initialHeight;

            resizeEntities(wRatio, hRatio);
            rescaleSpeed(wRatio, hRatio);
        });

        scene.heightProperty().addListener((obs, oldVal, newVal) -> {
            double wRatio = scene.getWidth() / initialWidth; // ← fix
            double hRatio = newVal.doubleValue() / initialHeight;

            resizeEntities( wRatio,hRatio);
            rescaleSpeed(wRatio, hRatio);
        });

        return scene;
    }

    private static void resizeEntities(double wRatio, double hRatio) {
        double scale = Math.min(wRatio, hRatio);
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            javafx.geometry.Point2D initPos = initialPositions.get(i);
            e.setPosition(initPos.getX() * wRatio, initPos.getY() * hRatio);
            e.setSize(initialSizes.get(i) * scale);
        }
    }

    private static void rescaleSpeed(double wRatio, double hRatio) {
        double scale = Math.min(wRatio, hRatio);
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).setSpeed(initialSpeeds.get(i) * scale);
        }
    }

    private static boolean checkCollision(Entity a, Entity b) {
        Shape intersection = Shape.intersect(a.getShape(), b.getShape());
        return intersection.getBoundsInLocal().getWidth() > 0;
    }

    private static void startGameAnimation(Player player, Scene scene, Stage stage, Pane root) {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                player.move(activeKeys);
                player.rotate(activeKeys);
                Bullet bullet = player.shoot(activeKeys, now);

                if (bullet != null) {
                    initEntity(bullet, root, entities, initialPositions, initialSpeeds, initialSizes);
                }

                List<Entity> toRemove = new ArrayList<>();

                Iterator<Entity> iterator = entities.iterator();
                while (iterator.hasNext()) {
                    Entity e = iterator.next();
                    e.move();
                    e.wrapAround(scene.getWidth(), scene.getHeight());

                    if (e instanceof Bullet && ((Bullet) e).isExpired()) {
                        root.getChildren().remove(e.getShape());
                        bullets.remove(e);
                        iterator.remove();
                        continue;
                    }

                    if (e instanceof Asteroid) {
                        if (checkCollision(player, e)) {
                            endGame(player, stage, scene);
                            this.stop();
                            return;
                        }

                        for (Bullet b : bullets) {
                            if (checkCollision(b, e)) {
                                root.getChildren().remove(e.getShape());
                                root.getChildren().remove(b.getShape());
                                toRemove.add(e);
                                toRemove.add(b);
                                break;
                            }
                        }
                    }
                }

                for (Entity e : toRemove) {
                    entities.remove(e);
                    bullets.remove(e);
                }
            }
        }.start();
    }
    private static void startGame(double width, double height, Pane root, Scene scene, Stage stage) {
        Player player = spawnPlayer(width, height, root, entities, initialPositions, initialSpeeds, initialSizes);
        spawnAsteroids(5, width, height, root, entities, initialPositions, initialSpeeds, initialSizes);
        startGameAnimation(player, scene, stage, root);
    }

    private static void endGame(Player player, Stage stage, Scene scene) {
        player.setDead(true);
        entities.clear();
        bullets.clear();
        activeKeys.clear();
        stage.setScene(GameOverScene.create(stage, scene.getWidth(), scene.getHeight()));
    }

    private static void initEntity(Entity e, Pane root, List<Entity> entities, List<javafx.geometry.Point2D> initialPositions, List<Double> initialSpeeds, List<Double> initialSizes) {
        root.getChildren().add(e.getShape());
        initialPositions.add(e.getPosition());
        initialSpeeds.add(e.getSpeed());
        initialSizes.add(e.getSize());
        entities.add(e);

        if (e instanceof Bullet) {
            bullets.add((Bullet) e);
        }
    }

    private static Player spawnPlayer(double width, double height, Pane root, List<Entity> entities, List<javafx.geometry.Point2D> initialPositions, List<Double> initialSpeeds, List<Double> initialSizes) {
        Player player = new Player(width / 2, height / 2, 25, Color.WHITE, 10.0);
        initEntity(player, root, entities, initialPositions, initialSpeeds, initialSizes);
        return player;
    }

    private static void spawnAsteroids(int count, double width, double height, Pane root, List<Entity> entities, List<javafx.geometry.Point2D> initialPositions, List<Double> initialSpeeds, List<Double> initialSizes) {
        for (int i = 0; i < count; i++) {
            double x = Math.random() * width;
            double y = Math.random() * height;
            double radius = 30 + Math.random() * 40;
            int points = 4 + (int)(Math.random() * 4);
            initEntity(new Asteroid(x, y, radius, 2.0, Color.GRAY, points), root, entities, initialPositions, initialSpeeds, initialSizes);
        }
    }
}