package com.georunner.app.model;

public enum ControlMode {
    TILT("Inclinacion (Acelerometro)"),
    TOUCH("Tactil (Toques en pantalla)"),
    INK("Escritura Digital (A, B, C)"),
    KEYBOARD("Teclado (PC)");

    private final String displayName;

    ControlMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
