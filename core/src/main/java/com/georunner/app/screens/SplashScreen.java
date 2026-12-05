package com.georunner.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.georunner.app.GeoRunnerGame;
import com.georunner.app.model.SubjectCategory;

public class SplashScreen implements Screen {
    private final GeoRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout;
    private Texture logoTexture;
    private float animTimer = 0f;

    private final float[] starX = new float[30];
    private final float[] starY = new float[30];

    public SplashScreen(GeoRunnerGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();

        float aspectRatio = (float) Gdx.graphics.getHeight() / Math.max(1, Gdx.graphics.getWidth());
        float worldWidth = 480f;
        float worldHeight = worldWidth * Math.max(1.5f, aspectRatio);

        this.viewport = new FitViewport(worldWidth, worldHeight, camera);
        this.layout = new GlyphLayout();

        if (Gdx.files.internal("incos.png").exists()) {
            try {
                logoTexture = new Texture(Gdx.files.internal("incos.png"));
                logoTexture.setFilter(TextureFilter.Linear, TextureFilter.Linear);
            } catch (Throwable ignored) {}
        } else if (Gdx.files.internal("school_logo.png").exists()) {
            try {
                logoTexture = new Texture(Gdx.files.internal("school_logo.png"));
                logoTexture.setFilter(TextureFilter.Linear, TextureFilter.Linear);
            } catch (Throwable ignored) {}
        }

        for (int i = 0; i < starX.length; i++) {
            starX[i] = MathUtils.random(0, worldWidth);
            starY[i] = MathUtils.random(0, worldHeight);
        }
    }

    @Override
    public void show() {
        com.georunner.app.model.AudioManager.getInstance().playMenuMusic();
    }

