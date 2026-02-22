package com.in2it.cats.adapter.cve.dto;

import lombok.Data;

@Data
public class CvssData {
    private String version;
    private String vectorString;
    private double baseScore;
    private String integrityImpact;
    private String availabilityImpact;
    private String confidentialityImpact;
}