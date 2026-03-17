package org.game.server;

import org.game.managers.AuthManager;
import org.game.lookup.LookupServerClient;
import org.game.lookup.RemoteQuestionRepository;
import org.game.managers.QuestionManager;
import org.game.managers.RoomManager;
import org.game.managers.ScoreManager;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class GameServer {
    private int port = 55555;
    private List<ClientHandler> clients = new ArrayList<>();
    private AuthManager authManager;
    private QuestionManager questionManager;
    private ScoreManager scoreManager;
    private RoomManager roomManager;
    private LookupServerClient lookupClient;

    private void initializeServices() {
        authManager = new AuthManager("data/users.json");
        scoreManager = new ScoreManager("data/scores.json");

        try {
            // here our server try to communicate with another by lookup client
            lookupClient = new LookupServerClient("localhost", 9999);
            lookupClient.connect();
            questionManager = new RemoteQuestionRepository(lookupClient);
        } catch (IOException e) {
            System.err.println("Failed to connect to Lookup Server");
            throw new RuntimeException("Cannot connect to Lookup Server", e);
        }

        roomManager = new RoomManager(questionManager, scoreManager);
    }

    public void start() {
        try {
            System.out.println("Game Server starting...");
            initializeServices();

            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Game Server listening on port " + port);

            while (true) {

                // our server
                Socket socket = serverSocket.accept(); // one client
                ClientHandler clientHandler = new ClientHandler(socket, authManager, roomManager, scoreManager);
                clients.add(clientHandler); // add client to list
                Thread t = new Thread(clientHandler); // runnable way
                t.start();
            }
        } catch (Exception e) {
            System.err.println("Error starting server");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        GameServer gameServer = new GameServer();
        gameServer.start();

    }

}
