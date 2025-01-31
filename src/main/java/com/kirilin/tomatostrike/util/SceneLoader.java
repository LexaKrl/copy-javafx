package com.kirilin.tomatostrike.util;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.controller.menu.WaitingRoomController;
import com.kirilin.tomatostrike.net.GameClient;
import com.kirilin.tomatostrike.net.PlayerInitializer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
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

    public static void loadOnlineGame(Stage stage, String map, PlayerInitializer initializer) throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneLoader.class.getResource(map));
        Parent gameRoot = loader.load();

        MapController mapController = loader.getController();
        mapController.setPlayerInitializer(initializer);

        Scene scene = new Scene(gameRoot);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        mapController.startGame();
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
