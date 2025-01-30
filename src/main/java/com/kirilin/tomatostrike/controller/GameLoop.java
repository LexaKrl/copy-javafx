package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.controller.map.MapController;
import javafx.animation.AnimationTimer;

public class GameLoop extends AnimationTimer {

    PlayerController playerController;
    BulletController bulletController;
    MapController mapController;

    public GameLoop(MapController mapController, PlayerController playerController, BulletController bulletController) {
        this.playerController = playerController;
        this.bulletController = bulletController;
        this.mapController = mapController;
    }

    @Override
    public void handle(long l) {
        playerController.movePlayer();
        bulletController.updateBullets();
        mapController.updateViewport();
    }
}
