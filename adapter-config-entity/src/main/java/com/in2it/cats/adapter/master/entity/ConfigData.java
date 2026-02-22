package com.in2it.cats.adapter.master.entity;

import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "CONFIG_DATA")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfigData {
    @Id
    String id;
    String type;
    Map<String,Object> properties;
}
