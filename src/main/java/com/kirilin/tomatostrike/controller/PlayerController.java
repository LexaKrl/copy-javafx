package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.entity.Player;
import com.kirilin.tomatostrike.protocol.Protocol;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class PlayerController {

    private static final double COUNTER_TERRORIST_POINT_X = 305;
    private static final double COUNTER_TERRORIST_POINT_Y = 155;
    private static final double TERRORIST_POINT_X = 3414;
    private static final double TERRORIST_POINT_Y = 3713;

    GameManager gameManager;

    @Setter
    private Player player;
    private Pane mapPane;
    private boolean up, down, left, right;
    List<Rectangle> walls;
    @Getter
    @Setter
    private List<Player> players;
    private MapController mapController;

    public PlayerController(List<Rectangle> walls, Pane mapPane, MapController mapController) {
        this.walls = walls;
        this.mapPane = mapPane;
        this.mapController = mapController;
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

        MapController.getNetworkExecutor().submit(() -> {
            mapController.getGameClient().send(Protocol.DEATH.formatted(player.getNickname()).getBytes(StandardCharsets.UTF_8));
        });
        gameManager.checkRoundEnd();
    }
}
