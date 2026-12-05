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
import com.georunner.app.model.ControlMode;
import com.georunner.app.model.ScoreManager;

public class ControlSettingsScreen implements Screen {
    private final GeoRunnerGame game;
    private final Screen returnScreen;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private final ScoreManager scoreManager;
    private ControlMode currentMode;
    private float animTimer = 0f;

    private final float[] starX = new float[25];
    private final float[] starY = new float[25];

    public ControlSettingsScreen(GeoRunnerGame game) {
        this(game, null);
    }

    public ControlSettingsScreen(GeoRunnerGame game, Screen returnScreen) {
        this.game = game;
        this.returnScreen = returnScreen;
        this.scoreManager = new ScoreManager();
        this.currentMode = scoreManager.getControlMode();
        if (this.currentMode == null) {
            this.currentMode = ControlMode.TILT;
        }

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
        if (!(returnScreen instanceof GameScreen)) {
            AudioManager.getInstance().playMenuMusic();
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.BACK)) {
            AudioManager.getInstance().playClick();
            if (returnScreen != null) {
                if (!(returnScreen instanceof GameScreen)) {
                    AudioManager.getInstance().playMenuMusic();
                } else {
                    AudioManager.getInstance().stopMusic();
                }
                game.setScreen(returnScreen);
            } else {
                game.setScreen(new SubjectSelectScreen(game));
            }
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

        // Fondo contenedor
        game.shapeRenderer.setColor(0.04f, 0.05f, 0.08f, 0.85f);
        game.shapeRenderer.rect(16, 16, wWidth - 32, wHeight - 32);

        game.shapeRenderer.setColor(0.1f, 0.14f, 0.24f, 0.95f);
        game.shapeRenderer.rect(20, 20, wWidth - 40, wHeight - 40);

        game.shapeRenderer.setColor(0.95f, 0.75f, 0.2f, 1f);
        game.shapeRenderer.rect(20, wHeight - 24, wWidth - 40, 4);

        // 4 Botones de Modo de Control
        float cardH = 48f;
        float spacing = 10f;
        float startY = wHeight - 195f;

        float cardX = 45f;
        float cardW = wWidth - 90f;

        float cardY1 = startY;
        float cardY2 = cardY1 - cardH - spacing;
        float cardY3 = cardY2 - cardH - spacing;
        float cardY4 = cardY3 - cardH - spacing;

        drawControlCard(cardX, cardY1, cardW, cardH, ControlMode.TILT);
        drawControlCard(cardX, cardY2, cardW, cardH, ControlMode.TOUCH);
        drawControlCard(cardX, cardY3, cardW, cardH, ControlMode.INK);
        drawControlCard(cardX, cardY4, cardW, cardH, ControlMode.KEYBOARD);

        // 3 Botones de Toggle de Audio
        float audioY1 = cardY4 - 48f;
        float audioY2 = audioY1 - 42f;
        float audioY3 = audioY2 - 42f;

        boolean sfxOn = AudioManager.getInstance().isSoundEnabled();
        boolean menuMusicOn = AudioManager.getInstance().isMenuMusicEnabled();
        boolean gameMusicOn = AudioManager.getInstance().isGameMusicEnabled();

        drawToggleCard(cardX, audioY1, cardW, 36f, sfxOn);
        drawToggleCard(cardX, audioY2, cardW, 36f, menuMusicOn);
        drawToggleCard(cardX, audioY3, cardW, 36f, gameMusicOn);

        // Botón Continuar
        float btnY = 35f;
        game.shapeRenderer.setColor(0.15f, 0.7f, 0.35f, 1f);
        game.shapeRenderer.rect(cardX, btnY, cardW, 48f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(cardX, btnY, cardW, 3f);
        game.shapeRenderer.rect(cardX, btnY + 45f, cardW, 3f);

        game.shapeRenderer.end();

        game.batch.begin();

        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("AJUSTES Y AUDIO", wHeight - 80f);

        game.font.setColor(Color.WHITE);
        drawCenteredFontText("Configura tus controles y volumen", wHeight - 118f);

        drawCardText(ControlMode.TILT.getDisplayName(), cardY1 + 31f, currentMode == ControlMode.TILT, cardX, cardW);
        drawCardText(ControlMode.TOUCH.getDisplayName(), cardY2 + 31f, currentMode == ControlMode.TOUCH, cardX, cardW);
        drawCardText(ControlMode.INK.getDisplayName(), cardY3 + 31f, currentMode == ControlMode.INK, cardX, cardW);
        drawCardText(ControlMode.KEYBOARD.getDisplayName(), cardY4 + 31f, currentMode == ControlMode.KEYBOARD, cardX, cardW);

        // Textos Botones Audio
        drawCardText("Efectos de Sonido: " + (sfxOn ? "SI" : "NO"), audioY1 + 24f, sfxOn, cardX, cardW);
        drawCardText("Musica de Menús: " + (menuMusicOn ? "SI" : "NO"), audioY2 + 24f, menuMusicOn, cardX, cardW);
        drawCardText("Musica de Partida: " + (gameMusicOn ? "SI" : "NO"), audioY3 + 24f, gameMusicOn, cardX, cardW);

        // Texto Botón Continuar
        layout.setText(game.titleFont, "CONTINUAR");
        game.titleFont.setColor(Color.WHITE);
        game.titleFont.draw(game.batch, "CONTINUAR", (wWidth - layout.width) / 2f, btnY + 31f);

        game.batch.end();

        // Detección de toque
        if (Gdx.input.justTouched()) {
            AudioManager.getInstance().playClick();
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            if (touchPos.x >= cardX && touchPos.x <= cardX + cardW) {
                if (touchPos.y >= cardY1 && touchPos.y <= cardY1 + cardH) {
                    currentMode = ControlMode.TILT;
                    scoreManager.setControlMode(currentMode);
                } else if (touchPos.y >= cardY2 && touchPos.y <= cardY2 + cardH) {
                    currentMode = ControlMode.TOUCH;
                    scoreManager.setControlMode(currentMode);
                } else if (touchPos.y >= cardY3 && touchPos.y <= cardY3 + cardH) {
                    currentMode = ControlMode.INK;
                    scoreManager.setControlMode(currentMode);
                } else if (touchPos.y >= cardY4 && touchPos.y <= cardY4 + cardH) {
                    currentMode = ControlMode.KEYBOARD;
                    scoreManager.setControlMode(currentMode);
                } else if (touchPos.y >= audioY1 && touchPos.y <= audioY1 + 36f) {
                    AudioManager.getInstance().setSoundEnabled(!sfxOn);
                } else if (touchPos.y >= audioY2 && touchPos.y <= audioY2 + 36f) {
                    AudioManager.getInstance().setMenuMusicEnabled(!menuMusicOn);
                } else if (touchPos.y >= audioY3 && touchPos.y <= audioY3 + 36f) {
                    AudioManager.getInstance().setGameMusicEnabled(!gameMusicOn);
                } else if (touchPos.y >= btnY && touchPos.y <= btnY + 48f) {
                    if (returnScreen != null) {
                        if (!(returnScreen instanceof GameScreen)) {
                            AudioManager.getInstance().playMenuMusic();
                        } else {
                            AudioManager.getInstance().stopMusic();
                        }
                        game.setScreen(returnScreen);
                    } else {
                        game.setScreen(new SubjectSelectScreen(game));
                    }
                    dispose();
                }
            }
        }
    }

    private void drawControlCard(float x, float y, float w, float h, ControlMode mode) {
        boolean isSelected = (currentMode == mode);
        if (isSelected) {
            game.shapeRenderer.setColor(0.25f, 0.6f, 0.85f, 1f);
        } else {
            game.shapeRenderer.setColor(0.15f, 0.2f, 0.35f, 1f);
        }
        game.shapeRenderer.rect(x, y, w, h);

        game.shapeRenderer.setColor(isSelected ? Color.CYAN : Color.GOLD);
        game.shapeRenderer.rect(x, y, w, 2.5f);
        game.shapeRenderer.rect(x, y + h - 2.5f, w, 2.5f);
    }

    private void drawToggleCard(float x, float y, float w, float h, boolean isOn) {
        if (isOn) {
            game.shapeRenderer.setColor(0.15f, 0.45f, 0.35f, 1f);
        } else {
            game.shapeRenderer.setColor(0.35f, 0.15f, 0.2f, 1f);
        }
        game.shapeRenderer.rect(x, y, w, h);

        game.shapeRenderer.setColor(isOn ? Color.GREEN : Color.GRAY);
        game.shapeRenderer.rect(x, y, w, 2f);
        game.shapeRenderer.rect(x, y + h - 2f, w, 2f);
    }

    private void drawCardText(String text, float y, boolean isSelected, float cardX, float cardW) {
        layout.setText(game.font, text);
        float posX = cardX + (cardW - layout.width) / 2f;
        game.font.setColor(isSelected ? Color.YELLOW : Color.WHITE);
        game.font.draw(game.batch, text, posX, y);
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
