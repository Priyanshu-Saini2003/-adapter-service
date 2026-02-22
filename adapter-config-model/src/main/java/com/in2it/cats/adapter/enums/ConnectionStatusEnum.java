package com.in2it.cats.adapter.enums;

public enum ConnectionStatusEnum {
	
	NOT_STARTED("Not Started"),
	PAUSED("Paused"),
	LIVE("Live"),
	ERROR("Error"),
	DRAFT("Draft"),
	SAVED("Saved"),
	ADAPTER_DISABLE("Adapter Disable"),
	CONNECTION_DISABLE("Connection Disable"),
	CONNECTION_ERROR("Connection Error"),
	INGESTION_ERROR("Ingestion Error"),
	INPUT_ERROR("Input Error"),
	ENABLE("Enable"),
	DISABLE("Disable"),
	ACTIVE("Active");



    private final String value;

    ConnectionStatusEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
