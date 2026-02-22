package com.in2it.cats.adapter.service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

import javax.jms.JMSException;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.in2it.cats.adapter.dto.AwsCloudWatchConfig;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SnmpConfigDTO;

import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;

public interface SnmpConnectionService {

    ResponseDTO performSnmpOperation(SnmpConfigDTO config, String operation) throws IOException;
    ResponseDTO udpConnection(String formData);
    ResponseDTO tcpConnection(String serverAddress, int port);

    ResponseDTO httpsConnection(MultipartFile file,String fromDetails) throws UnsupportedEncodingException;
    
    ResponseDTO testKafkaConnection(MultipartFile keyStore,MultipartFile truststore,String formData) throws JsonMappingException, JsonProcessingException;
    
    ResponseDTO testActiveMQConnection(String formData) throws JMSException;

    ResponseDTO testAwsCloudWatchConnection(String formData);
    
    ResponseDTO testAllConnection(MultipartFile keyStore, MultipartFile trustStore, MultipartFile tlsCertFile,
			MultipartFile certificateFile, String sourceDetails,String protocolName) throws Exception;


    ResponseDTO testConnection(String config, MultipartFile trustStoreFile, MultipartFile keyStoreFile, MultipartFile customCertificate) throws Exception;

    CloudWatchLogsClient getAwsCloudWatchClient(AwsCloudWatchConfig config);
    Map<Boolean, List<String>> testCloudWatchConnection(AwsCloudWatchConfig config);
    
}
