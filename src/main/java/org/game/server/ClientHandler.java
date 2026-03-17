package org.game.server;

import org.game.managers.AuthManager;
import org.game.managers.RoomManager;
import org.game.managers.ScoreManager;
import org.game.managers.ScoreManager.PlayerStatistics;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private AuthManager authManager;
    private RoomManager roomManager;
    private ScoreManager scoreManager;
    private String sessionId;
    private String currentRoomId;
    private String username;

    public ClientHandler(Socket socket, AuthManager authManager, RoomManager roomManager, ScoreManager scoreManager) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        this.authManager = authManager;
        this.roomManager = roomManager;
        this.scoreManager = scoreManager;
    }

    private void closeConnection() {
        try {
            if (currentRoomId != null && username != null) {
                roomManager.playerDisconnected(currentRoomId, username);
            }
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleLogin(String[] parts) {
        if (parts.length < 3) {
            sendResponse("400|Invalid format");
            return;
        }

        String username = parts[1];
        String password = parts[2];
        AuthManager.AuthResponse response = authManager.login(username, password);

        if (response.isSuccess()) {
            this.sessionId = response.getUsername();
            this.username = response.getUsername();
            sendResponse("200|Login successful|" + response.getUsername());
        } else {
            sendResponse(response.getStatusCode() + "|" + response.getMessage());
        }
    }

    private void handleRegister(String[] parts) {
        if (parts.length < 4) {
            sendResponse("400|Invalid format");
            return;
        }

        String name = parts[1];
        String username = parts[2];
        String password = parts[3];
        AuthManager.AuthResponse response = authManager.register(name, username, password);

        if (response.isSuccess()) {
            sendResponse("201|Registration successful");
        } else {
            sendResponse(response.getStatusCode() + "|" + response.getMessage());
        }
    }

    private void handleJoinPublicRoom() {
        if (sessionId == null) {
            sendResponse("401|Not authenticated");
            return;
        }

        String roomId = "public-room-1";
        if (roomManager.getRoom(roomId) == null) {
            roomManager.createRoom("system", "PUBLIC", this);
        }

        RoomManager.JoinResponse response = roomManager.joinRoom(roomId, username, this);
        if (response.success) {
            this.currentRoomId = roomId;
            sendResponse("200|Joined room|" + roomId);
        } else {
            sendResponse("400|" + response.message);
        }
    }

    private void handleAnswer(String[] parts) {
        if (sessionId == null) {
            sendResponse("401|Not authenticated");
            return;
        }

        if (currentRoomId == null) {
            sendResponse("400|Not in a game room");
            return;
        }

        if (parts.length < 2) {
            sendResponse("400|Invalid format");
            return;
        }

        String answer = parts[1].toUpperCase();
        try {
            roomManager.submitAnswer(currentRoomId, username, answer);
            sendResponse("200|Answer submitted");
        } catch (Exception e) {
            sendResponse("400|" + e.getMessage());
        }
    }

    private void handleLeaderboard() {
        if (sessionId == null) {
            sendResponse("401|Not authenticated");
            return;
        }

        List<PlayerStatistics> leaderboard = scoreManager.getLeaderboard();
        StringBuilder response = new StringBuilder("200|Leaderboard|");
        for (int i = 0; i < leaderboard.size(); i++) {
            PlayerStatistics stat = leaderboard.get(i);
            response.append(stat.getUsername()).append(":").append(stat.getTotalScore());
            if (i < leaderboard.size() - 1) {
                response.append(",");
            }
        }
        sendResponse(response.toString());
    }

    private void handleStats(String[] parts) {
        if (sessionId == null) {
            sendResponse("401|Not authenticated");
            return;
        }

        String targetUsername = parts.length > 1 ? parts[1] : username;
        PlayerStatistics stats = scoreManager.getPlayerStatistics(targetUsername);

        if (stats == null) {
            sendResponse("404|No statistics found");
            return;
        }

        sendResponse("200|Stats|" + stats.getUsername() + "|" + stats.getTotalGames() + "|" + stats.getTotalScore());
    }

    private void handleAdminStats() {
        if (sessionId == null) {
            sendResponse("401|Not authenticated");
            return;
        }

        if (!username.equals("admin")) {
            sendResponse("403|Not authorized");
            return;
        }

        int totalPlayers = scoreManager.getLeaderboard().size();
        String topPlayer = scoreManager.getPlayerWithMostWins();
        int totalQuestions = scoreManager.getTotalQuestionsPlayed();
        int highestScore = scoreManager.getHighestScore();

        String response = "200|Admin Stats|" + totalPlayers + "|" + (topPlayer != null ? topPlayer : "N/A") + "|" + totalQuestions + "|" + highestScore;
        sendResponse(response);
    }

    public void sendResponse(String response) {
        out.println(response);
    }

    private void handleMessage(String msg) {
        String[] parts = msg.split("\\|");
        String command = parts[0].toUpperCase();

        switch (command) {
            case "LOGIN":
                handleLogin(parts);
                break;
            case "REGISTER":
                handleRegister(parts);
                break;
            case "JOIN_PUBLIC_ROOM":
                handleJoinPublicRoom();
                break;
            case "ANSWER":
                handleAnswer(parts);
                break;
            case "LEADERBOARD":
                handleLeaderboard();
                break;
            case "STATS":
                handleStats(parts);
                break;
            case "ADMIN_STATS":
                handleAdminStats();
                break;
            default:
                sendResponse("400|Unknown command");
        }
    }

    @Override
    public void run() {
        try {
            String msg;
            while ((msg = in.readLine()) != null) {
                if (msg.trim().equals("-")) {
                    break;
                }
                handleMessage(msg);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeConnection();
        }
    }
}
