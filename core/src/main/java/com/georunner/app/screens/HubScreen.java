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

public class HubScreen implements Screen {
    private final GeoRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private final ScoreManager scoreManager;
    private float animTimer = 0f;

    private final float[] starX = new float[25];
    private final float[] starY = new float[25];

    public HubScreen(GeoRunnerGame game) {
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
            game.setScreen(new MainMenuScreen(game));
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

        // Botón de Flecha Atrás superior
        float backBtnX = 30f;
        float backBtnY = wHeight - 105f;
        game.shapeRenderer.setColor(0.2f, 0.35f, 0.55f, 1f);
        game.shapeRenderer.rect(backBtnX, backBtnY, 45f, 45f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(backBtnX, backBtnY, 45f, 3f);
        game.shapeRenderer.rect(backBtnX, backBtnY + 42f, 45f, 3f);

        // 3 Botones principales del Hub
        float btnW = wWidth - 90f;
        float btnH = 65f;
        float btnX = 45f;

        float btnY1 = wHeight - 280f;
        float btnY2 = btnY1 - btnH - 22f;
        float btnY3 = btnY2 - btnH - 22f;

        drawButtonBg(btnX, btnY1, btnW, btnH, new Color(0.15f, 0.6f, 0.35f, 1f));
        drawButtonBg(btnX, btnY2, btnW, btnH, new Color(0.15f, 0.45f, 0.75f, 1f));
        drawButtonBg(btnX, btnY3, btnW, btnH, new Color(0.6f, 0.25f, 0.6f, 1f));

        game.shapeRenderer.end();

        game.batch.begin();

        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("MENÚ PRINCIPAL", wHeight - 110f);

        game.font.setColor(Color.WHITE);
        drawCenteredFontText("Bienvenido, " + scoreManager.getPlayerName(), wHeight - 165f);

        // Texto del botón Atrás
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "<", backBtnX + 15f, backBtnY + 31f);

        // Textos de los botones
        drawButtonText("NUEVA PARTIDA", btnX + (btnW / 2f), btnY1 + 38f);
        drawButtonText("PERFIL Y ESTADISTICAS", btnX + (btnW / 2f), btnY2 + 38f);
        drawButtonText("RANKING DE PUNTAJES", btnX + (btnW / 2f), btnY3 + 38f);

        game.batch.end();

        // Detección de toque
        if (Gdx.input.justTouched()) {
            AudioManager.getInstance().playClick();
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            // Tocar botón Atrás superior
            if (touchPos.x >= backBtnX && touchPos.x <= backBtnX + 45f &&
                touchPos.y >= backBtnY && touchPos.y <= backBtnY + 45f) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
                return;
            }

            if (touchPos.x >= btnX && touchPos.x <= btnX + btnW) {
                if (touchPos.y >= btnY1 && touchPos.y <= btnY1 + btnH) {
                    game.setScreen(new SubjectSelectScreen(game));
                    dispose();
                } else if (touchPos.y >= btnY2 && touchPos.y <= btnY2 + btnH) {
                    game.setScreen(new ProfileScreen(game));
                    dispose();
                } else if (touchPos.y >= btnY3 && touchPos.y <= btnY3 + btnH) {
                    game.setScreen(new LeaderboardScreen(game));
                    dispose();
                }
            }
        }
    }

    private void drawButtonBg(float x, float y, float w, float h, Color color) {
        game.shapeRenderer.setColor(color);
        game.shapeRenderer.rect(x, y, w, h);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(x, y, w, 3);
        game.shapeRenderer.rect(x, y + h - 3, w, 3);
    }

    private void drawButtonText(String text, float centerX, float y) {
        layout.setText(game.font, text);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, text, centerX - (layout.width / 2f), y);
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
