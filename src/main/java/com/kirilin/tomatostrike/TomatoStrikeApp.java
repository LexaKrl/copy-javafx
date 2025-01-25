package com.kirilin.tomatostrike;

import com.kirilin.tomatostrike.util.SceneLoader;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;


public class TomatoStrikeApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        SceneLoader.loadMainMenu(stage);
    }

    public static void main(String[] args) {
        launch();
    }
}