package com.in2it.cats.adapter.v2.creational.config;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.ParserTypeMasterDataRepository;
import com.in2it.cats.adapter.repo.v2.ParsingRepository;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

public class DataParserConfig extends NodeConfig{
    public DataParserConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO, NodeConfigurationDataEntity nodeConfigurationDataEntity)
    {
        super(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
    }

    @Autowired
    private ParserTypeMasterDataRepository parserTypeMasterDataRepository;

    @Autowired
    ParsingRepository parsingRepository;




    @Value("${scdf.kafka.ip}")
    private String scdfKafkaIP;


    @Override
    void setProperties()
    {
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.kafka.binder.brokers", scdfKafkaIP);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-in-0.destination", scdfParsePropertiesDTO.getPreviousTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-out-0.destination", scdfParsePropertiesDTO.getCurrentTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.transformMessage-in-0.group", UUID.randomUUID().toString());
        scdfParsePropertiesDTO.getApplicationProperties().put("service.node.id", scdfParsePropertiesDTO.getCurrentTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("pipeline.name", scdfParsePropertiesDTO.getPipeLineId());
        scdfParsePropertiesDTO.getApplicationProperties().put("fail.message.kafka.topic", scdfParsePropertiesDTO.getApplicationProperties().get("fail.message.kafka.topic"));

        scdfParsePropertiesDTO.getApplicationProperties().put("processor.groks", getSCDFServiceData());
    }


    String getSCDFServiceData()
    {

        Optional<ParsingEntity> parsingEntity = parsingRepository.findByNodeIdAndPipelineId(nodeConfigurationDataEntity.getNodeId(),nodeConfigurationDataEntity.getPipelineId());

        if (parsingEntity.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Bucket doesn't exist"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }


        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(parsingEntity.get());
            String base64Encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
            return base64Encoded;

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize updated parsing grok Object for core service properties input data", e);
        }
    }





}
