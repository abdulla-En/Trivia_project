package org.game.managers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ScoreManager {
    private List<ScoreRecord> records;
    private Map<String, List<ScoreRecord>> recordsByUsername;
    private String filePath;
    private Gson gson;

    public ScoreManager(String filePath) {
        this.filePath = filePath;
        this.records = Collections.synchronizedList(new ArrayList<>());
        this.recordsByUsername = new ConcurrentHashMap<>();
        this.gson = new Gson();
        loadFromFile();
    }

    public void addScoreRecord(ScoreRecord record) {
        records.add(record);
        recordsByUsername.computeIfAbsent(record.getUsername(), k -> new ArrayList<>()).add(record);
        saveToFile();
    }

    public PlayerStatistics getPlayerStatistics(String username) {
        List<ScoreRecord> history = recordsByUsername.get(username);
        if (history == null || history.isEmpty()) {
            return null;
        }

        int totalGames = history.size();
        int totalScore = 0;
        for (ScoreRecord r : history) {
            totalScore += r.getScore();
        }
        double averageScore = (double) totalScore / totalGames;

        return new PlayerStatistics(username, totalGames, totalScore, averageScore);
    }

    public List<PlayerStatistics> getLeaderboard() {
        List<PlayerStatistics> stats = new ArrayList<>();
        for (String username : recordsByUsername.keySet()) {
            PlayerStatistics stat = getPlayerStatistics(username);
            if (stat != null) {
                stats.add(stat);
            }
        }
        stats.sort((a, b) -> Integer.compare(b.getTotalScore(), a.getTotalScore()));
        return stats.size() > 100 ? stats.subList(0, 100) : stats;
    }

    public int getTotalQuestionsPlayed() {
        return records.size();
    }

    public int getHighestScore() {
        int max = 0;
        for (ScoreRecord r : records) {
            if (r.getScore() > max) {
                max = r.getScore();
            }
        }
        return max;
    }

    public String getPlayerWithMostWins() {
        Map<String, Integer> wins = new HashMap<>();
        for (ScoreRecord r : records) {
            wins.put(r.getUsername(), wins.getOrDefault(r.getUsername(), 0) + 1);
        }
        String topPlayer = null;
        int maxWins = 0;
        for (Map.Entry<String, Integer> entry : wins.entrySet()) {
            if (entry.getValue() > maxWins) {
                maxWins = entry.getValue();
                topPlayer = entry.getKey();
            }
        }
        return topPlayer;
    }

    private void saveToFile() {
        try {
            Files.createDirectories(Paths.get(filePath).getParent());
            JsonObject root = new JsonObject();
            JsonArray recordsArray = new JsonArray();

            for (ScoreRecord record : records) {
                JsonObject recordObj = new JsonObject();
                recordObj.addProperty("recordId", record.getRecordId());
                recordObj.addProperty("username", record.getUsername());
                recordObj.addProperty("score", record.getScore());
                recordObj.addProperty("team", record.getTeam());
                recordObj.addProperty("gameType", record.getGameType());
                recordObj.addProperty("timestamp", record.getTimestamp());
                recordObj.addProperty("roomId", record.getRoomId());
                recordsArray.add(recordObj);
            }

            root.add("records", recordsArray);
            try (FileWriter writer = new FileWriter(filePath)) {
                gson.toJson(root, writer);
            }
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return;
            }

            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            JsonObject root = gson.fromJson(content, JsonObject.class);

            if (root != null && root.has("records")) {
                JsonArray recordsArray = root.getAsJsonArray("records");
                for (int i = 0; i < recordsArray.size(); i++) {
                    JsonObject recordObj = recordsArray.get(i).getAsJsonObject();
                    ScoreRecord record = new ScoreRecord(
                            recordObj.get("username").getAsString(),
                            recordObj.get("score").getAsInt(),
                            recordObj.get("team").getAsString(),
                            recordObj.get("gameType").getAsString(),
                            recordObj.get("timestamp").getAsLong(),
                            recordObj.get("roomId").getAsString()
                    );
                    records.add(record);
                    recordsByUsername.computeIfAbsent(record.getUsername(), k -> new ArrayList<>()).add(record);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading scores: " + e.getMessage());
        }
    }

    public static class ScoreRecord {
        private String recordId;
        private String username;
        private int score;
        private String team;
        private String gameType;
        private long timestamp;
        private String roomId;

        public ScoreRecord(String username, int score, String team, String gameType, long timestamp, String roomId) {
            this.recordId = UUID.randomUUID().toString();
            this.username = username;
            this.score = score;
            this.team = team;
            this.gameType = gameType;
            this.timestamp = timestamp;
            this.roomId = roomId;
        }

        public String getRecordId() { return recordId; }
        public String getUsername() { return username; }
        public int getScore() { return score; }
        public String getTeam() { return team; }
        public String getGameType() { return gameType; }
        public long getTimestamp() { return timestamp; }
        public String getRoomId() { return roomId; }
    }

    public static class PlayerStatistics {
        private String username;
        private int totalGames;
        private int totalScore;
        private double averageScore;

        public PlayerStatistics(String username, int totalGames, int totalScore, double averageScore) {
            this.username = username;
            this.totalGames = totalGames;
            this.totalScore = totalScore;
            this.averageScore = averageScore;
        }

        public String getUsername() { return username; }
        public int getTotalGames() { return totalGames; }
        public int getTotalScore() { return totalScore; }
        public double getAverageScore() { return averageScore; }
    }
}
