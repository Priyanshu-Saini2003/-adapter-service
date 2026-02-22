package com.in2it.cats.adapter.serviceImpl;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.in2it.cats.adapter.repo.v2.IServeAlertServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.master.entity.IServeMapperEntity;
import com.in2it.cats.adapter.master.entity.IServeServiceSubServiceMappingEntity;
import com.in2it.cats.adapter.repo.ConfigDataRepository;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.v2.AlertDefinitionRepository;
import com.in2it.cats.adapter.repo.v2.IServeMapperRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationInfoRepository;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.service.TaskService;
import com.in2it.cats.adapter.v2.dto.ActionConfig;
import com.in2it.cats.adapter.v2.dto.AlertConfig;
import com.in2it.cats.adapter.v2.dto.IndexConfig;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity.AlertAction;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {


    private final CustomApplicationInfoRepository customApplicationInfoRepo;

    private final ScdfIntegrationService scdfIntegrationService;

    private final ConfigDataRepository configDataRepo;

    private final AlertDefinitionRepository alertDefinitionRepository;

    private final IntegrationInfoRepository integrationInfoRepository;

    private final IServeMapperRepository iServeMapperRepository;

    private final IServeAlertServiceRepository iServeAlertServiceRepository;

    private final ObjectMapper objectMapper;

    @Value("${spring.data.elasticsearch.cluster-nodes}")
    private String elasticClusterNodes;

    private String elasticReproEnabled;
    @Value("${spring.redis.sentinel.master:defaultMaster}")
    private String sentinelMaster;
    @Value("${spring.redis.sentinel.nodes:defaultNode}")
    private String sentinelNodes;
    @Value("${spring.redis.password:defaultPassword}")
    private String sentinelPassword;

    @Value("${itsm-dev-url-adapter}")
    private String itsmUrl;

    @Value("${iprocess.url}")
    private String iprocessUrl;

    @Value("${elasticsearch.auth.enabled}")
    private boolean authEnabled;

    @Value("${security.encryption.key}")
    private String base64Key;

    @Value("${spring.elasticsearch.username}")
    private String clusterUserName;
    @Value("${spring.elasticsearch.password}")
    private String clusterUserPassword;

    @Override
    public ResponseDTO createTask(String id, String name) {

        CustomApplicationInfoEntity customApplicationInfoEntity = customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME);

        ResponseDTO responseDTO = null;
        try {
            responseDTO = scdfIntegrationService.createTask(name,customApplicationInfoEntity.getRegisteredApplicationName(),name+System.currentTimeMillis());
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
        }

        return responseDTO;



    }

    @Override
    public void destroyTask(String ruleName){
        scdfIntegrationService.destroyTask(ruleName);
    }

    @Override
    public void unschedule(String ruleName){
        scdfIntegrationService.unschedule(ruleName);
    }

    @Override
    public ResponseDTO launchTask(String id,String name) {

        Map<String, Object> taskProperties = ruleEnginePropertySetup(id);
        taskProperties.put("management.server.port","8080");
        taskProperties.put("management.endpoints.web.base-path","/actuator");
        CustomApplicationInfoEntity customApplicationInfoEntity = customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME);

        Map<String,String> finalProperties = new HashMap<>();
        ConfigData configData =   configDataRepo.findByType("Rule Builder");

        Map<String,Object> map = configData.getProperties();

        Map<String,Object> deploymentProperties = (Map<String, Object>) map.get("deployment");

        taskProperties.forEach((key,value) -> { finalProperties.put("app." + customApplicationInfoEntity.getRegisteredApplicationName() + "." + key, String.valueOf(value));});
        deploymentProperties.forEach((key,value) -> { finalProperties.put("deployer." + customApplicationInfoEntity.getRegisteredApplicationName() + "." + key, String.valueOf(value));});


        ResponseDTO responseDTO = null;
        try {
            responseDTO = scdfIntegrationService.launchTask(name,finalProperties,new ArrayList<>());
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "core.srv.issue");
        }
        return responseDTO;

    }

    private Map<String, Object> ruleEnginePropertySetup(String id) {

        Map<String,Object> taskProperties = new HashMap<>();

        Map<String, Object> masterIserve = masterIserve();
//        String userName = (String) masterIserve.get("userName");
//        String password = (String) masterIserve.get("password");
//        String fianlUserNamePassword=userName+":"+password;
//        String userNamePasswordEncode= encodData(fianlUserNamePassword);

        String alertConfigData= alertObjectConverter(id);
        taskProperties.put("elasticsearch.host-adapter",elasticClusterNodes);
        taskProperties.put("config.json-adapter",alertConfigData);
        taskProperties.put("itsm-dev-url-adapter",itsmUrl);
        taskProperties.put("iprocess-dev-url-adapter",iprocessUrl);
        taskProperties.put("userNameAndPassword-adapter",masterIserve.get("authorization"));
        taskProperties.put("spring.redis.sentinel.master",sentinelMaster);
        taskProperties.put("spring.redis.sentinel.nodes",sentinelNodes);
        taskProperties.put("spring.redis.sentinel.password",sentinelPassword);
        taskProperties.put("elasticsearch.auth.enabled",authEnabled);
        taskProperties.put("security.encryption.key",base64Key);
        taskProperties.put("spring.elasticsearch.username-adapter",clusterUserName);
        taskProperties.put("spring.elasticsearch.password-adapter",clusterUserPassword);

        return taskProperties;
    }

    private String getPropertyPrefix() {
        CustomApplicationInfoEntity customApplicationInfoEntity = customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME);

        return "app."+customApplicationInfoEntity.getRegisteredApplicationName()+".";
    }

    @Override
    public void scheduleTask(String id, String name) {

        Optional<AlertDefinitionEntity> alertData = alertDefinitionRepository.findById(id);
        if(alertData.isEmpty()) {
            throw new CatsCustomException(new Exception(), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
        }
        AlertDefinitionEntity alertDefinition = alertData.get();
        String cronExpression = generateCron(Math.toIntExact(alertDefinition.getRuleLogic().getRunConditionTime()),alertDefinition.getRuleLogic().getRunConditionTimeUnit());


        Map<String, Object> taskProperties = ruleEnginePropertySetup(id);
        taskProperties.put("management.server.port","8080");
        taskProperties.put("management.endpoints.web.base-path","/actuator");
        CustomApplicationInfoEntity customApplicationInfoEntity = customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME);

        Map<String,String> finalProperties = new HashMap<>();
        ConfigData configData =   configDataRepo.findByType("Rule Builder");

        Map<String,Object> map = configData.getProperties();

        Map<String,Object> deploymentProperties = (Map<String, Object>) map.get("deployment");

        taskProperties.forEach((key,value) -> { finalProperties.put("app." + customApplicationInfoEntity.getRegisteredApplicationName() + "." + key, String.valueOf(value));});
        deploymentProperties.forEach((key,value) -> { finalProperties.put("deployer." + customApplicationInfoEntity.getRegisteredApplicationName() + "." + key, String.valueOf(value));});

        finalProperties.put("scheduler.kubernetes.cron.expression",cronExpression);
        finalProperties.put("deployer.*.kubernetes.image-pull-secret","dockerhub-secret");
        finalProperties.put("deployer.*.kubernetes.deleteJob","true");
        finalProperties.put("deployer.*.kubernetes.deleteCompletedPods","true");
        finalProperties.put("deployer.*.kubernetes.jobTTLSecondsAfterFinished","300");
        try {
            scdfIntegrationService.schedule(name+"-schedule",name,finalProperties,new ArrayList<>());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }


    private String generateCron(int interval, String unit) {
        unit = unit.toLowerCase();
        switch (unit) {
            case "seconds","second":
                // Standard UNIX cron does not support seconds — only Quartz does.
                // If you still want seconds, you'd need Quartz.
                throw new IllegalArgumentException("UNIX cron does not support seconds.");
            case "minutes","minute":
                return "*/" + interval + " * * * *"; // every X minutes
            case "hours","hour":
                return "0 */" + interval + " * * *"; // every X hours
            case "days","day":
                return "0 0 */" + interval + " * *"; // every X days
            case "weeks","week":
                // In UNIX cron, no direct support for "every X weeks"
                // Approximating: run weekly on Sunday
                return "0 0 * * 0"; // every week (Sunday)
            default:
                throw new IllegalArgumentException("Unsupported time unit: " + unit);
        }
    }



    private String cronExpressionGenerator(long runQueryInEveryMillis, Long startTimeInMillis) {


        long intervalSeconds = TimeUnit.MILLISECONDS.toSeconds(runQueryInEveryMillis);

        if (intervalSeconds < 60) {
            return String.format("*/%d * * * * *", intervalSeconds);
        } else if (intervalSeconds < 3600) {
            long minutes = intervalSeconds / 60;
            return String.format("0 */%d * * * *", minutes);
        } else if (intervalSeconds < 86400) {
            long hours = intervalSeconds / 3600;
            return String.format("0 0 */%d * * *", hours);
        } else {
            long days = intervalSeconds / 86400;
            return String.format("0 0 0 */%d * *", days);
        }
    }

    public String alertObjectConverter(String id){

    	Map<String, Object> finalResponse=new HashMap<>();
    	String base64Encoded = null;

    	Optional<AlertDefinitionEntity> alertData = alertDefinitionRepository.findById(id);
    	if(alertData.isEmpty()) {
    		 throw new CatsCustomException(new Exception(), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
    	}
    	AlertDefinitionEntity alertDefinition = alertData.get();

    	AlertConfig alertConfig=new AlertConfig();
    	ArrayList<ActionConfig> actionConfigList= new ArrayList<ActionConfig>();


    	IndexConfig indexConfig=new IndexConfig();
    	indexConfig.setIndexName(alertDefinition.getSchemaName());
    	indexConfig.setEventType(alertDefinition.getAlertConfiguration().getEventType().get(0));
    	alertConfig.setIndexes(List.of(indexConfig));
    	if("exist".equalsIgnoreCase(alertDefinition.getSource())) {
    		alertConfig.setQueryInString("");
    	}
        alertConfig.setId(id);
        alertConfig.setClearEventQuery(alertDefinition.getAlertClearLogic().getQuery());
        alertConfig.setClearEventEntityHeaders(alertDefinition.getAlertClearLogic().getEventEntityHeaders());
        alertConfig.setEventEntityHeaders(alertDefinition.getRuleLogic().getEventEntityHeaders());
    	alertConfig.setQueryInString(alertDefinition.getRuleLogic().getRuleQuery());
    	alertConfig.setAlertName(alertDefinition.getAlertName());
    	alertConfig.setSeverity(alertDefinition.getAlertConfiguration().getSeverity());
    	alertConfig.setCategory(alertDefinition.getAlertConfiguration().getCategory());
    	alertConfig.setSubcategory(alertDefinition.getAlertConfiguration().getAssociatedSubCategory());
    	alertConfig.setLowLevelCategory(alertDefinition.getAlertConfiguration().getLowLevelCategory());
    	alertConfig.setAssociatedCategory(alertDefinition.getAlertConfiguration().getAssociatedSubCategory());
    	alertConfig.setGroupBy(alertDefinition.getAlertConfiguration().getGroupBy());
    	alertConfig.setMitreAttack(alertDefinition.getAlertConfiguration().getMitreAttack());
        alertConfig.setOccurrence(alertDefinition.getAlertConfiguration().getOccurrence());
    	Long alertWaitTime = alertDefinition.getAlertConfiguration().getAlertWaitTime();
    	if(alertWaitTime == null || alertWaitTime.equals(0L)) {
    		alertConfig.setAlertWaitTime(0);
    		alertConfig.setAlertWaitTimeFormat("Seconds");
    	}
    	alertConfig.setAlertWaitTime(Math.toIntExact(alertWaitTime));
    	alertConfig.setAlertWaitTimeFormat(alertDefinition.getAlertConfiguration().getTimeUnit());
    	alertConfig.setRunConditionEvery(Math.toIntExact(alertDefinition.getRuleLogic().getRunConditionTime()));
    	alertConfig.setRunConditionEveryFormat(alertDefinition.getRuleLogic().getRunConditionTimeUnit());
    	alertConfig.setSearchLastWithin(Math.toIntExact(alertDefinition.getRuleLogic().getSearchTime()));
    	alertConfig.setSearchLastWithinFormat(alertDefinition.getRuleLogic().getSearchTimeUnit());
        if(alertDefinition.getEventClassificationIds() != null && !alertDefinition.getEventClassificationIds().isEmpty()) {
            alertConfig.setEventClassificationId(alertDefinition.getEventClassificationIds().get(0));
        }
        alertConfig.setServiceId(alertDefinition.getAlertConfiguration().getServiceId());
        alertConfig.setSubServiceId(alertDefinition.getAlertConfiguration().getSubServiceId());
        //adding alert service subservice data
//        addAlertServiceSubServiceData(alertConfig);

           for (AlertAction action : alertDefinition.getAlertActions()) {
        	   ActionConfig  actionConfig=new ActionConfig();

               if (action.getAlertAction() != null) {
                   Optional<IntegrationInfoEntity> integrationConfig = integrationInfoRepository.findById(action.getIntegrationDataId()==null?action.getRunbookId():action.getIntegrationDataId());
                   if (integrationConfig.isEmpty()) {
                       throw new CatsCustomException(new Exception(), HttpStatus.NOT_FOUND.toString(), Constants.DATA_DOES_NOT_EXIST);
                   }

                   IntegrationInfoEntity integrationInfo = integrationConfig.get();

                   Map<String, String> collectHeaderMap = integrationInfo.getSchemaHeaderMappings().stream()
                           .filter(Objects::nonNull)
                           .flatMap((IntegrationInfoEntity.SchemaHeaderMapping schemaHeaderMapping) -> {
                               List<IntegrationInfoEntity.HeaderIntegration> headerIntegrations = schemaHeaderMapping.getHeaderIntegrations();
                               return headerIntegrations != null ? headerIntegrations.stream() : Stream.empty();
                           })
                           .filter(Objects::nonNull)
                           .collect(Collectors.toMap(
                                   IntegrationInfoEntity.HeaderIntegration::getIntegratedHeader,
                                   IntegrationInfoEntity.HeaderIntegration::getSelectedHeader,
                                   (existing, replacement) -> existing // handles duplicate keys
                           ));

                   actionConfig.setAlertAction(action.getAlertAction());
                   actionConfig.setTool(action.getTool());
                   actionConfig.setWorkflowType(action.getWorkflowType());
                   actionConfig.setIntegration(action.getIntegration());
                   actionConfig.setOrder(Math.toIntExact(action.getOrder()));
                   actionConfig.setWaitTime((action == null || action.equals(0L)) ? 0 : Math.toIntExact(action.getWaitTime()));
                   actionConfig.setWaitTimeFormat(action.getTimeUnit());
                   if(action.isRunbook()){
                       actionConfig.setRunbookId(action.getRunbookId());
                       actionConfig.setRunbookName(integrationInfo.getName());
                       actionConfig.setRunbook(action.isRunbook());
                       actionConfig.setWorkflow(integrationInfo.getApiInfo().getWorkflow());
                   }
                   actionConfig.setAuto(action.isAuto());
                   actionConfig.setIServeMappingMaster(masterIserve());
                   actionConfig.setHeaderMappings(collectHeaderMap);
                   actionConfigList.add(actionConfig);
               }
		}

           finalResponse.put("alert", alertConfig);
           finalResponse.put("action", actionConfigList);
        String jsonString = null;
        try {
            jsonString = objectMapper.writeValueAsString(finalResponse);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return jsonString;

    }

    private Map<String, Object> masterIserve(){
       List<IServeMapperEntity> iserveMapp = iServeMapperRepository.findAll();
 	   Map<String, Object> iServeValue = objectMapper.convertValue(iserveMapp.get(0), Map.class);
		return iServeValue;

    }

    private String encodData(Object  object) {
    	String base64Encoded=null;
    	try {
			  String jsonString = objectMapper.writeValueAsString(object);
			  base64Encoded = Base64.getEncoder().encodeToString(jsonString.getBytes(StandardCharsets.UTF_8));
		  } catch (JsonProcessingException e) {

			throw new RuntimeException("Failed to serialize ProcessingRule", e);
		}
		return base64Encoded;

    }

    /**
     * method to add alert service id and subservice id to alert config
     *
     * @param alertConfig
     */
    private void addAlertServiceSubServiceData(AlertConfig alertConfig) {
        System.out.println("alertName : " + alertConfig.getAlertName());
        IServeServiceSubServiceMappingEntity iServeServiceSubServiceMappingEntity = iServeAlertServiceRepository.findByAlertName(alertConfig.getAlertName());
        if (iServeServiceSubServiceMappingEntity != null) {
            alertConfig.setServiceId(iServeServiceSubServiceMappingEntity.getServiceId());
            alertConfig.setSubServiceId(iServeServiceSubServiceMappingEntity.getSubServiceId());
        }
    }

}
