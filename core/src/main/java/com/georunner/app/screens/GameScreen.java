package com.georunner.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.georunner.app.GeoRunnerGame;
import com.georunner.app.model.ControlMode;
import com.georunner.app.model.NativeQuestionProvider;
import com.georunner.app.model.Question;
import com.georunner.app.model.ScoreManager;
import com.georunner.app.model.SubjectCategory;

import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {
    private final GeoRunnerGame game;
    private final SubjectCategory category;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;

    // Posición y física del personaje
    private float playerX = 240f;
    private final float playerY = 120f;
    private final float playerRadius = 22f;
    private float animTimer = 0f;

    // Puntos para renderizar el trazo de escritura en pantalla (Modo INK)
    private final List<Vector3> userStrokePoints = new ArrayList<>();
    private boolean isDrawingStroke = false;

    // Estado de pausa
    private boolean isPaused = false;

    // Física y avance progresivo del muro y la carretera
    private final float INITIAL_SPEED = 105f;
    private final float MAX_SPEED = 340f;
    private float wallY = 900f;
    private float speed = INITIAL_SPEED;
    private float roadAnimY = 0f;
    private int score = 0;
    private int level = 1;
    private boolean hasEvaluatedWall = false;
    private boolean isGameOverPending = false;

    // Estrellas decorativas de fondo adaptables
    private final float[] starX = new float[30];
    private final float[] starY = new float[30];
    private final float[] starSpeed = new float[30];

    private Question currentQuestion = null;
    private boolean isLoadingQuestion = false;

    public GameScreen(GeoRunnerGame game) {
        this(game, SubjectCategory.GEOGRAPHY);
    }

    public GameScreen(GeoRunnerGame game, SubjectCategory category) {
        this.game = game;
        this.category = category != null ? category : SubjectCategory.GEOGRAPHY;
        this.camera = new OrthographicCamera();

        float aspectRatio = (float) Gdx.graphics.getHeight() / Math.max(1, Gdx.graphics.getWidth());
        float worldWidth = 480f;
        float worldHeight = worldWidth * Math.max(1.5f, aspectRatio);

        this.viewport = new FitViewport(worldWidth, worldHeight, camera);
        this.layout = new GlyphLayout();

        wallY = worldHeight + 100f;
        initStars(worldWidth, worldHeight);
        loadNextQuestion();
    }

    private void initStars(float wWidth, float wHeight) {
        for (int i = 0; i < starX.length; i++) {
            starX[i] = MathUtils.random(0, wWidth);
            starY[i] = MathUtils.random(0, wHeight);
            starSpeed[i] = MathUtils.random(25f, 70f);
        }
    }

    private void loadNextQuestion() {
        isLoadingQuestion = true;
        game.questionProvider.fetchNextQuestion(new NativeQuestionProvider.QuestionCallback() {
            @Override
            public void onSuccess(Question question) {
                currentQuestion = question;
                isLoadingQuestion = false;
            }

            @Override
            public void onError(Throwable throwable) {
                isLoadingQuestion = false;
            }
        });
    }

    @Override
    public void show() {
        if (!isPaused) {
            com.georunner.app.model.AudioManager.getInstance().playGameMusic();
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.BACK)) {
            if (!isPaused) {
                isPaused = true;
                com.georunner.app.model.AudioManager.getInstance().pauseMusic();
            } else {
                game.setScreen(new SubjectSelectScreen(game));
                dispose();
            }
            return;
        }

        animTimer += delta;
        ScreenUtils.clear(0.05f, 0.06f, 0.12f, 1f);

        handlePauseInput();

        updateInput(delta);
        if (!isPaused) {
            updatePhysics(delta);
        }

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        renderSpaceEnvironment(delta);
        renderRoadAndTerrain(delta);
        renderWallAndPortals();
        renderGeoExplorerPlayer();
        renderStrokeTrail();
        renderUI();
    }

    private void handlePauseInput() {
        if (Gdx.input.justTouched()) {
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            float wWidth = viewport.getWorldWidth();
            float wHeight = viewport.getWorldHeight();
            float bannerH = 135f;
            float bannerY = wHeight - bannerH - 10f;
            float pauseBtnX = wWidth - 65f;
            float pauseBtnY = bannerY + bannerH - 50f;

            if (!isPaused && touchPos.x >= pauseBtnX && touchPos.x <= pauseBtnX + 40f &&
                touchPos.y >= pauseBtnY && touchPos.y <= pauseBtnY + 45f) {
                com.georunner.app.model.AudioManager.getInstance().playClick();
                isPaused = true;
                com.georunner.app.model.AudioManager.getInstance().pauseMusic();
                return;
            }

            if (isPaused) {
                float menuW = 320f;
                float menuH = 300f;
                float menuX = (wWidth - menuW) / 2f;
                float menuY = (wHeight - menuH) / 2f;

                if (touchPos.x >= menuX + 30f && touchPos.x <= menuX + menuW - 30f &&
                    touchPos.y >= menuY + 180f && touchPos.y <= menuY + 225f) {
                    com.georunner.app.model.AudioManager.getInstance().playClick();
                    isPaused = false;
                    com.georunner.app.model.AudioManager.getInstance().resumeMusic();
                } else if (touchPos.x >= menuX + 30f && touchPos.x <= menuX + menuW - 30f &&
                           touchPos.y >= menuY + 115f && touchPos.y <= menuY + 160f) {
                    com.georunner.app.model.AudioManager.getInstance().playClick();
                    com.georunner.app.model.AudioManager.getInstance().pauseMusic();
                    game.setScreen(new ControlSettingsScreen(game, this));
                    dispose();
                } else if (touchPos.x >= menuX + 30f && touchPos.x <= menuX + menuW - 30f &&
                           touchPos.y >= menuY + 50f && touchPos.y <= menuY + 95f) {
                    com.georunner.app.model.AudioManager.getInstance().playClick();
                    game.setScreen(new SubjectSelectScreen(game));
                    dispose();
                }
            }
        }
    }

    private float currentVelocityX = 0f;

    private void updateInput(float delta) {
        if (isPaused) return;

        ScoreManager scoreManager = new ScoreManager();
        ControlMode mode = scoreManager.getControlMode();
        if (mode == null) mode = ControlMode.TILT;

        switch (mode) {
            case INK:
                if (Gdx.input.isTouched()) {
                    isDrawingStroke = true;
                    Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                    viewport.unproject(touchPos);
                    userStrokePoints.add(touchPos);
                    if (game.digitalInkProvider != null) {
                        game.digitalInkProvider.addPoint(touchPos.x, touchPos.y, System.currentTimeMillis());
                    }
                } else if (isDrawingStroke) {
                    isDrawingStroke = false;
                    if (game.digitalInkProvider != null) {
                        game.digitalInkProvider.finishStroke(letter -> {
                            if ("A".equalsIgnoreCase(letter)) {
                                playerX = 85f;
                            } else if ("B".equalsIgnoreCase(letter)) {
                                playerX = 235f;
                            } else if ("C".equalsIgnoreCase(letter)) {
                                playerX = 390f;
                            }
                        });
                    }
                    userStrokePoints.clear();
                }
                break;

            case TILT:
                float accelX = Gdx.input.getAccelerometerX();
                float maxTiltAccel = 2.0f;
                float normTilt = MathUtils.clamp(-accelX / maxTiltAccel, -1.0f, 1.0f);
                if (Math.abs(normTilt) < 0.04f) normTilt = 0f;
                currentVelocityX = MathUtils.lerp(currentVelocityX, normTilt * 450f, 18f * delta);
                playerX += currentVelocityX * delta;
                break;

            case TOUCH:
                if (Gdx.input.isTouched()) {
                    Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                    viewport.unproject(touchPos);
                    if (touchPos.x < 240f) {
                        playerX -= 450f * delta;
                    } else {
                        playerX += 450f * delta;
                    }
                }
                break;

            case KEYBOARD:
            default:
                if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
                    playerX -= 450f * delta;
                }
                if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
                    playerX += 450f * delta;
                }
                break;
        }

        if (playerX < 35f) playerX = 35f;
        if (playerX > 445f) playerX = 445f;
    }

    private void updatePhysics(float delta) {
        if (isGameOverPending || isPaused) return;

        if (speed < MAX_SPEED) {
            speed += delta * 1.8f;
        }

        wallY -= speed * delta;
        roadAnimY = (roadAnimY - speed * delta) % 60f;

        if (!hasEvaluatedWall && wallY <= playerY + 25f && wallY >= playerY - 25f) {
            hasEvaluatedWall = true;
            evaluateDoorCollision();
        }

        if (wallY < 10f) {
            wallY = viewport.getWorldHeight() + 80f;
            hasEvaluatedWall = false;
            loadNextQuestion();
        }
    }

    private void evaluateDoorCollision() {
        if (currentQuestion == null) return;

        int chosenDoor = -1;
        if (playerX >= 20f && playerX <= 150f) {
            chosenDoor = 0;
        } else if (playerX >= 165f && playerX <= 305f) {
            chosenDoor = 1;
        } else if (playerX >= 320f && playerX <= 460f) {
            chosenDoor = 2;
        }

        if (chosenDoor != -1 && currentQuestion.isCorrect(chosenDoor)) {
            score += 10;
            level++;
            com.georunner.app.model.AudioManager.getInstance().playCorrect();
            if (speed < MAX_SPEED) {
                speed += 12f;
            }
        } else {
            com.georunner.app.model.AudioManager.getInstance().playWrong();
            isGameOverPending = true;
            final Question failedQuestion = currentQuestion;
            game.questionProvider.fetchTriviaForQuestion(failedQuestion, new NativeQuestionProvider.TriviaCallback() {
                @Override
                public void onSuccess(String trivia) {
                    game.setScreen(new GameOverScreen(game, score, failedQuestion, trivia, category));
                    dispose();
                }

                @Override
                public void onError(Throwable throwable) {
                    game.setScreen(new GameOverScreen(game, score, failedQuestion, "¡Sigue explorando y respondiendo!", category));
                    dispose();
                }
            });
        }
    }

    private void renderSpaceEnvironment(float delta) {
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float wWidth = viewport.getWorldWidth();
        float wHeight = viewport.getWorldHeight();

        game.shapeRenderer.setColor(0.04f, 0.05f, 0.1f, 1f);
        game.shapeRenderer.rect(0, 0, wWidth, wHeight);

        for (int i = 0; i < starX.length; i++) {
            starY[i] -= starSpeed[i] * delta;
            if (starY[i] < 0) {
                starY[i] = wHeight;
                starX[i] = MathUtils.random(0, wWidth);
            }
            float brightness = 0.5f + 0.5f * MathUtils.sin(animTimer * 4f + i);
            game.shapeRenderer.setColor(brightness, brightness, 1f, 0.8f);
            game.shapeRenderer.circle(starX[i], starY[i], 1.8f);
        }

        game.shapeRenderer.end();
    }

    private void renderRoadAndTerrain(float delta) {
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float wHeight = viewport.getWorldHeight();

        game.shapeRenderer.setColor(0.07f, 0.09f, 0.15f, 1f);
        game.shapeRenderer.rect(0, 0, 15, wHeight);
        game.shapeRenderer.rect(465, 0, 15, wHeight);

        game.shapeRenderer.setColor(0.12f, 0.14f, 0.22f, 1f);
        game.shapeRenderer.rect(15, 0, 450, wHeight);

        game.shapeRenderer.setColor(0.95f, 0.65f, 0.15f, 1f);
        game.shapeRenderer.rect(12, 0, 5, wHeight);
        game.shapeRenderer.rect(463, 0, 5, wHeight);

        game.shapeRenderer.setColor(0.2f, 0.26f, 0.38f, 0.6f);
        for (float y = roadAnimY; y < wHeight; y += 70f) {
            if (y > 0) {
                game.shapeRenderer.rect(15, y, 450, 3f);
            }
        }

        game.shapeRenderer.setColor(0.25f, 0.35f, 0.5f, 1f);
        game.shapeRenderer.rect(160, 0, 4, wHeight);
        game.shapeRenderer.rect(315, 0, 4, wHeight);

        game.shapeRenderer.end();
    }

    private void renderWallAndPortals() {
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float portalH = 68f; // Muros y portales de mayor altura para albergar texto multilínea
        game.shapeRenderer.setColor(0.03f, 0.03f, 0.05f, 0.85f);
        game.shapeRenderer.rect(15, wallY - 12, 450, portalH);

        game.shapeRenderer.setColor(0.35f, 0.12f, 0.18f, 1f);
        game.shapeRenderer.rect(15, wallY, 450, portalH);

        game.shapeRenderer.setColor(0.85f, 0.7f, 0.2f, 1f);
        game.shapeRenderer.rect(15, wallY + portalH - 4f, 450, 4);

        drawPortalGate(20, wallY, 130, portalH, new Color(0.1f, 0.65f, 0.35f, 1f), new Color(0.3f, 0.95f, 0.55f, 1f));
        drawPortalGate(165, wallY, 140, portalH, new Color(0.12f, 0.45f, 0.85f, 1f), new Color(0.4f, 0.75f, 1f, 1f));
        drawPortalGate(320, wallY, 140, portalH, new Color(0.85f, 0.2f, 0.25f, 1f), new Color(1f, 0.5f, 0.55f, 1f));

        game.shapeRenderer.end();

        if (currentQuestion != null && currentQuestion.getOptions() != null) {
            game.batch.begin();
            game.font.setColor(Color.WHITE);

            String[] opts = currentQuestion.getOptions();
            ScoreManager sm = new ScoreManager();
            boolean isInkMode = sm.getControlMode() == ControlMode.INK;

            if (opts.length > 0) drawTextInPortal((isInkMode ? "A) " : "") + opts[0], 20, wallY, 130, portalH);
            if (opts.length > 1) drawTextInPortal((isInkMode ? "B) " : "") + opts[1], 165, wallY, 140, portalH);
            if (opts.length > 2) drawTextInPortal((isInkMode ? "C) " : "") + opts[2], 320, wallY, 140, portalH);

            game.batch.end();
        }
    }

    private void drawPortalGate(float x, float y, float w, float h, Color fillColor, Color glowColor) {
        game.shapeRenderer.setColor(fillColor);
        game.shapeRenderer.rect(x, y, w, h);

        game.shapeRenderer.setColor(glowColor);
        game.shapeRenderer.rect(x, y, 8, h);
        game.shapeRenderer.rect(x + w - 8, y, 8, h);
        game.shapeRenderer.rect(x, y, w, 3);
        game.shapeRenderer.rect(x, y + h - 3, w, 3);
    }

    private void renderGeoExplorerPlayer() {
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float propPulse = 4f * MathUtils.sin(animTimer * 15f);
        game.shapeRenderer.setColor(0.95f, 0.5f, 0.1f, 0.85f);
        game.shapeRenderer.triangle(
            playerX - 10f, playerY - 12f,
            playerX + 10f, playerY - 12f,
            playerX, playerY - 32f - propPulse
        );
        game.shapeRenderer.setColor(1f, 0.9f, 0.3f, 1f);
        game.shapeRenderer.triangle(
            playerX - 6f, playerY - 12f,
            playerX + 6f, playerY - 12f,
            playerX, playerY - 22f - propPulse
        );

        game.shapeRenderer.setColor(0.03f, 0.03f, 0.05f, 0.6f);
        game.shapeRenderer.ellipse(playerX - playerRadius, playerY - playerRadius - 5, playerRadius * 2, playerRadius * 1.2f);

        float ringOrbitX = 6f * MathUtils.cos(animTimer * 3f);
        game.shapeRenderer.setColor(0.2f, 0.85f, 1f, 0.7f);
        game.shapeRenderer.ellipse(playerX - playerRadius - 4 + ringOrbitX, playerY - 3, (playerRadius + 4) * 2, 7f);

        game.shapeRenderer.setColor(0.08f, 0.55f, 0.85f, 1f);
        game.shapeRenderer.circle(playerX, playerY, playerRadius);

        game.shapeRenderer.setColor(0.25f, 0.8f, 0.4f, 1f);
        game.shapeRenderer.circle(playerX - 4f, playerY + 3f, 7f);
        game.shapeRenderer.circle(playerX + 5f, playerY - 4f, 5f);

        game.shapeRenderer.setColor(0.95f, 0.8f, 0.2f, 0.9f);
        game.shapeRenderer.rect(playerX - 10f, playerY + 2f, 20f, 6f);

        game.shapeRenderer.end();
    }

    private void renderStrokeTrail() {
        if (!userStrokePoints.isEmpty()) {
            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            game.shapeRenderer.setColor(Color.YELLOW);
            for (Vector3 pt : userStrokePoints) {
                game.shapeRenderer.circle(pt.x, pt.y, 4f);
            }
            game.shapeRenderer.end();
        }
    }

    private void renderUI() {
        float wWidth = viewport.getWorldWidth();
        float wHeight = viewport.getWorldHeight();
        float bannerH = 135f; // Banner de preguntas más alto para albergar texto en varias líneas sin cortes
        float bannerY = wHeight - bannerH - 10f;

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        game.shapeRenderer.setColor(0.04f, 0.05f, 0.08f, 0.8f);
        game.shapeRenderer.rect(15, bannerY - 5, 450, bannerH + 5);

        game.shapeRenderer.setColor(0.09f, 0.13f, 0.24f, 0.95f);
        game.shapeRenderer.rect(15, bannerY, 450, bannerH);

        game.shapeRenderer.setColor(0.95f, 0.75f, 0.2f, 1f);
        game.shapeRenderer.rect(15, bannerY + bannerH, 450, 4);

        // Botón de Pausa [||]
        float pauseBtnX = wWidth - 65f;
        float pauseBtnY = bannerY + bannerH - 50f;
        game.shapeRenderer.setColor(0.2f, 0.35f, 0.55f, 1f);
        game.shapeRenderer.rect(pauseBtnX, pauseBtnY, 40f, 45f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(pauseBtnX, pauseBtnY, 40f, 3f);
        game.shapeRenderer.rect(pauseBtnX, pauseBtnY + 42f, 40f, 3f);

        if (isPaused) {
            // Fondo oscuro semitransparente de pausa
            game.shapeRenderer.setColor(0f, 0f, 0f, 0.75f);
            game.shapeRenderer.rect(0, 0, wWidth, wHeight);

            // Menú central de pausa
            float menuW = 320f;
            float menuH = 300f;
            float menuX = (wWidth - menuW) / 2f;
            float menuY = (wHeight - menuH) / 2f;

            game.shapeRenderer.setColor(0.1f, 0.14f, 0.26f, 1f);
            game.shapeRenderer.rect(menuX, menuY, menuW, menuH);
            game.shapeRenderer.setColor(Color.GOLD);
            game.shapeRenderer.rect(menuX, menuY + menuH - 4f, menuW, 4f);

            // 3 Botones del Menú de Pausa
            drawPauseButtonBg(menuX + 30f, menuY + 180f, menuW - 60f, 45f, new Color(0.15f, 0.6f, 0.35f, 1f));
            drawPauseButtonBg(menuX + 30f, menuY + 115f, menuW - 60f, 45f, new Color(0.15f, 0.4f, 0.7f, 1f));
            drawPauseButtonBg(menuX + 30f, menuY + 50f, menuW - 60f, 45f, new Color(0.7f, 0.2f, 0.25f, 1f));
        }

        game.shapeRenderer.end();

        game.batch.begin();

        // Nivel y Puntos
        game.titleFont.setColor(Color.GOLD);
        game.titleFont.draw(game.batch, "Niv." + level + " | Pts: " + score, 25, bannerY + bannerH - 15f);

        // Enunciado de la Pregunta en FUENTE GIGANTE MULTILÍNEA
        game.titleFont.getData().setScale(1.55f);
        game.titleFont.setColor(Color.WHITE);
        if (isLoadingQuestion || currentQuestion == null) {
            game.titleFont.draw(game.batch, "Consultando radar...", 25, bannerY + bannerH - 55f);
        } else {
            layout.setText(game.titleFont, currentQuestion.getStatement(), Color.WHITE, 350f, Align.left, true);
            game.titleFont.draw(game.batch, layout, 25, bannerY + bannerH - 48f);
        }
        game.titleFont.getData().setScale(1.8f);

        // Texto del botón pausa [ || ] centrado
        layout.setText(game.font, "||");
        float pauseTextX = pauseBtnX + (40f - layout.width) / 2f;
        float pauseTextY = pauseBtnY + (45f + layout.height) / 2f;
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "||", pauseTextX, pauseTextY);

        if (isPaused) {
            float menuW = 320f;
            float menuH = 300f;
            float menuX = (wWidth - menuW) / 2f;
            float menuY = (wHeight - menuH) / 2f;

            game.titleFont.setColor(Color.GOLD);
            layout.setText(game.titleFont, "JUEGO PAUSADO");
            game.titleFont.draw(game.batch, "JUEGO PAUSADO", menuX + (menuW - layout.width) / 2f, menuY + menuH - 30f);

            float b1Y = menuY + 180f;
            float b2Y = menuY + 115f;
            float b3Y = menuY + 50f;
            float bH = 45f;
            float bW = menuW - 60f;
            float bX = menuX + 30f;

            game.font.setColor(Color.WHITE);
            drawCenteredButtonText("Reanudar", bX, b1Y, bW, bH);
            drawCenteredButtonText("Controles", bX, b2Y, bW, bH);
            drawCenteredButtonText("Salir", bX, b3Y, bW, bH);
        }

        game.batch.end();
    }

    private void drawPauseButtonBg(float x, float y, float w, float h, Color color) {
        game.shapeRenderer.setColor(color);
        game.shapeRenderer.rect(x, y, w, h);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(x, y, w, 3);
        game.shapeRenderer.rect(x, y + h - 3, w, 3);
    }

    private void drawCenteredButtonText(String text, float boxX, float boxY, float boxW, float boxH) {
        layout.setText(game.font, text);
        float posX = boxX + (boxW - layout.width) / 2f;
        float posY = boxY + (boxH + layout.height) / 2f;
        game.font.draw(game.batch, text, posX, posY);
    }

    private void drawTextInPortal(String text, float x, float y, float width, float height) {
        // Formato multinea multilinea automático para que opciones largas bajen de renglón y no sobrepasen la puerta
        layout.setText(game.font, text, Color.WHITE, width - 10f, Align.center, true);
        float posX = x + 5f;
        float posY = y + (height + layout.height) / 2f;
        game.font.draw(game.batch, layout, posX, posY);
    }

    @Override
    public void resize(int width, int height) {
        float aspectRatio = (float) height / Math.max(1, width);
        float worldWidth = 480f;
        float worldHeight = worldWidth * Math.max(1.5f, aspectRatio);
        viewport.setWorldSize(worldWidth, worldHeight);
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {}
}
