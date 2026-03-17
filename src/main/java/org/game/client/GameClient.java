package org.game.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class GameClient {
    private String host;
    private int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Scanner scanner;

    public GameClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.scanner = new Scanner(System.in);
    }

    public void connect() throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        System.out.println("Connected to Game Server");

        // add a reader thread
            readCommand();
    }

    public void disconnect() {
        try {
            if (out != null) out.println("-");
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendCommand(String command) {
            out.println(command);
    }

    private void readCommand()
    {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                String response ;
                    while (((response = in.readLine()) != null))
                    {
                        System.out.println("\n Server: "+response);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.out.print("Connection closed!");
                }

            }
        }).start();
    }

    public void start() {
        System.out.println("Commands:");
        System.out.println("LOGIN|username|password");
        System.out.println("REGISTER|name|username|password");
        System.out.println("JOIN_PUBLIC_ROOM");
        System.out.println("ANSWER|A");
        System.out.println("LEADERBOARD");
        System.out.println("STATS");
        System.out.println("EXIT");
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            if ("EXIT".equalsIgnoreCase(input)) {
                disconnect();
                break;
            } else {
                sendCommand(input);
            }
        }

        scanner.close();
    }

    public static void main(String[] args) {
        try {
            GameClient client = new GameClient("localhost", 55555);
            client.connect();
            client.start();
        } catch (IOException e) {
            System.err.println("Failed to connect to Game Server: " + e.getMessage());
            System.err.println("Make sure Game Server is running on port 55555");
        }
    }
}
