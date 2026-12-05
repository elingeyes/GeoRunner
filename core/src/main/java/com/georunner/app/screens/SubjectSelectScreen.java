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
import com.georunner.app.model.SubjectCategory;
import com.georunner.app.model.SubjectQuestionBank;

public class SubjectSelectScreen implements Screen {
    private final GeoRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private float animTimer = 0f;

    private final float[] starX = new float[25];
    private final float[] starY = new float[25];

    public SubjectSelectScreen(GeoRunnerGame game) {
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

        // Fondo contenedor principal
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

        // 5 Tarjetas de Materias
        float cardH = 68f;
        float spacing = 18f;
        float startY = wHeight - 250f;

        float cardX = 30f;
        float cardW = wWidth - 60f;

        float cardY1 = startY;
        float cardY2 = cardY1 - cardH - spacing;
        float cardY3 = cardY2 - cardH - spacing;
        float cardY4 = cardY3 - cardH - spacing;
        float cardY5 = cardY4 - cardH - spacing;

        drawCardBgAndIcon(cardX, cardY1, cardW, cardH, new Color(0.1f, 0.5f, 0.3f, 1f), SubjectCategory.GEOGRAPHY, "Geografía");
        drawCardBgAndIcon(cardX, cardY2, cardW, cardH, new Color(0.15f, 0.4f, 0.7f, 1f), SubjectCategory.MATH, "Matemáticas");
        drawCardBgAndIcon(cardX, cardY3, cardW, cardH, new Color(0.6f, 0.2f, 0.3f, 1f), SubjectCategory.HISTORY, "Historia");
        drawCardBgAndIcon(cardX, cardY4, cardW, cardH, new Color(0.5f, 0.25f, 0.6f, 1f), SubjectCategory.SCIENCE, "Ciencias Naturales");
        drawCardBgAndIcon(cardX, cardY5, cardW, cardH, new Color(0.7f, 0.4f, 0.1f, 1f), SubjectCategory.LANGUAGE, "Lenguaje y Literatura");

        // Botón Configurar Controles en la parte inferior
        float btnY = 38f;
        game.shapeRenderer.setColor(0.18f, 0.35f, 0.65f, 1f);
        game.shapeRenderer.rect(cardX, btnY, cardW, 50f);
        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(cardX, btnY, cardW, 3f);
        game.shapeRenderer.rect(cardX, btnY + 47f, cardW, 3f);

        game.shapeRenderer.end();

        game.batch.begin();

        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("SELECCIONA MATERIA", wHeight - 88f);

        game.font.setColor(Color.WHITE);
        drawCenteredFontText("Elige el tema de tus preguntas", wHeight - 130f);

        // Texto del botón Atrás
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "<", backBtnX + 15f, backBtnY + 31f);

        // Textos alineados junto a sus iconos centrados en bloque
        drawCardTextGroup("Geografía", cardX, cardY1, cardW, cardH);
        drawCardTextGroup("Matemáticas", cardX, cardY2, cardW, cardH);
        drawCardTextGroup("Historia", cardX, cardY3, cardW, cardH);
        drawCardTextGroup("Ciencias Naturales", cardX, cardY4, cardW, cardH);
        drawCardTextGroup("Lenguaje y Literatura", cardX, cardY5, cardW, cardH);

