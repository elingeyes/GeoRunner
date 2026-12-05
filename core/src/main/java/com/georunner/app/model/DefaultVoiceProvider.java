package com.georunner.app.model;

public class DefaultVoiceProvider implements VoiceCommandProvider {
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
        return "Voz no disponible";
    }
}
