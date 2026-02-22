package com.in2it.cats.adapter.enums;

public enum NodeTypeEnum {
	
	ALL_SOURCE("All Source"),
	PROCESSOR("Data Parsing"),
	NORMALIZATION("Data Normalisation"),
	CLASSICFICATION("Data Classification"),
	WAREHOUSE("Data Warehouse"),
    DATA_MAPPER("Data Mapper");


    private final String value;

    NodeTypeEnum(String value) {
        this.value = value;
    }

    public String getValue(){
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    public static NodeTypeEnum fromValue(String value) {
        for (NodeTypeEnum type : values()) {
            if (type.getValue().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid node type: " + value);
    }

}
