package com.in2it.cats.adapter.serviceImpl;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.dataflow.core.ApplicationType;
import org.springframework.cloud.dataflow.rest.client.DataFlowTemplate;
import org.springframework.cloud.dataflow.rest.resource.AppRegistrationResource;
import org.springframework.cloud.dataflow.rest.resource.LaunchResponseResource;
import org.springframework.cloud.dataflow.rest.resource.LauncherResource;
import org.springframework.cloud.dataflow.rest.resource.StreamDefinitionResource;
import org.springframework.cloud.dataflow.rest.resource.TaskDefinitionResource;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.in2it.cats.adapter.client.SCDFCommunicator;
import com.in2it.cats.adapter.dto.ApplicationInfoDTO;
import com.in2it.cats.adapter.dto.ApplicationRegistrationDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.service.ScdfIntegrationService;

@Service
@RequiredArgsConstructor
public class ScdfIntegrationServiceImpl implements ScdfIntegrationService {


    private final RestTemplate restTemplate;

    @Value("${scdf.server.ip.port}")
    private String scdfServerIpPort;

    private DataFlowTemplate dataFlowTemplate;

    public static final org.apache.logging.log4j.Logger LOGGER = LogManager.getLogger(ScdfIntegrationServiceImpl.class);

    private DataFlowTemplate getDataFlowTemplate() {

        if (dataFlowTemplate == null) {
            try {
                dataFlowTemplate = new DataFlowTemplate(
                        new URI(scdfServerIpPort), restTemplate, null);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }
        return dataFlowTemplate;
    }

    @Override
    public void getRegisteredApplications() {

        PagedModel<AppRegistrationResource> apps = getDataFlowTemplate().appRegistryOperations().list();

        LOGGER.info(String.format("Retrieved {} application(s)",
                apps.getContent().size()));

        for (AppRegistrationResource app : apps.getContent()) {
            LOGGER.info(String.format("App Name: {}, App Type: {}, App URI: {}",
                    app.getName(),
                    app.getType(),
                    app.getUri()));
        }
    }

    @Override
    public List<ApplicationInfoDTO> getListOfStream() {
        List<ApplicationInfoDTO> apps = new ArrayList<>();
        PagedModel<StreamDefinitionResource> streamList = getDataFlowTemplate().streamOperations().list();
        for (StreamDefinitionResource app : streamList.getContent()) {
            apps.add(new ApplicationInfoDTO(app.getName(), app.getStatus(), app.getDescription()));
        }
        return apps;
    }

    @Override
    public boolean createStream(String streamName, List<String> streamDef, String streamDescription, boolean deploy) {
        String streamDefinition = streamDef.stream().collect(Collectors.joining(" | "));

        StreamDefinitionResource createStream = getDataFlowTemplate().streamOperations().createStream(streamName, streamDefinition, streamDescription, deploy);

        List link = createStream.getLinks().stream().toList();
        if (link.size() > 0) {
            return Boolean.valueOf(true);
        } else {
            return Boolean.valueOf(false);
        }
    }

    @Override
    public void deployStream(String streamName, Map<String, String> externalProperties) {
        getDataFlowTemplate().streamOperations().deploy(streamName, externalProperties);

    }

    @Override
    public void unDeployStream(String streamName) {
        getDataFlowTemplate().streamOperations().undeploy(streamName);

    }

    @Override
    public ResponseDTO getStreamDetails(String streamName) {
        try {
            StreamDefinitionResource streamDetails = getDataFlowTemplate().streamOperations().getStreamDefinition(streamName);
            ResponseDTO responseDTO = new ResponseDTO();
            responseDTO.setData(streamDetails);
            responseDTO.setSuccess(true);
            responseDTO.setErrorInfo(null);

            return responseDTO;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "stream.not.found");
        }
    }

