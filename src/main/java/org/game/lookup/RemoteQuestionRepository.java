package org.game.lookup;

import org.game.managers.QuestionManager;

import java.io.IOException;

// Welcome guys in Proxy Pattern !!!!!!!!!!!!
public class RemoteQuestionRepository extends QuestionManager {
    private LookupServerClient client;

    public RemoteQuestionRepository(LookupServerClient client) {
        super(null);
        this.client = client;
    }

    @Override
    public Question getRandomQuestion() {
        try {
            return client.getRandomQuestion();
        } catch (IOException e) {
            System.err.println("Error fetching random question: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Question getRandomQuestion(String value, String filterType) {
        try {
            return client.getRandomQuestion(value, filterType);
        } catch (IOException e) {
            System.err.println("Error fetching question by filter: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Question getRandomQuestionByBoth(String category, String difficulty) {
        try {
            return client.getRandomQuestionByBoth(category, difficulty);
        } catch (IOException e) {
            System.err.println("Error fetching question by both: " + e.getMessage());
            return null;
        }
    }
}
