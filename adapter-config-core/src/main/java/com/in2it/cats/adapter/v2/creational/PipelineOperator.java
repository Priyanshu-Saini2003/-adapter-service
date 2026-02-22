package com.in2it.cats.adapter.v2.creational;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.ScdfParsePropertiesDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.repo.ConfigDataRepository;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.v2.creational.config.ClassificationConfig;
import com.in2it.cats.adapter.v2.creational.config.DataParserConfig;
import com.in2it.cats.adapter.v2.creational.config.NodeConfig;
import com.in2it.cats.adapter.v2.creational.config.NormalizationConfig;
import com.in2it.cats.adapter.v2.creational.config.SinkElasticConfig;
import com.in2it.cats.adapter.v2.creational.config.SourceElasticConfig;

@Service
@RequiredArgsConstructor
public class PipelineOperator {


    private final PipelineRepository pipelineRepository;

    private final CustomApplicationInfoRepository customApplicationInfoRepository;

    private final ConfigDataRepository configDataRepository;

    private final NodeConfigurationRepository nodeConfigurationRepo;

    private final ScdfIntegrationService scdfIntegrationService;

    @Value("${scdf.kafka.host}")
    private String scdfKafkaHost;



    public ResponseDTO deployPipeline(String pipelineId) {
        PipelineEntity checkStatusOfPipeline = pipelineRepository.findByPipelineId(pipelineId);
        if(checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.LIVE.getValue())){
            return new ResponseDTO(true, "Pipeline already in Live status", null);
        }

