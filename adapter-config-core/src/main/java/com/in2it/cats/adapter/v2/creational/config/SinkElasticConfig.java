package com.in2it.cats.adapter.v2.creational.config;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;

public class SinkElasticConfig extends NodeConfig{
    public SinkElasticConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO, NodeConfigurationDataEntity nodeConfigurationDataEntity)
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

        List<String> aliasNameList = nodeConfigurationDataEntity.getWarehouseIndexSetEntity().getIndicesList().stream().map(e -> e.getAlias()).toList();
        String aliasName = aliasNameList.size() == 1 ? aliasNameList.get(0) : String.join(",", aliasNameList);
        scdfParsePropertiesDTO.setWarehouseIndexName(aliasName);


        scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-nodes", clusterNodes);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.data.elasticsearch.cluster-name", clusterName);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.username", clusterUserName);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.elasticsearch.password", clusterUserPassword);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.kafka.binder.brokers", scdfKafkaIP);
        scdfParsePropertiesDTO.getApplicationProperties().put("elasticsearch.auth.enabled",authEnabled);
        scdfParsePropertiesDTO.getApplicationProperties().put("security.encryption.key",base64Key);


        //handleSourceAndSinkElasticProperties(scdfParsePropertiesDTO);
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.messageSaved-in-0.group", UUID.randomUUID().toString());
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.indexname", scdfParsePropertiesDTO.getWarehouseIndexName());
        scdfParsePropertiesDTO.getApplicationProperties().put("spring.cloud.stream.bindings.messageSaved-in-0.destination", scdfParsePropertiesDTO.getPreviousTopicName());
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.isgenerate_logid", false);
        scdfParsePropertiesDTO.getApplicationProperties().put("elastic.destination.ismulti.warehouse",true);
    }


    String  getSCDFServiceData()
    {
        return null;
    }
}
