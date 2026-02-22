package com.in2it.cats.adapter.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;

public interface ConnectorService {

    ResponseDTO testConnection(ApiConnectionConfig config, MultipartFile trustStoreFile, MultipartFile keyStoreFile, MultipartFile customCertificate) throws Exception;

    ResponseDTO getConnector(List<String> protocolId);

    public ResponseDTO saveSourceConnector(MultipartFile keyStore, MultipartFile trustStore, MultipartFile tlsCertFile,
                                           MultipartFile certificateFile, String sourceDetails,String protocolName, String connectionId, String id) throws IOException;
}
