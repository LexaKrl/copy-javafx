package com.kirilin.tomatostrike.controller.map;

import com.kirilin.tomatostrike.controller.BulletController;
import com.kirilin.tomatostrike.controller.GameLoop;
import com.kirilin.tomatostrike.controller.PlayerController;
import com.kirilin.tomatostrike.entity.Bullet;
import com.kirilin.tomatostrike.entity.Player;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MapController {

    private static final double MAP_WIDTH = 4000;  // Width of the map
    private static final double MAP_HEIGHT = 4000;
    private static final int VIEWPORT_WIDTH = 1280;
    private static final int VIEWPORT_HEIGHT = 720;

    @FXML
    private Pane mapPane;

    @FXML
    private ImageView player;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private Rectangle wall;

    List<Rectangle> walls = new ArrayList<>();
    List<Player> enemies = new ArrayList<>();
    List<Bullet> bullets = new ArrayList<>();

    PlayerController playerController;
    BulletController bulletController;
    GameLoop gameLoop;

    @FXML
    void initialize() {
        playerController = new PlayerController(player, walls, mapPane);
        bulletController = new BulletController(mapPane, bullets, walls);
        gameLoop = new GameLoop(this, playerController, bulletController);

        player.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                setupHandling(newScene);
            }
        });

        scrollPane.setPrefSize(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        scrollPane.setPannable(false);

        for (Node node : mapPane.getChildren()) {
            if (node instanceof Rectangle) {
                walls.add((Rectangle) node);
            }
        }

        gameLoop.start();
    }

    private void setupHandling(Scene scene) {
        scene.setOnKeyPressed(this::handleKeyPressed);
        scene.setOnKeyReleased(this::handleKeyReleased);
        mapPane.setOnMouseMoved(this::handleMouseMovement);

        scene.setOnMouseClicked(this::handleOnMouseClicked);
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        playerController.handleKeyPressed(event);
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        playerController.handleKeyReleased(event);
    }

    public void handleMouseMovement(MouseEvent event) {
        playerController.handleMouseMovement(event);
    }

    private void handleOnMouseClicked(MouseEvent mouseEvent) {
        bulletController.shoot(player);
    }

    public void updateViewport() {
        double viewportX = player.getLayoutX() - ((double) VIEWPORT_WIDTH / 2);
        double viewportY = player.getLayoutY() - ((double) VIEWPORT_HEIGHT / 2);

        viewportX = Math.max(0, Math.min(MAP_WIDTH - VIEWPORT_WIDTH, viewportX));
        viewportY = Math.max(0, Math.min(MAP_HEIGHT - VIEWPORT_HEIGHT, viewportY));

        scrollPane.setHvalue(viewportX / (MAP_WIDTH - VIEWPORT_WIDTH));
        scrollPane.setVvalue(viewportY / (MAP_HEIGHT - VIEWPORT_HEIGHT));
    }
}
