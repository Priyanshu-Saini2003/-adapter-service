package com.in2it.cats.adapter.enums;

public enum CatExceptionMessageEnum {


    FAILED_TO_RESTORE_PIPELINE("SERVICE_001","Failed to restore pipeline",""),
	ELASTIC_IS_DOWN("DATA_MAPPER_SERVICE_001","Elastic is down.",""),
	DATA_NOT_FOUND("DATA_MAPPER_SERVICE_002","Data not found.",""),
	SCHEMA_INFO_NOT_FOUND("DATA_MAPPER_SERVICE_003","Schema Info not found.",""),
	SCHEMA_NAME_MUST_BE_8_OR_CHARACTER_LONG("DATA_MAPPER_SERVICE_004","Schema name must be at least 8 characters long.",""),
	SCHEMA_NAME_ONLY_CONTAINS_ALPHANUMERIC_CHARS_AND_HYPHENS("DATA_MAPPER_SERVICE_005","Schema name must only contain alphanumeric characters and hyphens.",""),
	SCHEMA_NAME_CANNOT_START_WITH_NUMBERS("DATA_MAPPER_SERVICE_006","Schema name must not start with a number.",""),
	NODE_NOT_FOUND("CLASSIFICATION_SERVICE","Node with given node_id is not found","");
	
    private String errorCode;
    private String message;
    private String details;

    CatExceptionMessageEnum(String errorCode,String message,String details) {
        this.errorCode = errorCode;
        this.message = message;
        this.details = details;
    }

    public String getErrorCode() {
        return errorCode;
    }
    public String getMessage() { return message; }
    public String getDetails() {
        return details;
    }
}
