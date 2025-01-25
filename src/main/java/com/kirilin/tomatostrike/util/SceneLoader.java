package com.kirilin.tomatostrike.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.AllArgsConstructor;

import java.io.IOException;
import java.util.Objects;

@AllArgsConstructor
public class SceneLoader {

    public static void loadMainMenu(Stage stage) throws IOException {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SceneLoader.class.getResource("/com/kirilin/tomatostrike/menu/menu.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1280, 720);
            scene.getStylesheets().add(Objects.requireNonNull(SceneLoader.class.getResource("/css/menu.css")).toExternalForm());
            stage.setTitle("Tomato Strike");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadSoloGame(Stage stage) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource(("/com/kirilin/tomatostrike/map/1v1_dust.fxml")));
            Scene scene = new Scene(loader.load(), 1280, 720);
            stage.setTitle("Tomato Strike");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadSettings(Stage stage) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource(("/com/kirilin/tomatostrike/map/1v1_dust.fxml")));
            Scene scene = new Scene(loader.load(), 1280, 720);
            stage.setTitle("Tomato Strike");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadFindGame(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource(("/com/kirilin/tomatostrike/map/1v1_dust.fxml")));
            Scene scene = new Scene(loader.load(), 1280, 720);
            stage.setTitle("Tomato Strike");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
