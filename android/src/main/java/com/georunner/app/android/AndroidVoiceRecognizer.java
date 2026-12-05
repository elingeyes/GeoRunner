package com.georunner.app.android;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import com.georunner.app.model.VoiceCommandProvider;
import java.util.ArrayList;
import java.util.Locale;

public class AndroidVoiceRecognizer implements VoiceCommandProvider {
    private final Context context;
    private SpeechRecognizer speechRecognizer;
    private Intent recognizerIntent;
    private boolean isListening = false;
    private String lastStatus = "Esperando voz...";

    public AndroidVoiceRecognizer(Context context) {
        this.context = context.getApplicationContext();
        initRecognizer();
    }

    private void initRecognizer() {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
                recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES");
                recognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
                lastStatus = "Micrófono listo";
            } else {
                lastStatus = "Reconocimiento no disponible";
            }
        } catch (Throwable t) {
            lastStatus = "Error init: " + t.getMessage();
        }
    }

    @Override
    public void startListening(VoiceListener listener) {
        if (speechRecognizer == null) {
            lastStatus = "SpeechRecognizer nulo";
            return;
        }

        try {
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {
                    lastStatus = "Escuchando... Di Izq/Der";
                }
                @Override
                public void onBeginningOfSpeech() {
                    lastStatus = "Voz detectada...";
                }
                @Override
                public void onRmsChanged(float rmsdB) {}
                @Override
                public void onBufferReceived(byte[] buffer) {}
                @Override
                public void onEndOfSpeech() {
                    lastStatus = "Procesando voz...";
                }
                @Override
                public void onError(int error) {
                    String errorMsg = "Error (" + error + ")";
                    switch (error) {
                        case SpeechRecognizer.ERROR_AUDIO: errorMsg = "Error audio (3)"; break;
                        case SpeechRecognizer.ERROR_CLIENT: errorMsg = "Error cliente (5)"; break;
                        case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS: errorMsg = "Sin permiso micro (9)"; break;
                        case SpeechRecognizer.ERROR_NETWORK: errorMsg = "Sin red/internet (2)"; break;
                        case SpeechRecognizer.ERROR_NO_MATCH: errorMsg = "No se oyó claro (7)"; break;
                        case SpeechRecognizer.ERROR_SPEECH_TIMEOUT: errorMsg = "Tiempo agotado (6)"; break;
                    }
                    lastStatus = errorMsg;
                    if (isListening) {
                        restartListening();
                    }
                }
                @Override
                public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        lastStatus = "Oído: " + matches.get(0);
                        for (String match : matches) {
                            listener.onCommandHeard(match.toLowerCase(Locale.ROOT));
                        }
                    } else {
                        lastStatus = "Sin coincidencias";
                    }
                    if (isListening) {
                        restartListening();
                    }
                }
                @Override
                public void onPartialResults(Bundle partialResults) {}
                @Override
                public void onEvent(int eventType, Bundle params) {}
            });

            isListening = true;
            speechRecognizer.startListening(recognizerIntent);
        } catch (Throwable t) {
            lastStatus = "Excepción start: " + t.getMessage();
        }
    }

    private void restartListening() {
        if (!isListening || speechRecognizer == null) return;
        try {
            speechRecognizer.startListening(recognizerIntent);
        } catch (Throwable ignored) {}
    }

    @Override
    public void stopListening() {
        isListening = false;
        try {
            if (speechRecognizer != null) {
                speechRecognizer.stopListening();
                speechRecognizer.destroy();
                speechRecognizer = null;
            }
        } catch (Throwable ignored) {}
    }

    @Override
    public boolean isVoiceSupported() {
        return speechRecognizer != null;
    }

    @Override
    public String getLastStatus() {
        return lastStatus;
    }
}
