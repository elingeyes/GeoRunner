package com.georunner.app.model;

public enum SubjectCategory {
    GEOGRAPHY("🌍 Geografía"),
    MATH("➗ Matemáticas"),
    HISTORY("📜 Historia"),
    SCIENCE("🔬 Ciencias"),
    LANGUAGE("📖 Lenguaje");

    private final String displayName;

    SubjectCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