    @Override
    public ResponseDTO destroyStream(String streamName) {
        try {
            getDataFlowTemplate().streamOperations().destroy(streamName);
            ResponseDTO responseDTO = new ResponseDTO();
            HashMap hashMap = new HashMap<>();
            hashMap.put("message", "Stream deleted successfully");
            hashMap.put("description", "");
            responseDTO.setData(hashMap);
            responseDTO.setSuccess(true);
            responseDTO.setErrorInfo(null);
            return responseDTO;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "stream.not.found");
        }
    }

    @Override
    public ResponseDTO registerApplication(ApplicationRegistrationDTO applicationRegistrationDTO) {

        ApplicationType type = null;
        switch (applicationRegistrationDTO.getType()) {
            case "source":
                type = ApplicationType.source;
                break;
            case "sink":
                type = ApplicationType.sink;
                break;
            case "processor":
                type = ApplicationType.processor;
                break;
        }

        try {
            if (type != null) {
                AppRegistrationResource app = getDataFlowTemplate().appRegistryOperations().register(applicationRegistrationDTO.getApplicatioName(), type, applicationRegistrationDTO.getUri(), applicationRegistrationDTO.getMetaDataUri(), applicationRegistrationDTO.isForce());
                ResponseDTO responseDTO = new ResponseDTO();
                responseDTO.setData(app);
                responseDTO.setSuccess(true);
                responseDTO.setErrorInfo(null);
                return responseDTO;
            } else {
                throw new CatsCustomException(new RuntimeException("type can not be null"), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "type.not.found");
            }
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "stream.not.found");
        }
    }

    @Override
    public ResponseDTO unRegisterApplication(String applicationName, String applicationType) {
        try {
            ApplicationType type = null;
            switch (applicationType) {
                case "source":
                    type = ApplicationType.source;
                    break;
                case "sink":
                    type = ApplicationType.sink;
                    break;
                case "processor":
                    type = ApplicationType.processor;
                    break;
            }
            if (type != null) {
                getDataFlowTemplate().appRegistryOperations().unregister(applicationName, type);
                ResponseDTO responseDTO = new ResponseDTO();
                HashMap hashMap = new HashMap<>();
                hashMap.put("message", "Application unregistered successfully");
                hashMap.put("description", "");
                responseDTO.setData(hashMap);
                responseDTO.setSuccess(true);
                responseDTO.setErrorInfo(null);
                return responseDTO;
            } else {
                throw new CatsCustomException(new RuntimeException("type can not be null"), HttpStatus.INTERNAL_SERVER_ERROR.toString(), "type.not.found");
            }
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "application.not.found");
        }
    }

    @Override
    public ResponseDTO streamLogsByApplication(String streamName, String applicationNameInStream) {
        try {
            String logs = getDataFlowTemplate().streamOperations().streamExecutionLog(streamName, applicationNameInStream);
            ResponseDTO responseDTO = new ResponseDTO();
            responseDTO.setData(logs);
            responseDTO.setSuccess(true);
            responseDTO.setErrorInfo(null);
            return responseDTO;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "stream.not.found");
        }
    }

    @Override
    public ResponseDTO streamLogs(String streamName) {
        try {
            String logs = getDataFlowTemplate().streamOperations().streamExecutionLog(streamName);
            ResponseDTO responseDTO = new ResponseDTO();
            responseDTO.setData(logs);
            responseDTO.setSuccess(true);
            responseDTO.setErrorInfo(null);
            return responseDTO;
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "stream.not.found");
        }
    }

    @Override
    public ResponseDTO listTasks() {
        PagedModel<TaskDefinitionResource> apps = getDataFlowTemplate().taskOperations().list();
        for (TaskDefinitionResource app : apps.getContent()) {
            LOGGER.info(String.format("App Name: {} , App description: {} , App status: {} ",
                    app.getName(),
                    app.getDescription(),
                    app.getStatus()));
        }
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(apps);
        responseDTO.setSuccess(true);
        responseDTO.setErrorInfo(null);
        return responseDTO;
    }

    @Override
    public ResponseDTO listPlatformsOfTasks() {
        PagedModel<LauncherResource> resources = getDataFlowTemplate().taskOperations().listPlatforms();
        for (LauncherResource app : resources.getContent()) {
            LOGGER.info(String.format("App Name: {} , App description: {} , App options: {} ",
                    app.getName(),
                    app.getDescription(),
                    app.getOptions()));
        }
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(resources);
        responseDTO.setSuccess(true);
        responseDTO.setErrorInfo(null);
        return responseDTO;
    }

    @Override
    public ResponseDTO createTask(String taskName, String taskDefinition, String taskDescription) {
        TaskDefinitionResource taskDefinitionResource = getDataFlowTemplate().taskOperations().create(taskName, taskDefinition, taskDescription);
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(taskDefinitionResource);
        responseDTO.setSuccess(true);
        responseDTO.setErrorInfo(null);
        return responseDTO;
    }

    @Override
    public void destroyTask(String taskName) {
        getDataFlowTemplate().taskOperations().destroy(taskName);
    }

    @Override
    public ResponseDTO launchTask(String taskName, Map<String, String> taskProperties, List<String> taskCommandLineArguments) {
        LaunchResponseResource launchResponseResource = getDataFlowTemplate().taskOperations().launch(taskName, taskProperties, taskCommandLineArguments);
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setData(launchResponseResource);
        responseDTO.setSuccess(true);
        responseDTO.setErrorInfo(null);
        return responseDTO;
    }

    @Override
    public void scheduleByPlatform(String scheduleName, String taskDefinitionName, Map<String, String> taskProperties, List<String> commandLineArgs, String platform) {
        getDataFlowTemplate().schedulerOperations().schedule(scheduleName, taskDefinitionName, taskProperties, commandLineArgs, platform);
    }

    @Override
    public void schedule(String scheduleName, String taskDefinitionName, Map<String, String> taskProperties, List<String> commandLineArgs) {
        getDataFlowTemplate().schedulerOperations().schedule(scheduleName, taskDefinitionName, taskProperties, commandLineArgs);
    }

    @Override
    public void unscheduleByPlatform(String scheduleName, String platform) {
        getDataFlowTemplate().schedulerOperations().unschedule(scheduleName, platform);
    }

    @Override
    public void unschedule(String scheduleName) {
        getDataFlowTemplate().schedulerOperations().unschedule(scheduleName);
    }
}
