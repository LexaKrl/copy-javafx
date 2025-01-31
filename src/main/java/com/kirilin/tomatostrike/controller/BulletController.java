package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.entity.Bullet;
import com.kirilin.tomatostrike.entity.Player;
import com.kirilin.tomatostrike.protocol.Protocol;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import lombok.Getter;
import lombok.Setter;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BulletController {

    private Pane mapPane;
    private List<Bullet> bullets;
    private List<Rectangle> walls;
    @Setter
    @Getter
    private List<Player> players;
    private List<Bullet> bulletsToRemove = new ArrayList<>();
    private MapController mapController;

    @Setter
    @Getter
    private PlayerController playerController;

    public BulletController(Pane mapPane, List<Bullet> bullets, List<Rectangle> walls, MapController mapController) {
        this.mapPane = mapPane;
        this.bullets = bullets;
        this.walls = walls;
        this.mapController = mapController;
    }

    public void shoot(Player player) {
        ImageView image = player.getView();

        double centerX = image.getLayoutX() + image.getFitWidth() / 2;
        double centerY = image.getLayoutY() + image.getFitHeight() / 2;

        double angle = Math.toRadians(image.getRotate());

        double bulletStartX = centerX + 20 * Math.cos(angle);
        double bulletStartY = centerY + 20 * Math.sin(angle);

        Bullet bullet = new Bullet(bulletStartX, bulletStartY, image.getRotate(), player.getSide());
        bullets.add(bullet);
        mapPane.getChildren().add(mapPane.getChildren().size() - 1, bullet);
        System.out.println("Shoot!");
    }

    protected void updateBullets() {
        bullets.removeAll(bulletsToRemove);
        bulletsToRemove.clear();
        for (Bullet bullet : bullets) {
            bullet.update();
            for (Rectangle wall : walls) {
                if (bullet.getBoundsInParent().intersects(wall.getBoundsInParent())) {
                    bulletsToRemove.add(bullet);
                    mapPane.getChildren().remove(bullet);
                    break;
                }
            }
            for (Player player : players) {
                if (bullet.getBoundsInParent().intersects(player.getView().getBoundsInParent())) {
                    if (!bullet.getSide().equals(player.getSide())) {
                        bulletsToRemove.add(bullet);
                        player.setHp(player.getHp() - 25);
                        MapController.getNetworkExecutor().submit(() -> {
                            mapController.getGameClient().send(Protocol.HP.formatted(player.getNickname(), player.getHp()).getBytes(StandardCharsets.UTF_8));
                        });
                        /* put protocol */
                        if (player.getHp() <= 0) {
                            playerController.dead(player);
                        }
                        System.out.println("Ouch! My hp are: " + player.getHp());
                        mapPane.getChildren().remove(bullet);
                        break;
                    }
                }
            }
        }
    }
}
