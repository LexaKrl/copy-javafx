package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.entity.Player;
import com.kirilin.tomatostrike.protocol.Protocol;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.nio.charset.StandardCharsets;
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

    private long lastSentTime = 0;
    private static final long SEND_INTERVAL = 25;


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

        if (!checkCollision(newX, newY)) {
            image.setLayoutX(newX);
            image.setLayoutY(newY);
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastSentTime >= SEND_INTERVAL) {
                lastSentTime = currentTime;
                sendPlayerPosition();
            }
        }
    }

    private void sendPlayerPosition() {
        if (mapController == null || mapController.getGameClient() == null) return;

        MapController.getNetworkExecutor().submit(() -> {
            mapController.getGameClient().send(Protocol.POSITION
                    .formatted(
                            player.getNickname(),
                            image.getLayoutX(),
                            image.getLayoutY(),
                            image.getRotate()
                    ).getBytes(StandardCharsets.UTF_8));
        });
    }


    private boolean checkCollision(double x, double y) {
        return walls.stream().anyMatch(wall -> wall.getBoundsInParent().intersects(x, y, image.getFitWidth(), image.getFitHeight()));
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
