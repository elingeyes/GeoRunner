package com.georunner.app.android;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.georunner.app.GeoRunnerGame;

/** Launches the Android application. */
public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();
        configuration.useImmersiveMode = false;
        configuration.useAccelerometer = true;
        configuration.useCompass = false;
        configuration.numSamples = 4;

        AndroidMLKitQuestionProvider provider = new AndroidMLKitQuestionProvider(this);
        AndroidVoiceRecognizer voiceRecognizer = new AndroidVoiceRecognizer(this);
        AndroidDigitalInkProvider inkProvider = new AndroidDigitalInkProvider(this);
        initialize(new GeoRunnerGame(provider, voiceRecognizer, inkProvider), configuration);
    }
}
