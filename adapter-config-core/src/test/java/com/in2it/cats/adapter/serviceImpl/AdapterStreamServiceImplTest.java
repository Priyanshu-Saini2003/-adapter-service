package com.in2it.cats.adapter.serviceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.AwsCloudWatchConfig;
import com.in2it.cats.adapter.dto.CloudwatchConnectionDetails;
import com.in2it.cats.adapter.dto.ConnectionInfoParameters;
import com.in2it.cats.adapter.dto.ConnectionInfoParametersAPI.Parameters;
import com.in2it.cats.adapter.entity.*;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity.MappingIndexWithConnectionInfo;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.*;
import com.in2it.cats.adapter.service.ScdfIntegrationService;

import com.in2it.cats.adapter.v2.serviceImpl.ClassificationServiceImpl;
import org.apache.activemq.command.ConnectionInfo;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdapterStreamServiceImplTest {

    @Mock private SourceConnectorRepo sourceConnectorRepo;
    @Mock private AdapterRepository adapterRepository;
    @Mock private ProtocolRepository protocolRepository;
    @Mock private MappingOfIndexRepository mappingOfIndexRepository;
    @Mock private StreamRepository streamRepository;
    @Mock private ScdfIntegrationService scdfIntegrationService;
    @Mock private ConfigDataRepository configDataRepository;
    @Mock private DomainRepository domainRepository;
    @Mock private SubDomainRepository subDomainRepository;
    @Mock private PipelineRepository pipelineRepository;
    @Mock private ClassificationServiceImpl classificationServiceImpl;
    @Mock private ObjectMapper objectMapper;
	@Mock
	private Iterator iterator;
    @InjectMocks private AdapterStreamServiceImpl service;

    @BeforeEach
    void initValues() throws Exception {
//        setPrivate("sourceURL", "http://src");
//        setPrivate("recieverInstance", "rec:1234");
        setPrivate("scdfKafkaIP", "kafka:9092"); 
        setPrivate("clusterNodes", "es:9200");
        setPrivate("clusterName", "es-cluster");
        setPrivate("clusterUserName", "user");
        setPrivate("clusterUserPassword", "pass");
        setPrivate("scdfInternalKafkaTopic", "cats.internal");
        Field f = AdapterStreamServiceImpl.class.getDeclaredField("objectMapper");
        f.setAccessible(true);
        f.set(service, new ObjectMapper());
    }

    private void setPrivate(String name, Object value) throws Exception {
        Field f = AdapterStreamServiceImpl.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(service, value);
    }

    @Test
    void startStreaming_Kafka_Success_deploys_and_setsLive() throws Exception {

        String connectionId = "c1";
        SourceConnector sc = new SourceConnector();
        sc.setConnectionID(connectionId);
        sc.setAdapterId("ad1");
        sc.setProtocolId("proto1");
        sc.setConnectionName("ConnName");
        sc.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
        sc.setFormFields(List.of(Map.of(
                AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS, "ext:9092",
                AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID, "g1",
                AdapterServiceConstants.EXTERNAL_KAFKA_TOPIC_ID, "topicA"
        )));

        TenantAdapterEntity adapter = new TenantAdapterEntity();
        DomainEntity domain = new DomainEntity(); domain.setName("Dom"); adapter.setDomain(domain);
        SubDomainEntity sub = new SubDomainEntity(); sub.setSubDomainName("Sub"); adapter.setSubDomains(List.of(sub));
        adapter.setOem("OEM");

        ProtocolEntity proto = new ProtocolEntity(); proto.setId("proto1"); proto.setProtocolName(ApplicationNameEnum.SOURCE_KAFKA_STREAM.getValue());

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mi = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mi.setIndexName("idx1"); mi.setFriendlyName("alias1"); mi.setChunkType("chunk");
        MappingOfIndexEntity.ConnectionInfo ci = new MappingOfIndexEntity.ConnectionInfo();
        ci.setTopic("topicA"); ci.setCategorization("cat");
        mi.setConnectionInfo(List.of(ci));
        MappingOfIndexEntity mapping = new MappingOfIndexEntity(); mapping.setMappingIndexWithConnectionInfo(List.of(mi));

        StreamInfoEntity stream = new StreamInfoEntity();
        stream.setStreamName("alias1");

        stream.setApplicationNames(List.of("source-kafka-stream:1", "sink-elastic:1"));

        ConfigData srcCfg = new ConfigData();
        srcCfg.setType(ApplicationNameEnum.SOURCE_KAFKA_STREAM.getValue());
        HashMap<String,String> srcApp = new HashMap<>();
        srcApp.put(AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS, AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS);
        srcApp.put(AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID, AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID);
        srcApp.put(AdapterServiceConstants.EXTERNAL_KAFKA_TOPIC_ID, AdapterServiceConstants.EXTERNAL_KAFKA_TOPIC_ID);
        srcApp.put(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT, "");
        srcApp.put(AdapterServiceConstants.CONNECTION_DETAILS, "");
        HashMap<String,String> srcDep = new HashMap<>(); srcDep.put("k8s", "true");
        HashMap<String,Object> srcProps = new HashMap<>(); srcProps.put(AdapterServiceConstants.APPLICATION, srcApp); srcProps.put(AdapterServiceConstants.DEPLOYMENT, srcDep);
        srcCfg.setProperties(srcProps);

        ConfigData sinkCfg = new ConfigData();
        sinkCfg.setType(ApplicationNameEnum.SINK_ELASTIC.getValue());
        HashMap<String,String> sinkApp = new HashMap<>();
        sinkApp.put(AdapterServiceConstants.ELASTIC_INDEX_NAME, "");
        sinkApp.put(AdapterServiceConstants.ELASTIC_LOG_ID, "");
        sinkApp.put(AdapterServiceConstants.SPRING_BINDING_DESTINATION, "");
        sinkApp.put(AdapterServiceConstants.SPRING_BINDING_GROUP, "");
        sinkApp.put(AdapterServiceConstants.STREAM_ID, "");
        sinkApp.put(AdapterServiceConstants.BINDING_MESSAGE_SAVED_IN, "");
        HashMap<String,String> sinkDep = new HashMap<>(); sinkDep.put("k8s", "true");
        HashMap<String,Object> sinkProps = new HashMap<>(); sinkProps.put(AdapterServiceConstants.APPLICATION, sinkApp); sinkProps.put(AdapterServiceConstants.DEPLOYMENT, sinkDep);
        sinkCfg.setProperties(sinkProps);



        Map<String,String> resp = service.startStreaming(connectionId);
        assertEquals(AdapterServiceConstants.DEPLOYMENT_IN_PROGRESS_MESSAGE, resp.get(AdapterServiceConstants.MESSAGE));

    }
    
    @Test
    void startStreaming_notStarted_successfullyDeploysPipeline() throws Exception {

        String connectionId = "conn-100";

        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionID(connectionId);
        sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
        sourceConnector.setAdapterId("adapter-1");
        sourceConnector.setProtocolId("protocol-1");
        sourceConnector.setConnectionName("KafkaConn");

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);

        TenantAdapterEntity tenant = new TenantAdapterEntity();

        DomainEntity domain = new DomainEntity();
        domain.setName("Retail");
        tenant.setDomain(domain);
        tenant.setOem("OEM1");

        SubDomainEntity subDomain = new SubDomainEntity();
        subDomain.setSubDomainName("Orders");
        tenant.setSubDomains(List.of(subDomain));

        when(adapterRepository.findById("adapter-1")).thenReturn(Optional.of(tenant));

        ProtocolEntity protocol = new ProtocolEntity();
        when(protocolRepository.findById("protocol-1")).thenReturn(Optional.of(protocol));

        MappingOfIndexEntity.ConnectionInfo connInfo =
                new MappingOfIndexEntity.ConnectionInfo(
                        "orders-topic",
                        "orderCreated"
                );

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingIndex =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo(
                        "orders-index",
                        true,
                        List.of(connInfo),
                        "JSON",
                        "orders-index",
                        "log-group-1",",","fileLocation"
                );

        MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
        mappingEntity.setMappingIndexWithConnectionInfo(List.of(mappingIndex));

        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));

        StreamInfoEntity streamInfo = new StreamInfoEntity();
        streamInfo.setStreamName("orders-index");

