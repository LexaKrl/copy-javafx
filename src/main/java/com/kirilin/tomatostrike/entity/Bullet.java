package com.kirilin.tomatostrike.entity;


import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Bullet extends Circle {

    private double velocityX;
    private double velocityY;
    private static final double SPEED = 50;
    private Side side;

    public Bullet(double startX, double startY, double angle, Side side) {
        super(startX, startY, 3);
        setFill(Color.YELLOW);

        this.side = side;

        velocityX = SPEED * Math.cos(Math.toRadians(angle));
        velocityY = SPEED * Math.sin(Math.toRadians(angle));
    }

    public void update() {
        setCenterX(getCenterX() + velocityX);
        setCenterY(getCenterY() + velocityY);
    }
}
