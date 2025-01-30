package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.entity.Bullet;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

import java.util.List;

public class BulletController {

    private Pane mapPane;
    private List<Bullet> bullets;
    private List<Rectangle> walls;


    public BulletController(Pane mapPane, List<Bullet> bullets, List<Rectangle> walls) {
        this.mapPane = mapPane;
        this.bullets = bullets;
        this.walls = walls;
    }

    public void shoot(ImageView player) {
        double centerX = player.getLayoutX() + player.getFitWidth() / 2;
        double centerY = player.getLayoutY() + player.getFitHeight() / 2;

        double angle = Math.toRadians(player.getRotate());

        double bulletStartX = centerX + 20 * Math.cos(angle);
        double bulletStartY = centerY + 20 * Math.sin(angle);

        Bullet bullet = new Bullet(bulletStartX, bulletStartY, player.getRotate());
        bullets.add(bullet);
        mapPane.getChildren().add(bullet);
    }

    protected void updateBullets() {
        for (Bullet bullet : bullets) {
            bullet.update();
            for (Rectangle wall : walls) {
                if (bullet.getBoundsInParent().intersects(wall.getBoundsInParent())) {
                    mapPane.getChildren().remove(bullet);
                    break;
                }
            }
        }
    }
}
