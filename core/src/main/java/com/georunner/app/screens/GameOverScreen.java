package com.georunner.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.georunner.app.GeoRunnerGame;
import com.georunner.app.model.AudioManager;
import com.georunner.app.model.Question;
import com.georunner.app.model.ScoreManager;
import com.georunner.app.model.SubjectCategory;

public class GameOverScreen implements Screen {
    private final GeoRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private final int finalScore;
    private final Question lastQuestion;
    private final String triviaMessage;
    private final boolean isNewRecord;
    private final int highScore;
    private float animTimer = 0f;

    public GameOverScreen(GeoRunnerGame game, int score, Question lastQuestion, String triviaMessage, SubjectCategory category) {
        this.game = game;
        this.finalScore = score;
        this.lastQuestion = lastQuestion;
        this.triviaMessage = triviaMessage != null ? triviaMessage : "";

        ScoreManager scoreManager = new ScoreManager();
        this.isNewRecord = scoreManager.saveScore(category, finalScore);
        this.highScore = scoreManager.getHighScore(category);

        this.camera = new OrthographicCamera();

        float aspectRatio = (float) Gdx.graphics.getHeight() / Math.max(1, Gdx.graphics.getWidth());
        float worldWidth = 480f;
        float worldHeight = worldWidth * Math.max(1.5f, aspectRatio);

        this.viewport = new FitViewport(worldWidth, worldHeight, camera);
        this.layout = new GlyphLayout();

        // Asegurar que la música de la partida se detenga al entrar a Game Over
        AudioManager.getInstance().stopMusic();
    }

    @Override
    public void show() {
        if (isNewRecord) {
            AudioManager.getInstance().playRecord();
        } else {
            AudioManager.getInstance().playGameOver();
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.BACK)) {
            AudioManager.getInstance().playClick();
            game.setScreen(new SubjectSelectScreen(game));
            dispose();
            return;
        }

        animTimer += delta;
        ScreenUtils.clear(0.12f, 0.04f, 0.06f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        float wWidth = viewport.getWorldWidth();
        float wHeight = viewport.getWorldHeight();

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        game.shapeRenderer.setColor(0.04f, 0.02f, 0.03f, 0.85f);
        game.shapeRenderer.rect(16, 16, wWidth - 32, wHeight - 32);

        game.shapeRenderer.setColor(0.22f, 0.07f, 0.1f, 0.95f);
        game.shapeRenderer.rect(20, 20, wWidth - 40, wHeight - 40);

        game.shapeRenderer.setColor(0.95f, 0.25f, 0.3f, 1f);
        game.shapeRenderer.rect(20, wHeight - 24, wWidth - 40, 4);

        game.shapeRenderer.end();

        game.batch.begin();

        game.titleFont.setColor(new Color(1f, 0.3f, 0.35f, 1f));
        drawCenteredTitleText("¡GAME OVER!", wHeight - 110f);

        if (isNewRecord) {
            float pulse = 0.8f + 0.2f * MathUtils.sin(animTimer * 8f);
            game.font.setColor(1f, 0.9f * pulse, 0.2f * pulse, 1f);
            drawCenteredFontText("¡NUEVO RECORD PERSONAL!", wHeight - 165f);
        }

        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("Puntos: " + finalScore + " (Récord: " + highScore + ")", wHeight - 215f);

        if (lastQuestion != null) {
            game.font.setColor(Color.WHITE);
            drawCenteredFontText("Correcta: " + lastQuestion.getCorrectAnswer(), wHeight - 275f);
        }

        game.font.setColor(Color.CYAN);
        drawCenteredFontText("DATO CURIOSO:", wHeight - 340f);

        game.smallFont.setColor(Color.LIGHT_GRAY);
        drawWrappedSmallText(triviaMessage, 40, wHeight - 390f, 400);

        float pulse = 0.8f + 0.2f * MathUtils.sin(animTimer * 5f);
        game.font.setColor(1f, 0.9f * pulse, 0.2f * pulse, 1f);
        drawCenteredFontText("¡TOCA PARA REINICIAR!", 120f);

        game.batch.end();

        if (Gdx.input.justTouched()) {
            AudioManager.getInstance().playClick();
            game.setScreen(new SubjectSelectScreen(game));
            dispose();
        }
    }

    private void drawCenteredTitleText(String text, float y) {
        layout.setText(game.titleFont, text);
        game.titleFont.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
    }

    private void drawCenteredFontText(String text, float y) {
        layout.setText(game.font, text);
        game.font.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
    }

    private void drawWrappedSmallText(String text, float x, float y, float targetWidth) {
        layout.setText(game.smallFont, text, Color.LIGHT_GRAY, targetWidth, 1, true);
        game.smallFont.draw(game.batch, layout, x, y);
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
