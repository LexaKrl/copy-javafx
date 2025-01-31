package com.kirilin.tomatostrike.controller;



import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.entity.Player;
import com.kirilin.tomatostrike.entity.Side;
import com.kirilin.tomatostrike.protocol.Protocol;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import lombok.Setter;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class GameManager {
    private int roundsToWin = 10;
    private int ctRoundsWon = 0;
    private int tRoundsWon = 0;
    private int currentRound = 1;

    private List<Player> counterTerrorists;
    private List<Player> terrorists;
    @Setter
    private List<Player> players;
    private PlayerController playerController;

    private MapController mapController;

    public GameManager(PlayerController playerController, MapController mapController) {
        this.mapController = mapController;
        this.playerController = playerController;
    }

    public void defineSides() {
        this.counterTerrorists = defineCt();
        this.terrorists = defineT();
    }

    public void startNewRound() {
        PauseTransition pause = new PauseTransition(Duration.seconds(3));

        /*mapController.showMessage("Round " + currentRound + " started!");*/
        pause.setOnFinished(event -> {
            if (ctRoundsWon >= roundsToWin || tRoundsWon >= roundsToWin) {
                mapController.getGameClient().send(Protocol.END.getBytes(StandardCharsets.UTF_8));
                endGame();
                return;
            }

            for (Player p : counterTerrorists) {
                playerController.spawn(p);
                p.setAlive(true);
            }

            for (Player p : terrorists) {
                playerController.spawn(p);
                p.setAlive(true);
            }
        });
        pause.play();

        System.out.println("Round " + currentRound + " started!");
    }

    public void checkRoundEnd() {
        boolean allTerroristsDead = terrorists.stream().noneMatch(Player::isAlive);
        boolean allCounterTerroristsDead = counterTerrorists.stream().noneMatch(Player::isAlive);

        if (allTerroristsDead) {
            ctRoundsWon++;

            /*mapController.showMessage("Round " + currentRound + " ended!");*/

            System.out.println("Counter-Terrorists win the round!");
            restartRound();
        } else if (allCounterTerroristsDead) {
            tRoundsWon++;

            /*mapController.showMessage("Terrorists win the round!");*/

            System.out.println("Terrorists win the round!");
            restartRound();
        }
    }

    private void restartRound() {
        mapController.getGameClient().send(Protocol.RESTART_ROUND.getBytes(StandardCharsets.UTF_8));
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(event -> {
            clearMap();
            currentRound++;
            startNewRound();
        });
        pause.play();
    }

    private void endGame() {
        if (ctRoundsWon > tRoundsWon) {

            /*mapController.showMessage("Counter-Terrorists win the match!");*/

            System.out.println("Counter-Terrorists win the match!");
        } else {

            /*mapController.showMessage("Terrorists win the match!");*/

            System.out.println("Terrorists win the match!");
        }
    }

    private List<Player> defineCt() {
        return players.stream().filter(p -> p.getSide().equals(Side.COUNTER_TERRORIST)).collect(Collectors.toList());
    }

    private List<Player> defineT() {
        return players.stream().filter(p -> p.getSide().equals(Side.TERRORIST)).collect(Collectors.toList());
    }

    private void clearMap() {
        mapController.clearMap();
    }
}

