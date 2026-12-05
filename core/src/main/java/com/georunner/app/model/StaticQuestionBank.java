package com.georunner.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class StaticQuestionBank implements NativeQuestionProvider {

    private static class CountryData {
        final String country;
        final String capital;
        final String continent;

        CountryData(String country, String capital, String continent) {
            this.country = country;
            this.capital = capital;
            this.continent = continent;
        }
    }

    private final List<CountryData> countryList;
    private final Random random;

    public StaticQuestionBank() {
        random = new Random();
        countryList = new ArrayList<>();
        populateData();
    }

    private void populateData() {
        countryList.add(new CountryData("Francia", "París", "Europa"));
        countryList.add(new CountryData("España", "Madrid", "Europa"));
        countryList.add(new CountryData("Italia", "Roma", "Europa"));
        countryList.add(new CountryData("Alemania", "Berlín", "Europa"));
        countryList.add(new CountryData("Japón", "Tokio", "Asia"));
        countryList.add(new CountryData("China", "Pekín", "Asia"));
        countryList.add(new CountryData("India", "Nueva Delhi", "Asia"));
        countryList.add(new CountryData("Corea del Sur", "Seúl", "Asia"));
        countryList.add(new CountryData("Brasil", "Brasilia", "América"));
        countryList.add(new CountryData("Argentina", "Buenos Aires", "América"));
        countryList.add(new CountryData("México", "Ciudad de México", "América"));
        countryList.add(new CountryData("Canadá", "Ottawa", "América"));
        countryList.add(new CountryData("Perú", "Lima", "América"));
        countryList.add(new CountryData("Colombia", "Bogotá", "América"));
        countryList.add(new CountryData("Chile", "Santiago", "América"));
        countryList.add(new CountryData("Egipto", "El Cairo", "África"));
        countryList.add(new CountryData("Marruecos", "Rabat", "África"));
        countryList.add(new CountryData("Sudáfrica", "Pretoria", "África"));
        countryList.add(new CountryData("Australia", "Canberra", "Oceanía"));
        countryList.add(new CountryData("Nueva Zelanda", "Wellington", "Oceanía"));
        countryList.add(new CountryData("Grecia", "Atenas", "Europa"));
        countryList.add(new CountryData("Reino Unido", "Londres", "Europa"));
        countryList.add(new CountryData("Portugal", "Lisboa", "Europa"));
        countryList.add(new CountryData("Países Bajos", "Ámsterdam", "Europa"));
        countryList.add(new CountryData("Rusia", "Moscú", "Europa/Asia"));
        countryList.add(new CountryData("Turquía", "Ankara", "Europa/Asia"));
        countryList.add(new CountryData("Suiza", "Berna", "Europa"));
        countryList.add(new CountryData("Suecia", "Estocolmo", "Europa"));
        countryList.add(new CountryData("Noruega", "Oslo", "Europa"));
        countryList.add(new CountryData("Tailandia", "Bangkok", "Asia"));
    }

    @Override
    public void fetchNextQuestion(QuestionCallback callback) {
        int questionType = random.nextInt(3);
        CountryData target = countryList.get(random.nextInt(countryList.size()));

        String statement;
        String correctAnswer;
        List<String> wrongAnswers = new ArrayList<>();

        if (questionType == 0) {
            statement = "¿Cuál es la capital de " + target.country + "?";
            correctAnswer = target.capital;
            while (wrongAnswers.size() < 2) {
                String alt = countryList.get(random.nextInt(countryList.size())).capital;
                if (!alt.equals(correctAnswer) && !wrongAnswers.contains(alt)) {
                    wrongAnswers.add(alt);
                }
            }
        } else if (questionType == 1) {
            statement = "¿De qué país es capital " + target.capital + "?";
            correctAnswer = target.country;
            while (wrongAnswers.size() < 2) {
                String alt = countryList.get(random.nextInt(countryList.size())).country;
                if (!alt.equals(correctAnswer) && !wrongAnswers.contains(alt)) {
                    wrongAnswers.add(alt);
                }
            }
        } else {
            statement = "¿En qué continente se encuentra " + target.country + "?";
            correctAnswer = target.continent;
            String[] continents = new String[]{"Europa", "Asia", "América", "África", "Oceanía"};
            List<String> contList = new ArrayList<>();
            for (String cont : continents) {
                if (!cont.equals(correctAnswer)) {
                    contList.add(cont);
                }
            }
            Collections.shuffle(contList);
            wrongAnswers.add(contList.get(0));
            wrongAnswers.add(contList.get(1));
        }

        List<String> options = new ArrayList<>();
        options.add(correctAnswer);
        options.addAll(wrongAnswers);
        Collections.shuffle(options);

        int correctIndex = options.indexOf(correctAnswer);
        Question question = new Question(statement, options.toArray(new String[0]), correctIndex);
        callback.onSuccess(question);
    }

    @Override
    public void fetchTriviaForQuestion(Question question, TriviaCallback callback) {
        String trivia = "¡Dato Geográfico! La respuesta correcta era: " + question.getCorrectAnswer() + ". ¡Explora y aprende más sobre el mapa mundial!";
        callback.onSuccess(trivia);
    }

    @Override
    public boolean isAiAvailable() {
        return false;
    }

    @Override
    public SubjectCategory getCategory() {
        return SubjectCategory.GEOGRAPHY;
    }
}
