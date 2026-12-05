package com.georunner.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class SubjectQuestionBank implements NativeQuestionProvider {
    private final SubjectCategory category;
    private final Random random;
    private final Set<String> askedStatements = new HashSet<>();

    public SubjectQuestionBank(SubjectCategory category) {
        this.category = category != null ? category : SubjectCategory.GEOGRAPHY;
        this.random = new Random();
    }

    @Override
    public void fetchNextQuestion(QuestionCallback callback) {
        Question q = null;
        int maxAttempts = 100;
        int attempts = 0;

        while (attempts < maxAttempts) {
            switch (category) {
                case MATH:
                    q = generateMathQuestion();
                    break;
                case HISTORY:
                    q = generateHistoryQuestion();
                    break;
                case SCIENCE:
                    q = generateScienceQuestion();
                    break;
                case LANGUAGE:
                    q = generateLanguageQuestion();
                    break;
                case GEOGRAPHY:
                default:
                    q = generateGeographyQuestion();
                    break;
            }

            if (q != null && !askedStatements.contains(q.getStatement())) {
                askedStatements.add(q.getStatement());
                break;
            }
            attempts++;
        }

        // Si se agotaron los intentos (se hicieron todas las preguntas), reiniciar memoria de la partida
        if (q == null || attempts >= maxAttempts) {
            askedStatements.clear();
            if (q == null) {
                q = generateGeographyQuestion();
            }
        }

        callback.onSuccess(q);
    }

    private Question generateMathQuestion() {
        int type = random.nextInt(5);
        String statement;
        int correctAnswer;
        List<Integer> wrong = new ArrayList<>();

        if (type == 0) { // Multiplicación
            int a = random.nextInt(12) + 3;
            int b = random.nextInt(12) + 3;
            statement = "¿Cuánto es " + a + " x " + b + "?";
            correctAnswer = a * b;
            while (wrong.size() < 2) {
                int alt = correctAnswer + random.nextInt(17) - 8;
                if (alt != correctAnswer && alt > 0 && !wrong.contains(alt)) wrong.add(alt);
            }
        } else if (type == 1) { // Suma
            int a = random.nextInt(150) + 25;
            int b = random.nextInt(120) + 15;
            statement = "¿Cuánto es " + a + " + " + b + "?";
            correctAnswer = a + b;
            while (wrong.size() < 2) {
                int alt = correctAnswer + random.nextInt(25) - 12;
                if (alt != correctAnswer && alt > 0 && !wrong.contains(alt)) wrong.add(alt);
            }
        } else if (type == 2) { // Resta
            int a = random.nextInt(150) + 50;
            int b = random.nextInt(a - 10) + 5;
            statement = "¿Cuánto es " + a + " - " + b + "?";
            correctAnswer = a - b;
            while (wrong.size() < 2) {
                int alt = correctAnswer + random.nextInt(21) - 10;
                if (alt != correctAnswer && alt >= 0 && !wrong.contains(alt)) wrong.add(alt);
            }
        } else if (type == 3) { // División exacta
            int b = random.nextInt(9) + 2;
            int multiplier = random.nextInt(12) + 3;
            int a = b * multiplier;
            statement = "¿Cuánto es " + a + " / " + b + "?";
            correctAnswer = multiplier;
            while (wrong.size() < 2) {
                int alt = correctAnswer + random.nextInt(9) - 4;
                if (alt != correctAnswer && alt > 0 && !wrong.contains(alt)) wrong.add(alt);
            }
        } else { // Porcentaje simple
            int base = (random.nextInt(10) + 1) * 10;
            int percent = (random.nextInt(4) + 1) * 10;
            statement = "¿Cuánto es el " + percent + "% de " + base + "?";
            correctAnswer = (base * percent) / 100;
            while (wrong.size() < 2) {
                int alt = correctAnswer + random.nextInt(7) - 3;
                if (alt != correctAnswer && alt >= 0 && !wrong.contains(alt)) wrong.add(alt);
            }
        }

        List<String> options = new ArrayList<>();
        options.add(String.valueOf(correctAnswer));
        for (int w : wrong) options.add(String.valueOf(w));
        Collections.shuffle(options);

        int correctIndex = options.indexOf(String.valueOf(correctAnswer));
        return new Question(statement, options.toArray(new String[0]), correctIndex);
    }

    private Question generateHistoryQuestion() {
        String[][] historyPool = {
            {"¿En qué año comenzó la Segunda Guerra Mundial?", "1939", "1914", "1945"},
            {"¿En qué año terminó la Segunda Guerra Mundial?", "1945", "1939", "1918"},
            {"¿En qué año comenzó la Primera Guerra Mundial?", "1914", "1939", "1905"},
            {"¿En qué año terminó la Primera Guerra Mundial?", "1918", "1945", "1925"},
            {"¿Qué civilización construyó Machu Picchu?", "Inca", "Maya", "Azteca"},
            {"¿Quién descubrió América en 1492?", "Cristóbal Colón", "Hernán Cortés", "Vasco da Gama"},
            {"¿En qué país se originaron los Juegos Olímpicos antiguos?", "Grecia", "Roma", "Egipto"},
            {"¿Quién fue el primer emperador romano?", "Augusto", "Julio César", "Nerón"},
            {"¿Qué muro cayó en 1989 marcando el fin de la Guerra Fría?", "Muro de Berlín", "Gran Muralla", "Muro de Adriano"},
            {"¿En qué año llegó el hombre a la Luna?", "1969", "1959", "1975"},
            {"¿Qué revolución histórica comenzó en Francia en 1789?", "Revolución Francesa", "Revolución Industrial", "Revolución Rusa"},
            {"¿Quién pintó la Mona Lisa?", "Leonardo da Vinci", "Miguel Ángel", "Pablo Picasso"},
            {"¿Qué imperio construyó el Coliseo de Roma?", "Imperio Romano", "Imperio Griego", "Imperio Bizantino"},
            {"¿Quién fue el famoso rey de Egipto cuya tumba se halló intacta?", "Tutankamón", "Ramsés II", "Cleopatra"},
            {"¿Quién fue el libertador de varios países de América del Sur?", "Simón Bolívar", "José de San Martín", "Miguel Hidalgo"},
            {"¿En qué país ocurrió la Revolución Industrial?", "Reino Unido", "Francia", "Estados Unidos"},
            {"¿Quién escribió la Declaración de Independencia de EE. UU.?", "Thomas Jefferson", "George Washington", "Benjamin Franklin"},
            {"¿Qué civilización mesoamericana construyó Chichén Itzá?", "Maya", "Inca", "Zapoteca"},
            {"¿Qué famoso conquistador lideró la caída del Imperio Azteca?", "Hernán Cortés", "Francisco Pizarro", "Diego de Almagro"},
            {"¿Qué famoso conquistador lideró la caída del Imperio Inca?", "Francisco Pizarro", "Hernán Cortés", "Pedro de Valdivia"},
            {"¿Quién fue el primer presidente de los Estados Unidos?", "George Washington", "Abraham Lincoln", "Thomas Jefferson"},
            {"¿Qué invento de Johannes Gutenberg revolucionó la lectura?", "La Imprenta", "El Telégrafo", "La Brújula"},
            {"¿En qué año cayó el Imperio Romano de Occidente?", "476 d.C.", "1453 d.C.", "300 d.C."},
            {"¿En qué país se construyeron las Pirámides de Guiza?", "Egipto", "Sudán", "Irak"},
            {"¿Quién lideró la independencia de la India mediante la no violencia?", "Mahatma Gandhi", "Jawaharlal Nehru", "Indira Gandhi"},
            {"¿Qué conflicto se libró entre el Norte y el Sur de EE. UU.?", "Guerra Secesión", "Guerra de Independencia", "Guerra Hispano-Estadounidense"},
            {"¿Qué cultura antigua utilizaba la escritura jeroglífica?", "Egipcia", "Romana", "Fenicia"},
            {"¿Quién fue la última reina del Antiguo Egipto?", "Cleopatra", "Nefertiti", "Hatshepsut"},
            {"¿Qué acontecimiento dio inicio a la Edad Moderna en 1453?", "Caída de Constantinopla", "Descubrimiento de América", "Reforma Protestante"},
            {"¿Quién propuso la teoría heliocéntrica del sistema solar?", "Nicolás Copérnico", "Galileo Galilei", "Isaac Newton"}
        };

        int idx = random.nextInt(historyPool.length);
        String[] item = historyPool[idx];
        String statement = item[0];
        String correct = item[1];
        List<String> options = new ArrayList<>();
        options.add(correct);
        options.add(item[2]);
        options.add(item[3]);
        Collections.shuffle(options);
        return new Question(statement, options.toArray(new String[0]), options.indexOf(correct));
    }

    private Question generateScienceQuestion() {
        String[][] sciencePool = {
            {"¿Cuál es el planeta más cercano al Sol?", "Mercurio", "Venus", "Marte"},
            {"¿Qué gas absorben las plantas durante la fotosíntesis?", "Dióxido de carbono", "Oxígeno", "Nitrógeno"},
            {"¿Cuál es el órgano más grande del cuerpo humano?", "Piel", "Hígado", "Cerebro"},
            {"¿Cuántos huesos tiene el cuerpo humano adulto?", "206", "180", "250"},
            {"¿Qué estado de la materia es el agua al congelarse?", "Sólido", "Líquido", "Gaseoso"},
            {"¿Cuál es el centro de nuestro sistema solar?", "Sol", "Tierra", "Júpiter"},
            {"¿Qué elemento químico tiene el símbolo 'O'?", "Oxígeno", "Oro", "Osmio"},
            {"¿Cuál es la velocidad de la luz en el vacío (aprox.)?", "300,000 km/s", "150,000 km/s", "1,200 km/h"},
            {"¿Cuál es el planeta más grande del sistema solar?", "Júpiter", "Saturno", "Neptuno"},
            {"¿Qué fuerza nos mantiene pegados a la Tierra?", "Gravedad", "Magnetismo", "Fricción"},
            {"¿Qué célula del cuerpo transporta oxígeno en la sangre?", "Glóbulos rojos", "Glóbulos blancos", "Plaquetas"},
            {"¿Qué planeta es conocido como el 'Planeta Rojo'?", "Marte", "Jupiter", "Venus"},
            {"¿Cuál es el metal líquido a temperatura ambiente?", "Mercurio", "Plomo", "Cobre"},
            {"¿Qué gas es indispensable para la respiración humana?", "Oxígeno", "Hidrógeno", "Helio"},
            {"¿Cuál es el animal terrestre más rápido del mundo?", "Guepardo", "León", "Antílope"},
            {"¿Qué parte de la célula contiene el ADN?", "Núcleo", "Citoplasma", "Membrana"},
            {"¿Qué científico formuló las leyes del movimiento y gravedad?", "Isaac Newton", "Albert Einstein", "Nikola Tesla"},
            {"¿Cuál es el mineral más duro de la naturaleza?", "Diamante", "Cuarzo", "Rubí"},
            {"¿Qué tipo de energía proviene del Sol?", "Energía Solar", "Energía Eólica", "Energía Geotérmica"},
            {"¿Cómo se llama el proceso de cambio de líquido a gas?", "Evaporación", "Condensación", "Sublimación"},
            {"¿Qué elemento tiene el símbolo químico 'Fe'?", "Hierro", "Fósforo", "Flúor"},
            {"¿Qué sistema del cuerpo se encarga de digerir alimentos?", "Sistema Digestivo", "Sistema Respiratorio", "Sistema Nervioso"},
            {"¿Cuál es el mamífero más grande del mundo?", "Ballena azul", "Elefante", "Tiburón ballena"},
            {"¿Qué planeta tiene los anillos más visibles?", "Saturno", "Urano", "Júpiter"},
            {"¿Qué instrumento mide la temperatura?", "Termómetro", "Barómetro", "Anemómetro"},
            {"¿Qué tipo de animal es una rana?", "Anfibio", "Reptil", "Mamífero"},
            {"¿Qué tipo de estrella es el Sol?", "Enana amarilla", "Gigante roja", "Supernova"},
            {"¿Qué rama de la ciencia estudia las plantas?", "Botánica", "Zoología", "Geología"},
            {"¿Qué partícula atómica tiene carga negativa?", "Electrón", "Protón", "Neutrón"},
            {"¿Qué gas es el más abundante en la atmósfera terrestre?", "Nitrógeno", "Oxígeno", "Argón"}
        };

        int idx = random.nextInt(sciencePool.length);
        String[] item = sciencePool[idx];
        String statement = item[0];
        String correct = item[1];
        List<String> options = new ArrayList<>();
        options.add(correct);
        options.add(item[2]);
        options.add(item[3]);
        Collections.shuffle(options);
        return new Question(statement, options.toArray(new String[0]), options.indexOf(correct));
    }

    private Question generateLanguageQuestion() {
        String[][] languagePool = {
            {"¿Cuál es el antónimo de la palabra 'alegre'?", "Triste", "Feliz", "Contento"},
            {"¿Cuál de las siguientes palabras está escrita correctamente?", "Zanahoria", "Sanahoria", "Zanahora"},
            {"¿Quién escribió la novela 'Don Quijote de la Mancha'?", "Miguel de Cervantes", "Gabriel García Márquez", "Pablo Neruda"},
            {"¿Qué categoría gramatical es la palabra 'rápidamente'?", "Adverbio", "Sustantivo", "Adjetivo"},
            {"¿Cuál es el sinónimo de la palabra 'rápido'?", "Veloz", "Lento", "Pesado"},
            {"¿Qué signo de puntuación se usa para indicar una pausa breve?", "Coma", "Punto", "Signo de interrogación"},
            {"¿Cuál es el plural de la palabra 'lápiz'?", "Lápices", "Lápizs", "Lápiceses"},
            {"¿Qué parte de la oración nombra personas, animales o cosas?", "Sustantivo", "Verbo", "Adjetivo"},
            {"¿Qué palabra es un verbo en infinitivo?", "Cantar", "Canto", "Cantado"},
            {"¿Cuál es el antónimo de 'construir'?", "Destruir", "Fabricar", "Crear"},
            {"¿Qué tipo de palabra es 'árbol' según su acentuación?", "Grave", "Aguda", "Esdrújula"},
            {"¿Qué tipo de palabra es 'canción' según su acentuación?", "Aguda", "Grave", "Esdrújula"},
            {"¿Qué tipo de palabra es 'música' según su acentuación?", "Esdrújula", "Aguda", "Grave"},
            {"¿Cuál es el sinónimo de 'bonito'?", "Hermoso", "Feo", "Oscuro"},
            {"¿Qué obra escribió Gabriel García Márquez?", "Cien años de soledad", "La Odisea", "Ficciones"},
            {"¿Cómo se llama la figura literaria que compara dos cosas?", "Símil / Comparación", "Metáfora", "Hipérbole"},
            {"¿Qué figura literaria exagera una realidad?", "Hipérbole", "Metáfora", "Personificación"},
            {"¿Qué tipo de oración expresa una duda?", "Dubitativa", "Imperativa", "Enunciativa"},
            {"¿Qué signo se utiliza al principio y fin de una pregunta?", "Signos de interrogación", "Comillas", "Puntos suspensivos"},
            {"¿Cuál es el sujeto en 'El perro corre en el parque'?", "El perro", "En el parque", "Corre"},
            {"¿Cuál es el núcleo del predicado en una oración?", "El Verbo", "El Sustantivo", "El Adjetivo"},
            {"¿Qué palabra contiene un diptongo?", "Tierra", "Feo", "Poeta"},
            {"¿Qué palabra contiene un hiato?", "Poeta", "Cielo", "Agua"},
            {"¿Cuál es el prefijo que significa 'antes de'?", "Pre-", "Re-", "Sub-"},
            {"¿Cuál es el sufijo que indica profesión u oficio?", "-dor / -ista", "-ción", "-mente"},
            {"¿Qué tipo de pronombre es 'nosotros'?", "Personal", "Posesivo", "Demonstrativo"},
            {"¿Cómo se llaman las palabras que suenan igual pero tienen diferente significado?", "Homófonas", "Sinónimas", "Antónimas"},
            {"¿Quién escribió 'Cien años de soledad'?", "Gabriel García Márquez", "Mario Vargas Llosa", "Jorge Luis Borges"},
            {"¿Qué género literario abarca poemas y versos?", "Lírico", "Narrativo", "Dramático"},
            {"¿Qué género literario abarca obras escritas para teatro?", "Dramático", "Lírico", "Narrativo"}
        };

        int idx = random.nextInt(languagePool.length);
        String[] item = languagePool[idx];
        String statement = item[0];
        String correct = item[1];
        List<String> options = new ArrayList<>();
        options.add(correct);
        options.add(item[2]);
        options.add(item[3]);
        Collections.shuffle(options);
        return new Question(statement, options.toArray(new String[0]), options.indexOf(correct));
    }

    private Question generateGeographyQuestion() {
        String[][] countryData = {
            {"Francia", "París", "Europa"},
            {"España", "Madrid", "Europa"},
            {"Italia", "Roma", "Europa"},
            {"Alemania", "Berlín", "Europa"},
            {"Japón", "Tokio", "Asia"},
            {"China", "Pekín", "Asia"},
            {"India", "Nueva Delhi", "Asia"},
            {"Corea del Sur", "Seúl", "Asia"},
            {"Brasil", "Brasilia", "América"},
            {"Argentina", "Buenos Aires", "América"},
            {"México", "Ciudad de México", "América"},
            {"Canadá", "Ottawa", "América"},
            {"Perú", "Lima", "América"},
            {"Colombia", "Bogotá", "América"},
            {"Chile", "Santiago", "América"},
            {"Egipto", "El Cairo", "África"},
            {"Marruecos", "Rabat", "África"},
            {"Sudáfrica", "Pretoria", "África"},
            {"Australia", "Canberra", "Oceanía"},
            {"Nueva Zelanda", "Wellington", "Oceanía"},
            {"Grecia", "Atenas", "Europa"},
            {"Reino Unido", "Londres", "Europa"},
            {"Portugal", "Lisboa", "Europa"},
            {"Países Bajos", "Ámsterdam", "Europa"},
            {"Rusia", "Moscú", "Europa/Asia"},
            {"Turquía", "Ankara", "Europa/Asia"},
            {"Suiza", "Berna", "Europa"},
            {"Suecia", "Estocolmo", "Europa"},
            {"Noruega", "Oslo", "Europa"},
            {"Tailandia", "Bangkok", "Asia"}
        };

        int questionType = random.nextInt(3);
        int targetIdx = random.nextInt(countryData.length);
        String[] target = countryData[targetIdx];

        String statement;
        String correctAnswer;
        List<String> wrongAnswers = new ArrayList<>();

        if (questionType == 0) {
            statement = "¿Cuál es la capital de " + target[0] + "?";
            correctAnswer = target[1];
            while (wrongAnswers.size() < 2) {
                String alt = countryData[random.nextInt(countryData.length)][1];
                if (!alt.equals(correctAnswer) && !wrongAnswers.contains(alt)) {
                    wrongAnswers.add(alt);
                }
            }
        } else if (questionType == 1) {
            statement = "¿De qué país es capital " + target[1] + "?";
            correctAnswer = target[0];
            while (wrongAnswers.size() < 2) {
                String alt = countryData[random.nextInt(countryData.length)][0];
                if (!alt.equals(correctAnswer) && !wrongAnswers.contains(alt)) {
                    wrongAnswers.add(alt);
                }
            }
        } else {
            statement = "¿En qué continente se encuentra " + target[0] + "?";
            correctAnswer = target[2];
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
        return new Question(statement, options.toArray(new String[0]), correctIndex);
    }

    @Override
    public void fetchTriviaForQuestion(Question question, TriviaCallback callback) {
        String trivia = "¡Dato educativo! La respuesta correcta era: " + question.getCorrectAnswer() + ". ¡Sigue aprendiendo y explorando nuevas materias!";
        callback.onSuccess(trivia);
    }

    @Override
    public boolean isAiAvailable() {
        return false;
    }

    @Override
    public SubjectCategory getCategory() {
        return category;
    }
}
