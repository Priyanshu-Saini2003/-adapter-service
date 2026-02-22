package com.in2it.cats.adapter.dto;

import java.util.Map;

import lombok.Data;

@Data
public class NormalizationMasterDTO {

    private String selectedHeaderName;
    private String customHeaderName;
    private String selectedHeaderDatatype;
    private String customHeaderDatatype;
    private boolean thousandSeparator=false;
    // not using enums as adapter-service will need them.
    private String normalizationLogic;
    // default,lookUp,converter
    private Map<Object,Object> lookUpMap;
    private String converterType;
    //number,currency,accounting,dateTime,percentage,fraction,scientific,text
    private int decimalPlaces;
    private String currencyOrAccountingSymbol;   
    private String dateTimeFormat;

    // text, default ==> have same functionality, but BA needs different key

}