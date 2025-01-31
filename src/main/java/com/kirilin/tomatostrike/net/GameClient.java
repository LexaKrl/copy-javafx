package com.kirilin.tomatostrike.net;

import com.kirilin.tomatostrike.protocol.Protocol;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class GameClient extends Thread {

    private DatagramSocket socket;
    private InetAddress address;
    private final int port = 12345;
    private final byte[] buffer = new byte[512];

    public static void main(String[] args) {
        GameClient gc = new GameClient();
        gc.start();
        System.out.println("Client started");
        gc.send(Protocol.CONNECT.getBytes(StandardCharsets.UTF_8));
        gc.send((Protocol.POSITION + ":216:11").getBytes(StandardCharsets.UTF_8));
    }

    public GameClient(){
        try {
            this.socket = new DatagramSocket();
            this.address = InetAddress.getLocalHost();
        } catch (SocketException | UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        while (true){
            byte[] data = new byte[512];
            DatagramPacket packet = new DatagramPacket(data, data.length);
            try {
                socket.receive(packet);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            System.out.println("Server: " + new String(packet.getData(), 0, packet.getLength()));
        }
    }

    public void send(byte[] data) {
        try {
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            socket.send(packet);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
