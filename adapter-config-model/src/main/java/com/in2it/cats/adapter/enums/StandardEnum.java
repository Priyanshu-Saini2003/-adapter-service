package com.in2it.cats.adapter.enums;

public enum StandardEnum {
    MAJOR("Major"),MINOR("Minor"),PATCH("Patch");
    private final String value;

    StandardEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}