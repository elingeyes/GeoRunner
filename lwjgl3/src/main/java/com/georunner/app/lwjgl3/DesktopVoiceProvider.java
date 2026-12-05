package com.georunner.app.lwjgl3;

import com.georunner.app.model.VoiceCommandProvider;

public class DesktopVoiceProvider implements VoiceCommandProvider {
    @Override
    public void startListening(VoiceListener listener) {}

    @Override
    public void stopListening() {}

    @Override
    public boolean isVoiceSupported() {
        return false;
    }

    @Override
    public String getLastStatus() {
        return "PC sin micrófono";
    }
}
