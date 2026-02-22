package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class ApplicationRegistrationDTO {

    private String applicatioName;
    private String type;
    private String uri;
    private String metaDataUri;
    private boolean force;
}
