package com.georunner.app.model;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class ScoreManager {
    private static final String PREF_NAME = "GeoRunnerPreferences";
    private static final String KEY_PLAYER_NAME = "playerName";
    private static final String KEY_CONTROL_MODE = "controlMode";
    private static final String KEY_SOUND_ENABLED = "soundEnabled";
    private static final String KEY_MENU_MUSIC_ENABLED = "menuMusicEnabled";
    private static final String KEY_GAME_MUSIC_ENABLED = "gameMusicEnabled";

    private final Preferences prefs;

    public ScoreManager() {
        prefs = Gdx.app.getPreferences(PREF_NAME);
    }

    public String getPlayerName() {
        return prefs.getString(KEY_PLAYER_NAME, "Explorador");
    }

    public void setPlayerName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            prefs.putString(KEY_PLAYER_NAME, name.trim());
            prefs.flush();
        }
    }

    public ControlMode getControlMode() {
        String name = prefs.getString(KEY_CONTROL_MODE, ControlMode.TILT.name());
        try {
            return ControlMode.valueOf(name);
        } catch (Throwable t) {
            return ControlMode.TILT;
        }
    }

    public void setControlMode(ControlMode mode) {
        if (mode != null) {
            prefs.putString(KEY_CONTROL_MODE, mode.name());
            prefs.flush();
        }
    }

    public boolean isSoundEnabled() {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public void setSoundEnabled(boolean enabled) {
        prefs.putBoolean(KEY_SOUND_ENABLED, enabled);
        prefs.flush();
    }

    public boolean isMenuMusicEnabled() {
        return prefs.getBoolean(KEY_MENU_MUSIC_ENABLED, true);
    }

    public void setMenuMusicEnabled(boolean enabled) {
        prefs.putBoolean(KEY_MENU_MUSIC_ENABLED, enabled);
        prefs.flush();
    }

    public boolean isGameMusicEnabled() {
        return prefs.getBoolean(KEY_GAME_MUSIC_ENABLED, true);
    }

    public void setGameMusicEnabled(boolean enabled) {
        prefs.putBoolean(KEY_GAME_MUSIC_ENABLED, enabled);
        prefs.flush();
    }

    public int getHighScore(SubjectCategory category) {
        String key = "highscore_" + (category != null ? category.name() : "GEOGRAPHY");
        return prefs.getInteger(key, 0);
    }

    public boolean saveScore(SubjectCategory category, int score) {
        String key = "highscore_" + (category != null ? category.name() : "GEOGRAPHY");
        int currentHigh = getHighScore(category);
        if (score > currentHigh) {
            prefs.putInteger(key, score);
            prefs.flush();
            return true;
        }
        return false;
    }
}
