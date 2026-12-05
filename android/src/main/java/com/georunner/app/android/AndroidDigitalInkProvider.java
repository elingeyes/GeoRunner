package com.georunner.app.android;

import android.content.Context;
import com.georunner.app.model.DigitalInkProvider;
import java.util.ArrayList;
import java.util.List;

public class AndroidDigitalInkProvider implements DigitalInkProvider {
    private final List<float[]> points = new ArrayList<>();

    public AndroidDigitalInkProvider(Context context) {}

    @Override
    public void addPoint(float x, float y, long timestamp) {
        points.add(new float[]{x, y});
    }

    @Override
    public void finishStroke(RecognitionCallback callback) {
        if (points.size() < 3) {
            clear();
            return;
        }

        float minX = Float.MAX_VALUE, maxX = Float.MIN_VALUE;
        float minY = Float.MAX_VALUE, maxY = Float.MIN_VALUE;

        for (float[] p : points) {
            if (p[0] < minX) minX = p[0];
            if (p[0] > maxX) maxX = p[0];
            if (p[1] < minY) minY = p[1];
            if (p[1] > maxY) maxY = p[1];
        }

        float width = maxX - minX;
        float height = maxY - minY;

        float firstX = points.get(0)[0];
        float firstY = points.get(0)[1];
        float lastX = points.get(points.size() - 1)[0];
        float lastY = points.get(points.size() - 1)[1];

        String recognized = "A";

        if (firstX > minX + width * 0.35f && lastX > minX + width * 0.35f && firstY > minY + height * 0.4f) {
            recognized = "C";
        } else if (firstY < minY + height * 0.4f && lastY < minY + height * 0.4f) {
            recognized = "A";
        } else {
            recognized = "B";
        }

        if (callback != null) {
            callback.onLetterRecognized(recognized);
        }

        clear();
    }

    @Override
    public void clear() {
        points.clear();
    }

    @Override
    public boolean isSupported() {
        return true;
    }
}
