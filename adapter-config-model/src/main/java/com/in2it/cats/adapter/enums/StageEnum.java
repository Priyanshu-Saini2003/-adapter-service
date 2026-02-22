package com.in2it.cats.adapter.enums;

public enum StageEnum {
    ALPHA("Alpha"),BETA("Beta"),RC("Rc"),LIVE("Live");


    private final String value;

    StageEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
