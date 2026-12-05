package com.georunner.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.georunner.app.GeoRunnerGame;
import com.georunner.app.model.AudioManager;
import com.georunner.app.model.ScoreManager;
import com.georunner.app.model.SubjectCategory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardScreen implements Screen {
    private final GeoRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private final ScoreManager scoreManager;
    private float animTimer = 0f;

    private final float[] starX = new float[25];
    private final float[] starY = new float[25];

    private static class ScoreEntry implements Comparable<ScoreEntry> {
        final String subjectName;
        final int score;

        ScoreEntry(String subjectName, int score) {
            this.subjectName = subjectName;
            this.score = score;
        }

        @Override
        public int compareTo(ScoreEntry other) {
            return Integer.compare(other.score, this.score);
        }
    }

    public LeaderboardScreen(GeoRunnerGame game) {
        this.game = game;
        this.scoreManager = new ScoreManager();
        this.camera = new OrthographicCamera();

        float aspectRatio = (float) Gdx.graphics.getHeight() / Math.max(1, Gdx.graphics.getWidth());
        float worldWidth = 480f;
        float worldHeight = worldWidth * Math.max(1.5f, aspectRatio);

        this.viewport = new FitViewport(worldWidth, worldHeight, camera);
        this.layout = new GlyphLayout();

        for (int i = 0; i < starX.length; i++) {
            starX[i] = MathUtils.random(0, worldWidth);
            starY[i] = MathUtils.random(0, worldHeight);
        }
    }

    @Override
    public void show() {
        AudioManager.getInstance().playMenuMusic();
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.BACK)) {
            AudioManager.getInstance().playClick();
            game.setScreen(new HubScreen(game));
            dispose();
            return;
        }

        animTimer += delta;
        ScreenUtils.clear(0.05f, 0.06f, 0.12f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        float wWidth = viewport.getWorldWidth();
        float wHeight = viewport.getWorldHeight();

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < starX.length; i++) {
            float blink = 0.4f + 0.6f * MathUtils.sin(animTimer * 3f + i);
            game.shapeRenderer.setColor(blink, blink, 1f, 0.8f);
            game.shapeRenderer.circle(starX[i], starY[i], 1.8f);
        }

        // Contenedor principal
        game.shapeRenderer.setColor(0.04f, 0.05f, 0.08f, 0.85f);
        game.shapeRenderer.rect(16, 16, wWidth - 32, wHeight - 32);

        game.shapeRenderer.setColor(0.1f, 0.14f, 0.24f, 0.95f);
        game.shapeRenderer.rect(20, 20, wWidth - 40, wHeight - 40);

        game.shapeRenderer.setColor(0.95f, 0.75f, 0.2f, 1f);
        game.shapeRenderer.rect(20, wHeight - 24, wWidth - 40, 4);

        // Botón de Flecha Atrás en la esquina superior izquierda
        float backBtnX = 30f;
        float backBtnY = wHeight - 105f;
        game.shapeRenderer.setColor(0.2f, 0.35f, 0.55f, 1f);
        game.shapeRenderer.rect(backBtnX, backBtnY, 45f, 45f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(backBtnX, backBtnY, 45f, 3f);
        game.shapeRenderer.rect(backBtnX, backBtnY + 42f, 45f, 3f);

        // Botón Volver inferior
        float btnW = wWidth - 90f;
        float btnH = 50f;
        float btnX = 45f;
        float btnY = 50f;

        game.shapeRenderer.setColor(0.6f, 0.2f, 0.25f, 1f);
        game.shapeRenderer.rect(btnX, btnY, btnW, btnH);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(btnX, btnY, btnW, 3f);
        game.shapeRenderer.rect(btnX, btnY + btnH - 3f, btnW, 3f);

        game.shapeRenderer.end();

        game.batch.begin();

        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("RANKING DE PUNTAJES", wHeight - 90f);

        game.font.setColor(Color.WHITE);
        drawCenteredFontText("Mejores marcas ordenadas", wHeight - 140f);

        // Texto del botón Atrás
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "<", backBtnX + 15f, backBtnY + 31f);

        // Calcular puntaje total acumulado
        int totalScore = scoreManager.getHighScore(SubjectCategory.GEOGRAPHY) +
                         scoreManager.getHighScore(SubjectCategory.MATH) +
                         scoreManager.getHighScore(SubjectCategory.HISTORY) +
                         scoreManager.getHighScore(SubjectCategory.SCIENCE) +
                         scoreManager.getHighScore(SubjectCategory.LANGUAGE);

        game.font.setColor(Color.YELLOW);
        drawCenteredFontText("Puntaje Total Global: " + totalScore + " pts", wHeight - 185f);

        List<ScoreEntry> entries = new ArrayList<>();
        entries.add(new ScoreEntry("Geografía", scoreManager.getHighScore(SubjectCategory.GEOGRAPHY)));
        entries.add(new ScoreEntry("Matemáticas", scoreManager.getHighScore(SubjectCategory.MATH)));
        entries.add(new ScoreEntry("Historia", scoreManager.getHighScore(SubjectCategory.HISTORY)));
        entries.add(new ScoreEntry("Ciencias Naturales", scoreManager.getHighScore(SubjectCategory.SCIENCE)));
        entries.add(new ScoreEntry("Lenguaje y Lit.", scoreManager.getHighScore(SubjectCategory.LANGUAGE)));
        Collections.sort(entries);

        float startY = wHeight - 235f;
        float rowH = 40f;
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry entry = entries.get(i);
            drawRankRow((i + 1) + ". " + entry.subjectName, entry.score, startY - (rowH * i));
        }

        // Texto Volver
        layout.setText(game.font, "VOLVER AL MENÚ");
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "VOLVER AL MENÚ", (wWidth - layout.width) / 2f, btnY + 32f);

        game.batch.end();

        if (Gdx.input.justTouched()) {
            AudioManager.getInstance().playClick();
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            // Tocar botón Atrás superior
            if (touchPos.x >= backBtnX && touchPos.x <= backBtnX + 45f &&
                touchPos.y >= backBtnY && touchPos.y <= backBtnY + 45f) {
                game.setScreen(new HubScreen(game));
                dispose();
                return;
            }

            if (touchPos.x >= btnX && touchPos.x <= btnX + btnW &&
                touchPos.y >= btnY && touchPos.y <= btnY + btnH) {
                game.setScreen(new HubScreen(game));
                dispose();
            }
        }
    }

    private void drawRankRow(String rankTitle, int score, float y) {
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, rankTitle, 50f, y);
        game.font.setColor(Color.GREEN);
        game.font.draw(game.batch, score + " pts", 340f, y);
    }

    private void drawCenteredTitleText(String text, float y) {
        layout.setText(game.titleFont, text);
        game.titleFont.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
    }

    private void drawCenteredFontText(String text, float y) {
        layout.setText(game.font, text);
        game.font.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
    }

    @Override
    public void resize(int width, int height) {
        float aspectRatio = (float) height / Math.max(1, width);
        float worldWidth = 480f;
        float worldHeight = worldWidth * Math.max(1.5f, aspectRatio);
        viewport.setWorldSize(worldWidth, worldHeight);
        viewport.update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {}
}
