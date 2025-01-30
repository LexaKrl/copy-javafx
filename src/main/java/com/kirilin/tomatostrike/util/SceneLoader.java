package com.kirilin.tomatostrike.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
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

            Image icon = new Image(Objects.requireNonNull(SceneLoader.class.getResource("/img/menu/tomato-strike-logo.png")).toExternalForm());
            stage.getIcons().add(icon);
            stage.setTitle("Tomato Strike");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadMap(Stage stage, String map) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource(map));
            Scene scene = new Scene(loader.load(), 1280, 720);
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


    public static void loadWaitingRoom(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource(("/com/kirilin/tomatostrike/menu/waiting-room.fxml")));
            Scene scene = new Scene(loader.load(), 1280, 720);
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
