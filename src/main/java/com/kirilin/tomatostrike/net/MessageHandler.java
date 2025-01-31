package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.controller.menu.WaitingRoomController;
import com.kirilin.tomatostrike.entity.Side;

import java.net.InetAddress;

public class MessageHandler {

    public static void handleMenuMessage(WaitingRoomController client, String message) {
        String[] answer = message.split(":");
        System.out.println(message);
        switch (answer[0]) {
            case "CONNECT" -> {
                client.getPlayers().add(new PlayerInfo(answer[1]));
                client.printToConsole(client.getConnectConsole(), answer[1] + " connected");
                System.out.println("player connected");
            } case "DISCONNECT" -> {
                client.getPlayers().remove(new PlayerInfo(answer[1]));
                client.printToConsole(client.getConnectConsole(), answer[1] + " disconnected");
                System.out.println("player disconnected");
            } case "CHOOSE_SIDE" -> {
                Side side;
                side = answer[2].equals("COUNTER_TERRORIST") ? Side.COUNTER_TERRORIST : Side.TERRORIST;

                client.getPlayers().stream()
                        .filter(p -> p.getName().equals(answer[1])) // Find player by name
                        .findFirst()
                        .ifPresent(p -> p.setSide(side));
                client.printToConsole(client.getRoomConsole(), answer[1] + " join " + side);
                System.out.println("player choose side");
            } case "READY" -> {
                client.getPlayers().stream()
                        .filter(p -> p.getName().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> p.setReady(true));
                client.printToConsole(client.getRoomConsole(), answer[1] + " is ready");
                System.out.println("player is ready");
            } case "UNREADY" -> {
                client.getPlayers().stream()
                        .filter(p -> p.getName().equals(answer[1]))
                        .findFirst()
                        .ifPresent(p -> p.setReady(false));
                client.printToConsole(client.getRoomConsole(), answer[1] + " is not ready");
                System.out.println("player is not ready");
            }
        }
    }
}
