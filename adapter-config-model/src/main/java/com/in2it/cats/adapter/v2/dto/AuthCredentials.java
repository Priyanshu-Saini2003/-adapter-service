package com.in2it.cats.adapter.v2.dto;

import lombok.Data;

@Data
public class AuthCredentials {
    // BASIC
    private String username;
    private String password;
    
    // BEARER
    private String token;

    // API_KEY
    private String key;
    private String headerName;
    
}
