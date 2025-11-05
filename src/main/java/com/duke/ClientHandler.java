package com.duke;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;

public class ClientHandler implements Runnable {
    private final ClientConnection client;
    private BufferedReader in;
    private PrintWriter out;

    public ClientHandler(ClientConnection client) {
        this.client = client;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(client.socket.getInputStream()));
            out = new PrintWriter(client.socket.getOutputStream(), true);

            out.println("Hello, your name: " + client.name);
            out.println("Server command ('exit')");

            String clientMessage;

            while ((clientMessage = in.readLine()) != null) {
                String time = LocalTime.now().format(Server.TIME_FORMATTER);

                if (clientMessage.trim().equalsIgnoreCase("exit")) {
                    System.out.printf("[%s] [SERVER] Get command 'exit' from %s. Disconnect... %n", time, client.name);
                    break;
                }
                else {
                    System.out.println("[SERVER] your command (" + clientMessage + ") not found.");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        finally {
            closeConnection();
        }
    }

    private void closeConnection() {
        synchronized (Server.clientConnections) {
            Server.clientConnections.remove(client);
        }

        try {
            if (client.socket != null && !client.socket.isClosed()) {
                client.socket.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        String time = LocalTime.now().format(Server.TIME_FORMATTER);
        System.out.printf("[%s] [SERVER] %s disconnected. Active client: %d%n", time, client.name, Server.clientConnections.size());
    }
}