    @Override
    public void render(float delta) {
        animTimer += delta;
        ScreenUtils.clear(0.04f, 0.05f, 0.1f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        float wWidth = viewport.getWorldWidth();
        float wHeight = viewport.getWorldHeight();

        // 1. Fondo Estelar Suave
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < starX.length; i++) {
            float blink = 0.5f + 0.5f * MathUtils.sin(animTimer * 2f + i);
            game.shapeRenderer.setColor(0.2f * blink, 0.6f * blink, 0.9f, 0.8f);
            game.shapeRenderer.circle(starX[i], starY[i], 1.8f);
        }

        // Marco Contenedor General
        game.shapeRenderer.setColor(0.04f, 0.06f, 0.12f, 0.9f);
        game.shapeRenderer.rect(12, 12, wWidth - 24, wHeight - 24);

        game.shapeRenderer.setColor(0.08f, 0.12f, 0.22f, 0.95f);
        game.shapeRenderer.rect(16, 16, wWidth - 32, wHeight - 32);

        game.shapeRenderer.setColor(0.95f, 0.75f, 0.2f, 1f);
        game.shapeRenderer.rect(16, wHeight - 20, wWidth - 32, 4);

        // 2. Imagen Superior Aún MÁS Grande (maxWidth = 380f, maxHeight = 260f)
        float maxHeight = 260f;
        float maxWidth = 380f;
        float calculatedW = maxWidth;
        float calculatedH = maxHeight;

        if (logoTexture != null) {
            calculatedW = maxWidth;
            calculatedH = calculatedW / ((float) logoTexture.getWidth() / logoTexture.getHeight());

            if (calculatedH > maxHeight) {
                calculatedH = maxHeight;
                calculatedW = calculatedH * ((float) logoTexture.getWidth() / logoTexture.getHeight());
            }
        }

        float imgX = (wWidth - calculatedW) / 2f;
        float imgY = wHeight - calculatedH - 22f;

        // 3. Márgenes laterales de 35px
        float cardX = 35f;
        float cardW = wWidth - 70f;

        // SECCIÓN 1: NIVEL EDUCATIVO (Tarjeta más alta = 75f, con amplio espacio superior e inferior)
        float gradeCardY = imgY - 82f;
        float gradeCardH = 75f;
        drawCardBox(cardX, gradeCardY, cardW, gradeCardH, new Color(0.12f, 0.22f, 0.4f, 0.9f), Color.CYAN);

        // SECCIÓN 2: ASIGNATURAS DE JUEGO (Tarjeta ampliada: 195f)
        float subjectCardH = 195f;
        float subjectCardY = gradeCardY - subjectCardH - 16f;
        drawCardBox(cardX, subjectCardY, cardW, subjectCardH, new Color(0.08f, 0.16f, 0.3f, 0.92f), Color.GOLD);

        // Iconos vectoriales de las 5 Asignaturas (Separación: 30f)
        float startIconY = subjectCardY + subjectCardH - 48f;
        float lineGap = 30f;
        float iconCx = cardX + 30f;

        drawSubjectIcon(iconCx, startIconY, SubjectCategory.GEOGRAPHY);
        drawSubjectIcon(iconCx, startIconY - lineGap, SubjectCategory.MATH);
        drawSubjectIcon(iconCx, startIconY - (lineGap * 2), SubjectCategory.HISTORY);
        drawSubjectIcon(iconCx, startIconY - (lineGap * 3), SubjectCategory.SCIENCE);
        drawSubjectIcon(iconCx, startIconY - (lineGap * 4), SubjectCategory.LANGUAGE);

        // SECCIÓN 3: CONTENIDO TEMÁTICO (Tarjeta ampliada: 185f)
        float contentCardH = 185f;
        float contentCardY = subjectCardY - contentCardH - 16f;
        drawCardBox(cardX, contentCardY, cardW, contentCardH, new Color(0.1f, 0.18f, 0.35f, 0.92f), Color.CYAN);

        // Puntos de color para el contenido temático (Separación: 28f)
        float bulletCx = cardX + 24f;
        float startContentY = contentCardY + contentCardH - 44f;
        float contentGap = 28f;

        game.shapeRenderer.setColor(0f, 0.75f, 0.95f, 1f);
        game.shapeRenderer.circle(bulletCx, startContentY, 4.5f);
        game.shapeRenderer.setColor(1f, 0.5f, 0.1f, 1f);
        game.shapeRenderer.circle(bulletCx, startContentY - contentGap, 4.5f);
        game.shapeRenderer.setColor(0.9f, 0.2f, 0.25f, 1f);
        game.shapeRenderer.circle(bulletCx, startContentY - (contentGap * 2), 4.5f);
        game.shapeRenderer.setColor(0.6f, 0.25f, 0.85f, 1f);
        game.shapeRenderer.circle(bulletCx, startContentY - (contentGap * 3), 4.5f);
        game.shapeRenderer.setColor(0.95f, 0.75f, 0.15f, 1f);
        game.shapeRenderer.circle(bulletCx, startContentY - (contentGap * 4), 4.5f);

        // 4. Botón Inferior Fijo "INGRESAR" (Sólido)
        float btnY = 32f;
        float btnH = 50f;
        game.shapeRenderer.setColor(0.15f, 0.55f, 0.3f, 1f);
        game.shapeRenderer.rect(cardX, btnY, cardW, btnH);

        game.shapeRenderer.setColor(Color.GOLD);
        game.shapeRenderer.rect(cardX, btnY, cardW, 3f);
        game.shapeRenderer.rect(cardX, btnY + btnH - 3f, cardW, 3f);

        game.shapeRenderer.end();

        // 5. Renderizado de Textos e Imagen
        game.batch.begin();

        if (logoTexture != null) {
            game.batch.draw(logoTexture, imgX, imgY, calculatedW, calculatedH);
        } else {
            game.titleFont.setColor(Color.GOLD);
            drawCenteredTitleText("INCOS", imgY + 100f, 1.8f);
        }

        // TEXTOS SECCIÓN 1: NIVEL EDUCATIVO (Posición centrada con amplio espacio superior e inferior)
        game.smallFont.setColor(Color.GOLD);
        drawCenteredSmallText("NIVEL EDUCATIVO", gradeCardY + 52f, 1.15f);

        game.font.setColor(Color.WHITE);
        drawCenteredFontText("Educación Secundaria", gradeCardY + 24f, 1.35f);

        // TEXTOS SECCIÓN 2: ASIGNATURAS DE JUEGO
        game.titleFont.setColor(Color.CYAN);
        drawCenteredTitleText("ASIGNATURAS DE JUEGO", subjectCardY + subjectCardH - 18f, 1.25f);

        game.font.setColor(Color.WHITE);
        float textLeftX = cardX + 52f;
        drawFontTextLeft("Geografía Mundial", textLeftX, startIconY + 4f, 1.25f);
        drawFontTextLeft("Matemáticas", textLeftX, startIconY - lineGap + 4f, 1.25f);
        drawFontTextLeft("Historia Universal", textLeftX, startIconY - (lineGap * 2) + 4f, 1.25f);
        drawFontTextLeft("Ciencias Naturales", textLeftX, startIconY - (lineGap * 3) + 4f, 1.25f);
        drawFontTextLeft("Lenguaje y Literatura", textLeftX, startIconY - (lineGap * 4) + 4f, 1.25f);

        // TEXTOS SECCIÓN 3: CONTENIDO TEMÁTICO
        game.titleFont.setColor(Color.GOLD);
        drawCenteredTitleText("TEMAS Y COMPETENCIAS", contentCardY + contentCardH - 18f, 1.25f);

        game.smallFont.setColor(Color.WHITE);
        float contentLeftX = cardX + 38f;
        drawSmallTextLeft("Capitales, Países y Continentes", contentLeftX, startContentY + 4f, 1.08f);
        drawSmallTextLeft("Operaciones Rápida y Porcentajes", contentLeftX, startContentY - contentGap + 4f, 1.08f);
        drawSmallTextLeft("Civilizaciones y Eventos Mundiales", contentLeftX, startContentY - (contentGap * 2) + 4f, 1.08f);
        drawSmallTextLeft("Astronomía, Biología y Física", contentLeftX, startContentY - (contentGap * 3) + 4f, 1.08f);
        drawSmallTextLeft("Gramática, Ortografía y Literatura", contentLeftX, startContentY - (contentGap * 4) + 4f, 1.08f);

        // TEXTO BOTÓN INGRESAR
        game.titleFont.setColor(Color.WHITE);
        drawCenteredTitleText("INGRESAR", btnY + 34f, 1.35f);

        game.batch.end();

        // Al tocar cualquier parte de la pantalla o botón, avanza al menú
        if (Gdx.input.justTouched()) {
            com.georunner.app.model.AudioManager.getInstance().playClick();
            game.setScreen(new MainMenuScreen(game));
            dispose();
        }
    }

