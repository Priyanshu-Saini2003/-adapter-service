package com.in2it.cats.adapter.v2.creational.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;

public class DataMapperConfig extends NodeConfig{
    public DataMapperConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO, NodeConfigurationDataEntity nodeConfigurationDataEntity)
    {
        super(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
    }
    @Value("${scdf.kafka.ip}")
    private String scdfKafkaIP;

    @Autowired
    private SchemaDetailsMasterRepository schemaDetailsMasterRepository;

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

        scdfParsePropertiesDTO.getApplicationProperties().put("isense.processor.mapper.config", getSCDFServiceData());
    }


    String getSCDFServiceData()
    {
        List<DataMapperEntity.SchemaInfo> schemas =  nodeConfigurationDataEntity.getDataMapperEntity().getSchemas();



        List<HashMap<String,Object>> schemaList = new ArrayList<>();
        schemas.stream().filter(schema->schema != null).forEach(schema -> {
            HashMap<String,Object> mapperDataConfig = new HashMap<>();
            mapperDataConfig.put("schemaName",schema.getSchemaName());

            Map<String, String> header = schema.getDataMappingInfo().stream().filter(headerInfo -> headerInfo.getDataTransformation() == null)
                    .collect(Collectors.toMap(
                            headerInfo -> headerInfo.getDestinationHeaders().get(0).getDestinationName(),
                            headerInfo -> headerInfo.getSourceHeaders().get(0).getSourceName()
                    ));
            mapperDataConfig.put("oneToOneMapping",header);


            List<String> scriptList = schema.getDataMappingInfo().stream().filter(headerInfo -> headerInfo.getDataTransformation() != null)
                    .filter(headerInfo -> "SPLIT".equalsIgnoreCase(headerInfo.getDataTransformation().getTransformationOperation().getOperationType())  || "MERGE".equalsIgnoreCase(headerInfo.getDataTransformation().getTransformationOperation().getOperationType()))
                    .map(headerInfo-> headerInfo.getDataTransformation().getScriptKey())
                    .toList();
            HashMap derivedMapping = new HashMap();
            derivedMapping.put("js",scriptList);
            mapperDataConfig.put("derivedMapping",derivedMapping);

            if(!schema.getMapperName().isBlank())
            {
                Optional<SchemaDetailsMaster> schemaDetailsMaster = schemaDetailsMasterRepository.findBySchemaName(schema.getSchemaName());
                Map<String,Object> lookUpMapping=  schemaDetailsMaster.get().getMappingList().stream().filter(mappingEntry-> mappingEntry.getMapperName().equalsIgnoreCase(schema.getMapperName())).toList()
                        .stream().findFirst().get().getHeaderMappingList().stream().filter(mappingHeader->mappingHeader.getTransformationType().equalsIgnoreCase("lookup"))
                        .collect(Collectors.toMap(mappingHeader-> mappingHeader.getDestinationColumnName(),mappingHeader-> mappingHeader.getLookupData()));
                mapperDataConfig.put("lookUpMapping",lookUpMapping);
            }

            mapperDataConfig.put("orderOfExecution", Arrays.asList("ONE_TO_ONE","LOOK_UP","DERIVED"));
            schemaList.add(mapperDataConfig);
        });

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(schemaList).replace("\"", "\\\"");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize Data_Mapper data", e);
        }
    }
}
