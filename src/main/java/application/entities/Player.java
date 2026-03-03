package application.entities;


import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import java.util.Collections;
import java.util.Set;

public class Player extends Entity {
    public void setDead(boolean dead) {
        this.dead = dead;
    }

    private boolean dead;
    private long lastShotTime = 0;
    private static final long SHOT_COOLDOWN = 1_000_000_000L;
    private final Set<KeyCode> MOVEMENT_KEYS = Set.of(KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);

    public Player(double x, double y, double size, Color color, double speed) {
        super(x, y, size, speed, color);
        updateShape();
    }

    @Override
    protected void updateShape() {
        shape.getPoints().setAll(
                0.0, -size,                 // top point
                -size * 0.7, size * 0.7,    // bottom-left wing
                0.0, size * 0.5,             // middle bottom (indent)
                size * 0.7, size * 0.7       // bottom-right wing
        );

    }

    public void move(Set<KeyCode> activeKeys) {
        if (Collections.disjoint(activeKeys, MOVEMENT_KEYS)) {
            return;
        }
        double radians = Math.toRadians(shape.getRotate() - 90);
        x += Math.cos(radians) * speed;
        y += Math.sin(radians) * speed;
        shape.setTranslateX(x);
        shape.setTranslateY(y);
    }

    public void rotate(Set<KeyCode> activeKeys){
        double dx = 0;
        double dy = 0;

        if (activeKeys.contains(KeyCode.UP))    dy -= 1;
        if (activeKeys.contains(KeyCode.DOWN))  dy += 1;
        if (activeKeys.contains(KeyCode.LEFT))  dx -= 1;
        if (activeKeys.contains(KeyCode.RIGHT)) dx += 1;

        if(dx != 0 || dy != 0 ){
            double radians = Math.atan2(dy, dx);
            double degrees = Math.toDegrees(radians);
            shape.setRotate(degrees + 90);
        }
    }

    public Bullet shoot(Set<KeyCode> activeKeys, long now) {
        if (activeKeys.contains(KeyCode.SPACE) && now - lastShotTime > SHOT_COOLDOWN) {
            lastShotTime = now;
            double angle = Math.toRadians(shape.getRotate() - 90);
            double tipX = x + Math.cos(angle) * size;
            double tipY = y + Math.sin(angle) * size;
            return new Bullet((int) tipX, (int) tipY, 5, 7, Color.YELLOW, angle);
        }
        return null;
    }
}