    private void drawSubjectIcon(float cx, float cy, SubjectCategory category) {
        switch (category) {
            case GEOGRAPHY:
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.circle(cx, cy, 13f);
                game.shapeRenderer.setColor(0.08f, 0.55f, 0.85f, 1f);
                game.shapeRenderer.circle(cx, cy, 11f);
                game.shapeRenderer.setColor(0.25f, 0.8f, 0.4f, 1f);
                game.shapeRenderer.circle(cx - 2f, cy + 2f, 5f);
                game.shapeRenderer.circle(cx + 3f, cy - 3f, 4f);
                break;

            case MATH:
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.circle(cx, cy, 13f);
                game.shapeRenderer.setColor(0.9f, 0.45f, 0.1f, 1f);
                game.shapeRenderer.circle(cx, cy, 11f);
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.rect(cx - 5f, cy - 1.5f, 10f, 3f);
                game.shapeRenderer.rect(cx - 1.5f, cy - 5f, 3f, 10f);
                break;

            case HISTORY:
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.circle(cx, cy, 13f);
                game.shapeRenderer.setColor(0.75f, 0.2f, 0.25f, 1f);
                game.shapeRenderer.circle(cx, cy, 11f);
                game.shapeRenderer.setColor(0.95f, 0.9f, 0.75f, 1f);
                game.shapeRenderer.rect(cx - 5f, cy - 6f, 10f, 12f);
                game.shapeRenderer.setColor(0.5f, 0.3f, 0.15f, 1f);
                game.shapeRenderer.rect(cx - 3f, cy + 2f, 6f, 1.5f);
                game.shapeRenderer.rect(cx - 3f, cy - 1f, 6f, 1.5f);
                game.shapeRenderer.rect(cx - 3f, cy - 4f, 6f, 1.5f);
                break;

            case SCIENCE:
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.circle(cx, cy, 13f);
                game.shapeRenderer.setColor(0.5f, 0.2f, 0.7f, 1f);
                game.shapeRenderer.circle(cx, cy, 11f);
                game.shapeRenderer.setColor(0.2f, 0.9f, 1f, 0.8f);
                game.shapeRenderer.ellipse(cx - 8f, cy - 3f, 16f, 6f);
                game.shapeRenderer.circle(cx, cy, 3f);
                break;

            case LANGUAGE:
            default:
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.circle(cx, cy, 13f);
                game.shapeRenderer.setColor(0.85f, 0.5f, 0.1f, 1f);
                game.shapeRenderer.circle(cx, cy, 11f);
                game.shapeRenderer.setColor(Color.WHITE);
                game.shapeRenderer.rect(cx - 6f, cy - 4.5f, 5.5f, 9f);
                game.shapeRenderer.rect(cx + 0.5f, cy - 4.5f, 5.5f, 9f);
                game.shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
                game.shapeRenderer.rect(cx - 0.5f, cy - 4.5f, 1f, 9f);
                break;
        }
    }

