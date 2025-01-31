package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.protocol.Protocol;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class GameServer extends Thread {


    public static final int PORT = 12345;
    private final DatagramSocket socket;
    private final byte[] buffer = new byte[512];
    private List<Client> clients = new ArrayList<>();
    private boolean isOpened = true;

    public static void main(String[] args) {
        try {
            GameServer gs = new GameServer();
            gs.start();
            System.out.println("Server started and listening on port: " + PORT);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public GameServer() {
        try {
            this.socket = new DatagramSocket(PORT);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        while (true) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength());
                InetAddress address = packet.getAddress();
                int port = packet.getPort();

                handleMessage(message, address, port);

            } catch (SocketTimeoutException e) {
                throw new RuntimeException(e.getMessage());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void handleMessage(String message, InetAddress address, int port) {
        String[] answer = message.split(":");
        if (answer[0].equalsIgnoreCase(Protocol.SERVER_CONNECT) && isOpened) {
            if (addClient(address, port, answer[1])) {
                System.out.println("New player connected: " + address + ":" + port);
                sendMessage("Welcome to the server!", address, port);
            } else {
                sendMessage("You are already connected!", address, port);
            }
        } else if (answer[0].equalsIgnoreCase(Protocol.SERVER_DISCONNECT)) {

            removeClient(address, port);
            System.out.println("Player disconnected: " + address + ":" + port);

        } else if (answer[0].equalsIgnoreCase(Protocol.SERVER_CHECK_PLAYERS)) {
            StringBuilder players = new StringBuilder(Protocol.SERVER_CHECK_PLAYERS);
            clients.forEach(p -> players.append(":").append(p.getName()));

            for (Client client : clients) {
                sendMessage(players.toString(), client.getAddress(), client.getPort());
            }
        } else if (answer[0].equalsIgnoreCase(Protocol.CREATE_ROOM)) {
            isOpened = false;
        } else {
            System.out.println("Message from " + address + ":" + port + " - " + message);
            broadcastMessage(message, address, port);
        }
    }

    private boolean addClient(InetAddress address, int port, String name) {
        for (Client client : clients) {
            if (client.getAddress().equals(address) && client.getPort() == port) {
                return false;
            }
        }
        clients.add(new Client(address, port, name));
        return true;
    }

    private void broadcastMessage(String message, InetAddress excludeAddress, int excludePort) {
        for (Client client : clients) {
            if (!(client.getAddress().equals(excludeAddress) && client.getPort() == excludePort)) {
                sendMessage(message, client.getAddress(), client.getPort());
            }
        }
    }


    private void sendMessage(String message, InetAddress address, int port) {
        try {
            byte[] data = message.getBytes(StandardCharsets.UTF_8);
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            socket.send(packet);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("MESSAGE SENT");
    }

    private void removeClient(InetAddress address, int port) {
        clients.removeIf(client -> client.getAddress().equals(address) && client.getPort() == port);
    }

    private static class Client {
        private final InetAddress address;
        private final int port;
        private final String name;

        public Client(InetAddress address, int port, String name) {
            this.address = address;
            this.port = port;
            this.name = name;
        }

        public InetAddress getAddress() {
            return address;
        }

        public int getPort() {
            return port;
        }

        public String getName() {return name;}
    }
}
