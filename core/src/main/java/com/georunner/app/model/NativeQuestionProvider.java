package com.georunner.app.model;

public interface NativeQuestionProvider {
    interface QuestionCallback {
        void onSuccess(Question question);
        void onError(Throwable throwable);
    }

    interface TriviaCallback {
        void onSuccess(String trivia);
        void onError(Throwable throwable);
    }

    void fetchNextQuestion(QuestionCallback callback);
    void fetchTriviaForQuestion(Question question, TriviaCallback callback);
    boolean isAiAvailable();
    SubjectCategory getCategory();
}
