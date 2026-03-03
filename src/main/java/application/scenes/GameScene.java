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
    private static int asteroidCount = 0;
    private static long lastAsteroidSpawn = 0;
    private static final long ASTEROID_SPAWN_INTERVAL = 5_000_000_000L;
    private static double lastWidth;
    private static double lastHeight;

    public static Scene create(Stage stage, double width, double height) {
        Pane root = new Pane();
        root.setStyle("-fx-background-color: #1B263B;");

        Scene scene = new Scene(root, width, height);
        stage.setScene(scene);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());

        lastWidth = width;
        lastHeight = height;

        scene.setOnKeyPressed(e -> activeKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> activeKeys.remove(e.getCode()));

        stage.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) activeKeys.clear();
        });

        startGame(width, height, root, scene, stage);

        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            double wRatio = newVal.doubleValue() / lastWidth;
            resizeEntities(wRatio, 1.0);
            rescaleSpeed(wRatio, 1.0);
            lastWidth = newVal.doubleValue();
        });

        scene.heightProperty().addListener((obs, oldVal, newVal) -> {
            double hRatio = newVal.doubleValue() / lastHeight;
            resizeEntities(1.0, hRatio);
            rescaleSpeed(1.0, hRatio);
            lastHeight = newVal.doubleValue();
        });

        return scene;
    }

    private static void resizeEntities(double wRatio, double hRatio) {
        double scale = Math.min(wRatio, hRatio);
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            double newX = initialPositions.get(i).getX() * wRatio;
            double newY = initialPositions.get(i).getY() * hRatio;
            double newSize = initialSizes.get(i) * scale;
            e.setPosition(newX, newY);
            e.setSize(newSize);
            initialPositions.set(i, new Point2D(newX, newY));
            initialSizes.set(i, newSize);
        }
    }

    private static void rescaleSpeed(double wRatio, double hRatio) {
        double scale = Math.min(wRatio, hRatio);
        for (int i = 0; i < entities.size(); i++) {
            double newSpeed = initialSpeeds.get(i) * scale;
            entities.get(i).setSpeed(newSpeed);
            initialSpeeds.set(i, newSpeed);
        }
    }

    private static void removeEntity(Entity e, Pane root) {
        int idx = entities.indexOf(e);
        if (idx >= 0) {
            initialPositions.remove(idx);
            initialSpeeds.remove(idx);
            initialSizes.remove(idx);
            entities.remove(idx);
        }
        root.getChildren().remove(e.getShape());
        if (e instanceof Bullet) bullets.remove(e);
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
                    initEntity(bullet, root);
                }

                if (asteroidCount < 5) {
                    spawnAsteroids(1, scene.getWidth(), scene.getHeight(), root);
                } else if (now - lastAsteroidSpawn > ASTEROID_SPAWN_INTERVAL) {
                    spawnAsteroids(1, scene.getWidth(), scene.getHeight(), root);
                    lastAsteroidSpawn = now;
                }

                Iterator<Entity> iterator = entities.iterator();
                while (iterator.hasNext()) {
                    Entity e = iterator.next();
                    e.move();
                    e.wrapAround(scene.getWidth(), scene.getHeight());

                    if (e instanceof Bullet && ((Bullet) e).isExpired()) {
                        int idx = entities.indexOf(e);
                        if (idx >= 0) {
                            initialPositions.remove(idx);
                            initialSpeeds.remove(idx);
                            initialSizes.remove(idx);
                        }
                        root.getChildren().remove(e.getShape());
                        bullets.remove((Bullet) e);
                        iterator.remove();
                    }
                }

                handleCollisions(player, stage, scene, root, this);
            }
        }.start();
    }

    private static void handleCollisions(Player player, Stage stage, Scene scene, Pane root, AnimationTimer timer) {
        List<Entity> toRemove = new ArrayList<>();

        for (Entity e : entities) {
            if (e instanceof Asteroid) {
                if (checkCollision(player, e)) {
                    endGame(player, stage, scene);
                    timer.stop();
                    return;
                }

                for (Bullet b : bullets) {
                    if (checkCollision(b, e)) {
                        toRemove.add(e);
                        toRemove.add(b);
                        asteroidCount--;
                        break;
                    }
                }
            }
        }

        for (Entity e : toRemove) {
            removeEntity(e, root);
        }
    }

    private static void startGame(double width, double height, Pane root, Scene scene, Stage stage) {
        Player player = spawnPlayer(width, height, root);
        spawnAsteroids(5, width, height, root);
        startGameAnimation(player, scene, stage, root);
    }

    private static void endGame(Player player, Stage stage, Scene scene) {
        player.setDead(true);
        entities.clear();
        bullets.clear();
        initialPositions.clear();
        initialSpeeds.clear();
        initialSizes.clear();
        activeKeys.clear();
        asteroidCount = 0;
        lastAsteroidSpawn = 0;
        stage.setScene(GameOverScene.create(stage, scene.getWidth(), scene.getHeight()));
    }

    private static void initEntity(Entity e, Pane root) {
        root.getChildren().add(e.getShape());
        initialPositions.add(e.getPosition());
        initialSpeeds.add(e.getSpeed());
        initialSizes.add(e.getSize());
        entities.add(e);

        if (e instanceof Bullet) {
            bullets.add((Bullet) e);
        }
    }

    private static Player spawnPlayer(double width, double height, Pane root) {
        Player player = new Player(width / 2, height / 2, 25, Color.WHITE, 10.0);
        initEntity(player, root);
        return player;
    }

    private static void spawnAsteroids(int count, double width, double height, Pane root) {
        for (int i = 0; i < count; i++) {
            double x, y;
            if (Math.random() < 0.5) {
                x = Math.random() < 0.5 ? -20 : width + 20;
                y = Math.random() * height;
            } else {
                x = Math.random() * width;
                y = Math.random() < 0.5 ? -20 : height + 20;
            }
            double radius = 30 + Math.random() * 40;
            int points = 4 + (int)(Math.random() * 4);
            initEntity(new Asteroid(x, y, radius, 2.0, Color.GRAY, points), root);
        }
        asteroidCount += count;
    }
}