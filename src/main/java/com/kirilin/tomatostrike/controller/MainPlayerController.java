package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.entity.Player;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class MainPlayerController {

    private static final int PLAYER_SPEED = 5;

    private final Pane mapPane;
    @Getter
    @Setter
    private Player player;
    @Getter
    @Setter
    private ImageView image;
    private boolean up, down, left, right;
    private List<Rectangle> walls;
    MapController mapController;


    public MainPlayerController(Pane mapPane, List<Rectangle> walls, MapController mapController) {
        this.mapPane = mapPane;
        this.walls = walls;
        this.mapController = mapController;
    }

    protected void movePlayer() {
        if (player == null || !player.isAlive() || image == null) return;

        double newX = image.getLayoutX();
        double newY = image.getLayoutY();

        if (right) { newX += PLAYER_SPEED; }
        if (left) { newX -= PLAYER_SPEED; }
        if (up) { newY -= PLAYER_SPEED; }
        if (down) { newY += PLAYER_SPEED; }

        newX = Math.max(0, Math.min(mapPane.getWidth() - image.getFitWidth(), newX));
        newY = Math.max(0, Math.min(mapPane.getHeight() - image.getFitHeight(), newY));

        Rectangle shape = new Rectangle(newX, newY, image.getFitWidth(), image.getFitHeight());

        if (!checkCollision(shape)) {
            image.setLayoutX(newX);
            image.setLayoutY(newY);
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

    public void handleMouseMovement(MouseEvent event) {
        if (image == null) return;

        double mouseX = event.getX();
        double mouseY = event.getY();

        double playerX = image.getLayoutX() + image.getFitWidth() / 2;
        double playerY = image.getLayoutY() + image.getFitHeight() / 2;

        double angle = Math.toDegrees(Math.atan2(mouseY - playerY, mouseX - playerX));

        image.setRotate(angle);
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

}