    private void drawCardBox(float x, float y, float w, float h, Color bgColor, Color borderColor) {
        game.shapeRenderer.setColor(bgColor);
        game.shapeRenderer.rect(x, y, w, h);

        game.shapeRenderer.setColor(borderColor);
        game.shapeRenderer.rect(x, y, w, 3);
        game.shapeRenderer.rect(x, y + h - 3, w, 3);
        game.shapeRenderer.rect(x, y, 3, h);
        game.shapeRenderer.rect(x + w - 3, y, 3, h);
    }

    private void drawCenteredTitleText(String text, float y, float scale) {
        game.titleFont.getData().setScale(scale);
        layout.setText(game.titleFont, text);
        game.titleFont.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
        game.titleFont.getData().setScale(1.8f);
    }

    private void drawCenteredFontText(String text, float y, float scale) {
        game.font.getData().setScale(scale);
        layout.setText(game.font, text);
        game.font.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
        game.font.getData().setScale(1.2f);
    }

    private void drawCenteredSmallText(String text, float y, float scale) {
        game.smallFont.getData().setScale(scale);
        layout.setText(game.smallFont, text);
        game.smallFont.draw(game.batch, text, (viewport.getWorldWidth() - layout.width) / 2f, y);
        game.smallFont.getData().setScale(0.95f);
    }

    private void drawFontTextLeft(String text, float x, float y, float scale) {
        game.font.getData().setScale(scale);
        game.font.draw(game.batch, text, x, y);
        game.font.getData().setScale(1.2f);
    }

    private void drawSmallTextLeft(String text, float x, float y, float scale) {
        game.smallFont.getData().setScale(scale);
        game.smallFont.draw(game.batch, text, x, y);
        game.smallFont.getData().setScale(0.95f);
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

    @Override
    public void dispose() {
        if (logoTexture != null) {
            logoTexture.dispose();
            logoTexture = null;
        }
    }
}
