package com.in2it.cats.adapter.v2.creational.config;

import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;


public abstract class NodeConfig {
    public ScdfParsePropertiesDTO scdfParsePropertiesDTO;
    public NodeConfigurationDataEntity nodeConfigurationDataEntity;
    public NodeConfig(ScdfParsePropertiesDTO scdfParsePropertiesDTO,NodeConfigurationDataEntity nodeConfigurationDataEntity)
    {
        this.scdfParsePropertiesDTO = scdfParsePropertiesDTO;
        this.nodeConfigurationDataEntity = nodeConfigurationDataEntity;
    }

    abstract void setProperties();



}
