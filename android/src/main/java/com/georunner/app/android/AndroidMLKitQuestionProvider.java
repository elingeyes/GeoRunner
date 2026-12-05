package com.georunner.app.android;

import android.content.Context;
import com.georunner.app.model.NativeQuestionProvider;
import com.georunner.app.model.Question;
import com.georunner.app.model.SubjectCategory;
import com.georunner.app.model.SubjectQuestionBank;

public class AndroidMLKitQuestionProvider implements NativeQuestionProvider {
    private SubjectQuestionBank questionBank;
    private SubjectCategory currentCategory = SubjectCategory.GEOGRAPHY;

    public AndroidMLKitQuestionProvider(Context context) {
        this.questionBank = new SubjectQuestionBank(currentCategory);
    }

    @Override
    public void fetchNextQuestion(QuestionCallback callback) {
        if (questionBank == null) {
            questionBank = new SubjectQuestionBank(currentCategory);
        }
        questionBank.fetchNextQuestion(callback);
    }

    @Override
    public void fetchTriviaForQuestion(Question question, TriviaCallback callback) {
        if (questionBank == null) {
            questionBank = new SubjectQuestionBank(currentCategory);
        }
        questionBank.fetchTriviaForQuestion(question, callback);
    }

    @Override
    public boolean isAiAvailable() {
        return false; // Utiliza el generador algorítmico dinámico en tiempo real
    }

    @Override
    public SubjectCategory getCategory() {
        return currentCategory;
    }
}
