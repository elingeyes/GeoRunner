package com.georunner.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.georunner.app.model.DefaultDigitalInkProvider;
import com.georunner.app.model.DefaultVoiceProvider;
import com.georunner.app.model.DigitalInkProvider;
import com.georunner.app.model.NativeQuestionProvider;
import com.georunner.app.model.StaticQuestionBank;
import com.georunner.app.model.VoiceCommandProvider;
import com.georunner.app.screens.SplashScreen;

public class GeoRunnerGame extends Game {
    public SpriteBatch batch;
    public BitmapFont titleFont;
    public BitmapFont font;
    public BitmapFont smallFont;
    public ShapeRenderer shapeRenderer;
    public NativeQuestionProvider questionProvider;
    public VoiceCommandProvider voiceProvider;
    public DigitalInkProvider digitalInkProvider;

    public GeoRunnerGame() {
        this(new StaticQuestionBank(), new DefaultVoiceProvider(), new DefaultDigitalInkProvider());
    }

    public GeoRunnerGame(NativeQuestionProvider questionProvider) {
        this(questionProvider, new DefaultVoiceProvider(), new DefaultDigitalInkProvider());
    }

    public GeoRunnerGame(NativeQuestionProvider questionProvider, DigitalInkProvider digitalInkProvider) {
        this(questionProvider, new DefaultVoiceProvider(), digitalInkProvider);
    }

    public GeoRunnerGame(NativeQuestionProvider questionProvider, VoiceCommandProvider voiceProvider, DigitalInkProvider digitalInkProvider) {
        this.questionProvider = questionProvider != null ? questionProvider : new StaticQuestionBank();
        this.voiceProvider = voiceProvider != null ? voiceProvider : new DefaultVoiceProvider();
        this.digitalInkProvider = digitalInkProvider != null ? digitalInkProvider : new DefaultDigitalInkProvider();
    }

    @Override
    public void create() {
        com.badlogic.gdx.Gdx.input.setCatchKey(com.badlogic.gdx.Input.Keys.BACK, true);
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        createFonts();
        this.setScreen(new SplashScreen(this));
    }

    private void createFonts() {
        titleFont = new BitmapFont();
        titleFont.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        titleFont.setUseIntegerPositions(false);
        titleFont.getData().setScale(1.8f);

        font = new BitmapFont();
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        font.setUseIntegerPositions(false);
        font.getData().setScale(1.2f);

        smallFont = new BitmapFont();
        smallFont.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
        smallFont.setUseIntegerPositions(false);
        smallFont.getData().setScale(0.95f);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (batch != null) batch.dispose();
        if (titleFont != null) titleFont.dispose();
        if (font != null) font.dispose();
        if (smallFont != null) smallFont.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }
}
