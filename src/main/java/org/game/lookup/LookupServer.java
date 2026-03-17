package org.game.lookup;

import org.game.managers.QuestionManager;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class LookupServer {
    private int port = 9999;
    private List<LookupClientHandler> clients = new ArrayList<>();
    private QuestionManager questionManager;

    private void initializeServices() {
        questionManager = new QuestionManager("src/main/java/org/game/lookup/data/questions.json");
    }

    public void start() {
        try {
            System.out.println("Lookup Server starting...");
            initializeServices();

            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Lookup Server listening on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                LookupClientHandler clientHandler = new LookupClientHandler(socket, questionManager);
                clients.add(clientHandler);
                Thread t = new Thread(clientHandler);
                t.start();
            }
        } catch (Exception e) {
            System.err.println("Error starting Lookup Server");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        LookupServer lookupServer = new LookupServer();
        lookupServer.start();
    }
}
