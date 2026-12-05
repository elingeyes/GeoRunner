package com.georunner.app.model;

public interface VoiceCommandProvider {
    interface VoiceListener {
        void onCommandHeard(String command);
    }

    void startListening(VoiceListener listener);
    void stopListening();
    boolean isVoiceSupported();
    String getLastStatus();
}
