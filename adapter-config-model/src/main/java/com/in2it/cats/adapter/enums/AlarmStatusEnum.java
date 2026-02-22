package com.in2it.cats.adapter.enums;

public enum AlarmStatusEnum {
    NEW("New"),
    IN_PROGRESS("In Progress"),
    CLOSED("Closed"),
    RESOLVED("Resolved");

    private final String status;

    AlarmStatusEnum(String status) {
        this.status = status;
    }

    public String getValue() {
        return status;
    }

    public static AlarmStatusEnum fromName(String name) {
        for (AlarmStatusEnum state : values()) {
            if (state.getValue().equalsIgnoreCase(name)) {
                return state;
            }
        }
        throw new IllegalArgumentException("Unsupported status: " + name);
    }
}
