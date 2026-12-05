package com.georunner.app.model;

public class DefaultDigitalInkProvider implements DigitalInkProvider {
    @Override
    public void addPoint(float x, float y, long timestamp) {}

    @Override
    public void finishStroke(RecognitionCallback callback) {}

    @Override
    public void clear() {}

    @Override
    public boolean isSupported() {
        return false;
    }
}
