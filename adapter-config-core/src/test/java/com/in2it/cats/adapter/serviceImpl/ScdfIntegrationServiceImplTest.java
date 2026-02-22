package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.cloud.dataflow.core.ApplicationType;
import org.springframework.cloud.dataflow.rest.client.AppRegistryOperations;
import org.springframework.cloud.dataflow.rest.client.DataFlowTemplate;
import org.springframework.cloud.dataflow.rest.client.SchedulerOperations;
import org.springframework.cloud.dataflow.rest.client.StreamOperations;
import org.springframework.cloud.dataflow.rest.client.TaskOperations;
import org.springframework.cloud.dataflow.rest.resource.AppRegistrationResource;
import org.springframework.cloud.dataflow.rest.resource.LaunchResponseResource;
import org.springframework.cloud.dataflow.rest.resource.LauncherResource;
import org.springframework.cloud.dataflow.rest.resource.StreamDefinitionResource;
import org.springframework.cloud.dataflow.rest.resource.TaskDefinitionResource;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.Links;
import org.springframework.hateoas.PagedModel;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.in2it.cats.adapter.client.SCDFCommunicator;
import com.in2it.cats.adapter.dto.ApplicationInfoDTO;
import com.in2it.cats.adapter.dto.ApplicationRegistrationDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;

@ExtendWith(MockitoExtension.class)
public class ScdfIntegrationServiceImplTest {

	@Mock
	private RestTemplate restTemplate;

	@Mock
	private SCDFCommunicator scdfCommunicator;

	@Mock
	private DataFlowTemplate dataFlowTemplate;

	@Mock
	private PagedModel<AppRegistrationResource> appRegistrationResourcePagedModel;

	@Mock
	private PagedModel<StreamDefinitionResource> streamDefinitionResourcePagedModel;

	@Mock
	private AppRegistryOperations appRegistryOperations;

	@Mock
	private StreamOperations streamOperations;
	@InjectMocks
	private ScdfIntegrationServiceImpl scdfIntegrationService;
	@Mock
	private TaskOperations taskOperations;
	@Mock
	private SchedulerOperations schedulerOperations;


	@BeforeEach
    void setup() {
        ReflectionTestUtils.setField(scdfIntegrationService, "scdfServerIpPort", "serverport");  
        ReflectionTestUtils.setField(scdfIntegrationService, "dataFlowTemplate", dataFlowTemplate);
       
	}


	@Test
	void getRegisteredApplicationsTest() {
		AppRegistrationResource app = mock(AppRegistrationResource.class);
		when(app.getName()).thenReturn("App1");
		when(app.getType()).thenReturn("source");
		when(app.getUri()).thenReturn("http://example.com");

		when(dataFlowTemplate.appRegistryOperations()).thenReturn(appRegistryOperations);
		when(appRegistryOperations.list()).thenReturn(appRegistrationResourcePagedModel);
		when(appRegistrationResourcePagedModel.getContent()).thenReturn(List.of(app));

		scdfIntegrationService.getRegisteredApplications();

		verify(appRegistryOperations).list();
		verify(appRegistrationResourcePagedModel, times(2)).getContent();
	}

	@Test
	void getListOfStreamTest() {
		StreamDefinitionResource stream1 = mock(StreamDefinitionResource.class);
		when(stream1.getName()).thenReturn("Stream1");
		when(stream1.getStatus()).thenReturn("deployed");
		when(stream1.getDescription()).thenReturn("Test Stream");

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.list()).thenReturn(streamDefinitionResourcePagedModel);
		when(streamDefinitionResourcePagedModel.getContent()).thenReturn(List.of(stream1));

