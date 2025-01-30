package com.kirilin.tomatostrike.controller;

import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PlayerController {

    private static final int PLAYER_SPEED = 5;

    private ImageView player;
    private Pane mapPane;
    private boolean up, down, left, right;
    List<Rectangle> walls;

    public PlayerController(ImageView player, List<Rectangle> walls, Pane mapPane) {
        this.player = player;
        this.walls = walls;
        this.mapPane = mapPane;
    }

    protected void movePlayer() {
        double newX = player.getLayoutX();
        double newY = player.getLayoutY();

        if (right) { newX += PLAYER_SPEED; }
        if (left) { newX -= PLAYER_SPEED; }
        if (up) { newY -= PLAYER_SPEED; }
        if (down) { newY += PLAYER_SPEED; }

        newX = Math.max(0, Math.min(mapPane.getWidth() - player.getFitWidth(), newX));
        newY = Math.max(0, Math.min(mapPane.getHeight() - player.getFitHeight(), newY));

        Rectangle shape = new Rectangle(newX, newY, player.getFitWidth(), player.getFitHeight());

        if (!checkCollision(shape)) {
            player.setLayoutX(newX);
            player.setLayoutY(newY);
        }
    }

    private boolean checkCollision(Rectangle shape) {
        for (Rectangle wall : walls) {
            if (shape.getBoundsInParent().intersects(wall.getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    public void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case W -> up = true;
            case S -> down = true;
            case A -> left = true;
            case D -> right = true;
        }
    }

    public void handleKeyReleased(KeyEvent event) {
        switch (event.getCode()) {
            case W -> up = false;
            case S -> down = false;
            case A -> left = false;
            case D -> right = false;
        }
    }

    public void handleMouseMovement(MouseEvent event) {
        double mouseX = event.getX();
        double mouseY = event.getY();

        double playerX = player.getLayoutX() + player.getFitWidth() / 2;
        double playerY = player.getLayoutY() + player.getFitHeight() / 2;

        double angle = Math.toDegrees(Math.atan2(mouseY - playerY, mouseX - playerX));

        player.setRotate(angle);
    }
}
