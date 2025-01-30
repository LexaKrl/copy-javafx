package com.kirilin.tomatostrike.controller.menu;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class WaitingRoomController {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button connectButton;

    @FXML
    private Button disconnectButton;

    @FXML
    void connect(ActionEvent event) {

    }

    @FXML
    void disconnect(ActionEvent event) {

    }

    @FXML
    void initialize() {
        disconnectButton.setDisable(true);
    }

}
