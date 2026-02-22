package com.in2it.cats.adapter.config;

import java.util.UUID;

public class UUIDUtils {
    public static  String generateId(){
        return UUID.randomUUID().toString();
    }
}
