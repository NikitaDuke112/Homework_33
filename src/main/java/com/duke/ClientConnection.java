package com.duke;

import java.net.Socket;
import java.time.LocalTime;

public class ClientConnection {
    String name;
    LocalTime connectionTime;
    Socket socket;

    public ClientConnection(String name, Socket socket) {
        this.name = name;
        this.socket = socket;
        this.connectionTime = LocalTime.now();
    }
}
