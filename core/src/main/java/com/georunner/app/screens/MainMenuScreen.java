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

public class MainMenuScreen implements Screen {
    private final GeoRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private float animTimer = 0f;
    private boolean showInstructions = false;

    private final float[] starX = new float[30];
    private final float[] starY = new float[30];

    public MainMenuScreen(GeoRunnerGame game) {
        this.game = game;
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

        // Logo / Emblema superior
        float emblemY = wHeight - 110f;
        game.shapeRenderer.setColor(0.15f, 0.6f, 0.95f, 1f);
        game.shapeRenderer.circle(wWidth / 2f, emblemY, 44f);
        game.shapeRenderer.setColor(0.25f, 0.85f, 0.45f, 1f);
        game.shapeRenderer.circle(wWidth / 2f - 9f, emblemY + 6f, 18f);
        game.shapeRenderer.circle(wWidth / 2f + 11f, emblemY - 8f, 14f);

        // Botón INICIAR
        float btnW = wWidth - 90f;
        float startBtnY = 150f;
        game.shapeRenderer.setColor(0.15f, 0.65f, 0.4f, 1f);
        game.shapeRenderer.rect(45f, startBtnY, btnW, 55f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(45f, startBtnY, btnW, 3f);
        game.shapeRenderer.rect(45f, startBtnY + 52f, btnW, 3f);

        // Botón ¿CÓMO JUGAR? debajo de INICIAR
        float howBtnY = 85f;
        game.shapeRenderer.setColor(0.18f, 0.35f, 0.65f, 1f);
        game.shapeRenderer.rect(45f, howBtnY, btnW, 45f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(45f, howBtnY, btnW, 3f);
        game.shapeRenderer.rect(45f, howBtnY + 42f, btnW, 3f);

        // Panel de instrucciones superior
        if (showInstructions) {
            game.shapeRenderer.setColor(0.08f, 0.12f, 0.22f, 0.96f);
            game.shapeRenderer.rect(30f, 250f, wWidth - 60f, 145f);
            game.shapeRenderer.setColor(Color.CYAN);
            game.shapeRenderer.rect(30f, 250f, wWidth - 60f, 2f);
            game.shapeRenderer.rect(30f, 395f, wWidth - 60f, 2f);
        }

        game.shapeRenderer.end();

        game.batch.begin();

        // Título en dos filas
        game.titleFont.getData().setScale(2.2f);
        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("GEORUNNER", emblemY - 70f);
        drawCenteredTitleText("EXPLORER", emblemY - 115f);

        // Subtítulo
        game.font.getData().setScale(1.3f);
        game.font.setColor(Color.CYAN);
        drawCenteredFontText("Viaje Educativo por el Mundo", emblemY - 160f);

        // Texto del Botón INICIAR
        float pulse = 0.8f + 0.2f * MathUtils.sin(animTimer * 5f);
        game.titleFont.getData().setScale(1.8f);
        game.titleFont.setColor(1f, 0.9f * pulse, 0.2f * pulse, 1f);
        layout.setText(game.titleFont, "INICIAR");
        game.titleFont.draw(game.batch, "INICIAR", (wWidth - layout.width) / 2f, startBtnY + 38f);

        // Texto del Botón ¿CÓMO JUGAR?
        game.font.getData().setScale(1.2f);
        game.font.setColor(Color.WHITE);
        layout.setText(game.font, "¿CÓMO JUGAR?");
        game.font.draw(game.batch, "¿CÓMO JUGAR?", (wWidth - layout.width) / 2f, howBtnY + 28f);

        // Instrucciones en el panel superior si están activas
        if (showInstructions) {
            game.smallFont.setColor(Color.YELLOW);
            drawCenteredSmallText("Instrucciones de juego:", 370f);
            game.smallFont.setColor(Color.WHITE);
            drawCenteredSmallText("- Inclina tu telefono a los lados para moverte.", 335f);
            drawCenteredSmallText("- Cruza la puerta con la respuesta correcta.", 305f);
            drawCenteredSmallText("- En PC usa las Flechas / A-D o toques.", 275f);
        }

        game.batch.end();

        // Detección de toques con retroalimentación de clic garantizada
        if (Gdx.input.justTouched()) {
            AudioManager.getInstance().playClick();
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            if (touchPos.x >= 45f && touchPos.x <= wWidth - 45f) {
                // Tocar INICIAR
                if (touchPos.y >= startBtnY && touchPos.y <= startBtnY + 55f) {
                    game.setScreen(new HubScreen(game));
                    dispose();
                }
                // Tocar ¿CÓMO JUGAR?
                else if (touchPos.y >= howBtnY && touchPos.y <= howBtnY + 45f) {
                    showInstructions = !showInstructions;
                }
            }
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

    private void drawCenteredSmallText(String text, float y) {
        layout.setText(game.smallFont, text);
        game.smallFont.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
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
