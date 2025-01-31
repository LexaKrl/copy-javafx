package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.controller.map.MapController;
import com.kirilin.tomatostrike.controller.menu.WaitingRoomController;
import com.kirilin.tomatostrike.entity.Side;
import javafx.application.Platform;
import javafx.scene.image.ImageView;

import java.util.Arrays;
import java.util.List;

public class MessageHandler {

    public static void handleMenuMessage(WaitingRoomController client, String message) {
        String[] answer = message.split(":");
        if (answer.length == 0) return; // Предотвращаем ошибки

        System.out.println("Received: " + message);

        switch (answer[0]) {
            case "CONNECT" -> {
                if (answer.length < 2) return; // Проверяем, что есть ник
                PlayerInfo newPlayer = new PlayerInfo(answer[1]);

                Platform.runLater(() -> {
                    client.getPlayers().add(newPlayer);
                    client.printToConsole(client.getConnectConsole(), answer[1] + " connected");
                });
            }

            case "DISCONNECT" -> {
                if (answer.length < 2) return;
                PlayerInfo disconnectedPlayer = new PlayerInfo(answer[1]);

                Platform.runLater(() -> {
                    client.getPlayers().removeIf(p -> p.getName().equals(answer[1])); // Безопасное удаление
                    client.printToConsole(client.getConnectConsole(), answer[1] + " disconnected");
                });
            }

            case "CHOOSE_SIDE" -> {
                if (answer.length < 3) return;
                Side side = "COUNTER_TERRORIST".equals(answer[2]) ? Side.COUNTER_TERRORIST : Side.TERRORIST;

                Platform.runLater(() -> {
                    client.getPlayers().stream()
                            .filter(p -> p.getName().equals(answer[1]))
                            .findFirst()
                            .ifPresent(p -> p.setSide(side));

                    client.printToConsole(client.getRoomConsole(), answer[1] + " joined " + side);
                });
            }

            case "CHECK_PLAYERS" -> {
                if (answer.length < 2) return;
                List<PlayerInfo> newPlayers = Arrays.stream(answer)
                        .skip(1)
                        .map(PlayerInfo::new)
                        .filter(newPlayer -> client.getPlayers().stream()
                                .noneMatch(existing -> existing.getName().equals(newPlayer.getName())))
                        .toList();

                Platform.runLater(() -> client.getPlayers().addAll(newPlayers));
            }

            case "READY", "UNREADY" -> {
                if (answer.length < 2) return;
                boolean isReady = answer[0].equals("READY");

                Platform.runLater(() -> {
                    client.getPlayers().stream()
                            .filter(p -> p.getName().equals(answer[1]))
                            .findFirst()
                            .ifPresent(p -> p.setReady(isReady));

                    client.printToConsole(client.getRoomConsole(), answer[1] + (isReady ? " is ready" : " is not ready"));
                });
            }

            case "START" -> Platform.runLater(client::gameStarter);
        }
    }

    public static void updateGameMessages(MapController controller, String message) {
        String[] answer = message.split(":");
        if (answer.length == 0) return;

        System.out.println("Received: " + message);

        switch (answer[0]) {
            case "POSITION" -> {
                if (answer.length < 5) return;

                Platform.runLater(() -> {
                    controller.getPlayers().stream()
                            .filter(p -> p.getNickname().equals(answer[1]))
                            .findFirst()
                            .ifPresent(p -> {
                                try {
                                    ImageView view = p.getView();
                                    view.setLayoutX(Double.parseDouble(answer[2]));
                                    view.setLayoutY(Double.parseDouble(answer[3]));
                                    view.setRotate(Double.parseDouble(answer[4]));
                                } catch (NumberFormatException e) {
                                    System.err.println("Invalid position data: " + message);
                                }
                            });
                });
            }

            case "SHOOT" -> {
                if (answer.length < 2) return;

                Platform.runLater(() -> {
                    controller.getPlayers().stream()
                            .filter(p -> p.getNickname().equals(answer[1]))
                            .findFirst()
                            .ifPresent(p -> controller.getBulletController().shoot(p));
                });
            }

            case "HP" -> {
                if (answer.length < 3) return;

                Platform.runLater(() -> {
                    controller.getPlayers().stream()
                            .filter(p -> p.getNickname().equals(answer[1]))
                            .findFirst()
                            .ifPresent(p -> {
                                try {
                                    p.setHp(Integer.parseInt(answer[2]));
                                } catch (NumberFormatException e) {
                                    System.err.println("Invalid HP data: " + message);
                                }
                            });
                });
            }

            case "DEATH" -> {
                if (answer.length < 2) return;

                Platform.runLater(() -> {
                    controller.getPlayers().stream()
                            .filter(p -> p.getNickname().equals(answer[1]))
                            .findFirst()
                            .ifPresent(controller.getPlayerController()::dead);
                });
            }

            case "RESTART_ROUND" -> Platform.runLater(controller.getGameManager()::startNewRound);
        }
    }
}
