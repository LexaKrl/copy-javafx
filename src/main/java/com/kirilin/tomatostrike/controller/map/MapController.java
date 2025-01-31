package com.kirilin.tomatostrike.controller.map;

import com.kirilin.tomatostrike.controller.*;
import com.kirilin.tomatostrike.entity.Bullet;
import com.kirilin.tomatostrike.entity.Player;
import com.kirilin.tomatostrike.entity.Side;
import com.kirilin.tomatostrike.net.*;
import com.kirilin.tomatostrike.protocol.Protocol;
import javafx.animation.KeyFrame;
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

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Getter
@Setter
public class MapController implements GameClientListener {
    private static final int VIEWPORT_WIDTH = 1280;
    private static final int VIEWPORT_HEIGHT = 720;

    @FXML
    private Pane overlayPane, mapPane, ctSpawn, tSpawn;

    @FXML
    private Label centerLabel;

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
    MainPlayerController mainPlayerController;
    GameManager gameManager;
    PlayerInitializer playerInitializer;

    GameLoop gameLoop;
    GameClient gameClient;
    @Getter
    private static final ExecutorService networkExecutor = Executors.newFixedThreadPool(5);


    @FXML
    void initialize() {
        System.out.println("Initializing Map");
        playerController = new PlayerController(walls, mapPane, this);
        bulletController = new BulletController(mapPane, bullets, walls, this);
        bulletController.setPlayerController(playerController);
        mainPlayerController = new MainPlayerController(mapPane, walls, this);

        gameLoop = new GameLoop(this, mainPlayerController, bulletController, playerController);
        gameManager = new GameManager(playerController, this);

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
        System.out.println("Map initialization successful");
    }

    public void startGame() {
        System.out.println("Starting Game");
        gameClient = playerInitializer.initializeGameClient();
        gameClient.setListener(this);
        initializeGame();

        gameManager.startNewRound();
        System.out.println("Game successfully started");
    }

    private void initializeGame() {
        PlayerInfo mainPlayerInfo = playerInitializer.getMainPlayerInfo();
        players = playerInitializer.initializePlayers();

        mainPlayer = players.stream()
                .filter(p -> p.getNickname().equals(mainPlayerInfo.getName()))
                .findFirst()
                .orElse(null);

        mainPlayerController.setPlayer(mainPlayer);
        mainPlayerController.setImage(mainPlayer.getView());

        playerController.setPlayers(players);
        playerController.setPlayer(mainPlayer);

        mapPane.getScene().getWindow().setOnCloseRequest(event -> {
            stopGame();
        });

        bulletController.setPlayers(players);
        gameManager.setPlayers(players);
        gameManager.defineSides();
    }

    private void setupHandling(Scene scene) {
        scene.setOnKeyPressed(this::handleKeyPressed);
        scene.setOnKeyReleased(this::handleKeyReleased);
        mapPane.setOnMouseMoved(this::handleMouseMovement);


        scene.setOnMouseClicked(event -> {
            System.out.println("Mouse clicked event detected"); // Проверка
            handleOnMouseClicked(event);
        });
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        mainPlayerController.handleKeyPressed(event);
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        mainPlayerController.handleKeyReleased(event);
    }

    public void handleMouseMovement(MouseEvent event) {
        mainPlayerController.handleMouseMovement(event);
    }


    private boolean isShooting = false;

    private void handleOnMouseClicked(MouseEvent mouseEvent) {
        if (isShooting) return;

        isShooting = true;
        MapController.getNetworkExecutor().submit(() -> {
            gameClient.send(Protocol.SHOOT.formatted(mainPlayer.getNickname()).getBytes(StandardCharsets.UTF_8));
        });
        bulletController.shoot(mainPlayer);

        // Через короткое время снимаем блокировку
        new Timeline(new KeyFrame(Duration.millis(100), e -> isShooting = false)).play();
    }

    public void updateViewport() {
        if (mainPlayer == null) return;
        ImageView image = mainPlayer.getView();

        double centerX = image.getLayoutX() + image.getFitWidth() / 2;
        double centerY = image.getLayoutY() + image.getFitHeight() / 2;

        double viewportX = centerX - (VIEWPORT_WIDTH / 2);
        double viewportY = centerY - (VIEWPORT_HEIGHT / 2);

        viewportX = Math.max(0, Math.min(mapPane.getWidth() - VIEWPORT_WIDTH, viewportX));
        viewportY = Math.max(0, Math.min(mapPane.getHeight() - VIEWPORT_HEIGHT, viewportY));

        scrollPane.setHvalue(viewportX / (mapPane.getWidth() - VIEWPORT_WIDTH) * scrollPane.getHmax());
        scrollPane.setVvalue(viewportY / (mapPane.getHeight() - VIEWPORT_HEIGHT) * scrollPane.getVmax());
    }

    public void clearMap() {
        mapPane.getChildren().removeIf(node -> node instanceof ImageView && node.getId() != null && node.getId().endsWith("View"));
    }

    @Override
    public void onMessageReceived(String message) {
        MessageHandler.updateGameMessages(this, message);
    }

    public void stopGame() {
        System.out.println("Closing game...");

        if (gameClient != null) {
            gameClient.stopClient();
        }

        Platform.exit();

        System.exit(0);
    }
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