        if(!checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.NOT_STARTED.getValue()) && !checkStatusOfPipeline.getPipelineStatus().equals(ConnectionStatusEnum.PAUSED.getValue())){
            throw new CatsCustomException(new IllegalArgumentException("Pipeline status will be NotStarted OR Paused stage"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }

        // PipelineStreamInfo pipelineStreamInfo = pipelineStreamInfoRepo.findByPipelineId(pipelineId);
        PipelineEntity pipelineEntityInfo = pipelineRepository.findByPipelineId(pipelineId);
        if (pipelineEntityInfo == null) {
            throw new CatsCustomException(new IllegalArgumentException("Pipeline doesn't exist in pipeline stream info"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
        }


        // fetching all data , as per current design there won't be excessive data
        // in this collection which may cause issue while fetching complete data from collection


        List<CustomApplicationInfoEntity> customAppInfoList = customApplicationInfoRepository.findAll();
        Map<String,CustomApplicationInfoEntity> customApplicationMap = customAppInfoList.stream()
                .filter(app -> app.getRegisteredApplicationName() != null && !app.getRegisteredApplicationName().trim().isEmpty())
                .collect(Collectors.toMap(CustomApplicationInfoEntity::getRegisteredApplicationName, Function.identity()));

        // fetching all data of ConfigData collection,  for avoid multiple hit db collection
        // in this collection which may cause issue while fetching complete data from collection

        List<ConfigData> configDataList = configDataRepository.findAll();
        Map<String, ConfigData> configDataMap = configDataList.stream()
                .filter(data -> data.getType() != null && !data.getType().trim().isEmpty())
                .peek(dataMap -> {
                    if (dataMap.getProperties() == null) {
                        throw new CatsCustomException(new IllegalArgumentException("Elastic properties are missing"), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
                    }
                }).collect(Collectors.toMap(ConfigData::getType, Function.identity()));

        // fetching all data of NodeConfigurationData  collection which related to given pipeline, and purpose of  avoid multiple times hit db collection
        // in this collection which may cause issue while fetching complete data from collection

        List<NodeConfigurationDataEntity> nodeConfigurationDataList= nodeConfigurationRepo.findAllByPipelineId(pipelineId);
        Map<String, NodeConfigurationDataEntity> nodeConfigMap = nodeConfigurationDataList.stream()
                .filter(nodeConfig -> nodeConfig.getNodeId() != null && !nodeConfig.getNodeId().trim().isEmpty())
                .collect(Collectors.toMap(NodeConfigurationDataEntity::getNodeId, Function.identity()));


        LinkedHashMap<String, String> nodesAndApplications = pipelineEntityInfo.getApplicationNames().stream().map(appName -> appName.split(": ", 2)).filter(parts -> parts.length == 2).collect(Collectors.toMap(parts -> parts[0].trim(), parts -> parts[1].trim(), (existing, replacement) -> existing, LinkedHashMap::new));

        LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap = new LinkedHashMap<>();
        ScdfParsePropertiesDTO scdfParsePropertiesDTO=new ScdfParsePropertiesDTO();
        for (Map.Entry<String, String> entry : nodesAndApplications.entrySet()) {
            String nodeId = entry.getKey();
            String applicationName = entry.getValue();

            CustomApplicationInfoEntity customAppInfo = customApplicationMap.get(applicationName);
            ConfigData configData = configDataMap.get(customAppInfo.getApplicationName());

            LinkedHashMap<String, Object> scdfApplicationProperties = (LinkedHashMap<String, Object>) configData.getProperties().get("application");
            LinkedHashMap<String, Object> scdfDeploymentProperties = (LinkedHashMap<String, Object>) configData.getProperties().get("deployment");

            NodeConfigurationDataEntity nodeConfigurationDataEntity = nodeConfigMap.get(nodeId);

            scdfParsePropertiesDTO.setApplicationProperties(scdfApplicationProperties);
            scdfParsePropertiesDTO.setProtocolName(customAppInfo.getApplicationName());
            scdfParsePropertiesDTO.setCurrentTopicName(nodeId);
            scdfParsePropertiesDTO.setConnectionId(pipelineEntityInfo.getConnectionId());
            scdfParsePropertiesDTO.setPipeLineId(pipelineId);
            scdfParsePropertiesDTO.setPipelineVersion(checkStatusOfPipeline.getVersion());
            ApplicationNameEnum protocol = ApplicationNameEnum.fromName(customAppInfo.getApplicationName());


//case JSON_PROCESSOR->

            NodeConfig nodeConfigTest = switch (protocol) {
                case SOURCE_ELASTIC -> nodeConfigTest =new SourceElasticConfig(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
                case SINK_ELASTIC -> nodeConfigTest = new SinkElasticConfig(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
                case PROCESSOR -> nodeConfigTest = new DataParserConfig(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
                case CLASSICFICATION -> nodeConfigTest = new ClassificationConfig(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
                case DATA_MAPPER -> nodeConfigTest = new DataParserConfig(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
                case NORMALIZATION -> nodeConfigTest = new NormalizationConfig(scdfParsePropertiesDTO,nodeConfigurationDataEntity);
                case SOURCE_KAFKA_STREAM-> null;
                case SOURCE_KAFKA_API-> null;
                case SOURCE_ACTIVEMQ-> null;
                case SOURCE_UDP-> null;
                case SOURCE_TCP-> null;
                case SOURCE_SNMPV1V2-> null;
                case SOURCE_SNMPV3-> null;
                case SOURCE_HTTP-> null;
                case SOURCE_CLOUDWATCH -> null;
                case REST_API-> null;
                case RULE_BUILDER_ENGINE-> null;
                case JSON_PROCESSOR-> null;
                case SYSLOG_PROCESSOR-> null;
                case XML_TO_JSON_PROCESSOR-> null;
                case REST_API_V2 -> null;
                case SCRIPT_PROCESSOR -> null;
                case SOURCE_FTP -> null;
            };

            scdfParsePropertiesDTO.setPreviousTopicName(nodeId);

            LinkedHashMap<String, LinkedHashMap<String, Object>> innerMap = applicationPropertyTypeMap.computeIfAbsent(nodeId, k -> new LinkedHashMap<>());
            innerMap.put("application", scdfApplicationProperties);
            innerMap.put("deployment", scdfDeploymentProperties);
        }

        deployStreams(pipelineEntityInfo, applicationPropertyTypeMap);
        //ConnectionMasterStatus   connectionMasterStatus = connectorMasterStatusRepository.findByName(Constants.LIVE);
        PipelineEntity existingPipeline = pipelineRepository.findByPipelineId(pipelineId);
        existingPipeline.setPipelineStatus(ConnectionStatusEnum.LIVE.getValue());
        pipelineRepository.save(existingPipeline);

        HashMap<String, String> response = new HashMap<>();
        response.put(Constants.MESSAGE_FOR_PIPELINE, "Stream deployed successfully.");
        // logger.info("Pipeline deployed successfully for pipelineId: {}", pipelineId);

        return new ResponseDTO(true, "Pipeline Deployed Successfully", null);
    }


    public void deployStreams(PipelineEntity pipelineEntityInfo, LinkedHashMap<String, LinkedHashMap<String, LinkedHashMap<String, Object>>> applicationPropertyTypeMap) {
        List<String> applicationNames = pipelineEntityInfo.getApplicationNames();
        LinkedHashMap<String, String> finalProperties = new LinkedHashMap<>();
        for (String appName : applicationNames) {
            String applicationNode = appName.split(": ")[0];
            LinkedHashMap<String, LinkedHashMap<String, Object>> appProperties = applicationPropertyTypeMap.get(applicationNode);

            if (appProperties.containsKey("application")) {
                appProperties.get("application").forEach((key, value) -> {
                    finalProperties.put("app." + applicationNode + "." + key, String.valueOf(value));
                });
            }
            if (appProperties.containsKey("deployment")) {
                appProperties.get("deployment").forEach((key, value) -> {
                    value = String.valueOf(value).concat(","+scdfKafkaHost);
                    finalProperties.put("deployer." + applicationNode + "." + key, String.valueOf(value));
                });
            }
        }

        //  logger.info("Attempting to deploy stream: " + pipelineEntityInfo.getStreamName());
        try {
            scdfIntegrationService.deployStream(pipelineEntityInfo.getPipelineId(), finalProperties);
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
        }
        //  logger.info("Stream deployed successfully: " + pipelineEntityInfo.getStreamName());
        pipelineEntityInfo.setDeploy(true);
        pipelineRepository.save(pipelineEntityInfo);
    }


}