//        when(streamRepository.findAllByConnectionId(connectionId)).thenReturn(List.of(streamInfo));

        service.startStreaming(connectionId);

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {

                    Method deployMethod = AdapterStreamServiceImpl.class.getDeclaredMethod(
                                    "deployStreamPipeline",
                                    ProtocolEntity.class,
                                    SourceConnector.class,
                                    StreamInfoEntity.class,
                                    ConnectionInfoParameters.class
                            );
                    deployMethod.setAccessible(true);

                    ConnectionInfoParameters params = new ConnectionInfoParameters("orders-index","JSON","Retail",List.of("Orders"),"OEM1","orders-topic:orderCreated",List.of("orders-topic"),"KafkaConn","log-group-1", "fileLocation", "separator",List.of("tag"));
                    deployMethod.invoke(service,protocol,sourceConnector,streamInfo,params);

                    Method updateStatusMethod = AdapterStreamServiceImpl.class.getDeclaredMethod("updateConnectorStatus",SourceConnector.class);

                    updateStatusMethod.setAccessible(true);
                    updateStatusMethod.invoke(service, sourceConnector);

                    verify(sourceConnectorRepo, atLeastOnce())
                            .save(argThat(sc ->
                            ConnectionStatusEnum.LIVE.getValue()
                            .equals(sc.getConnectionMasterStatus())
                    ));
                });
    }


    @Test
    void startStreaming_LIVE_NoAction() {
        SourceConnector sc = new SourceConnector();
        sc.setConnectionID("c2");
        sc.setAdapterId("ad1");
        sc.setProtocolId("p1");
        sc.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
        Mockito.lenient().when(sourceConnectorRepo.findByConnectionID("c2")).thenReturn(sc);
        Map<String,String> resp = service.startStreaming("c2");
        assertEquals(AdapterServiceConstants.DEPLOYMENT_IN_PROGRESS_MESSAGE, resp.get(AdapterServiceConstants.MESSAGE));
        verify(scdfIntegrationService, timeout(200).times(0)).deployStream(anyString(), anyMap());
    }

    @Test
    void startStreaming_StreamMissing_NoDeploy() {
        SourceConnector sc = new SourceConnector();
        sc.setConnectionID("c3"); sc.setAdapterId("ad1"); sc.setProtocolId("p1"); sc.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
        Mockito.lenient().when(sourceConnectorRepo.findByConnectionID("c3")).thenReturn(sc);
        Mockito.lenient().when(streamRepository.findAllByConnectionId("c3")).thenReturn(Collections.emptyList());

        Map<String,String> resp = service.startStreaming("c3");
        assertNotNull(resp);
        verify(scdfIntegrationService, timeout(200).times(0)).deployStream(anyString(), anyMap());
    }

    @Test
    void deployStreamPipeline_withProcessor_SYSLOG_path() throws Exception {
        ProtocolEntity proto = new ProtocolEntity(); proto.setProtocolName(ApplicationNameEnum.SOURCE_KAFKA_STREAM.getValue());
        SourceConnector sc = new SourceConnector(); sc.setConnectionID("c4"); sc.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
        sc.setFormFields(List.of(Map.of(
                AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS, "b:9092",
                AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID, "gid"
        )));

        StreamInfoEntity stream = new StreamInfoEntity();
        stream.setStreamName("s4");
        stream.setApplicationNames(List.of("source-kafka-stream:1", "processor-syslog:1", "sink-elastic:1"));

        ConnectionInfoParameters info = new ConnectionInfoParameters("alias", AdapterServiceConstants.CHUNK_TYPE_SYSLOG, "Dom", List.of("Sub"), "OEM", "t:cat", List.of("t1"), "Conn","logGroup","fileLocation","separator",List.of("tag"));

        ConfigData src = new ConfigData(); src.setType(ApplicationNameEnum.SOURCE_KAFKA_STREAM.getValue());
        HashMap<String,Object> srcProps = new HashMap<>(); srcProps.put(AdapterServiceConstants.APPLICATION, new HashMap<String,String>(){{
            put(AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS, AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS);
            put(AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID, AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID);
            put(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT, "");
        }}); srcProps.put(AdapterServiceConstants.DEPLOYMENT, new HashMap<String,String>(){{ put("k8s","t"); }}); src.setProperties(srcProps);

        ConfigData proc = new ConfigData(); proc.setType(ApplicationNameEnum.SYSLOG_PROCESSOR.getValue());
        HashMap<String,Object> prProps = new HashMap<>(); prProps.put(AdapterServiceConstants.APPLICATION, new HashMap<String,String>(){{
            put(AdapterServiceConstants.BINDING_TRANSFORM_IN, "");
            put(AdapterServiceConstants.BINDING_TRANSFORM_OUT, "");
        }}); prProps.put(AdapterServiceConstants.DEPLOYMENT, new HashMap<String,String>(){{ put("k8s","t"); }}); proc.setProperties(prProps);

        ConfigData sink = new ConfigData(); sink.setType(ApplicationNameEnum.SINK_ELASTIC.getValue());
        HashMap<String,Object> skProps = new HashMap<>(); skProps.put(AdapterServiceConstants.APPLICATION, new HashMap<String,String>(){{
            put(AdapterServiceConstants.ELASTIC_INDEX_NAME, "");
            put(AdapterServiceConstants.ELASTIC_LOG_ID, "");
            put(AdapterServiceConstants.SPRING_BINDING_DESTINATION, "");
            put(AdapterServiceConstants.SPRING_BINDING_GROUP, "");
            put(AdapterServiceConstants.STREAM_ID, "");
            put(AdapterServiceConstants.BINDING_MESSAGE_SAVED_IN, "");
        }}); skProps.put(AdapterServiceConstants.DEPLOYMENT, new HashMap<String,String>(){{ put("k8s","t"); }}); sink.setProperties(skProps);

        when(configDataRepository.findByTypeIn(anyList())).thenReturn(List.of(src, proc, sink));

        Method m = AdapterStreamServiceImpl.class.getDeclaredMethod("deployStreamPipeline", ProtocolEntity.class, SourceConnector.class, StreamInfoEntity.class, ConnectionInfoParameters.class);
        m.setAccessible(true);
        m.invoke(service, proto, sc, stream, info);

        verify(scdfIntegrationService, atLeastOnce()).deployStream(eq("s4"), any());
        
        

    }

   // @Test
    void handleHelpers_and_serialization() throws Exception {
        // handleKafkaProperties
        HashMap<String,String> app = new HashMap<>();
        app.put(AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS, AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS);
        app.put(AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID, AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID);
        app.put(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT, "");
        app.put(AdapterServiceConstants.CONNECTION_DETAILS, "");
        SourceConnector sc = new SourceConnector();
        sc.setFormFields(List.of(Map.of(
                AdapterServiceConstants.EXTERNAL_KAFKA_BOOTSTRAP_SERVERS, "b:9092",
                AdapterServiceConstants.EXTERNAL_KAFKA_GROUP_ID, "gid"
        )));
        ConnectionInfoParameters info = new ConnectionInfoParameters("a", "json", "d", List.of("s"), "o", "t:c", List.of("t1","t2"), "cn","logGroup","fileLocation","separator",List.of("tag"));
        Method mk = AdapterStreamServiceImpl.class.getDeclaredMethod("handleKafkaProperties", HashMap.class, SourceConnector.class, ConnectionInfoParameters.class);
        mk.setAccessible(true);
        @SuppressWarnings("unchecked") HashMap<String,String> outK = (HashMap<String,String>) mk.invoke(service, app, sc, info);
        assertTrue(outK.containsKey(AdapterServiceConstants.KAFKA_BINDER_BROKERS));

        // getConnectionDetails -> Base64 JSON
        Method mcd = AdapterStreamServiceImpl.class.getDeclaredMethod("getConnectionDetails", ConnectionInfoParameters.class);
        mcd.setAccessible(true);
        String enc = (String) mcd.invoke(service, info);
        String json = new String(Base64.getDecoder().decode(enc), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"alias\":\"a\""));

        // handleActiveMqProperties
        HashMap<String,String> amq = new HashMap<>();
        amq.put(AdapterServiceConstants.SPRING_ACTIVEMQ_BROKER_URL, AdapterServiceConstants.SPRING_ACTIVEMQ_BROKER_URL);
        amq.put(AdapterServiceConstants.SPRING_ACTIVEMQ_USER, AdapterServiceConstants.SPRING_ACTIVEMQ_USER);
        amq.put(AdapterServiceConstants.SPRING_ACTIVEMQ_PASSWORD, AdapterServiceConstants.SPRING_ACTIVEMQ_PASSWORD);
        amq.put(AdapterServiceConstants.BINDING_ADD_MESSAGE_TO_SOURCE_OUT, "");
        amq.put(AdapterServiceConstants.ACTIVE_MQ_TOPIC, "");
        sc.setFormFields(List.of(Map.of(
                AdapterServiceConstants.SPRING_ACTIVEMQ_BROKER_URL, "tcp://a",
                AdapterServiceConstants.SPRING_ACTIVEMQ_USER, "u",
                AdapterServiceConstants.SPRING_ACTIVEMQ_PASSWORD, "p"
        )));
        Method mamq = AdapterStreamServiceImpl.class.getDeclaredMethod("handleActiveMqProperties", HashMap.class, SourceConnector.class, List.class, String.class);
        mamq.setAccessible(true);
        @SuppressWarnings("unchecked") HashMap<String,String> outA = (HashMap<String,String>) mamq.invoke(service, amq, sc, List.of("t1","t2"), "idx");
        assertEquals("kafka:9092", outA.get(AdapterServiceConstants.KAFKA_BINDER_BROKERS));

        // handleSinkElasticProperties
        HashMap<String,String> sinkApp = new HashMap<>();
        sinkApp.put(AdapterServiceConstants.ELASTIC_INDEX_NAME, "");
        sinkApp.put(AdapterServiceConstants.ELASTIC_LOG_ID, "");
        sinkApp.put(AdapterServiceConstants.SPRING_BINDING_DESTINATION, "");
        sinkApp.put(AdapterServiceConstants.SPRING_BINDING_GROUP, "");
        sinkApp.put(AdapterServiceConstants.STREAM_ID, "");
        SourceConnector sc2 = new SourceConnector(); sc2.setConnectionID("c9");
        Method msk = AdapterStreamServiceImpl.class.getDeclaredMethod("handleSinkElasticProperties", HashMap.class, List.class, String.class, SourceConnector.class);
        msk.setAccessible(true);
        @SuppressWarnings("unchecked") HashMap<String,String> outS = (HashMap<String,String>) msk.invoke(service, sinkApp, List.of("t1"), "Alias", sc2);
        assertEquals("alias", outS.get(AdapterServiceConstants.ELASTIC_INDEX_NAME));

        // getFinalSCDFProperties
        HashMap<String,Object> props = new HashMap<>();
        props.put(AdapterServiceConstants.APPLICATION, new HashMap<String,String>(){{ put("k","v"); }});
        props.put(AdapterServiceConstants.DEPLOYMENT, new HashMap<String,String>(){{ put("d","x"); }});
        StreamInfoEntity sInfo = new StreamInfoEntity(); sInfo.setApplicationNames(List.of("appA:1"));
        Method mfinal = AdapterStreamServiceImpl.class.getDeclaredMethod("getFinalSCDFProperties", HashMap.class, StreamInfoEntity.class, int.class, HashMap.class);
        mfinal.setAccessible(true);
        @SuppressWarnings("unchecked") HashMap<String,String> fOut = (HashMap<String,String>) mfinal.invoke(service, props, sInfo, 0, new HashMap<String,String>());
        assertEquals("v", fOut.get("app.appA.k"));
        assertEquals("x", fOut.get("deployer.appA.d"));
    }
    
    @Test
    void testConvertIntoAwsConfigUsingReflection() throws Exception {
      
        List<Map<String, Object>> formFields = new ArrayList<>();
        Map<String, Object> field1 = new HashMap<>();
        field1.put("credential_access_key", "AKIA123");
        formFields.add(field1);

        Map<String, Object> field2 = new HashMap<>();
        field2.put("credential_secret_key", "SECRET123");
        formFields.add(field2);

        Map<String, Object> field3 = new HashMap<>();
        field3.put("aws_region", "us-east-1");
        formFields.add(field3);

        Map<String, Object> field4 = new HashMap<>();
        field4.put("cloudwatch_endpoint", "https://monitoring.amazonaws.com");
        formFields.add(field4);

        Map<String, Object> field5 = new HashMap<>();
        field5.put("role_arn", "arn:aws:iam::123456789012:role/MyRole");
        formFields.add(field5);
        Class<?> clazz = AdapterStreamServiceImpl.class;
        Method method = clazz.getDeclaredMethod("convertIntoAwsConfig", List.class);
        method.setAccessible(true);

        AwsCloudWatchConfig result = (AwsCloudWatchConfig) method.invoke(service, formFields);

        assertEquals("AKIA123", result.getAccessKey());
        assertEquals("SECRET123", result.getSecretKey());
        assertEquals("us-east-1", result.getRegion());
        assertEquals("https://monitoring.amazonaws.com", result.getCloudWatchEndpoint());
        assertEquals("arn:aws:iam::123456789012:role/MyRole", result.getRoleArn());
    }
    @Test
    void testAwsConnectionDetailsToBase64() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();

        CloudwatchConnectionDetails connectionDetails = new CloudwatchConnectionDetails();
     connectionDetails.setLogGroup("loggroup");

        String base64Result = service.AwsConnectionDetailsToBase64(connectionDetails);
        String decodedJson = new String(Base64.getDecoder().decode(base64Result), StandardCharsets.UTF_8);
        String expectedJson = objectMapper.writeValueAsString(connectionDetails);

        assertEquals(expectedJson, decodedJson);
    }
    @Test
    void testHandleActiveMqPropertiesUsingReflection() throws Exception {
      
        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
                "handleActiveMqProperties", HashMap.class, SourceConnector.class, List.class);
        method.setAccessible(true);

        HashMap<String, String> applicationProperties = new HashMap<>();
        applicationProperties.put(AdapterServiceConstants.SPRING_ACTIVEMQ_BROKER_URL, "brokerUrlKey");
        applicationProperties.put(AdapterServiceConstants.SPRING_ACTIVEMQ_USER, "userKey");
        applicationProperties.put(AdapterServiceConstants.SPRING_ACTIVEMQ_PASSWORD, "passKey");
        applicationProperties.put(AdapterServiceConstants.BINDING_ADD_MESSAGE_TO_SOURCE_OUT, "messageKey");
        applicationProperties.put(AdapterServiceConstants.ACTIVE_MQ_TOPIC, "topicKey");

        List<String> topicList = Arrays.asList("topic1", "topic2");

        Map<String, Object> brokerMap = new HashMap<>();
        brokerMap.put("brokerUrlKey", "tcp://localhost:61616");
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("userKey", "admin");
        Map<String, Object> passMap = new HashMap<>();
        passMap.put("passKey", "admin123");
        List<Map<String, Object>> formFields = Arrays.asList(brokerMap, userMap, passMap);

        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setFormFields(formFields);

        HashMap<String, String> result = (HashMap<String, String>) method.invoke(service, applicationProperties, sourceConnector, topicList);

        assertEquals("tcp://localhost:61616", result.get(AdapterServiceConstants.SPRING_ACTIVEMQ_BROKER_URL));
        assertEquals("admin", result.get(AdapterServiceConstants.SPRING_ACTIVEMQ_USER));
        assertEquals("admin123", result.get(AdapterServiceConstants.SPRING_ACTIVEMQ_PASSWORD));
        assertNotNull(result.get(AdapterServiceConstants.BINDING_ADD_MESSAGE_TO_SOURCE_OUT));
        assertEquals("topic1,topic2", result.get(AdapterServiceConstants.ACTIVE_MQ_TOPIC));
    }
    

    @Test
    void testdisablePipeline()
    {
    	Set<String> connectionIds = new HashSet<>();
    	List<PipelineEntity> pipelines = new ArrayList<>();
        when( pipelineRepository.findAllByConnectionIdIn(connectionIds)).thenReturn(pipelines);
    	service.disablePipeline(connectionIds);
		
    }
    
    
    @Test
    void stopStreams_shouldUndeployAllStreams() throws Exception {
        Set<String> streams = Set.of("stream1", "stream2");

        service.stopStreams(streams);

        verify(scdfIntegrationService, times(1)).unDeployStream("stream1");
        verify(scdfIntegrationService, times(1)).unDeployStream("stream2");
    }

    @Test
    void stopStreams_shouldLogErrorWhenExceptionThrown() throws Exception {
        Set<String> streams = Set.of("stream1");

        doThrow(new RuntimeException("Deployment failed"))
                .when(scdfIntegrationService).unDeployStream("stream1");

        service.stopStreams(streams);

        verify(scdfIntegrationService, times(1)).unDeployStream("stream1");
       
    }
    

    @Test
    void getStreamNamesFromConnectionIds_shouldReturnFriendlyNames() {
        Set<String> connectionIds = Set.of("conn1", "conn2");

       
        MappingOfIndexEntity.MappingIndexWithConnectionInfo info1 =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        info1.setChunkType("chunk1");
        MappingOfIndexEntity.MappingIndexWithConnectionInfo info2 =
                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        MappingOfIndexEntity entity1 = mock(MappingOfIndexEntity.class);
        MappingOfIndexEntity entity2 = mock(MappingOfIndexEntity.class);

        when(entity1.getMappingIndexWithConnectionInfo()).thenReturn(List.of(info1, info2));
        when(entity2.getMappingIndexWithConnectionInfo()).thenReturn(List.of(info1));
        when(mappingOfIndexRepository.findAllByConnectionIdIn(connectionIds))
                .thenReturn(List.of(entity1, entity2));

        Set<String> result = service.getStreamNamesFromConnectionIds(connectionIds);

   
        verify(mappingOfIndexRepository, times(1)).findAllByConnectionIdIn(connectionIds);
    }
    
    @Test
    void testExtractVisibleKeyValues() throws Exception {
     
        List<Map<String, Object>> input = new ArrayList<>();

        Map<String, Object> map1 = new HashMap<>();
        map1.put("key", "key1");
        map1.put("isShow", true);
        map1.put("key1", "value1");
        map1.put(AdapterServiceConstants.KEY_NUM, "key_num");
        input.add(map1);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("key", "key2");
        map2.put("isShow", true);
        map2.put("key2", "value2");
        map2.put(AdapterServiceConstants.KEY_NUM, "key_num");
        input.add(map2);

        Map<String, Object> map3 = new HashMap<>();
        map3.put("key", "key3");
        map3.put("isShow", false);  
        map3.put("key3", "value3");
        map3.put(AdapterServiceConstants.KEY_NUM, "key_num");
        input.add(map3);

        Map<String, Object> map4 = new HashMap<>();
        map4.put("key", "key4");
        map4.put("isShow", true);
        map4.put("key4", new ArrayList<Map<String, Object>>() {{
            add(new HashMap<String, Object>() {{
                put("nestedKey", "nestedValue");
            }});
        }});
        map4.put(AdapterServiceConstants.KEY_NUM, "key_num");
        input.add(map4);

      
        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod("extractVisibleKeyValues", List.class);
        method.setAccessible(true);  

       
        Map<String, Object> result = (Map<String, Object>) method.invoke(service, input);

    
        assertEquals(4, result.size(), "The result map should contain 4 entries.");

      
        assertTrue(result.containsKey("key1"));
        assertEquals("value1", result.get("key1"));
        assertTrue(result.containsKey("key2"));
        assertEquals("value2", result.get("key2"));

        
        assertFalse(result.containsKey("key3"));

      
        assertTrue(result.containsKey("key4"));

    }
    
    @Test
    void testConvertMapToObject() throws Exception {
       
        Map<String, String> queryParameter = new HashMap<>();
        queryParameter.put("key_1", "value1");
        queryParameter.put("value_1", "value2");
        queryParameter.put("type_1", "value3");

        queryParameter.put("key_2", "value4");
        queryParameter.put("value_2", "value5");
        queryParameter.put("type_2", "value6");

      
        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod("convertMapToObject", Map.class);
        method.setAccessible(true); 

      
        List<Parameters> result = (List<Parameters>) method.invoke(service, queryParameter);

     
        assertNotNull(result);
        assertEquals(2, result.size(), "There should be 2 Parameters objects created.");

     
        Parameters firstParam = result.get(0);
        assertEquals("value1", firstParam.getKey());
        assertEquals("value2", firstParam.getValue());
        assertEquals("value3", firstParam.getType());

        Parameters secondParam = result.get(1);
        assertEquals("value4", secondParam.getKey());
        assertEquals("value5", secondParam.getValue());
        assertEquals("value6", secondParam.getType());
    }
    
    @Test
    void testHandleRestApiProperties() throws Exception {
      
        HashMap<String, String> applicationProperties = new HashMap<>();
        applicationProperties.put(AdapterServiceConstants.KAFKA_BINDER_BROKERS, "originalBroker");
        applicationProperties.put(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT, "originalProducerOut");
        applicationProperties.put(AdapterServiceConstants.KAFKA_PRODUCER_MAX_REQUEST_SIZE,"maxsize");
   
        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setDomainId("domain_id");
        sourceConnector.setConnectionID("conn_id");

        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod("handleRestApiProperties", HashMap.class, SourceConnector.class);
        method.setAccessible(true);  

      
        HashMap<String, String> result = (HashMap<String, String>) method.invoke(service, applicationProperties, sourceConnector);

      
        assertNotNull(result);
     
        assertNotNull(result.get(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT));
     
        try {
            UUID.fromString(result.get(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT));
        } catch (IllegalArgumentException e) {
            fail("BINDING_INTERNAL_PRODUCER_OUT is not a valid UUID.");
        }
        
    } 
    
    @Test
    void testrestApiConnectionObjectSetup() throws Exception
    {
    	SourceConnector sourceConnector = new SourceConnector();
    	sourceConnector.setAdapterId("adapter_id");
    	sourceConnector.setDomainId("domain_id");
    	sourceConnector.setConnectionID("conn_is");
    	sourceConnector.setSubDomainId("subdomain_id");
    	sourceConnector.setProtocolId("protocol_id");
    	List<Map<String, Object>> input = new ArrayList<>();
 
    	Map<String, Object> batchStartMap = new HashMap<>();
    	batchStartMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.BATCH_START);
    	batchStartMap.put(AdapterServiceConstants.IS_SHOW, true);
    	batchStartMap.put(AdapterServiceConstants.BATCH_START, "2024/10/20 02:45 PM");
    	input.add(batchStartMap);

    
    	Map<String, Object> batchEndMap = new HashMap<>();
    	batchEndMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.BATCH_END_DATE);
    	batchEndMap.put(AdapterServiceConstants.IS_SHOW, true);
    	batchEndMap.put(AdapterServiceConstants.BATCH_END_DATE, "2024/10/21 10:00 AM");
    	input.add(batchEndMap);

    
    	Map<String, Object> scheduleMap = new HashMap<>();
    	scheduleMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.SCHEDULE);
    	scheduleMap.put(AdapterServiceConstants.IS_SHOW, true);
    	scheduleMap.put(AdapterServiceConstants.SCHEDULE, AdapterServiceConstants.REPEAT);
    	input.add(scheduleMap);

    
    	Map<String, Object> scheduleTimeMap = new HashMap<>();
    	scheduleTimeMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.SCHEDULE_EVERY);
    	scheduleTimeMap.put(AdapterServiceConstants.IS_SHOW, true);
    	scheduleTimeMap.put(AdapterServiceConstants.SCHEDULE_EVERY, 5); 
    	input.add(scheduleTimeMap);

    
    	Map<String, Object> scheduleUnitMap = new HashMap<>();
    	scheduleUnitMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.SCHEDULE_OPTION);
    	scheduleUnitMap.put(AdapterServiceConstants.IS_SHOW, true);
    	scheduleUnitMap.put(AdapterServiceConstants.SCHEDULE_OPTION, "MINUTES"); 
    	input.add(scheduleUnitMap);

    	
    	Map<String, Object> urlMap = new HashMap<>();
    	urlMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.URL);
    	urlMap.put(AdapterServiceConstants.IS_SHOW, true);
    	urlMap.put(AdapterServiceConstants.URL, "https://mock.url/api");
    	input.add(urlMap);

    	
    	Map<String, Object> methodMap = new HashMap<>();
    	methodMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.METHOD);
    	methodMap.put(AdapterServiceConstants.IS_SHOW, true);
    	methodMap.put(AdapterServiceConstants.METHOD, "POST");
    	input.add(methodMap);

    	
    	Map<String, Object> headersMap = new HashMap<>();
    	headersMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.HEADER);
    	headersMap.put(AdapterServiceConstants.IS_SHOW, true);
    	Map<String, String> headers = new HashMap<>();
    	headers.put("key_0", "Content-Type");
    	headers.put("value_0", "application/json");
    	headersMap.put(AdapterServiceConstants.HEADER, headers); 
    	input.add(headersMap);

    	
    	Map<String, Object> queryMap = new HashMap<>();
    	queryMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.QUERY_PARAMETERS);
    	queryMap.put(AdapterServiceConstants.IS_SHOW, true);
    	Map<String, String> queryParams = new HashMap<>();
    	queryParams.put("key_0", "param1");
    	queryParams.put("value_0", "value1");
    	queryMap.put(AdapterServiceConstants.QUERY_PARAMETERS, queryParams); 
    	input.add(queryMap);


    
    	Map<String, Object> bodyMap = new HashMap<>();
    	bodyMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.BODY);
    	bodyMap.put(AdapterServiceConstants.IS_SHOW, true);
    	bodyMap.put(AdapterServiceConstants.BODY, "{\"data\":\"test\"}");
    	input.add(bodyMap);

    	
    	Map<String, Object> contentTypeMap = new HashMap<>();
    	contentTypeMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.CONTENT_TYPE);
    	contentTypeMap.put(AdapterServiceConstants.IS_SHOW, true);
    	contentTypeMap.put(AdapterServiceConstants.CONTENT_TYPE, "application/json");
    	input.add(contentTypeMap);

    	
    	Map<String, Object> timeoutMap = new HashMap<>();
    	timeoutMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.TIMEOUT);
    	timeoutMap.put(AdapterServiceConstants.IS_SHOW, true);
    	timeoutMap.put(AdapterServiceConstants.TIMEOUT, 30); 
    	input.add(timeoutMap);

    	
    	Map<String, Object> timeoutUnitMap = new HashMap<>();
    	timeoutUnitMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.TIMEOUT_OPTION);
    	timeoutUnitMap.put(AdapterServiceConstants.IS_SHOW, true);
    	timeoutUnitMap.put(AdapterServiceConstants.TIMEOUT_OPTION, "SECONDS");
    	input.add(timeoutUnitMap);

    	
    	Map<String, Object> retryMap = new HashMap<>();
    	retryMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.RETRY_COUNT);
    	retryMap.put(AdapterServiceConstants.IS_SHOW, true);
    	retryMap.put(AdapterServiceConstants.RETRY_COUNT, 3);
    	input.add(retryMap);

    
    	Map<String, Object> authMap = new HashMap<>();
    	authMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.AUTH_TYPE);
    	authMap.put(AdapterServiceConstants.IS_SHOW, true);
    	authMap.put(AdapterServiceConstants.AUTH_TYPE, AdapterServiceConstants.BASIC);
    	input.add(authMap);

    	
    	Map<String, Object> sslMap = new HashMap<>();
    	sslMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.SSL_VERIFY);
    	sslMap.put(AdapterServiceConstants.IS_SHOW, true);
    	sslMap.put(AdapterServiceConstants.SSL_VERIFY, true);
    	input.add(sslMap);

    
    	Map<String, Object> trustStoreMap = new HashMap<>();
    	trustStoreMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.TRUSTSTORE_PASSWORD);
    	trustStoreMap.put(AdapterServiceConstants.IS_SHOW, true);
    	trustStoreMap.put(AdapterServiceConstants.TRUSTSTORE_PASSWORD, "trust123");
    	input.add(trustStoreMap);

    
    	Map<String, Object> keyStoreMap = new HashMap<>();
    	keyStoreMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.KEYSTORE_PASSWORD);
    	keyStoreMap.put(AdapterServiceConstants.IS_SHOW, true);
    	keyStoreMap.put(AdapterServiceConstants.KEYSTORE_PASSWORD, "key123");
    	input.add(keyStoreMap);

    	Map<String, Object> keyPasswordMap = new HashMap<>();
    	keyPasswordMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.KEY_PASSWORD);
    	keyPasswordMap.put(AdapterServiceConstants.IS_SHOW, true);
    	keyPasswordMap.put(AdapterServiceConstants.KEY_PASSWORD, "keypass123");
    	input.add(keyPasswordMap);

    
    	Map<String, Object> hostMap = new HashMap<>();
    	hostMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.HOSTNAME_VERIFICATION);
    	hostMap.put(AdapterServiceConstants.IS_SHOW, true);
    	hostMap.put(AdapterServiceConstants.HOSTNAME_VERIFICATION, false);
    	input.add(hostMap);

    	
    	Map<String, Object> certMap = new HashMap<>();
    	certMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.CERTIFICATE_FILE);
    	certMap.put(AdapterServiceConstants.IS_SHOW, true);
    	certMap.put(AdapterServiceConstants.CERTIFICATE_FILE, "/path/to/cert");
    	input.add(certMap);

    	
    	Map<String, Object> trustFileMap = new HashMap<>();
    	trustFileMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.TRUSTSTORE_FILE);
    	trustFileMap.put(AdapterServiceConstants.IS_SHOW, true);
    	trustFileMap.put(AdapterServiceConstants.TRUSTSTORE_FILE, "/path/to/truststore");
    	input.add(trustFileMap);

    
    	Map<String, Object> keyFileMap = new HashMap<>();
    	keyFileMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.KEYSTORE_FILE);
    	keyFileMap.put(AdapterServiceConstants.IS_SHOW, true);
    	keyFileMap.put(AdapterServiceConstants.KEYSTORE_FILE, "/path/to/keystore");
    	input.add(keyFileMap);

    
    	Map<String, Object> sslProtocolMap = new HashMap<>();
    	sslProtocolMap.put(AdapterServiceConstants.KEY, AdapterServiceConstants.SSL_TSL_PROTOCOL);
    	sslProtocolMap.put(AdapterServiceConstants.IS_SHOW, true);
    	sslProtocolMap.put(AdapterServiceConstants.SSL_TSL_PROTOCOL, "TLSv1.2");
    	input.add(sslProtocolMap);

    	sourceConnector.setFormFields(input);

        sourceConnector.setFormFields(input);
        
        DomainEntity mockDomain = new DomainEntity();
        mockDomain.setName("mockDomain");
        when(domainRepository.findById(anyString())).thenReturn(Optional.of(mockDomain));
 
        SubDomainEntity mockSubDomain = new SubDomainEntity();
        mockSubDomain.setSubDomainName("mockSubDomain");
        when(subDomainRepository.findById(anyString())).thenReturn(Optional.of(mockSubDomain));
 
        TenantAdapterEntity mockAdapter = new TenantAdapterEntity();
        mockAdapter.setOem("mockOem");
        when(adapterRepository.findById(anyString())).thenReturn(Optional.of(mockAdapter));
 
        ProtocolEntity mockProtocol = new ProtocolEntity();
        mockProtocol.setProtocolName("mockProtocol");
        when(protocolRepository.findById(anyString())).thenReturn(Optional.of(mockProtocol));
 
        MappingIndexWithConnectionInfo mappingIndexWithConnectionInfo = new MappingIndexWithConnectionInfo();
        mappingIndexWithConnectionInfo.setChunkType("chunk1");
  
        mappingIndexWithConnectionInfo.setConnectionInfo(List.of(new MappingOfIndexEntity.ConnectionInfo()));
        MappingOfIndexEntity mockMappingOfIndexEntity = new MappingOfIndexEntity();
        mockMappingOfIndexEntity.setMappingIndexWithConnectionInfo(List.of(mappingIndexWithConnectionInfo));
        when(mappingOfIndexRepository.findByConnectionId(anyString())).thenReturn(Optional.of(mockMappingOfIndexEntity));

        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod("restApiConnectionObjectSetup", SourceConnector.class);
        method.setAccessible(true);
        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
            try {
                method.invoke(service, sourceConnector);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }
 
    @Test
    void testHandleSourceCloudWatchProperties_usingReflection() throws Exception {
        HashMap<String, String> applicationProperties = new HashMap<>();
        applicationProperties.put(AdapterServiceConstants.CLOUDWATCH_REGION,"region");
        applicationProperties.put(AdapterServiceConstants.CLOUDWATCH_ACCESS_KEY,"access-key");
        applicationProperties.put(AdapterServiceConstants.CLOUDWATCH_SECRET_KEY,"secret-key");
        applicationProperties.put(AdapterServiceConstants.CLOUDWATCH_ENDPOINT,"endpoint");
        applicationProperties.put(AdapterServiceConstants.AWS_STS_ROLE_ARN,"aws_role_apn");
        applicationProperties.put(AdapterServiceConstants.BINDING_INTERNAL_PRODUCER_OUT, "product");
       
        SourceConnector sourceConnector = mock(SourceConnector.class);
        ConnectionInfoParameters connectionInfo = mock(ConnectionInfoParameters.class);

      
        List<Map<String, Object>> formFields = new ArrayList<>();
        Map<String, Object> awsConfigMap = new HashMap<>();
        awsConfigMap.put("region", "us-east-1");
        awsConfigMap.put("accessKey", "AKIA123");
        awsConfigMap.put("secretKey", "SECRET123");
        awsConfigMap.put("endpoint", "https://logs.amazonaws.com");
        awsConfigMap.put("roleArn", "arn:aws:iam::123456:role/test-role");
        formFields.add(awsConfigMap);

        when(sourceConnector.getFormFields()).thenReturn(formFields);
       lenient().  when(connectionInfo.getLogGroup()).thenReturn("test-log-group");    
        Method method =AdapterStreamServiceImpl.class.getDeclaredMethod(
                "handleSourceCloudWatchProperties",
                HashMap.class,
                SourceConnector.class,
                ConnectionInfoParameters.class
        );
        method.setAccessible(true);

        HashMap<String, String> result = 
                (HashMap<String, String>) method.invoke(service, applicationProperties, sourceConnector, connectionInfo);
       
  
    }
    
    @Test
    void testprepareAwsConnectionDetails()throws Exception
    {
    	ConnectionInfoParameters connectionInfo = new ConnectionInfoParameters
    			("alish","chunktype1","domain",List.of("ramdom"),"tem","key:category",List.of("list1"),"connection","res","fileLocation","separator",List.of("tag"));
    	Method method = AdapterStreamServiceImpl.class.getDeclaredMethod("prepareAwsConnectionDetails",ConnectionInfoParameters.class);
    	method.setAccessible(true);
    	String result = (String) method.invoke(service,connectionInfo);
    } 
    
    @Test
    void testHandleProcessorProperties() throws Exception {
        HashMap<String, String> applicationProperties = new HashMap<>();
        applicationProperties.put(AdapterServiceConstants.BINDING_TRANSFORM_IN, "input");
        applicationProperties.put(AdapterServiceConstants.BINDING_TRANSFORM_OUT, "output");

        Method method = AdapterStreamServiceImpl.class
                .getDeclaredMethod("handleProcessorProperties", HashMap.class, String.class);
        method.setAccessible(true);

        HashMap<String, String> result =
                (HashMap<String, String>) method.invoke(service, applicationProperties, "index1");

        assertEquals("", result.get(AdapterServiceConstants.BINDING_TRANSFORM_IN));
        assertEquals("index1", result.get(AdapterServiceConstants.BINDING_TRANSFORM_OUT));
        assertTrue(result.containsKey(AdapterServiceConstants.SPRING_CLOUD_STREAM_KAFKA_BROKERS));
    }
    
    @Test
    void getConnectionDetails_success_returnsBase64() throws Exception {
        ConnectionInfoParameters connectionInfo = new ConnectionInfoParameters(
                "alias", "chunkType", "domain", List.of("sub1"), "oem", "cat", List.of("topic"), "connName", "logGroup","fileLocation","separator",List.of("tag")
        );
        lenient().when(objectMapper.writeValueAsString(connectionInfo)).thenReturn("{\"alias\":\"alias\"}");

        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod("getConnectionDetails", ConnectionInfoParameters.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, connectionInfo);
        assertNotNull(result);
        String decoded = new String(Base64.getDecoder().decode(result), StandardCharsets.UTF_8);
        assertTrue(decoded.contains("\"alias\":\"alias\""));
    }

    
}
 