package org.game.managers;

import org.game.server.ClientHandler;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RoomManager {
    private Map<String, GameRoom> rooms;
    private QuestionManager questionManager;
    private ScoreManager scoreManager;
    private int maxPlayersPerTeam = 5;
    private int totalRounds = 10;
    private int pointsPerCorrectAnswer = 10;

    public RoomManager(QuestionManager questionManager, ScoreManager scoreManager) {
        this.rooms = new ConcurrentHashMap<>();
        this.questionManager = questionManager;
        this.scoreManager = scoreManager;
    }

    public String createRoom(String ownerId, String roomType,ClientHandler client) {
        String roomId ="public-room-1";
        GameRoom room = new GameRoom(roomId, ownerId, roomType ,client);
        rooms.put(roomId, room);
        return roomId;
    }

    public JoinResponse joinRoom(String roomId, String username , ClientHandler client) {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            return new JoinResponse(false, null, null, "Room not found");
        }

        if (!"Waiting".equals(room.getState())) {
            return new JoinResponse(false, null, null, "Room not in waiting state");
        }

        if (room.getPlayers().stream().anyMatch(p -> p.getUsername().equals(username))) {
            return new JoinResponse(false, null, null, "Player already in room");
        }

        Player player = new Player(username , client);

        if (room.isSinglePlayer()) {
            room.addPlayer(player);
            return new JoinResponse(true, roomId, "SOLO", "Joined successfully");
        }

        int teamACount = room.getTeamACount();
        int teamBCount = room.getTeamBCount();

        if (teamACount >= maxPlayersPerTeam && teamBCount >= maxPlayersPerTeam) {
            return new JoinResponse(false, null, null, "Both teams are full");
        }

        String assignedTeam;
        if (teamACount > teamBCount) {
            assignedTeam = "B";
            room.getTeamB().addPlayer(player);
        } else {
            assignedTeam = "A";
            room.getTeamA().addPlayer(player);
        }

        player.setTeam(assignedTeam);
        room.addPlayer(player);

        return new JoinResponse(true, roomId, assignedTeam, "Joined successfully");
    }

    public void startGame(String roomId) throws Exception {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            throw new Exception("Room not found");
        }

        if (room.getPlayerCount() < 2) {
            throw new Exception("Minimum 2 players required");
        }

        room.setState("Playing");
        room.setCurrentRound(1);

        QuestionManager.Question question = questionManager.getRandomQuestion();
        if (question != null) {
            room.setCurrentQuestion(question);
            startQuestionTimer(roomId);
        }
    }

    private void startQuestionTimer(String roomId) {
        new Thread(() -> {
            GameRoom room = rooms.get(roomId);
            if(room == null) return;
            try {
                broadcastToRoom(room ,"TIME_LEFT|15");
                Thread.sleep(5000);
                broadcastToRoom(room ,"TIME_LEFT|10");
                Thread.sleep(5000);
                broadcastToRoom(room ,"TIME_LEFT|5");
                Thread.sleep(5000);
                broadcastToRoom(room ,"TIME_UP");
            } catch (InterruptedException e) {
                System.out.println("Timer interrupted for room " + roomId);
            }
        }).start();
    }

    public void submitAnswer(String roomId, String username, String answer) throws Exception {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            throw new Exception("Room not found");
        }

        if (!answer.matches("[A-D]")) {
            throw new Exception("Invalid answer");
        }

        room.recordAnswer(username, answer);

        if (room.getPlayers().size() == room.getAllAnswers().size()) {
            evaluateAnswers(roomId);
            nextRound(roomId);
        }
    }

    public void evaluateAnswers(String roomId) {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            return;
        }

        QuestionManager.Question question = room.getCurrentQuestion();
        if (question == null) {
            return;
        }

        String correctAnswer = question.getCorrectAnswer();
        Map<String, String> allAnswers = room.getAllAnswers();

        for (Player player : room.getPlayers()) {
            String playerAnswer = allAnswers.get(player.getUsername());

            if (playerAnswer != null && playerAnswer.equals(correctAnswer)) {
                player.addScore(pointsPerCorrectAnswer);

                if (!room.isSinglePlayer()) {
                    Team team = "A".equals(player.getTeam()) ? room.getTeamA() : room.getTeamB();
                    team.addScore(pointsPerCorrectAnswer);
                }
            }
        }
    }

    public void nextRound(String roomId) throws Exception {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            throw new Exception("Room not found");
        }

        room.clearAnswers();

        int nextRound = room.getCurrentRound() + 1;
        if (nextRound > totalRounds) {
            endGame(roomId);
        } else {
            room.setCurrentRound(nextRound);
            QuestionManager.Question question = questionManager.getRandomQuestion();
            if (question != null) {
                room.setCurrentQuestion(question);
                startQuestionTimer(roomId);
            }
        }
    }

    public void endGame(String roomId) throws Exception {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            throw new Exception("Room not found");
        }

        room.setState("Finished");

        for (Player player : room.getPlayers()) {
            String team = room.isSinglePlayer() ? null : player.getTeam();
            ScoreManager.ScoreRecord record = new ScoreManager.ScoreRecord(player.getUsername(), player.getScore(), team, "Trivia", System.currentTimeMillis(), roomId);
            scoreManager.addScoreRecord(record);
        }
    }

    public void playerDisconnected(String roomId, String username) {
        GameRoom room = rooms.get(roomId);
        if (room == null) {
            return;
        }

        room.removePlayer(username);

        if (room.getPlayers().isEmpty()) {
            rooms.remove(roomId);
        }
    }

    private void broadcastToRoom(GameRoom room, String message) {
        for (Player player : room.getPlayers()) {
            try {
                player.getClient().sendResponse(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public GameRoom getRoom(String roomId) {
        return rooms.get(roomId);
    }

    public void deleteRoom(String roomId) {
        rooms.remove(roomId);
    }

    public static class JoinResponse {
        public boolean success;
        public String roomId;
        public String team;
        public String message;

        public JoinResponse(boolean success, String roomId, String team, String message) {
            this.success = success;
            this.roomId = roomId;
            this.team = team;
            this.message = message;
        }
    }

    public static class Player {
        private String username;
        private String team;
        private int score;
        private ClientHandler client;

        public Player(String username , ClientHandler client) {
            this.username = username;
            this.client = client;
            this.team = null;
            this.score = 0;
        }
        public ClientHandler getClient() {return client;}
        public void setTeam(String team) { this.team = team; }
        public void addScore(int points) { this.score += points; }

        public String getUsername() { return username; }
        public String getTeam() { return team; }
        public int getScore() { return score; }
    }

    public static class Team {
        private String teamId;
        private List<Player> players;
        private int score;

        public Team(String teamId) {
            this.teamId = teamId;
            this.players = new ArrayList<>();
            this.score = 0;
        }

        public void addPlayer(Player player) { players.add(player); }
        public void removePlayer(String username) { players.removeIf(p -> p.getUsername().equals(username)); }
        public void addScore(int points) { this.score += points; }

        public String getTeamId() { return teamId; }
        public List<Player> getPlayers() { return new ArrayList<>(players); }
        public int getPlayerCount() { return players.size(); }
        public int getScore() { return score; }
    }

    public static class GameRoom {
        private String roomId;
        private String ownerId;
        private String state;
        private String roomType;
        private List<Player> players;
        private Team teamA;
        private Team teamB;
        private QuestionManager.Question currentQuestion;
        private int currentRound;
        private int totalRounds;
        private Map<String, String> playerAnswers;

        public GameRoom(String roomId, String ownerId, String roomType,ClientHandler client) {
            this.roomId = roomId;
            this.ownerId = ownerId;
            this.roomType = roomType;
            this.state = "Waiting";
            this.players = Collections.synchronizedList(new ArrayList<>());
            this.teamA = new Team("A");
            this.teamB = new Team("B");
            this.currentRound = 0;
            this.totalRounds = 10;
            this.playerAnswers = new ConcurrentHashMap<>();

            Player owner = new Player(ownerId , client);
            players.add(owner);
            if (!"SINGLE_PLAYER".equals(roomType)) {
                teamA.addPlayer(owner);
                owner.setTeam("A");
            }
        }

        public boolean isSinglePlayer() { return "SINGLE_PLAYER".equals(roomType); }
        public void addPlayer(Player player) { players.add(player); }
        public void removePlayer(String username) {
            players.removeIf(p -> p.getUsername().equals(username));
            teamA.removePlayer(username);
            teamB.removePlayer(username);
        }
        public void recordAnswer(String username, String answer) { playerAnswers.put(username, answer); }
        public void clearAnswers() { playerAnswers.clear(); }
        public void setCurrentQuestion(QuestionManager.Question question) { this.currentQuestion = question; }
        public void setState(String state) { this.state = state; }

        public String getRoomId() { return roomId; }
        public String getOwnerId() { return ownerId; }
        public String getState() { return state; }
        public String getRoomType() { return roomType; }
        public List<Player> getPlayers() { return new ArrayList<>(players); }
        public Team getTeamA() { return teamA; }
        public Team getTeamB() { return teamB; }
        public QuestionManager.Question getCurrentQuestion() { return currentQuestion; }
        public Map<String, String> getAllAnswers() { return new HashMap<>(playerAnswers); }
        public int getPlayerCount() { return players.size(); }
        public int getTeamACount() { return teamA.getPlayerCount(); }
        public int getTeamBCount() { return teamB.getPlayerCount(); }
        public int getCurrentRound() { return currentRound; }
        public void setCurrentRound(int round) { this.currentRound = round; }
        public int getTotalRounds() { return totalRounds; }
    }
}
