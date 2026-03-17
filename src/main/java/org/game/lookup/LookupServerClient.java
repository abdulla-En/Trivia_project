package org.game.lookup;

import com.google.gson.Gson;
import org.game.managers.QuestionManager;

import java.io.*;
import java.net.Socket;

public class LookupServerClient {
    private String host;
    private int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Gson gson;

    public LookupServerClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.gson = new Gson();
    }

    public void connect() throws IOException {
        this.socket = new Socket(host, port);
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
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

    public QuestionManager.Question getRandomQuestion() throws IOException {
        out.println("GET_RANDOM_QUESTION");
        String response = in.readLine();
        return parseResponse(response);
    }

    public QuestionManager.Question getRandomQuestion(String value, String filterType) throws IOException {
        out.println("GET_RANDOM_QUESTION_BY_FILTER|" + filterType + "|" + value);
        String response = in.readLine();
        return parseResponse(response);
    }

    public QuestionManager.Question getRandomQuestionByBoth(String category, String difficulty) throws IOException {
        out.println("GET_RANDOM_QUESTION_BY_BOTH|" + category + "|" + difficulty);
        String response = in.readLine();
        return parseResponse(response);
    }

    private QuestionManager.Question parseResponse(String response) {
        if (response == null) {
            return null;
        }

        String[] parts = response.split("\\|", 2);
        if (parts.length < 2) {
            return null;
        }

        String statusCode = parts[0];
        String data = parts[1];

        if ("200".equals(statusCode)) {
            try {
                return gson.fromJson(data, QuestionManager.Question.class);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}
