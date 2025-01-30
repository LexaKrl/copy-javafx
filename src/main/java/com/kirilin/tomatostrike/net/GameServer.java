package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.protocol.Protocol;

import java.io.Closeable;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class GameServer extends Thread {


    public static final int PORT = 12345;
    private final DatagramSocket socket;
    private final byte[] buffer = new byte[512];
    private List<ClientHandler> clients = new ArrayList<>();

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
        if (message.equalsIgnoreCase(Protocol.CONNECT)) { /* CONNECT to the server */
            if (addClient(address, port)) {
                System.out.println("New player connected: " + address + ":" + port);
                sendMessage("Welcome to the server!", address, port);
            } else {
                sendMessage("You are already connected!", address, port);
            }
        } else if (message.equalsIgnoreCase(Protocol.DISCONNECT)) { /* DISCONNECT from the server */
            removeClient(address, port);
            System.out.println("Player disconnected: " + address + ":" + port);
        } else { /* send message to the server */
            System.out.println("Message from " + address + ":" + port + " - " + message);
            broadcastMessage(message, address, port);
        }
    }

    private boolean addClient(InetAddress address, int port) {
        for (ClientHandler client : clients) {
            if (client.getAddress().equals(address) && client.getPort() == port) {
                return false;
            }
        }
        clients.add(new ClientHandler(address, port));
        return true;
    }

    private void broadcastMessage(String message, InetAddress excludeAddress, int excludePort) {
        for (ClientHandler client : clients) {
            if (!client.getAddress().equals(excludeAddress) || client.getPort() != excludePort) {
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
    }

    private void removeClient(InetAddress address, int port) {
        clients.removeIf(client -> client.getAddress().equals(address) && client.getPort() == port);
    }

    private static class ClientHandler {
        private final InetAddress address;
        private final int port;

        public ClientHandler(InetAddress address, int port) {
            this.address = address;
            this.port = port;
        }

        public InetAddress getAddress() {
            return address;
        }

        public int getPort() {
            return port;
        }
    }
}
