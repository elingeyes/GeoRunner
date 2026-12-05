package com.georunner.app.model;

public class Question {
    private final String statement;
    private final String[] options;
    private final int correctOptionIndex;

    public Question(String statement, String[] options, int correctOptionIndex) {
        this.statement = statement;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getStatement() {
        return statement;
    }

    public String[] getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public boolean isCorrect(int chosenIndex) {
        return chosenIndex == correctOptionIndex;
    }

    public String getCorrectAnswer() {
        if (options != null && correctOptionIndex >= 0 && correctOptionIndex < options.length) {
            return options[correctOptionIndex];
        }
        return "";
    }
}
