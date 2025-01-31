package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.entity.Player;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class PlayerController {

    private static final int PLAYER_SPEED = 5;
    private static final double COUNTER_TERRORIST_POINT_X = 305;
    private static final double COUNTER_TERRORIST_POINT_Y = 155;
    private static final double TERRORIST_POINT_X = 3414;
    private static final double TERRORIST_POINT_Y = 3713;

    GameManager gameManager;

    @Setter
    private Player player;
    @Setter
    private ImageView image;
    private Pane mapPane;
    private boolean up, down, left, right;
    List<Rectangle> walls;

    public PlayerController(List<Rectangle> walls, Pane mapPane) {
        this.walls = walls;
        this.mapPane = mapPane;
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

    public void spawn(Player player) {
        try {
            double spawnX;
            double spawnY;
            switch (player.getSide()) {
                case COUNTER_TERRORIST -> {
                    spawnX = COUNTER_TERRORIST_POINT_X;
                    spawnY = COUNTER_TERRORIST_POINT_Y;
                    player.getView().setImage(new Image(Objects.requireNonNull(Player.class.getResource("/img/application/CT.png")).toExternalForm()));
                    player.getView().setFitHeight(171);
                    player.getView().setFitWidth(243);
                }
                case TERRORIST -> {
                    spawnX = TERRORIST_POINT_X;
                    spawnY = TERRORIST_POINT_Y;
                    player.getView().setImage(new Image(Objects.requireNonNull(Player.class.getResource("/img/application/T.png")).toExternalForm()));
                    player.getView().setFitHeight(164);
                    player.getView().setFitWidth(243);
                }
                default -> {
                    spawnX = 100;
                    spawnY = 100;
                }
            }
            player.setHp(100);
            player.getView().setId(player.getNickname() + "View");

            ImageView spawnedImage = player.getView();
            mapPane.getChildren().add(spawnedImage);
            spawnedImage.setLayoutX(spawnX);
            spawnedImage.setLayoutY(spawnY);

            System.out.println("Player spawned at: " + spawnX + ", " + spawnY);
            System.out.println("Image in pane? " + mapPane.getChildren().contains(spawnedImage));

        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    public void dead(Player player) {
        if (!player.isAlive()) return;

        player.setAlive(false);
        player.getView().setImage(new Image(Objects.requireNonNull(Player.class.getResource("/img/application/skull.png")).toExternalForm()));
        player.getView().setFitHeight(150);
        player.getView().setFitWidth(150);
        player.getView().setId(player.getNickname() + "DeadView");

        gameManager.checkRoundEnd();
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
}
