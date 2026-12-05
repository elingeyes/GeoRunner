package com.georunner.app.model;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioManager {
    private static AudioManager instance;

    private Sound sfxCorrect;
    private Sound sfxWrong;
    private Sound sfxClick;
    private Sound sfxRecord;
    private Sound sfxGameOver;
    private Music bgmMenu;
    private Music bgmRunner;

    private boolean soundEnabled = true;
    private boolean menuMusicEnabled = true;
    private boolean gameMusicEnabled = true;

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    private AudioManager() {
        ScoreManager sm = new ScoreManager();
        this.soundEnabled = sm.isSoundEnabled();
        this.menuMusicEnabled = sm.isMenuMusicEnabled();
        this.gameMusicEnabled = sm.isGameMusicEnabled();
        loadAudio();
    }

    private void loadAudio() {
        try {
            if (Gdx.files.internal("correct.mp3").exists()) {
                sfxCorrect = Gdx.audio.newSound(Gdx.files.internal("correct.mp3"));
                sfxRecord = Gdx.audio.newSound(Gdx.files.internal("correct.mp3"));
            }
            if (Gdx.files.internal("wrong.mp3").exists()) {
                sfxWrong = Gdx.audio.newSound(Gdx.files.internal("wrong.mp3"));
            }
            if (Gdx.files.internal("click.mp3").exists()) {
                sfxClick = Gdx.audio.newSound(Gdx.files.internal("click.mp3"));
            }
            if (Gdx.files.internal("game_over.mp3").exists()) {
                sfxGameOver = Gdx.audio.newSound(Gdx.files.internal("game_over.mp3"));
            }
            if (Gdx.files.internal("menu_music.mp3").exists()) {
                bgmMenu = Gdx.audio.newMusic(Gdx.files.internal("menu_music.mp3"));
                if (bgmMenu != null) {
                    bgmMenu.setLooping(true);
                    bgmMenu.setVolume(0.35f);
                }
            }
            if (Gdx.files.internal("game_music.mp3").exists()) {
                bgmRunner = Gdx.audio.newMusic(Gdx.files.internal("game_music.mp3"));
                if (bgmRunner != null) {
                    bgmRunner.setLooping(true);
                    bgmRunner.setVolume(0.35f);
                }
            }
        } catch (Throwable t) {
            Gdx.app.log("AudioManager", "Error cargando archivos de audio personalizados", t);
        }
    }

    public void playCorrect() {
        if (soundEnabled && sfxCorrect != null) {
            sfxCorrect.play(1.0f);
        }
    }

    public void playWrong() {
        if (soundEnabled && sfxWrong != null) {
            sfxWrong.play(1.0f);
        }
    }

    public void playClick() {
        if (soundEnabled && sfxClick != null) {
            sfxClick.play(0.8f);
        }
    }

    public void playRecord() {
        stopMusic();
        if (soundEnabled && sfxRecord != null) {
            sfxRecord.play(1.0f);
        }
    }

    public void playGameOver() {
        stopMusic();
        if (soundEnabled && sfxGameOver != null) {
            sfxGameOver.play(1.0f);
        }
    }

    public void playMenuMusic() {
        if (bgmRunner != null && bgmRunner.isPlaying()) {
            bgmRunner.stop();
        }
        if (menuMusicEnabled && bgmMenu != null) {
            if (!bgmMenu.isPlaying()) {
                bgmMenu.play();
            }
        } else {
            if (bgmMenu != null && bgmMenu.isPlaying()) {
                bgmMenu.stop();
            }
        }
    }

    public void playGameMusic() {
        if (bgmMenu != null && bgmMenu.isPlaying()) {
            bgmMenu.stop();
        }
        if (gameMusicEnabled && bgmRunner != null) {
            if (!bgmRunner.isPlaying()) {
                bgmRunner.play();
            }
        } else {
            if (bgmRunner != null && bgmRunner.isPlaying()) {
                bgmRunner.stop();
            }
        }
    }

    public void pauseMusic() {
        if (bgmRunner != null && bgmRunner.isPlaying()) {
            bgmRunner.pause();
        }
        if (bgmMenu != null && bgmMenu.isPlaying()) {
            bgmMenu.pause();
        }
    }

    public void resumeMusic() {
        if (bgmRunner != null) {
            if (gameMusicEnabled && !bgmRunner.isPlaying()) {
                bgmRunner.play();
            }
        } else if (bgmMenu != null) {
            if (menuMusicEnabled && !bgmMenu.isPlaying()) {
                bgmMenu.play();
            }
        }
    }

    public void stopMusic() {
        if (bgmMenu != null && bgmMenu.isPlaying()) bgmMenu.stop();
        if (bgmRunner != null && bgmRunner.isPlaying()) bgmRunner.stop();
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public boolean isMenuMusicEnabled() {
        return menuMusicEnabled;
    }

    public boolean isGameMusicEnabled() {
        return gameMusicEnabled;
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        new ScoreManager().setSoundEnabled(enabled);
    }

    public void setMenuMusicEnabled(boolean enabled) {
        this.menuMusicEnabled = enabled;
        new ScoreManager().setMenuMusicEnabled(enabled);
        if (!enabled && bgmMenu != null && bgmMenu.isPlaying()) {
            bgmMenu.stop();
        }
    }

    public void setGameMusicEnabled(boolean enabled) {
        this.gameMusicEnabled = enabled;
        new ScoreManager().setGameMusicEnabled(enabled);
        if (!enabled && bgmRunner != null && bgmRunner.isPlaying()) {
            bgmRunner.stop();
        }
    }
}
