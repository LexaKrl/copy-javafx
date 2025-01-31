package com.kirilin.tomatostrike.controller.menu;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.entity.Side;
import com.kirilin.tomatostrike.net.*;
import com.kirilin.tomatostrike.protocol.Protocol;
import com.kirilin.tomatostrike.util.SceneLoader;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lombok.Getter;

public class WaitingRoomController implements GameClientListener {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button ctBtn, tBtn, connectButton, disconnectButton, readyBtn, unreadyBtn, createRoomBtn, startGameBtn;

    @FXML
    @Getter
    private TextArea roomConsole, connectConsole;

    @FXML
    private TextField nicknameField;

    @FXML
    private Tab connectTab, roomTab;

    @Getter
    private GameClient gameClient;
    @Getter
    private List<PlayerInfo> players = new ArrayList<>();

    private PlayerInfo currentPlayer;

    @FXML
    void startGame(ActionEvent event) {
        gameClient.send(Protocol.START.getBytes(StandardCharsets.UTF_8));
        gameStarter();
    }

    public void gameStarter() {
        if (!checkAllReady()) return;
        try {
            FXMLLoader loader = new FXMLLoader(WaitingRoomController.class.getResource("/com/kirilin/tomatostrike/map/main-map.fxml"));
            Parent gameRoot = loader.load();

            MapController mapController = loader.getController();

            mapController.setGameClient(gameClient);
            mapController.setPlayerInitializer(new PlayerInitializer(currentPlayer, players, gameClient));

            Stage stage = (Stage) roomConsole.getScene().getWindow();
            Scene gameScene = new Scene(gameRoot);
            stage.setScene(gameScene);
            stage.show();

            mapController.startGame();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean checkAllReady() {
        return players.stream().allMatch(PlayerInfo::isReady);
    }

    @FXML
    void connect(ActionEvent event) {
        String nickname = nicknameField.getText().trim();

        if (nickname.isEmpty()) {
            printToConsole(connectConsole, "Please enter a nickname before connecting.");
            return;
        }

        currentPlayer.setName(nickname);
        players.add(currentPlayer);

        connectButton.setDisable(true);
        disconnectButton.setDisable(false);
        roomTab.setDisable(false);

        gameClient = new GameClient(this);
        gameClient.start();

        gameClient.send(Protocol.CONNECT.formatted(currentPlayer.getName()).getBytes(StandardCharsets.UTF_8));
        gameClient.send(Protocol.SERVER_CHECK_PLAYERS.getBytes(StandardCharsets.UTF_8));
        printToConsole(connectConsole, "Connected to server");
    }

    @FXML
    void disconnect(ActionEvent event) {
        disconnectButton.setDisable(true);
        connectButton.setDisable(false);
        roomTab.setDisable(true);

        gameClient.send(Protocol.DISCONNECT.formatted(currentPlayer.getName()).getBytes(StandardCharsets.UTF_8));
        printToConsole(connectConsole, "Disconnected from server");

        players.clear();
        gameClient.stopClient();
        gameClient = null;
    }

    @FXML
    void getReady(ActionEvent event) {
        readyBtn.setDisable(true);
        unreadyBtn.setDisable(false);
        ctBtn.setDisable(true);
        tBtn.setDisable(true);

        currentPlayer.setReady(true);
        gameClient.send(Protocol.READY.formatted(currentPlayer.getName()).getBytes(StandardCharsets.UTF_8));
        printToConsole(roomConsole, currentPlayer.getName() + " is ready");
    }

    @FXML
    void createRoom(ActionEvent event) {
        gameClient.send(Protocol.CREATE_ROOM.getBytes(StandardCharsets.UTF_8));
        printToConsole(connectConsole, "Room created");
    }

    @FXML
    void getUnready(ActionEvent event) {
        unreadyBtn.setDisable(true);
        readyBtn.setDisable(false);
        ctBtn.setDisable(false);
        tBtn.setDisable(false);

        currentPlayer.setReady(false);
        gameClient.send(Protocol.UNREADY.formatted(currentPlayer.getName()).getBytes(StandardCharsets.UTF_8));
        printToConsole(roomConsole, currentPlayer.getName() + " is not ready");
    }

    @FXML
    void chooseCt(ActionEvent event) {
        currentPlayer.setSide(Side.COUNTER_TERRORIST);
        gameClient.send(Protocol.CHOOSE_SIDE.formatted(currentPlayer.getName(), currentPlayer.getSide()).getBytes(StandardCharsets.UTF_8));
        printToConsole(roomConsole, currentPlayer.getName() + " join " + Side.COUNTER_TERRORIST);
    }

    @FXML
    void chooseT(ActionEvent event) {
        currentPlayer.setSide(Side.TERRORIST);
        gameClient.send(Protocol.CHOOSE_SIDE.formatted(currentPlayer.getName(), currentPlayer.getSide()).getBytes(StandardCharsets.UTF_8));
        printToConsole(roomConsole, currentPlayer.getName() + " join " + Side.TERRORIST);
    }

    @FXML
    void initialize() {
        disconnectButton.setDisable(true);
        unreadyBtn.setDisable(true);
        connectConsole.setEditable(false);
        roomConsole.setEditable(false);
        roomTab.setDisable(true);

        currentPlayer = new PlayerInfo("");
    }

    public void printToConsole(TextArea console, String message) {
        console.appendText(message + "\n");
        System.out.println((long) players.size());
    }

    @Override
    public void onMessageReceived(String message) {
        MessageHandler.handleMenuMessage(this, message);
    }
}
