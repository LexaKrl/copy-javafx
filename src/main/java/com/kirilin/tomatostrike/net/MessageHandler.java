package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.controller.menu.WaitingRoomController;
import com.kirilin.tomatostrike.entity.Side;
import javafx.scene.image.ImageView;

import java.util.Arrays;
import java.util.List;

public class MessageHandler {

    public static void handleMenuMessage(WaitingRoomController client, String message) {
        String[] answer = message.split(":");
        System.out.println(message);
        switch (answer[0]) {
            case "CONNECT" -> {
                client.getPlayers().add(new PlayerInfo(answer[1]));
                client.printToConsole(client.getConnectConsole(), answer[1] + " connected");
                System.out.println("player connected");
            }

            case "DISCONNECT" -> {
                client.getPlayers().remove(new PlayerInfo(answer[1]));
                client.printToConsole(client.getConnectConsole(), answer[1] + " disconnected");
                System.out.println("player disconnected");
            }

            case "CHOOSE_SIDE" -> {
                Side side;
                side = answer[2].equals("COUNTER_TERRORIST") ? Side.COUNTER_TERRORIST : Side.TERRORIST;

                client.getPlayers().stream()
                        .filter(p -> p.getName().equals(answer[1])) // Find player by name
                        .findFirst()
                        .ifPresent(p -> p.setSide(side));
                client.printToConsole(client.getRoomConsole(), answer[1] + " join " + side);
                System.out.println("player choose side");
            }

            case "CHECK_PLAYERS" -> {
                List<PlayerInfo> newPlayers = Arrays.stream(answer)
                        .skip(1)
                        .map(PlayerInfo::new)
                        .filter(newPlayer -> client.getPlayers().stream()
                                .noneMatch(existing -> existing.getName().equals(newPlayer.getName())))
                        .toList();

                client.getPlayers().addAll(newPlayers);
            }

            case "READY" -> {
                client.getPlayers().stream()
                        .filter(p -> p.getName().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> p.setReady(true));
                client.printToConsole(client.getRoomConsole(), answer[1] + " is ready");
                System.out.println("player is ready");
            }

            case "UNREADY" -> {
                client.getPlayers().stream()
                        .filter(p -> p.getName().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> p.setReady(false));
                client.printToConsole(client.getRoomConsole(), answer[1] + " is not ready");
                System.out.println("player is not ready");
            }

            case "START" -> {
                client.gameStarter();
            }
        }
    }

    public static void updateGameMessages(MapController controller, String message) {
        String[] answer = message.split(":");
        System.out.println(message);
        switch (answer[0]) {
            case "POSITION" -> {
                controller.getPlayers().stream()
                        .filter(p -> p.getNickname().equals(answer[1])) // Find player by name
                        .findFirst()
                        .ifPresent(p -> {
                            ImageView view = p.getView();
                            view.setLayoutX(Double.parseDouble(answer[2]));
                            view.setLayoutY(Double.parseDouble(answer[3]));
                            view.setRotate(Double.parseDouble(answer[4]));
                        });
            }

            case "SHOOT" -> {
                controller.getPlayers().stream()
                        .filter(p -> p.getNickname().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> {
                            controller.getBulletController().shoot(p);
                        });
            }

            case "HP" -> {
                controller.getPlayers().stream()
                        .filter(p -> p.getNickname().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> {
                            p.setHp(Integer.parseInt(answer[2]));
                        });
            }

            case "DEATH" -> {
                controller.getPlayers().stream()
                        .filter(p -> p.getNickname().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> {
                            controller.getPlayerController().dead(p);
                        });
            }

            case "RESTART_ROUND" -> {
                controller.getGameManager().startNewRound();
            }
        }
    }
}
