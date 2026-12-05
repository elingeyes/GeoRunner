package com.georunner.app.lwjgl3;

import com.georunner.app.model.NativeQuestionProvider;
import com.georunner.app.model.Question;
import com.georunner.app.model.StaticQuestionBank;
import com.georunner.app.model.SubjectCategory;

public class DesktopQuestionProvider implements NativeQuestionProvider {
    private final StaticQuestionBank staticBank;

    public DesktopQuestionProvider() {
        this.staticBank = new StaticQuestionBank();
    }

    @Override
    public void fetchNextQuestion(QuestionCallback callback) {
        staticBank.fetchNextQuestion(callback);
    }

    @Override
    public void fetchTriviaForQuestion(Question question, TriviaCallback callback) {
        staticBank.fetchTriviaForQuestion(question, callback);
    }

    @Override
    public boolean isAiAvailable() {
        return false;
    }

    @Override
    public SubjectCategory getCategory() {
        return staticBank != null ? staticBank.getCategory() : SubjectCategory.GEOGRAPHY;
    }
}
