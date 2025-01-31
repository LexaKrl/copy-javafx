package com.kirilin.tomatostrike.net;


import com.kirilin.tomatostrike.protocol.Protocol;
import lombok.Setter;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;


public class GameClient extends Thread {

    private DatagramSocket socket;
    private InetAddress address;
    private final int port = 12345;
    @Setter
    private GameClientListener listener;

    public static void main(String[] args) {
        GameClient gc = new GameClient();
        gc.start();
        System.out.println("Client started");
        gc.send(Protocol.CONNECT.formatted("lexa").getBytes(StandardCharsets.UTF_8));
        gc.send((Protocol.POSITION + ":216:11").getBytes(StandardCharsets.UTF_8));
    }

    public GameClient() {
        try {
            this.socket = new DatagramSocket();
            this.address = InetAddress.getLocalHost();
        } catch (SocketException | UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    public GameClient(GameClientListener listener) {
        try {
            this.socket = new DatagramSocket();
            this.address = InetAddress.getLocalHost();
            this.listener = listener;
        } catch (SocketException | UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        try {
            while (!socket.isClosed()) {
                byte[] data = new byte[512];
                DatagramPacket packet = new DatagramPacket(data, data.length);
                System.out.println("Waiting for packet...");

                socket.receive(packet); // Здесь будет IOException после закрытия сокета
                String message = new String(packet.getData(), 0, packet.getLength());

                if (listener != null) {
                    listener.onMessageReceived(message);
                    System.out.println("Message received: " + message);
                }
            }
        } catch (IOException e) {
            System.out.println("Client stopped.");
        }
    }

    public void send(byte[] data) {
        try {
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            socket.send(packet);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Data sent");
    }

    public void stopClient() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        interrupt();
        System.out.println("Client disconnected.");
    }
}
