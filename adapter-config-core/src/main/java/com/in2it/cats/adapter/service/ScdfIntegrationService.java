package com.in2it.cats.adapter.service;

import java.util.List;
import java.util.Map;

import com.in2it.cats.adapter.dto.ApplicationInfoDTO;
import com.in2it.cats.adapter.dto.ApplicationRegistrationDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;

public interface ScdfIntegrationService
{

    // related to application registered of type (source, sink, processor)

    public void getRegisteredApplications();
    public List<ApplicationInfoDTO> getListOfStream();
    public boolean createStream(String streamName , List<String> streamDef,String streamDescription, boolean deploy);
    public void deployStream(String streamName, Map<String , String> externalProperties);
    public void unDeployStream(String streamName);
    public ResponseDTO getStreamDetails(String streamName);
    public ResponseDTO destroyStream(String streamName);
    public ResponseDTO registerApplication(ApplicationRegistrationDTO applicationRegistrationDTO);
    public ResponseDTO unRegisterApplication(String applicationName,String applicationType);
    public ResponseDTO streamLogsByApplication(String streamName,String applicationNameInStream);
    public ResponseDTO streamLogs(String streamName);

    // related to application registered of type task and its scheduling

    public ResponseDTO listTasks();
    public ResponseDTO listPlatformsOfTasks();
    public ResponseDTO createTask(String taskName, String taskDefinition, String taskDescription);
    public ResponseDTO launchTask(String taskName, Map<String, String> taskProperties, List<String> taskCommandLineArguments);
    public void scheduleByPlatform(String scheduleName, String taskDefinitionName, Map<String, String> taskProperties, List<String> commandLineArgs, String platform);
    public void schedule(String scheduleName, String taskDefinitionName, Map<String, String> taskProperties, List<String> commandLineArgs);
    public void unscheduleByPlatform(String scheduleName, String platform);
    public void unschedule(String scheduleName);
    public void destroyTask(String taskName) ;
}
