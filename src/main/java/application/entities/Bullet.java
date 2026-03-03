package application.entities;

import javafx.scene.paint.Color;

public class Bullet extends Entity{
    double direction;
    private final long createdAt = System.currentTimeMillis();

    public Bullet(int x, int y, int size, double speed, Color color, double direction) {
        super(x, y, size, speed, color);
        this.direction = direction;
        updateShape();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - createdAt > 1500; // 1.5 seconds
    }

    @Override
    protected void updateShape() {
        shape.getPoints().clear();
        shape.getPoints().addAll(
                -size, -size,  // top left
                size, -size,  // top right
                size,  size,  // bottom right
                -size,  size   // bottom left
        );
    }

    @Override
    public void move() {
        x += Math.cos(direction) * speed;
        y += Math.sin(direction) * speed;
        shape.setTranslateX(x);
        shape.setTranslateY(y);
    }
}
