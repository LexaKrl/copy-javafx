package com.kirilin.tomatostrike.controller;

import com.kirilin.tomatostrike.controller.map.MapController;
import javafx.animation.AnimationTimer;

public class GameLoop extends AnimationTimer {

    MainPlayerController mainPlayerController;
    BulletController bulletController;
    MapController mapController;

    public GameLoop(MapController mapController, MainPlayerController mainPlayerController, BulletController bulletController) {
        this.mainPlayerController = mainPlayerController;
        this.bulletController = bulletController;
        this.mapController = mapController;
    }

    @Override
    public void handle(long l) {
        mainPlayerController.movePlayer();
        bulletController.updateBullets();
        mapController.updateViewport();
    }
}
