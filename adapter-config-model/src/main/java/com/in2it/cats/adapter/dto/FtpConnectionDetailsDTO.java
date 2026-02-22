package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FtpConnectionDetailsDTO {
    private String connectionName;
    private String category;
    private String domain;
    private List<String> subDomain;
    private String oem;
    private List<String> tag;
    private String chunkType;

    private boolean schedule;
    private String scheduleUnit;
    private String start;
    private String end;
    private long scheduleTime;

    private String host;
    private int port;
    private String userName;
    private String password;
    private String fileLocation;
    private String separator;
    private List<String> wildCard;
}
