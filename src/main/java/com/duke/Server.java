package com.duke;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Server {
    private static final int PORT = 8081;
    public static final List<ClientConnection> clientConnections = new ArrayList<>();
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] Server Started on port: " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();

                String clientName = "client-" + clientConnections.size() + 1;

                ClientConnection newClient = new ClientConnection(clientName, clientSocket);
                synchronized (clientConnections) {
                    clientConnections.add(newClient);
                }

                String time = LocalTime.now().format(TIME_FORMATTER);
                System.out.printf("[%s] [SERVER] %s connected, Active client: %d%n", time, clientName, clientConnections.size());

                new Thread(new ClientHandler(newClient)).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
