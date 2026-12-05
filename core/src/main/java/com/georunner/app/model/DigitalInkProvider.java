package com.georunner.app.model;

public interface DigitalInkProvider {
    interface RecognitionCallback {
        void onLetterRecognized(String letter);
    }

    void addPoint(float x, float y, long timestamp);
    void finishStroke(RecognitionCallback callback);
    void clear();
    boolean isSupported();
}
