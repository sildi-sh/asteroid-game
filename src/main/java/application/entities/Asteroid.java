package application.entities;

import javafx.scene.paint.Color;

public class Asteroid extends Entity {
    private final int points;
    private double[] pointsRadius;
    private final double rotationSpeed = (Math.random() * 2 - 1) * 0.5;
    private final double direction = Math.random() * 2 * Math.PI;

    // Constructor generates the asteroid shape immediately
    public Asteroid(double x, double y, double radius, double speed, Color color, int points) {
        super(x, y, radius, speed, color);
        this.points = points;
        create();
    }

    public void create() {
        pointsRadius = new double[points];
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            pointsRadius[i] = 0.7 + Math.random() * 0.6;
            double xpoint = Math.cos(angle) * (size * pointsRadius[i]); // ← use saved ratio
            double ypoint = Math.sin(angle) * (size * pointsRadius[i]);
            shape.getPoints().addAll(xpoint, ypoint);
        }
    }

    @Override
    public void updateShape() {
        shape.getPoints().clear();
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            double xpoint = Math.cos(angle) * (size * pointsRadius[i]);
            double ypoint = Math.sin(angle) * (size * pointsRadius[i]);
            shape.getPoints().addAll(xpoint, ypoint);
        }
    }

    @Override
    public void move(){
        shape.setLayoutX(shape.getLayoutX() + Math.cos(direction) * speed);
        shape.setLayoutY(shape.getLayoutY() + Math.sin(direction) * speed);
        shape.setRotate(shape.getRotate() + rotationSpeed);
    }
}