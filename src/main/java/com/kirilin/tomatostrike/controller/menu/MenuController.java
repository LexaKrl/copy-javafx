package com.kirilin.tomatostrike.controller.menu;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import com.kirilin.tomatostrike.util.SceneLoader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;


public class MenuController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private ImageView background;

    @FXML
    private Button waitingRoomBtn;

    @FXML
    private Button nothingBtn;

    @FXML
    private Button settingBtn;

    @FXML
    void switchWaitingRoom(ActionEvent event) {
        SceneLoader.loadWaitingRoom((Stage)((Node) event.getSource()).getScene().getWindow());
    }

    @FXML
    void openSettings(ActionEvent event) throws IOException {
        SceneLoader.loadSettings((Stage)((Node) event.getSource()).getScene().getWindow());
    }

    @FXML
    void soloGameStart(ActionEvent event) throws IOException {
        SceneLoader.loadMap((Stage)((Node) event.getSource()).getScene().getWindow(), "/com/kirilin/tomatostrike/map/main-map.fxml");
    }

    @FXML
    void initialize() {

    }

}
