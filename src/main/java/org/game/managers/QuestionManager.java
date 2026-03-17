package org.game.managers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class QuestionManager {
    private Map<String, Question> questions;
    private Map<String, List<Question>> questionsByCategory;
    private Map<String, List<Question>> questionsByDifficulty;
    private String filePath;
    private Gson gson;
    private Random random;


    public QuestionManager(String filePath) {
        this.filePath = filePath;
        this.questions = new ConcurrentHashMap<>();
        this.questionsByCategory = new ConcurrentHashMap<>();
        this.questionsByDifficulty = new ConcurrentHashMap<>();
        this.gson = new Gson();
        this.random = new Random();
        if (this.filePath != null) {
            loadFromFile();
        }
    }

    public Question getRandomQuestion() {
        if (questions.isEmpty()) {
            return null;
        }
        List<Question> list = new ArrayList<>(questions.values());
        return list.get(random.nextInt(list.size()));
    }

    public Question getRandomQuestion(String value, String filterType) {
        List<Question> filtered = null;

        if ("category".equalsIgnoreCase(filterType)) {
            filtered = questionsByCategory.get(value); // catch from map
        } else if ("difficulty".equalsIgnoreCase(filterType)) {
            filtered = questionsByDifficulty.get(value);
        }

        if (filtered == null || filtered.isEmpty()) {
            return null;
        }

        return filtered.get(random.nextInt(filtered.size()));
    }

    public Question getRandomQuestionByBoth(String category, String difficulty) {
        List<Question> categoryQuestions = questionsByCategory.get(category);
        if (categoryQuestions == null || categoryQuestions.isEmpty()) {
            return null;
        }

        List<Question> filtered = new ArrayList<>();
        for (Question q : categoryQuestions) {
            if (q.getDifficulty().equals(difficulty)) {
                filtered.add(q);
            }
        }

        if (filtered.isEmpty()) {
            return null;
        }
        return filtered.get(random.nextInt(filtered.size()));
    }

    public List<Question> getAllQuestions() {
        return new ArrayList<>(questions.values());
    }

    public Set<String> getCategories() {
        return new HashSet<>(questionsByCategory.keySet());
    }

    public Set<String> getDifficulties() {
        return new HashSet<>(questionsByDifficulty.keySet());
    }

    private void saveToFile() {
        try {
            Files.createDirectories(Paths.get(filePath).getParent());

            JsonObject root = new JsonObject();
            JsonArray questionsArray = new JsonArray();

            for (Question question : questions.values()) {
                JsonObject questionObj = new JsonObject();
                questionObj.addProperty("id", question.getId());
                questionObj.addProperty("text", question.getText());
                questionObj.addProperty("category", question.getCategory());
                questionObj.addProperty("difficulty", question.getDifficulty());

                JsonArray choicesArray = new JsonArray();
                for (String choice : question.getChoices()) {
                    choicesArray.add(choice);
                }
                questionObj.add("choices", choicesArray);
                questionObj.addProperty("correctAnswer", question.getCorrectAnswer());

                questionsArray.add(questionObj);
            }

            root.add("questions", questionsArray);

            try (FileWriter writer = new FileWriter(filePath)) {
                gson.toJson(root, writer);
            }
        } catch (IOException e) {
            System.err.println("Error saving questions: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return;
            }

            String content = new String(Files.readAllBytes(Paths.get(filePath))); // read file
            JsonObject root = gson.fromJson(content, JsonObject.class); // convert it as json

            if (root != null && root.has("questions")) { // validate it exists and it there questions
                JsonArray questionsArray = root.getAsJsonArray("questions"); // loop to retrive each obj as json to can deal with
                for (int i = 0; i < questionsArray.size(); i++) {
                    JsonObject questionObj = questionsArray.get(i).getAsJsonObject();

                    List<String> choices = new ArrayList<>();  // i need to keep choises here for QuestionBuild
                    JsonArray choicesArray = questionObj.getAsJsonArray("choices");
                    for (int j = 0; j < choicesArray.size(); j++) {
                        choices.add(choicesArray.get(j).getAsString()); // loop to retrive each obj as json to can deal with
                    } // for loop ended here each quesion has multi choise

                    Question question = new Question(
                            questionObj.get("id").getAsString(),
                            questionObj.get("text").getAsString(),
                            questionObj.get("category").getAsString(),
                            questionObj.get("difficulty").getAsString(),
                            choices,
                            questionObj.get("correctAnswer").getAsString()
                    );

                    questions.put(question.getId(), question);
                    questionsByCategory.computeIfAbsent(question.getCategory(), k -> new ArrayList<>()).add(question);
                    questionsByDifficulty.computeIfAbsent(question.getDifficulty(), k -> new ArrayList<>()).add(question);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading questions: " + e.getMessage());
        }
    }

    public static class Question {
        private String id;
        private String text;
        private String category;
        private String difficulty;
        private List<String> choices;
        private String correctAnswer;

        public Question(String id, String text, String category, String difficulty, List<String> choices, String correctAnswer) {
            this.id = id;
            this.text = text;
            this.category = category;
            this.difficulty = difficulty;
            this.choices = choices;
            this.correctAnswer = correctAnswer;
        }

        public String getId() { return id; }
        public String getText() { return text; }
        public String getCategory() { return category; }
        public String getDifficulty() { return difficulty; }
        public List<String> getChoices() { return choices; }
        public String getCorrectAnswer() { return correctAnswer; }
    }
}
