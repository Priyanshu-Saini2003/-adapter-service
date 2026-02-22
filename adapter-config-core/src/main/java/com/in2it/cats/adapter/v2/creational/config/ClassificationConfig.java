package com.in2it.cats.adapter.v2.creational.config;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;

public class ClassificationConfig extends NodeConfig{

    public ClassificationConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO, NodeConfigurationDataEntity nodeConfigurationDataEntity)
    {
        super(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
    }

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

//        scdfParsePropertiesDTO.getApplicationProperties().put("classification.config.data", getSCDFServiceData());
    }


//    String getSCDFServiceData()
//    {
//        List<ClassificationEntity.ConfigurationDetails> classifiedData = nodeConfigurationDataEntity.getClassificationEntity().getDetails();
//        try {
//            ObjectMapper objectMapper = new ObjectMapper();
//            return objectMapper.writeValueAsString(classifiedData).replace("\"", "\\\"");
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException("Failed to serialize classification data", e);
//        }
//    }
}
