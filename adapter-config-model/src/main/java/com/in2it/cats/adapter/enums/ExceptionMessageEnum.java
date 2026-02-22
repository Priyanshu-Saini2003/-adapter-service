package com.in2it.cats.adapter.enums;

public enum ExceptionMessageEnum {


    FAILED_TO_RESTORE_PIPELINE("Failed to restore pipeline"),
    RESTORE_VERIFICATION("Source pipeline must be current, Source pipeline and Target pipeline must have same group_id, Pipeline must not be in Draft"),
	SOURCE_TARGET_PIPELINEID_SAME("Source and target pipeline IDs must be different.");

    private final String value;
    ExceptionMessageEnum(String value) {
        this.value = value;
    }
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static ExceptionMessageEnum fromValue(String value) {
        for (ExceptionMessageEnum suffix : values()) {
            if (suffix.getValue().equalsIgnoreCase(value)) {
                return suffix;
            }
        }
        throw new IllegalArgumentException("Unsupported suffix: " + value);
    }
}
