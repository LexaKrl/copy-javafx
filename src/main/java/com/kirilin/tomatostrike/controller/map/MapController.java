package com.kirilin.tomatostrike.controller.map;

import com.kirilin.tomatostrike.controller.BulletController;
import com.kirilin.tomatostrike.controller.GameLoop;
import com.kirilin.tomatostrike.controller.GameManager;
import com.kirilin.tomatostrike.controller.PlayerController;
import com.kirilin.tomatostrike.entity.Bullet;
import com.kirilin.tomatostrike.entity.Player;
import com.kirilin.tomatostrike.entity.Side;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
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
    private Pane overlayPane;

    @FXML
    private Label centerLabel;

    @FXML
    private Pane mapPane;

    @FXML
    private Pane ctSpawn;

    @FXML
    private Pane tSpawn;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private Rectangle wall;

    Player mainPlayer;

    List<Rectangle> walls = new ArrayList<>();
    List<Bullet> bullets = new ArrayList<>();
    List<Player> players = new ArrayList<>();

    PlayerController playerController;
    BulletController bulletController;
    GameManager gameManager;
    GameLoop gameLoop;

    @FXML
    void initialize() {
        mainPlayer = new Player(Side.COUNTER_TERRORIST, "Lexa");
        Player ter = new Player(Side.TERRORIST, "ter");

        players.add(mainPlayer);
        players.add(ter);

        playerController = new PlayerController(mainPlayer, walls, mapPane);
        bulletController = new BulletController(mapPane, bullets, walls, players);
        bulletController.setPlayerController(playerController);

        gameLoop = new GameLoop(this, playerController, bulletController);
        gameManager = new GameManager(players, playerController, this);

        playerController.setGameManager(gameManager);

        mapPane.sceneProperty().addListener((observable, oldScene, newScene) -> {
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
        gameManager.startNewRound();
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
        bulletController.shoot(mainPlayer);
    }

    public void updateViewport() {
        ImageView image = mainPlayer.getView();

        double viewportX = image.getLayoutX() - ((double) VIEWPORT_WIDTH / 2);
        double viewportY = image.getLayoutY() - ((double) VIEWPORT_HEIGHT / 2);

        viewportX = Math.max(0, Math.min(MAP_WIDTH - VIEWPORT_WIDTH, viewportX));
        viewportY = Math.max(0, Math.min(MAP_HEIGHT - VIEWPORT_HEIGHT, viewportY));

        scrollPane.setHvalue(viewportX / (MAP_WIDTH - VIEWPORT_WIDTH));
        scrollPane.setVvalue(viewportY / (MAP_HEIGHT - VIEWPORT_HEIGHT));
    }

    public void clearMap() {
        mapPane.getChildren().removeIf(node -> node instanceof ImageView && node.getId() != null && node.getId().endsWith("View"));
    }

    /*public void showMessage(String message) {
        Platform.runLater(() -> {
            Label messageLabel = new Label(message);
            messageLabel.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-text-fill: white; -fx-font-size: 24px; "
                    + "-fx-padding: 10px; -fx-alignment: center;");

            overlayPane.getChildren().add(messageLabel); // Add before calculating size

            // Use Platform.runLater again to make sure layout updates before positioning
            Platform.runLater(() -> {
                messageLabel.setLayoutX((overlayPane.getWidth() - messageLabel.getWidth()) / 2);
                messageLabel.setLayoutY((overlayPane.getHeight() - messageLabel.getHeight()) / 2);
            });

            // Remove label after 3 seconds
            new Timeline(new KeyFrame(Duration.seconds(3), e -> {
                overlayPane.getChildren().remove(messageLabel);
            })).play();
        });
        System.out.println("Showing message");
    }*/
}