        // Texto Botón Controles
        layout.setText(game.font, "Configurar Controles de Juego");
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "Configurar Controles de Juego", (wWidth - layout.width) / 2f, btnY + 32f);

        game.batch.end();

        // Detección de toque
        if (Gdx.input.justTouched()) {
            AudioManager.getInstance().playClick();
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            // Tocar botón Atrás
            if (touchPos.x >= backBtnX && touchPos.x <= backBtnX + 45f &&
                touchPos.y >= backBtnY && touchPos.y <= backBtnY + 45f) {
                game.setScreen(new HubScreen(game));
                dispose();
                return;
            }

            SubjectCategory selectedCategory = null;
            if (touchPos.x >= cardX && touchPos.x <= cardX + cardW) {
                if (touchPos.y >= cardY1 && touchPos.y <= cardY1 + cardH) {
                    selectedCategory = SubjectCategory.GEOGRAPHY;
                } else if (touchPos.y >= cardY2 && touchPos.y <= cardY2 + cardH) {
                    selectedCategory = SubjectCategory.MATH;
                } else if (touchPos.y >= cardY3 && touchPos.y <= cardY3 + cardH) {
                    selectedCategory = SubjectCategory.HISTORY;
                } else if (touchPos.y >= cardY4 && touchPos.y <= cardY4 + cardH) {
                    selectedCategory = SubjectCategory.SCIENCE;
                } else if (touchPos.y >= cardY5 && touchPos.y <= cardY5 + cardH) {
                    selectedCategory = SubjectCategory.LANGUAGE;
                } else if (touchPos.y >= btnY && touchPos.y <= btnY + 50f) {
                    game.setScreen(new ControlSettingsScreen(game));
                    dispose();
                    return;
                }
            }

            if (selectedCategory != null) {
                game.questionProvider = new SubjectQuestionBank(selectedCategory);
                game.setScreen(new GameScreen(game, selectedCategory));
                dispose();
            }
        }
    }

    private void drawCardBgAndIcon(float x, float y, float w, float h, Color bgColor, SubjectCategory category, String text) {
        game.shapeRenderer.setColor(bgColor);
        game.shapeRenderer.rect(x, y, w, h);

        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(x, y, w, 3);
        game.shapeRenderer.rect(x, y + h - 3, w, 3);

        layout.setText(game.font, text);
        float iconRadius = 17f;
        float iconWidth = iconRadius * 2f;
        float blockGap = 12f;
        float totalBlockW = iconWidth + blockGap + layout.width;

        float blockStartX = x + (w - totalBlockW) / 2f;
        float cx = blockStartX + iconRadius;
        float cy = y + h / 2f;

        game.shapeRenderer.setColor(Color.WHITE);
        game.shapeRenderer.circle(cx, cy, iconRadius);

        drawSubjectIcon(cx, cy, category);
    }

    private void drawCardTextGroup(String text, float cardX, float cardY, float cardW, float cardH) {
        layout.setText(game.font, text);
        float iconRadius = 17f;
        float iconWidth = iconRadius * 2f;
        float blockGap = 12f;
        float totalBlockW = iconWidth + blockGap + layout.width;

        float blockStartX = cardX + (cardW - totalBlockW) / 2f;
        float textX = blockStartX + iconWidth + blockGap;
        float textY = cardY + (cardH + layout.height) / 2f;

        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, text, textX, textY);
    }

    private void drawSubjectIcon(float cx, float cy, SubjectCategory category) {
        switch (category) {
            case GEOGRAPHY:
                game.shapeRenderer.setColor(0.08f, 0.55f, 0.85f, 1f);
                game.shapeRenderer.circle(cx, cy, 14f);
                game.shapeRenderer.setColor(0.25f, 0.8f, 0.4f, 1f);
                game.shapeRenderer.circle(cx - 3f, cy + 3f, 6f);
                game.shapeRenderer.circle(cx + 4f, cy - 4f, 5f);
                break;

            case MATH:
                game.shapeRenderer.setColor(0.9f, 0.45f, 0.1f, 1f);
                game.shapeRenderer.circle(cx, cy, 14f);
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.rect(cx - 6f, cy - 2f, 12f, 4f);
                game.shapeRenderer.rect(cx - 2f, cy - 7f, 4f, 14f);
                break;

            case HISTORY:
                game.shapeRenderer.setColor(0.75f, 0.2f, 0.25f, 1f);
                game.shapeRenderer.circle(cx, cy, 14f);
                game.shapeRenderer.setColor(0.95f, 0.9f, 0.75f, 1f);
                game.shapeRenderer.rect(cx - 6f, cy - 8f, 12f, 16f);
                game.shapeRenderer.setColor(0.5f, 0.3f, 0.15f, 1f);
                game.shapeRenderer.rect(cx - 4f, cy + 3f, 8f, 2f);
                game.shapeRenderer.rect(cx - 4f, cy - 1f, 8f, 2f);
                game.shapeRenderer.rect(cx - 4f, cy - 5f, 8f, 2f);
                break;

            case SCIENCE:
                game.shapeRenderer.setColor(0.5f, 0.2f, 0.7f, 1f);
                game.shapeRenderer.circle(cx, cy, 14f);
                game.shapeRenderer.setColor(0.2f, 0.9f, 1f, 0.8f);
                game.shapeRenderer.ellipse(cx - 10f, cy - 3.5f, 20f, 7f);
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.circle(cx, cy, 4f);
                break;

            case LANGUAGE:
            default:
                game.shapeRenderer.setColor(0.85f, 0.5f, 0.1f, 1f);
                game.shapeRenderer.circle(cx, cy, 14f);
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.rect(cx - 8f, cy - 6f, 7f, 12f);
                game.shapeRenderer.rect(cx + 1f, cy - 6f, 7f, 12f);
                game.shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
                game.shapeRenderer.rect(cx - 1f, cy - 6f, 2f, 12f);
                break;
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
