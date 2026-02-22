package com.in2it.cats.adapter.master.entity;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "MASTER_SSL_PROTOCOL")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SSLProtocolEntity {
    private String id;
    private String name;
}
