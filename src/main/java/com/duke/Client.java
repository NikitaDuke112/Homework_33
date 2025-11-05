package com.duke;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class Client {
    private static final String IP = "localhost";
    private static final int PORT = 8081;

    public static void main(String[] args) {
        System.out.println("[CLIENT] try connect to server " + IP + ":" + PORT);

        try (Socket socket = new Socket(IP, PORT)) {
          BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
          PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
          Scanner scanner = new Scanner(System.in);

          System.out.println("[CLIENT] connect!");

          Thread readerThread = new Thread(() -> {
              try {
                  String serverResponse;
                  while ((serverResponse = in.readLine()) != null) {
                      System.out.println("[SERVER] " +  serverResponse);
                  }
              } catch (IOException e) {
                  System.out.println("[SERVER] IOException, closing connection");
              }
          });

          readerThread.start();

          readerThread.join(500); // 0.5

          while (true) {
              if (socket.isClosed()) {
                  break;
              }

              System.out.print("Write command: ");
              String command = scanner.nextLine();

              if (command.trim().isEmpty()) {
                  continue;
              }

              out.println(command);

              if (command.trim().equalsIgnoreCase("exit")) {
                  break;
              }
          }
        }  catch (ConnectException e) {
            System.err.println("[CLIENT] cannot connect to " + IP + ":" + PORT);
        } catch (InterruptedException e) {
            System.err.println("[CLIENT] Error client " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[CLIENT] Error client " + e.getMessage());
        } finally {
            System.out.println("[CLIENT] exit!");
        }
    }
}
