package com.in2it.cats.adapter.v2.creational.config;

import org.springframework.beans.factory.annotation.Value;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.SourceConnectionEntity;

public class SourceElasticConfig extends NodeConfig{
    public SourceElasticConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO, NodeConfigurationDataEntity nodeConfigurationDataEntity)
    {
        super(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
    }


    @Value("${scdf.kafka.ip}")
    private String scdfKafkaIP;
    @Value("${spring.data.elasticsearch.cluster-nodes}")
    private String clusterNodes;
    @Value("${spring.data.elasticsearch.cluster-name}")
    private String clusterName;
    @Value("${spring.elasticsearch.username}")
    private String clusterUserName;
    @Value("${spring.elasticsearch.password}")
    private String clusterUserPassword;
    @Value("${elasticsearch.auth.enabled}")
    private boolean authEnabled;
    @Value("${security.encryption.key}")
    private String base64Key;

    @Override
    void setProperties()
    {
        SourceConnectionEntity sourceConnection = nodeConfigurationDataEntity.getSourceConnectionEntity();
        scdfParsePropertiesDTO.setIndexName(sourceConnection.getIndexName());


        // elasticsearch properties
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-nodes", clusterNodes);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-name", clusterName);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.username", clusterUserName);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.password", clusterUserPassword);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.kafka.binder.brokers", scdfKafkaIP);
        scdfParsePropertiesDTO.getApplicationProperties().put("elasticsearch.auth.enabled",authEnabled);
        scdfParsePropertiesDTO.getApplicationProperties().put("security.encryption.key",base64Key);


       // handleSourceAndSinkElasticProperties(scdfParsePropertiesDTO);
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.indexname", scdfParsePropertiesDTO.getIndexName());
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.startTimestamp", scdfParsePropertiesDTO.getPauseTimeInMillis());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.addMessageToSource-out-0.destination", scdfParsePropertiesDTO.getCurrentTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("pipeline.version.name",scdfParsePropertiesDTO.getPipelineVersion());
    }


    String getSCDFServiceData()
    {

        return null;
    }
}
