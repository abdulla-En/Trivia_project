package org.game.managers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AuthManager {
    private Map<String, User> users;
    private String filePath;
    private Gson gson;

    public AuthManager(String filePath) {
        this.filePath = filePath;
        this.users = new ConcurrentHashMap<>();
        this.gson = new Gson();
        loadFromFile();
    }

    public AuthResponse login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return new AuthResponse(401, "Invalid credentials");
        }

        User user = users.get(username);
        if (user == null) {
            return new AuthResponse(404, "User not found");
        }

        if (!user.getPassword().equals(password)) {
            return new AuthResponse(401, "Password incorrect");
        }

        return new AuthResponse(200, "Login successful", username);
    }

    public AuthResponse register(String name, String username, String password) {
        if (name == null || name.isEmpty() || username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return new AuthResponse(400, "All fields required");
        }

        if (users.containsKey(username)) {
            return new AuthResponse(409, "Username already exists");
        }

        User user = new User(username, password, name);
        users.put(username, user);
        saveToFile();
        return new AuthResponse(201, "Registration successful", username);
    }

    public User getUser(String username) {
        return users.get(username);
    }

    private void saveToFile() {
        try {
            Files.createDirectories(Paths.get(filePath).getParent());
            JsonObject root = new JsonObject();
            JsonArray usersArray = new JsonArray();

            for (User user : users.values()) {
                JsonObject userObj = new JsonObject();
                userObj.addProperty("username", user.getUsername());
                userObj.addProperty("password", user.getPassword());
                userObj.addProperty("name", user.getName());
                usersArray.add(userObj);
            }

            root.add("users", usersArray);
            try (FileWriter writer = new FileWriter(filePath)) {
                gson.toJson(root, writer);
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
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

            if (root != null && root.has("users")) {
                JsonArray usersArray = root.getAsJsonArray("users");
                for (int i = 0; i < usersArray.size(); i++) {
                    JsonObject userObj = usersArray.get(i).getAsJsonObject();
                    User user = new User(
                            userObj.get("username").getAsString(),
                            userObj.get("password").getAsString(),
                            userObj.get("name").getAsString()
                    );
                    users.put(user.getUsername(), user);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    public static class User {
        private String username;
        private String password;
        private String name;

        public User(String username, String password, String name) {
            this.username = username;
            this.password = password;
            this.name = name;
        }

        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getName() { return name; }
    }

    public static class AuthResponse {
        private int statusCode;
        private String message;
        private String username;

        public AuthResponse(int statusCode, String message) {
            this.statusCode = statusCode;
            this.message = message;
            this.username = null;
        }

        public AuthResponse(int statusCode, String message, String username) {
            this.statusCode = statusCode;
            this.message = message;
            this.username = username;
        }

        public int getStatusCode() { return statusCode; }
        public String getMessage() { return message; }
        public String getUsername() { return username; }
        public boolean isSuccess() { return statusCode == 200 || statusCode == 201; }
    }
}
