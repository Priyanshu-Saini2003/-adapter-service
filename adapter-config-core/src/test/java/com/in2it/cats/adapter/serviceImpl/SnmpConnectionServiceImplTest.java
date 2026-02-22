package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;
import org.snmp4j.PDU;
import org.snmp4j.ScopedPDU;
import org.snmp4j.Snmp;
import org.snmp4j.UserTarget;
import org.snmp4j.event.ResponseEvent;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AwsCloudWatchConfig;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SnmpConfigDTO;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;
import com.in2it.cats.adapter.v2.dto.AuthCredentials;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogGroupsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogGroupsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.LogGroup;

public class SnmpConnectionServiceImplTest {

    @InjectMocks
    SnmpConnectionServiceImpl snmpConnectionService;

    @Mock
    AdapterRepository adapterRepository;

    @Mock
    private Logger logger;
    
    @Mock
    private MultipartFile keyStore;
    
    @Mock
    private MultipartFile truststore;
    
    @Mock
    private Properties consumerProps;
    
    @Mock
    private KafkaConsumer<String, String> mockConsumer;
    @Mock
    private AwsCloudWatchConfig config;

    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

//    @Test
//    void testSaveFileToDisk_WritesFile() throws Exception {
//        snmpConnectionService.sourceURL = tempDir.toString();
//        MockMultipartFile mf = new MockMultipartFile("f", "file.txt", "text/plain", "data".getBytes());
//        String path = snmpConnectionService.saveFileToDisk(mf, "Adapter Name With Spaces");
//        assertNotNull(path);
//        java.nio.file.Path p = java.nio.file.Paths.get(path);
//        assertTrue(java.nio.file.Files.exists(p));
//        assertTrue(p.toString().contains("AdapterNameWithSpaces"));
//    }

    @Test
    void testPrivateMappings_auth_privacy_security() throws Exception {
        java.lang.reflect.Method mAuth = SnmpConnectionServiceImpl.class.getDeclaredMethod("getAuthProtocol", String.class);
        mAuth.setAccessible(true);
        assertNotNull(mAuth.invoke(snmpConnectionService, "MD5"));
        assertNotNull(mAuth.invoke(snmpConnectionService, "SHA"));
        assertNotNull(mAuth.invoke(snmpConnectionService, "SHA-256"));
        assertNotNull(mAuth.invoke(snmpConnectionService, "SHA-224"));
        assertNotNull(mAuth.invoke(snmpConnectionService, "SHA-512"));
        try { mAuth.invoke(snmpConnectionService, "BAD"); } catch (Exception e) { assertTrue(e.getCause().getMessage().contains("Invalid authentication protocol")); }

        java.lang.reflect.Method mPriv = SnmpConnectionServiceImpl.class.getDeclaredMethod("getPrivacyProtocol", String.class);
        mPriv.setAccessible(true);
        assertNotNull(mPriv.invoke(snmpConnectionService, "DES"));
        assertNotNull(mPriv.invoke(snmpConnectionService, "AES"));
        try { mPriv.invoke(snmpConnectionService, "BAD"); } catch (Exception e) { assertTrue(e.getCause().getMessage().contains("Invalid privacy protocol")); }

        java.lang.reflect.Method mSec = SnmpConnectionServiceImpl.class.getDeclaredMethod("getSecurityLevel", String.class);
        mSec.setAccessible(true);
        assertEquals(org.snmp4j.security.SecurityLevel.NOAUTH_NOPRIV, mSec.invoke(snmpConnectionService, "noauthnopriv"));
        assertEquals(org.snmp4j.security.SecurityLevel.AUTH_NOPRIV, mSec.invoke(snmpConnectionService, "authnopriv"));
        assertEquals(org.snmp4j.security.SecurityLevel.AUTH_PRIV, mSec.invoke(snmpConnectionService, "authpriv"));
        try { mSec.invoke(snmpConnectionService, "BAD"); } catch (Exception e) { assertTrue(e.getCause().getMessage().contains("Invalid security level")); }
    }

    @Test
    void testCreateTrapPDU_BuildsTrap() throws Exception {
        SnmpConfigDTO cfg = new SnmpConfigDTO();
        cfg.setNodeOrInstance("host1");
        java.lang.reflect.Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("createTrapPDU", SnmpConfigDTO.class);
        m.setAccessible(true);
        PDU pdu = (PDU) m.invoke(snmpConnectionService, cfg);
        assertEquals(PDU.TRAP, pdu.getType());
        // at least one binding added
        assertTrue(pdu.size() >= 1);
    }

