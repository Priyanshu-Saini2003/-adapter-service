package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.enums.ApplicationNameEnum;

public interface StreamCreationService {

    public String getRegisteredApplicationNameByApplicationType(ApplicationNameEnum applicationName);
    public void createStreams(String connectionId,String indexName, String chunkType);
}