		List<ApplicationInfoDTO> result = scdfIntegrationService.getListOfStream();

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals("Stream1", result.get(0).getName());
		assertEquals("deployed", result.get(0).getStatus());
	}

	@Test
	void createStreamTest() {
		String streamName = "Stream1";
		List<String> streamDef = List.of("source", "processor", "sink");
		String streamDescription = "Test Stream";
		boolean deploy = true;

		StreamDefinitionResource createStream = mock(StreamDefinitionResource.class);

		when(createStream.getLinks()).thenReturn(Links.of(Link.of("http://example.com"))); // Simulate that links are
																							// present
		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.createStream(streamName, "source | processor | sink", streamDescription, deploy))
				.thenReturn(createStream);

		boolean result = scdfIntegrationService.createStream(streamName, streamDef, streamDescription, deploy);

		assertTrue(result);
		verify(streamOperations).createStream(streamName, "source | processor | sink", streamDescription, deploy);

		when(createStream.getLinks()).thenReturn(Links.of());
		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.createStream(streamName, "source | processor | sink", streamDescription, deploy))
				.thenReturn(createStream);

		result = scdfIntegrationService.createStream(streamName, streamDef, streamDescription, deploy);

		assertFalse(result);
		verify(streamOperations, times(2)).createStream(streamName, "source | processor | sink", streamDescription,
				deploy);
	}

	@Test
	void deployStreamTest() {
		String streamName = "Stream1";
		Map<String, String> externalProperties = new HashMap<>();

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);

		scdfIntegrationService.deployStream(streamName, externalProperties);

		verify(streamOperations).deploy(streamName, externalProperties);
	}

	@Test
	void unDeployStreamTest() {

		String streamName = "Stream1";

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);

		scdfIntegrationService.unDeployStream(streamName);

		verify(streamOperations).undeploy(streamName);
	}

	@Test
	void getStreamDetailsTest() {
		String streamName = "Stream1";
		StreamDefinitionResource streamDetails = mock(StreamDefinitionResource.class);

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.getStreamDefinition(streamName)).thenReturn(streamDetails);

		ResponseDTO response = scdfIntegrationService.getStreamDetails(streamName);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		verify(streamOperations).getStreamDefinition(streamName);

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.getStreamDefinition(streamName)).thenThrow(new RuntimeException("Stream not found"));

		assertThrows(CatsCustomException.class, () -> scdfIntegrationService.getStreamDetails(streamName));
	}

	@Test
	void destroyStreamTest() {

		String streamName = "Stream1";

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);

		ResponseDTO response = scdfIntegrationService.destroyStream(streamName);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		assertEquals("Stream deleted successfully", ((HashMap) response.getData()).get("message"));
		verify(streamOperations).destroy(streamName);

		doThrow(new RuntimeException("Stream not found")).when(streamOperations).destroy(streamName);

		assertThrows(CatsCustomException.class, () -> scdfIntegrationService.destroyStream(streamName));
	}

	@Test
	void streamLogsByApplicationTest() {
		String streamName = "Stream1";
		String applicationNameInStream = "TestApp";
		String logs = "Logs from Stream1";

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.streamExecutionLog(streamName, applicationNameInStream)).thenReturn(logs);

		ResponseDTO response = scdfIntegrationService.streamLogsByApplication(streamName, applicationNameInStream);

		assertNotNull(response);
		assertEquals(logs, response.getData());
		assertTrue(response.isSuccess());

		when(streamOperations.streamExecutionLog(streamName, applicationNameInStream))
				.thenThrow(new RuntimeException("Logs not found"));

		assertThrows(CatsCustomException.class,
				() -> scdfIntegrationService.streamLogsByApplication(streamName, applicationNameInStream));
	}

	@Test
	void streamLogsTest() {
		String streamName = "Stream1";
		String logs = "Logs from Stream1";

		when(dataFlowTemplate.streamOperations()).thenReturn(streamOperations);
		when(streamOperations.streamExecutionLog(streamName)).thenReturn(logs);

		ResponseDTO response = scdfIntegrationService.streamLogs(streamName);

		assertNotNull(response);
		assertEquals(logs, response.getData());
		assertTrue(response.isSuccess());

		when(streamOperations.streamExecutionLog(streamName)).thenThrow(new RuntimeException("Stream not found"));

		assertThrows(CatsCustomException.class, () -> scdfIntegrationService.streamLogs(streamName));
	}

	@Test
	void registerApplicationTest() {

		ApplicationRegistrationDTO applicationRegistrationDTO = mock(ApplicationRegistrationDTO.class);
		when(applicationRegistrationDTO.getApplicatioName()).thenReturn("TestApp");
		when(applicationRegistrationDTO.getType()).thenReturn("source");
		when(applicationRegistrationDTO.getUri()).thenReturn("http://example.com");
		when(applicationRegistrationDTO.getMetaDataUri()).thenReturn("http://metadata.com");
		when(applicationRegistrationDTO.isForce()).thenReturn(true);

		AppRegistrationResource appRegistrationResource = mock(AppRegistrationResource.class);
		when(appRegistrationResource.getName()).thenReturn("TestApp");

		when(dataFlowTemplate.appRegistryOperations()).thenReturn(appRegistryOperations);
		when(appRegistryOperations.register(applicationRegistrationDTO.getApplicatioName(), ApplicationType.source,
				applicationRegistrationDTO.getUri(), applicationRegistrationDTO.getMetaDataUri(),
				applicationRegistrationDTO.isForce())).thenReturn(appRegistrationResource);

		ResponseDTO responseDTO = scdfIntegrationService.registerApplication(applicationRegistrationDTO);
		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		assertNotNull(responseDTO.getData());
		assertEquals("TestApp", ((AppRegistrationResource) responseDTO.getData()).getName());
		assertNull(responseDTO.getErrorInfo());
		verify(appRegistryOperations).register(applicationRegistrationDTO.getApplicatioName(), ApplicationType.source,
				applicationRegistrationDTO.getUri(), applicationRegistrationDTO.getMetaDataUri(),
				applicationRegistrationDTO.isForce());

		when(applicationRegistrationDTO.getType()).thenReturn("sink");
		when(appRegistryOperations.register(anyString(), any(ApplicationType.class), anyString(), anyString(),
				anyBoolean())).thenReturn(appRegistrationResource);
		responseDTO = scdfIntegrationService.registerApplication(applicationRegistrationDTO);
		assertNotNull(responseDTO);
		verify(appRegistryOperations).register(applicationRegistrationDTO.getApplicatioName(), ApplicationType.sink,
				applicationRegistrationDTO.getUri(), applicationRegistrationDTO.getMetaDataUri(),
				applicationRegistrationDTO.isForce());

		when(applicationRegistrationDTO.getType()).thenReturn("processor");
		when(appRegistryOperations.register(anyString(), any(ApplicationType.class), anyString(), anyString(),
				anyBoolean())).thenReturn(appRegistrationResource);
		responseDTO = scdfIntegrationService.registerApplication(applicationRegistrationDTO);
		assertNotNull(responseDTO);
		verify(appRegistryOperations).register(applicationRegistrationDTO.getApplicatioName(),
				ApplicationType.processor, applicationRegistrationDTO.getUri(),
				applicationRegistrationDTO.getMetaDataUri(), applicationRegistrationDTO.isForce());

		when(applicationRegistrationDTO.getType()).thenReturn("invalidType");
		assertThrows(CatsCustomException.class,
				() -> scdfIntegrationService.registerApplication(applicationRegistrationDTO));

	}

	@Test
	void unRegisterApplicationTest() {
		String applicationName = "TestApp";
		String applicationType = "source";

		when(dataFlowTemplate.appRegistryOperations()).thenReturn(appRegistryOperations);

		ResponseDTO response = scdfIntegrationService.unRegisterApplication(applicationName, applicationType);

		assertNotNull(response);
		assertTrue(response.isSuccess());
		verify(appRegistryOperations).unregister(applicationName, ApplicationType.source);

		applicationType = "processor";
		response = scdfIntegrationService.unRegisterApplication(applicationName, applicationType);
		verify(appRegistryOperations).unregister(applicationName, ApplicationType.processor);

		applicationType = "sink";
		response = scdfIntegrationService.unRegisterApplication(applicationName, applicationType);
		verify(appRegistryOperations).unregister(applicationName, ApplicationType.sink);

		assertThrows(CatsCustomException.class,
				() -> scdfIntegrationService.unRegisterApplication(applicationName, "invalidType"));
		assertThrows(CatsCustomException.class,
				() -> scdfIntegrationService.unRegisterApplication(applicationName, null));

	}

	@Test
	void testlistTasksTest() {
	
	    TaskDefinitionResource task1 = mock(TaskDefinitionResource.class);
	    when(task1.getName()).thenReturn("Task1");
	    when(task1.getDescription()).thenReturn("Sample Task 1");
	    when(task1.getStatus()).thenReturn("DEPLOYED");

	    TaskDefinitionResource task2 = mock(TaskDefinitionResource.class);
	    when(task2.getName()).thenReturn("Task2");
	    when(task2.getDescription()).thenReturn("Sample Task 2");
	    when(task2.getStatus()).thenReturn("UNDEPLOYED");

	
	    PagedModel<TaskDefinitionResource> taskPagedModel = mock(PagedModel.class);
	    when(taskPagedModel.getContent()).thenReturn(List.of(task1, task2));

	 
	    when(dataFlowTemplate.taskOperations()).thenReturn(taskOperations);
	    when(taskOperations.list()).thenReturn(taskPagedModel);


	    scdfIntegrationService.listTasks();

	 
	    verify(taskOperations).list();
	    verify(taskPagedModel).getContent();
	}

	@Test
	void testlistPlatformsOfTasks()
	{
		LauncherResource lanuce =  mock(LauncherResource.class);
		 when(lanuce.getName()).thenReturn("Task1");
		    when(lanuce.getDescription()).thenReturn("Sample Task 1");
		    PagedModel<LauncherResource> lanucePagedModel = mock(PagedModel.class);
		    when(lanucePagedModel.getContent()).thenReturn(List.of(lanuce));
		    when(dataFlowTemplate.taskOperations()).thenReturn(taskOperations);
		    when(taskOperations.listPlatforms()).thenReturn(lanucePagedModel);
		    scdfIntegrationService.listPlatformsOfTasks();
		    verify(taskOperations).listPlatforms();
		    verify(lanucePagedModel).getContent();
	}
	
	@Test
	void testcreateTask()
	{
		TaskDefinitionResource taskDefinitionResource = mock(TaskDefinitionResource.class);
		when(dataFlowTemplate.taskOperations()).thenReturn(taskOperations);
		when(taskOperations.create("bfbeb","fbuebuf","jdcbbb")).thenReturn(taskDefinitionResource);
		scdfIntegrationService.createTask("bfbeb","fbuebuf","jdcbbb");
		verify(taskOperations).create("bfbeb","fbuebuf","jdcbbb");
	}

	@Test
	void testlaunchTask()
	{
		LaunchResponseResource launchresponse = mock(LaunchResponseResource.class);
		when(dataFlowTemplate.taskOperations()).thenReturn(taskOperations);
		when(taskOperations.launch(anyString(),anyMap(),anyList())).thenReturn(launchresponse);
		scdfIntegrationService.launchTask("knei", Map.of("kcbbwe","bcewuvc"),List.of("kbeb"));
		verify(taskOperations).launch(anyString(),anyMap(),anyList());
		
	}
	
}
