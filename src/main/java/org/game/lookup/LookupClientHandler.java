package org.game.lookup;

import com.google.gson.Gson;
import org.game.managers.QuestionManager;

import java.io.*;
import java.net.Socket;

public class LookupClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private QuestionManager questionManager;
    private Gson gson;

    public LookupClientHandler(Socket socket, QuestionManager questionManager) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        this.questionManager = questionManager;
        this.gson = new Gson();
    }

    private void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleGetRandomQuestion() {
        QuestionManager.Question question = questionManager.getRandomQuestion();
        if (question != null) {
            String json = gson.toJson(question);
            sendResponse("200|" + json);
        } else {
            sendResponse("404|No questions available");
        }
    }

    private void handleGetRandomQuestionByFilter(String[] parts) {
        if (parts.length < 3) {
            sendResponse("400|Invalid format");
            return;
        }

        String filterType = parts[1];
        String value = parts[2];
        QuestionManager.Question question = questionManager.getRandomQuestion(value, filterType);
        if (question != null) {
            String json = gson.toJson(question);
            sendResponse("200|" + json);
        } else {
            sendResponse("404|No questions found");
        }
    }

    private void handleGetRandomQuestionByBoth(String[] parts) {
        if (parts.length < 3) {
            sendResponse("400|Invalid format");
            return;
        }

        String category = parts[1];
        String difficulty = parts[2];
        QuestionManager.Question question = questionManager.getRandomQuestionByBoth(category, difficulty);
        if (question != null) {
            String json = gson.toJson(question);
            sendResponse("200|" + json);
        } else {
            sendResponse("404|No questions found");
        }
    }

    private void sendResponse(String response) {
        out.println(response);
    }

    private void handleMessage(String msg) {
        String[] parts = msg.split("\\|");
        String command = parts[0].toUpperCase();

        switch (command) {
            case "GET_RANDOM_QUESTION":
                handleGetRandomQuestion();
                break;
            case "GET_RANDOM_QUESTION_BY_FILTER":
                handleGetRandomQuestionByFilter(parts);
                break;
            case "GET_RANDOM_QUESTION_BY_BOTH":
                handleGetRandomQuestionByBoth(parts);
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
