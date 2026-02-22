package com.in2it.cats.adapter.v2.creational.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.NormalizationMasterDTO;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;

public class NormalizationConfig extends NodeConfig{
    public NormalizationConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO, NodeConfigurationDataEntity nodeConfigurationDataEntity)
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

        scdfParsePropertiesDTO.getApplicationProperties().put("normalization.processor.json", getSCDFServiceData());

    }


    String getSCDFServiceData()
    {
        List<NormalizationEntity.HeaderMappings> headerMappings = nodeConfigurationDataEntity.getNormalizationEntity().getHeaderMappings();
        List<NormalizationMasterDTO> normalizationDTOs = new ArrayList<>();
        for (NormalizationEntity.HeaderMappings headerMapping : headerMappings) {
            Map<Object, Object> mapData = new HashMap<>();
            NormalizationMasterDTO normalizationDTO = new NormalizationMasterDTO();
            normalizationDTO.setCustomHeaderName(headerMapping.getHeaderName());
            normalizationDTO.setNormalizationLogic(headerMapping.getNormalizationLogicType());
            normalizationDTO.setSelectedHeaderName(headerMapping.getMappedHeaderName());
            normalizationDTO.setCustomHeaderDatatype(headerMapping.getDataType());
            normalizationDTO.setConverterType(headerMapping.getDataType());

            if ( headerMapping.getDataValue() != null) {
                normalizationDTO.setCurrencyOrAccountingSymbol(headerMapping.getDataValue());
                normalizationDTO.setDateTimeFormat(headerMapping.getLocalValue());
                normalizationDTO.setDecimalPlaces(Integer.parseInt(headerMapping.getDecimalPlace()));
            }

            if(headerMapping.getLookupSetting()!=null && !headerMapping.getLookupSetting().isEmpty()) {
                mapData = headerMapping.getLookupSetting().stream()
                        .collect(Collectors.toMap(
                                lookupSetting -> lookupSetting.getLookupValue(),
                                lookupSetting -> {
                                    String lookupDefault = lookupSetting.getDefaultValue();
                                    return (lookupDefault != null && !lookupDefault.isEmpty()) ? lookupDefault : "";
                                }
                        ));

                normalizationDTO.setLookUpMap(mapData);
            }
            normalizationDTOs.add(normalizationDTO);
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(normalizationDTOs).replace("\"", "\\\"");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize normalization data", e);
        }
    }
}
