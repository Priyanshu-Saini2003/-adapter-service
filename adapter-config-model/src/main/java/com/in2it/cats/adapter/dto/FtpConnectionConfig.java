package com.in2it.cats.adapter.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FtpConnectionConfig {

    private String ip;

    private int port;

    private String userName;

    private String password;

}
