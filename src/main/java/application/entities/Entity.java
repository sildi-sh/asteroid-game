package application.entities;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public abstract class Entity {
    protected Polygon shape;
    protected double x, y;   // current position
    protected double size;   // size or radius
    protected double speed;

    public Entity(double x, double y, double size, double speed, Color color) {
        this.size = size;
        this.speed = speed;

        Polygon shape = new Polygon();
        shape.setFill(color);

        this.shape = shape;
        setPosition(x, y);
    }


    public double getSize() {
        return size;
    }

    public double getSpeed() {
        return speed;
    }
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public Polygon getShape() {
        return shape;
    }

    public Point2D getPosition() {
        return new Point2D(x, y);
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
        shape.setTranslateX(x);
        shape.setTranslateY(y);
    }

    public void setSize(double newSize) {
        this.size = newSize;
        updateShape();
    }

    public void wrapAround(double screenWidth, double screenHeight) {
        javafx.geometry.Bounds bounds = shape.getBoundsInParent();

        if (bounds.getMinX() > screenWidth) shape.setLayoutX(shape.getLayoutX() - screenWidth - bounds.getWidth());
        if (bounds.getMaxX() < 0) shape.setLayoutX(shape.getLayoutX() + screenWidth + bounds.getWidth());
        if (bounds.getMinY() > screenHeight) shape.setLayoutY(shape.getLayoutY() - screenHeight - bounds.getHeight());
        if (bounds.getMaxY() < 0) shape.setLayoutY(shape.getLayoutY() + screenHeight + bounds.getHeight());
    }

    protected abstract void updateShape();
    public void move(){};
}