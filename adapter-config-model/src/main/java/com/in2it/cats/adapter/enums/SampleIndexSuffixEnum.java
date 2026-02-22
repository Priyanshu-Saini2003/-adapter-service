package com.in2it.cats.adapter.enums;


public enum SampleIndexSuffixEnum {

    PARSING("_parse"),
    NORMALIZATION("_norm"),
    CLASSIFICATION("_classification"),
    MAPPER("_mapper"),
	SCRIPT("_script");

    private final String value;

    SampleIndexSuffixEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static SampleIndexSuffixEnum fromValue(String value) {
        for (SampleIndexSuffixEnum suffix : values()) {
            if (suffix.getValue().equalsIgnoreCase(value)) {
                return suffix;
            }
        }
        throw new IllegalArgumentException("Unsupported suffix: " + value);
    }



}
