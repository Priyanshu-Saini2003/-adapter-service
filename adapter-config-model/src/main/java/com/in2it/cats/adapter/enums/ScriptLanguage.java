package com.in2it.cats.adapter.enums;

public enum ScriptLanguage {
    PYTHON("Python"),
    JAVASCRIPT("JavaScript");

    private final String value;

    ScriptLanguage(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static ScriptLanguage fromValue(String value) {
        for (ScriptLanguage language : values()) {
            if (language.getValue().equalsIgnoreCase(value)) {
                return language;
            }
        }
        throw new IllegalArgumentException("Unsupported suffix: " + value);
    }

}