    @Test
    void testTcpConnection_Success() throws Exception {
        java.net.ServerSocket server = new java.net.ServerSocket(0);
        int port = server.getLocalPort();
        Thread t = new Thread(() -> {
            try {
                java.net.Socket s = server.accept();
                s.close();
                server.close();
            } catch (Exception ignored) {}
        });
        t.start();
        ResponseDTO res = snmpConnectionService.tcpConnection("127.0.0.1", port);
        assertTrue(res.isSuccess());
    }

    @Test
    void testTestAllConnection_RestApi_Failure() throws Exception {
        String cfg = "{\"url\":\"http://localhost:9\", \"method\":\"GET\"}";
        ResponseDTO r = snmpConnectionService.testAllConnection(null, null, null, null, cfg, com.in2it.cats.adapter.constant.Constants.REST_API);
        assertNotNull(r);
        assertFalse(r.isSuccess());
        assertEquals("Connection Failed", r.getData());
    }

	
    @Test
    void testPerformSnmpOperation() throws Exception 
    {
    	SnmpConfigDTO configDTO = new SnmpConfigDTO();
    	configDTO.setSnmpVersion("v1");
    	configDTO.setNodeOrInstance("127.0.0.1");
    	configDTO.setPort(161);
    	configDTO.setReadCommunityString("public");
    	configDTO.setAuthPassphrase("auth");
    	configDTO.setAuthProtocol("MD5");
    	configDTO.setConnectionLabel("connectiong");
    	configDTO.setContextEngineId("context_engine_id");
    	configDTO.setEngineId("engine_id");
    	configDTO.setFirstAndLastIPAddressRange("first_last_address_range");
    	configDTO.setMaxRepetition(0);
    	configDTO.setMaxRequestSize(0);
    	configDTO.setMaxVarsPerPDU(0);
    	configDTO.setPrivacyPassphrase("privacy_passPhrase");
    	configDTO.setPrivacyProtocol("DES");
    	configDTO.setReadCommunityString("read_community");
    	configDTO.setRetries(0);
    	configDTO.setSecurityLevel("security_level");
    	configDTO.setSecurityName("security_name");
    	configDTO.setTimeout(0);
    	configDTO.setTtl(0);
    	configDTO.setWriteCommunityString("write_community");
    	
    	String operation = "get";
    	ResponseDTO expectedResponse = new ResponseDTO(true, "SNMP Response", null);
    	Snmp snmp = mock(Snmp.class);
    	PDU pdu = mock(PDU.class);
    	PDU spdu = mock(ScopedPDU.class); 
    	org.snmp4j.Target target = mock(org.snmp4j.Target.class);
    	ResponseEvent responseEvent = mock(ResponseEvent.class);
    	Mockito.when(snmp.send(spdu, target)).thenReturn(responseEvent);
    	Mockito.when(responseEvent.getResponse()).thenReturn(pdu);

    	Mockito.when(pdu.getType()).thenReturn(PDU.GET);

    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		assertEquals("ScopedPDU must not be used with MPv1", e.getMessage());
		}
    	operation = "getnext";
    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		assertEquals("ScopedPDU must not be used with MPv1", e.getMessage());
		}
    	operation = "trap";
    	
    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		
    		assertEquals("java.lang.NullPointerException", e.getClass().getName());
    	}
    	configDTO.setSnmpVersion("v2");
    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		assertEquals("java.lang.NullPointerException", e.getClass().getName());
    	}
    	configDTO.setSnmpVersion("v3");
    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		assertEquals("java.lang.IllegalArgumentException", e.getClass().getName());
    	}
    	configDTO.setSnmpVersion("v108");
    	
    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		assertTrue(e.getMessage().contains("Invalid operation: v108"));
    	}
    	configDTO.setSnmpVersion("v1");
    	operation = "op";
    	try
    	{
    		ResponseDTO response = snmpConnectionService.performSnmpOperation(configDTO, operation);
    		
    		
    	}
    	catch (Exception e) {
    		assertTrue(e.getMessage().contains("Invalid operation: op"));
    	}
    	
    }
    @Test
    void testTcpConnection_Fail() {
        String serverAddress = "127.0.0.1";
        int port = 1234;
        ResponseDTO response = snmpConnectionService.tcpConnection(serverAddress, port);

        assertNotNull(response);
        assertFalse(response.isSuccess());
    }

    @Test
    void testTestAllConnection() throws Exception {

    	String sourceDetails = "{ \"formFields\": [{\"bind_address\": \"127.0.0.1\", \"port\": 1234}]}";
        
        ResponseDTO response = snmpConnectionService.testAllConnection(null, null, null, null, sourceDetails, "UDP");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("Connection Test Sucessfully", response.getData());
        
        sourceDetails = "{ \"formFields\": [{\"bind_addresss\": \"127.0.0.1\", \"ports\": 1234}]}";
        
        response = snmpConnectionService.testAllConnection(null, null, null, null, sourceDetails, "UDP");
        
        assertNotNull(response);
        assertTrue(!response.isSuccess());
        assertEquals("Connection test failed. Please check the Bind address and port.", response.getData());
        
        
        try {
            snmpConnectionService.testAllConnection(null, null, null, null, sourceDetails, "INVALID_PROTOCOL");
        }catch (Exception exception) {
        	assertTrue(exception.getMessage().contains("Test Connection is Failed"));
		}
        
        MultipartFile file = new MockMultipartFile("certificate", "cert.pem", "application/x-pem-file", "dummy data".getBytes());
        sourceDetails = "{ \"formFields\": [{\"resource_url\": \"https://example/api/endpoint\"}]}";

		when(adapterRepository.findById(anyString())).thenReturn(Optional.of(new TenantAdapterEntity()));
        HttpClient httpClient = mock(HttpClient.class);
        HttpResponse httpResponse = mock(HttpResponse.class);
        when(httpClient.execute(any(HttpGet.class))).thenReturn(httpResponse);
        
        response = snmpConnectionService.testAllConnection(null, null, null, file, sourceDetails, "HTTP(S)");
        
        assertNotNull(response);
        assertTrue(!response.isSuccess());
        assertEquals("Connection test failed. Please check the certificate file.", response.getData());
        
        sourceDetails = "{ \"formFields\": [{\"connection_url\": \"tcp://localhost:61616\", \"username\": \"admin\", \"password\": \"admin\"}]}";
        response = snmpConnectionService.testAllConnection(null, null, null, file, sourceDetails, "Active MQ");
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Connection test falied.Please check ActiveMQ broker url and ensure the password is correct", response.getData());
        
        response = snmpConnectionService.testAllConnection(null, null, null, file, sourceDetails, "Kafka Streams");
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("Connection test failed. Please check the Kafka Bootstrap Server url.", response.getData());
        
        response = snmpConnectionService.testAllConnection(null, null, null, file, sourceDetails, "AWS CloudWatch");
        assertNotNull(response);
        assertFalse(response.isSuccess());
        
    }
    
    @Test
    void testProcessHeadersUsingReflection() throws Exception {
    
        ApiConnectionConfig config = new ApiConnectionConfig();

        
        List<Map<String, Object>> headersList = new ArrayList<>();
        Map<String, Object> header1 = new HashMap<>();
        header1.put("key1", "Authorization");
        header1.put("value1", "Bearer token123");
        Map<String, Object> header2 = new HashMap<>();
        header2.put("keyName", "Content-Type");
        header2.put("valueName", "application/json");

        headersList.add(header1);
        headersList.add(header2);

       
        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod("processHeaders", Object.class, ApiConnectionConfig.class);
        method.setAccessible(true);
        method.invoke(snmpConnectionService, headersList, config);

       
        Map<String, String> headers = config.getHeaders();
        assertNotNull(headers);
        assertEquals(2, headers.size());
        assertEquals("Bearer token123", headers.get("Authorization"));
        assertEquals("application/json", headers.get("Content-Type"));
    }

    @Test
    void testProcessHeadersWithNonListValue() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();
        String notAList = "some string";

        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod("processHeaders", Object.class, ApiConnectionConfig.class);
        method.setAccessible(true);
        method.invoke(snmpConnectionService, notAList, config);
    }
    

    @Test
    void testCreateV3TargetUsingReflection() throws Exception {
     
        SnmpConfigDTO config = new SnmpConfigDTO();
        config.setSecurityName("mySecurity");
        config.setNodeOrInstance("127.0.0.1");
        config.setPort(161);
        config.setRetries(2);
        config.setTimeout(1500);
        config.setSecurityLevel("authpriv");


        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod("createV3Target", SnmpConfigDTO.class);
        method.setAccessible(true);
        UserTarget target = (UserTarget) method.invoke(snmpConnectionService, config);

      
        assertNotNull(target);
        assertEquals("mySecurity", target.getSecurityName().toString());
        assertEquals("127.0.0.1/161", target.getAddress().toString());
        assertEquals(2, target.getRetries());
        assertEquals(1500, target.getTimeout());
        assertEquals(org.snmp4j.mp.SnmpConstants.version3, target.getVersion());
    }
    
    @Test
    void testgetAwsCloudWatchClient()
    {
    	
    	try (MockedStatic<AwsBasicCredentials> mocked = mockStatic(AwsBasicCredentials.class)) {
    	    AwsBasicCredentials dummy = AwsBasicCredentials.create("dummy", "dummy");
    	    mocked.when(() -> AwsBasicCredentials.create("JHGYFF_TKJB","JJVHC_455JB"))
    	          .thenReturn(dummy);
    	    
    }
    	AwsCloudWatchConfig awsconfig = new AwsCloudWatchConfig();
    	awsconfig.setAccessKey("dummy");
    	awsconfig.setSecretKey("dummy");
    	awsconfig.setRegion("america");
    	awsconfig.setRoleArn("evwvcy");
    	awsconfig.setCloudWatchEndpoint("iwefue");
    	snmpConnectionService.getAwsCloudWatchClient(awsconfig);
    }
    
    @Test
    void testKafkaConnectionSuccess() throws Exception {
        String adapterId = "adapter-123";
        String formData = "{ \"adapterId\": \"" + adapterId + "\", \"formFields\": [{ \"BOOTSTRAP_SERVERS\": \"localhost:9092\" }] }";

        TenantAdapterEntity tenant = new TenantAdapterEntity();
        tenant.setAdapterName("testAdapter");

        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(tenant));

        SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
        doReturn(true).when(spyService).validateKafka(any(Properties.class));
        doReturn("/dummy/path/truststore").when(spyService).saveFileToDisk(eq(truststore), anyString());
        doReturn("/dummy/path/keystore").when(spyService).saveFileToDisk(eq(keyStore), anyString());

        ResponseDTO response = spyService.testKafkaConnection(keyStore, truststore, formData);

        assertTrue(response.isSuccess());
        assertEquals("Connection Test Sucessfully", response.getData());
        assertNull(response.getErrorInfo());
    }

    @Test
    void testKafkaConnectionFailure() throws Exception {
        String adapterId = "adapter-123";
        String formData = "{ \"adapterId\": \"" + adapterId + "\", \"formFields\": [{ \"BOOTSTRAP_SERVERS\": \"localhost:9092\" }] }";

        SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
        doReturn(false).when(spyService).validateKafka(any(Properties.class));

        ResponseDTO response = spyService.testKafkaConnection(null, null, formData);

        assertFalse(response.isSuccess());
        assertEquals("Connection test failed. Please check the Kafka Bootstrap Server url.", response.getData());
        assertNull(response.getErrorInfo());
    }
    
    @Test
    void testKafkaConnectionWithSSL() throws Exception {
        String adapterId = "adapter-ssl";
        Map<String, Object> sslField = new HashMap<>();
        sslField.put("SSL", true);
        sslField.put(Constants.BOOTSTRAP_SERVERS, "localhost:9093");
        sslField.put(Constants.TRUSTSTORE_PASSWORD, "trustpass");
        sslField.put(Constants.KEYSTORE_PASSWORD, "keypass");
        sslField.put(Constants.KEYPASSWORD, "keypass");

        List<Map<String, Object>> formFields = new ArrayList<>();
        formFields.add(sslField);

        LinkedHashMap<String, Object> protocolDetails = new LinkedHashMap<>();
        protocolDetails.put(Constants.ADAPTERID, "adapter-ssl");
        protocolDetails.put(Constants.FORM_FIELDS, formFields);

    
        String formData = new ObjectMapper().writeValueAsString(protocolDetails);
        TenantAdapterEntity tenant = new TenantAdapterEntity();
        tenant.setAdapterName("sslAdapter");

        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(tenant));

        SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
        doReturn(true).when(spyService).validateKafka(any(Properties.class));
        doReturn("/dummy/path/truststore.jks").when(spyService).saveFileToDisk(eq(truststore), anyString());
        doReturn("/dummy/path/keystore.jks").when(spyService).saveFileToDisk(eq(keyStore), anyString());

        ResponseDTO response = spyService.testKafkaConnection(keyStore, truststore, formData);

        assertTrue(response.isSuccess());
        assertEquals("Connection Test Sucessfully", response.getData());
        assertNull(response.getErrorInfo());

      
        ArgumentCaptor<Properties> propsCaptor = ArgumentCaptor.forClass(Properties.class);
        verify(spyService).validateKafka(propsCaptor.capture());
        Properties capturedProps = propsCaptor.getValue();
    }

    @Test
    void testCloudWatchConnectionSuccess() {
        CloudWatchLogsClient mockClient = mock(CloudWatchLogsClient.class);
        DescribeLogGroupsResponse mockResponse = DescribeLogGroupsResponse.builder()
                .logGroups(
                        LogGroup.builder().logGroupName("groupA").build(),
                        LogGroup.builder().logGroupName("groupB").build()
                )
                .build();

        SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
        doReturn(mockClient).when(spyService).getAwsCloudWatchClient(any());

        when(mockClient.describeLogGroups(any(DescribeLogGroupsRequest.class))).thenReturn(mockResponse);

        Map<Boolean, List<String>> result = spyService.testCloudWatchConnection(config);

        assertTrue(result.containsKey(true));
        assertEquals(Arrays.asList("groupA", "groupB"), result.get(true));

        verify(mockClient).close();
    }

    @Test
    void testCloudWatchConnectionFailure() {
        CloudWatchLogsClient mockClient = mock(CloudWatchLogsClient.class);

        SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
        doReturn(mockClient).when(spyService).getAwsCloudWatchClient(any());
        Map<Boolean, List<String>> result = spyService.testCloudWatchConnection(config);

        assertTrue(result.containsKey(false));
        assertTrue(result.get(false).isEmpty());

        verify(mockClient).close();
    }
    
    @Test
    void testAwsCloudWatchConnection_UsingReflection() throws Exception { 
        SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
        String formData = "{\n" +
                "  \"formFields\": [\n" +
                "    {\"accessKey\": \"dummyAccess\"},\n" +
                "    {\"secretKey\": \"dummySecret\"},\n" +
                "    {\"region\": \"us-east-1\"},\n" +
                "    {\"roleArn\": \"arn:aws:iam::123456789:role/dummy\"},\n" +
                "    {\"cloudWatchEndpoint\": \"logs.us-east-1.amazonaws.com\"}\n" +
                "  ]\n" +
                "}";

     
        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
                "parseAwsCloudWatchConfig",
                String.class
        );
        method.setAccessible(true);


        AwsCloudWatchConfig config =
                (AwsCloudWatchConfig) method.invoke(spyService, formData);

      
        Map<Boolean, List<String>> result = new HashMap<>();
        result.put(true, Arrays.asList("log-group-1"));
      
        doReturn(result).when(spyService).testCloudWatchConnection(config);

        
        ResponseDTO response = spyService.testAwsCloudWatchConnection(formData);

        
        assertTrue(response.isSuccess());
        assertEquals("AWS CloudWatch connection test successful", response.getData());
    } 
    
    @Test
    void testtestAwsCloudWatchConnection_FalseCondition()throws Exception
    {
    	 SnmpConnectionServiceImpl spyService = spy(snmpConnectionService);
         String formData = "{\n" +
                 "  \"formFields\": [\n" +
                 "    {\"accessKey\": \"dummyAccess\"},\n" +
                 "    {\"secretKey\": \"dummySecret\"},\n" +
                 "    {\"region\": \"us-east-1\"},\n" +
                 "    {\"roleArn\": \"arn:aws:iam::123456789:role/dummy\"},\n" +
                 "    {\"cloudWatchEndpoint\": \"logs.us-east-1.amazonaws.com\"}\n" +
                 "  ]\n" +
                 "}";

      
         Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
                 "parseAwsCloudWatchConfig",
                 String.class
         );
         method.setAccessible(true);


         AwsCloudWatchConfig config =
                 (AwsCloudWatchConfig) method.invoke(spyService, formData);

       
         Map<Boolean, List<String>> result = new HashMap<>();
         result.put(false, Arrays.asList("log-group-1"));
       
         doReturn(result).when(spyService).testCloudWatchConnection(config);

         
         ResponseDTO response = spyService.testAwsCloudWatchConnection(formData);

         
         assertFalse(response.isSuccess());
         assertEquals("AWS CloudWatch connection "
					+ "test failed. Please check credentials and configuration.", response.getData());
    }
    


    @Test
    void testValidateKafkaFailure() {
        Properties props = new Properties();

        try (MockedConstruction<KafkaConsumer> mocked = mockConstruction(
                KafkaConsumer.class,
                (mock, context) -> when(mock.listTopics(any(Duration.class))).thenThrow(new RuntimeException("fail"))
        )) {
            boolean result = snmpConnectionService.validateKafka(props);
            assertFalse(result);
        }
    }

    @Test
    void testValidateKafkaTimeout() throws Exception {
        Properties props = new Properties();

        try (MockedConstruction<KafkaConsumer> mocked = mockConstruction(
                KafkaConsumer.class,
                (mock, context) -> when(mock.listTopics(any(Duration.class))).thenAnswer(inv -> {
                    Thread.sleep(60000);
                    return Collections.emptyMap();
                })
        )) {
            boolean result = snmpConnectionService.validateKafka(props);
            assertFalse(result);
        }
    }
    @Test
    void testProcessQueryParameters() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();

        List<Map<String, Object>> params = new ArrayList<>();

        Map<String, Object> row1 = new HashMap<>();
        row1.put("rowId", "1");
        row1.put("key_1", "username");
        row1.put("value", "admin");

        Map<String, Object> row2 = new HashMap<>();
        row2.put("rowId", "2");
        row2.put("key_1", "timeout");
        row2.put("value", "30");

        params.add(row1);
        params.add(row2);

        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
                "processQueryParameters",
                Object.class,
                ApiConnectionConfig.class
        );
        method.setAccessible(true);

        method.invoke(snmpConnectionService, params, config);

        Map<String, String> result = config.getParameters();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("admin", result.get("username"));
        assertEquals("30", result.get("timeout"));
    }
    @Test
    void testProcessAuthBasic() throws Exception {
     
        ApiConnectionConfig config = new ApiConnectionConfig();

        Map<String, Object> child = new HashMap<>();
        child.put("dependsOn", "BASIC");
        child.put("username", "john");
        child.put("password", "secret");

        Map<String, Object> map = new HashMap<>();
        map.put("childInputs", List.of(child));

        Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("processAuth",Object.class,Map.class,ApiConnectionConfig.class);
        m.setAccessible(true);
        m.invoke(snmpConnectionService, "basic", map, config);
        AuthCredentials creds = config.getAuthCredentials();
        assertNotNull(creds);
        assertEquals("john", creds.getUsername());
        assertEquals("secret", creds.getPassword());
    }
    @Test
    void testProcessAuthBEARER() throws Exception {
     
        ApiConnectionConfig config = new ApiConnectionConfig();

        Map<String, Object> child = new HashMap<>();
        child.put("dependsOn", "BEARER");
        child.put("token", "token123");
        child.put("token_url", "url123");

        Map<String, Object> map = new HashMap<>();
        map.put("childInputs", List.of(child));

        Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("processAuth",Object.class,Map.class,ApiConnectionConfig.class);
        m.setAccessible(true);
        m.invoke(snmpConnectionService, "BEARER", map, config);
        AuthCredentials creds = config.getAuthCredentials();
        assertNotNull(creds);
        assertEquals("url123", creds.getToken());
    }
    @Test
    void testProcessAuthAPI_KEY() throws Exception {
        
        ApiConnectionConfig config = new ApiConnectionConfig();

        Map<String, Object> child = new HashMap<>();
        child.put("dependsOn", "API_KEY");
        child.put("key1", "key");
        child.put("header_name", "header1");

        Map<String, Object> map = new HashMap<>();
        map.put("childInputs", List.of(child));

        Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("processAuth",Object.class,Map.class,ApiConnectionConfig.class);
        m.setAccessible(true);
        m.invoke(snmpConnectionService, "API_KEY", map, config);
        AuthCredentials creds = config.getAuthCredentials();
        assertNotNull(creds);
        assertEquals("key", creds.getKey());
        assertEquals("header1", creds.getHeaderName());
    }
    
    @Test
    void testProcessAuthDefault() throws Exception {
    	
    	ApiConnectionConfig config = new ApiConnectionConfig();
    	
    	Map<String, Object> child = new HashMap<>();
    	child.put("dependsOn", "Sample");
    	
    	Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("processAuth",Object.class,Map.class,ApiConnectionConfig.class);
    	m.setAccessible(true);
    	m.invoke(snmpConnectionService, "Sample", new HashMap<>(), config);
    	AuthCredentials creds = config.getAuthCredentials();
    	assertNotNull(creds);
    }
    
    @Test
    void testbuildRequestBody()throws Exception
    {
    	   ApiConnectionConfig config = new ApiConnectionConfig();
    	   config.setBody("some body");
    	   Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("buildRequestBody",ApiConnectionConfig.class);
           m.setAccessible(true);
           m.invoke(snmpConnectionService,config);
    }
    @Test
    void testbuildRequestInstanseOf()throws Exception
    {
    	   ApiConnectionConfig config =new ApiConnectionConfig();
    	   config.setBody(null);
    	   Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("buildRequestBody",ApiConnectionConfig.class);
           m.setAccessible(true);
           m.invoke(snmpConnectionService,config);
    }
    
    @Test
    void testbuildRequestWithNonBody()throws Exception
    {
    	   ApiConnectionConfig config =new ApiConnectionConfig();
    	   Map<String,Object> mapbody = new HashMap<>();
    	   mapbody.put("key1","value");
    	   config.setBody(mapbody);
    	   Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod("buildRequestBody",ApiConnectionConfig.class);
           m.setAccessible(true);
           m.invoke(snmpConnectionService,config);
    }
    
    @Test
    void testSaveFileToDisk() throws Exception {
   
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("testfile.txt");

     
        String adapterName = "TestAdapter";
        String tempDir = System.getProperty("java.io.tmpdir") + "/testSourceURL";
        Field sourceField = SnmpConnectionServiceImpl.class.getDeclaredField("sourceURL");
        sourceField.setAccessible(true);
        sourceField.set(snmpConnectionService, System.getProperty("java.io.tmpdir") + "/testSourceURL");

       
        String savedPath = snmpConnectionService.saveFileToDisk(file, adapterName);

      
        assertTrue(savedPath.contains(adapterName.replaceAll("\\s+", "")));
        assertTrue(savedPath.endsWith("testfile.txt"));

        
        verify(file).transferTo((File) any());


    
        Files.walk(Path.of(tempDir))
                .map(Path::toFile)
                .sorted((a, b) -> -a.compareTo(b))
                .forEach(File::delete);
    }

    @Test
    void testSaveFileToDiskIOException() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("testfile.txt");
        doThrow(new IOException("Cannot write file")).when(file).transferTo(any(File.class));

        String adapterName = "TestAdapter";
        String tempDir = System.getProperty("java.io.tmpdir") + "/testSourceURL";
        Field sourceField = SnmpConnectionServiceImpl.class.getDeclaredField("sourceURL");
        sourceField.setAccessible(true);
        sourceField.set(snmpConnectionService, System.getProperty("java.io.tmpdir") + "/testSourceURL");

        CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
        snmpConnectionService.saveFileToDisk(file, adapterName)
        );

        assertEquals("404 NOT_FOUND", exception.getErrorCode());

      
        Files.walk(Path.of(tempDir))
                .map(Path::toFile)
                .sorted((a, b) -> -a.compareTo(b))
                .forEach(File::delete);
    }

    @Test
    void testBuildHttpClientNoSSL() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();
        config.setSslVerify(false);
        config.setTimeout(5000);

        Method method = SnmpConnectionServiceImpl.class
                .getDeclaredMethod("buildHttpClient", ApiConnectionConfig.class, MultipartFile.class, MultipartFile.class, MultipartFile.class);
        method.setAccessible(true);

        Object result = method.invoke(snmpConnectionService, config, null, null, null);

        assertNotNull(result);
        assertTrue(result instanceof okhttp3.OkHttpClient);
    }

    @Test
    void testAddAuthHeaders_BASIC() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();
        Request.Builder builder = new Request.Builder();

        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
                "addAuthHeaders", ApiConnectionConfig.class, Request.Builder.class);
        method.setAccessible(true);

      
        config.setAuthType(null);
        config.setUrl("Url123");
        method.invoke(snmpConnectionService, config, builder);

        config.setAuthType(ApiConnectionConfig.AuthType.NONE);
        config.setAuthCredentials(null);
        method.invoke(snmpConnectionService, config, builder);

       
        config.setAuthType(ApiConnectionConfig.AuthType.BASIC);
        AuthCredentials basicCreds = new AuthCredentials();
        basicCreds.setUsername("user");
        basicCreds.setPassword("pass");
        config.setAuthCredentials(basicCreds);

        builder = new Request.Builder();
        method.invoke(snmpConnectionService, config, builder);
    }
    
    @Test
    void testAddAuthHeaders_BEARER()throws Exception
    {
    	ApiConnectionConfig config = new ApiConnectionConfig();
        Request.Builder builder = new Request.Builder();

        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
                "addAuthHeaders", ApiConnectionConfig.class, Request.Builder.class);
        method.setAccessible(true);
    	 config.setAuthType(ApiConnectionConfig.AuthType.BEARER);
         AuthCredentials bearerCreds = new AuthCredentials();
         bearerCreds.setToken("mytoken");
         config.setAuthCredentials(bearerCreds);

         builder = new Request.Builder();
         method.invoke(snmpConnectionService, config, builder);
    }
    
    @Test
    void testAddAuthHeaders_API_KEY()throws Exception
    {
    	ApiConnectionConfig config = new ApiConnectionConfig();
        Request.Builder builder = new Request.Builder();

        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
                "addAuthHeaders", ApiConnectionConfig.class, Request.Builder.class);
        method.setAccessible(true);
        config.setAuthType(ApiConnectionConfig.AuthType.API_KEY);
        AuthCredentials apiKeyCreds = new AuthCredentials();
        apiKeyCreds.setKey("apikey123");
        apiKeyCreds.setHeaderName("X-API-KEY");
        config.setAuthCredentials(apiKeyCreds);

        builder = new Request.Builder();
        method.invoke(snmpConnectionService, config, builder);
    }

    


    @Test
    void testbuildHttpClient()throws Exception
    {
    	   ApiConnectionConfig config = new ApiConnectionConfig();
    	   config.setContentType("content1");
    	   config.setSslVerify(false);
    	   MockMultipartFile emptyFile = new MockMultipartFile(
    		        "fileParam",   
    		        "empty-file.txt", 
    		        "application/octet-stream", 
    		        new byte[0]    
    		);
    	   
    	   Method m = SnmpConnectionServiceImpl.class.getDeclaredMethod
    			   ("buildHttpClient",ApiConnectionConfig.class,MultipartFile.class,MultipartFile.class,MultipartFile.class);
    	   m.setAccessible(true);
    	   OkHttpClient client =(OkHttpClient) m.invoke(snmpConnectionService,config,emptyFile,emptyFile,emptyFile);
    }
    
    @Test
    void testProcessMapReflection() throws Exception {
        Map<String, Object> testMap = new HashMap<>();
        testMap.put("url", "http://example.com");
        testMap.put("method", "POST");
        testMap.put("content_type", "application/xml");
        testMap.put("timeout", "30");
        testMap.put("retry_count", 5);
        testMap.put("ssl_verify", false);
        testMap.put("hostname_verification", false);
        testMap.put("truststore_password", "trustpass");
        testMap.put("keystore_password", "keypass");
        testMap.put("key_password", "key123");
        testMap.put("ssl_tsl_protocol", "TLSv1.3");
        testMap.put("body", "{\"data\":\"test\"}");
        testMap.put("auth_type", "basic");  
        testMap.put("header", Map.of("Authorization", "Bearer token"));
        testMap.put("query_parameters", Map.of("param1", "value1"));

      
        testMap.put("nested_map", Map.of(
                "url", "http://nested.com",
                "ssl_verify", true
        ));
      
        List<Map<String, Object>> nestedList = new ArrayList<>();
        nestedList.add(Map.of("method", "PUT"));
        nestedList.add(Map.of("timeout", 60));
        testMap.put("nested_list", nestedList);

      
        ApiConnectionConfig config = new ApiConnectionConfig();

      
        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod(
        	    "processMap", Map.class,ApiConnectionConfig.class
        	);
        	method.setAccessible(true);


    
        method.invoke(snmpConnectionService, testMap, config);


    }
    
    @Test
    void testBuildHttpClient() throws Exception {
        ApiConnectionConfig config = new ApiConnectionConfig();
        config.setTimeout(5000);
        config.setSslVerify(true);
        config.setProtocol("TLSv1.3");
        config.setHostnameVerification(false);
        config.setTrustStorePassword("trust123");
        config.setKeyStorePassword("key123");
        KeyStore ts = KeyStore.getInstance(KeyStore.getDefaultType());
        ts.load(null, null);
        ByteArrayOutputStream tsOut = new ByteArrayOutputStream();
        ts.store(tsOut, "trust123".toCharArray());
        MultipartFile trustStoreFile = new MockMultipartFile(
                "truststore", "ts.jks",
                "application/octet-stream", tsOut.toByteArray()
        );
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);
        ByteArrayOutputStream ksOut = new ByteArrayOutputStream();
        ks.store(ksOut, "key123".toCharArray());
        MultipartFile keyStoreFile = new MockMultipartFile(
                "keystore", "ks.jks",
                "application/octet-stream", ksOut.toByteArray()
        );
        String dummyCert ="dummyCertData";
        InputStream certStream = new ByteArrayInputStream(dummyCert.getBytes(StandardCharsets.UTF_8));
        Method method = SnmpConnectionServiceImpl.class.getDeclaredMethod("buildHttpClient",ApiConnectionConfig.class,MultipartFile.class,MultipartFile.class,MultipartFile.class);
        method.setAccessible(true);
        OkHttpClient client = (OkHttpClient) method.invoke(snmpConnectionService,config,trustStoreFile,keyStoreFile,null);
        assertNotNull(client);
    }

}

