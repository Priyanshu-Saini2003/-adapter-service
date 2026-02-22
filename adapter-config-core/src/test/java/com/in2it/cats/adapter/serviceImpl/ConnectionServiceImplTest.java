package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.in2it.cats.adapter.repo.*;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.PartitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.MappingOfIndexDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.CategoryEntity;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.LogCategoryMaster;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.master.entity.TagEntity;
import com.in2it.cats.adapter.service.IndexCreationService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ConnectionServiceImplTest {

    @Mock
    private SubDomainRepository subDomainRepository;

    @Mock
    private AdapterRepository adapterRepository;

    @Mock
    private SourceConnectorRepo connectorRepo;

    @Mock
    private DomainRepository domainRepository;

    @Mock
    private IndexCreationService indexCreationService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private SequenceGeneratorConfig sequenceGenerator;

    @Mock
    private MappingOfIndexRepository mappingOfIndexRepository;

    @Mock
    private KafkaConsumer<String, String> kafkaConsumer;
    
    @Mock
    private ConnectorMasterStatusRepo connectorMasterStatusRepo;
    
    @Mock
    private LogCategoryMasterRepository logCategoryMasterRepository;

    @Mock
    private com.in2it.cats.adapter.repo.v2.ScheduleRepository scheduleRepository;

    @Mock
    private com.in2it.cats.adapter.repo.v2.ContentTypeRepository contentTypeRepository;

    @Mock
    private com.in2it.cats.adapter.repo.v2.AuthTypeRepository authTypeRepository;

    @Mock
    private com.in2it.cats.adapter.repo.v2.APIMethodRepository apiMethodRepository;

    @Mock
    private com.in2it.cats.adapter.repo.v2.SSLProtocolRepository sslProtocolRepository;

    @Mock
    private DataLakeRetentionPolicyRepository dataLakeRetentionPolicyRepository;

    @Mock
    private com.in2it.cats.adapter.service.RetentionPolicyService retentionPolicyService;

    @Mock
    private com.in2it.cats.adapter.service.DataLakeService dataLakeService;

    @Mock
    private com.in2it.cats.adapter.repo.PipelineRepository pipelineRepository;

    @InjectMocks
    private ConnectionServiceImpl connectionService;

    @Test
    void getTopicListTest() {
    	String connectionId = "connectionId";
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setAdapterId("adapterId");
		sourceConnector.setConnectionID(connectionId);
		sourceConnector.setConnectionName("connectionName");
		sourceConnector.setDomainId("domainId");
		sourceConnector.setId("id");
		sourceConnector.setProtocolId("protocolId");
		sourceConnector.setStatus("status");
		sourceConnector.setFormFields(List.of(Map.of(Constants.BOOTSTRAP_SERVERS, "dummy")));
		PartitionInfo partitionInfo = new PartitionInfo("test-topic", 0, null, null, null);
		Map<String, List<PartitionInfo>> topics = Collections.singletonMap("test-topic",
				Collections.singletonList(partitionInfo));
		when(connectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
        ResponseDTO response = connectionService.getTopicList(connectionId);
        assertNotNull(response);
        assertTrue(response.isSuccess());

    }
    
    @Test
    void getTopicList_SSLPropertiesCovered() {
        String connectionId = "SampleConnectionId";
        SourceConnector connector = new SourceConnector();
        connector.setConnectionID(connectionId);
        connector.setFormFields(List.of(
            Map.of(
                Constants.BOOTSTRAP_SERVERS, "SampleBootStrapServer",
                Constants.TRUSTSTORE_PASSWORD, "SampleTrustStorePwd",
                Constants.KEYSTORE_PASSWORD, "SampleKeyStorePwd",
                Constants.KEYPASSWORD, "SampleKeyPwd",
                Constants.TRUSTORE, "SampleTrustore",
                Constants.KEYSTORE, "SampleKeyStore",
                Constants.SSL, "true"
            )
        ));

        when(connectorRepo.findByConnectionID(connectionId)).thenReturn(connector);

        try (MockedConstruction<KafkaConsumer> mockConsumer = Mockito.mockConstruction(KafkaConsumer.class, 
                (mock, context) -> {
                    when(mock.listTopics()).thenReturn(Collections.emptyMap());
                })) {

            ResponseDTO response = connectionService.getTopicList(connectionId);

            assertNotNull(response);
            assertTrue(response.isSuccess());

            assertEquals(1, mockConsumer.constructed().size());
        }
    }
    
    @Test
    void getTopicList_NoSSL_ShouldCallListTopics() {

        List<Map<String,Object>> fields = new ArrayList<>();
        Map<String,Object> map = new HashMap<>();
        map.put(Constants.BOOTSTRAP_SERVERS, "localhost:9092");
        map.put(Constants.SSL, true);
        fields.add(map);

        SourceConnector connector = mock(SourceConnector.class);
        when(connector.getFormFields()).thenReturn(fields);
        when(connectorRepo.findByConnectionID("123")).thenReturn(connector);

        try (MockedConstruction<KafkaConsumer> mocked = mockConstruction(
                KafkaConsumer.class,
                (mock, context) -> {

                    Map<String,List<PartitionInfo>> topicMap = new HashMap<>();
                    topicMap.put("Topic1", Collections.emptyList());
                    topicMap.put("Topic2", Collections.emptyList());

                    when(mock.listTopics()).thenReturn(topicMap);
                }
        )) {

            ResponseDTO response = connectionService.getTopicList("123");

            assertTrue(response.isSuccess());
            List<String> topics = (List<String>) response.getData();
            assertEquals(2, topics.size());
        }
    }


    @Test
    void getScheduleList_getContentType_getAuthType_getApiMethod_getSSLProtocol() {
        when(scheduleRepository.findAll()).thenReturn(List.of(new com.in2it.cats.adapter.master.entity.ScheduleEntity()));
        when(contentTypeRepository.findAll()).thenReturn(List.of(new com.in2it.cats.adapter.master.entity.ContentTypeEntity()));
        when(authTypeRepository.findAll()).thenReturn(List.of(new com.in2it.cats.adapter.master.entity.AuthTypeEntity()));
        when(apiMethodRepository.findAll()).thenReturn(List.of(new com.in2it.cats.adapter.master.entity.APIMethodEntity()));
        when(sslProtocolRepository.findAll()).thenReturn(List.of(new com.in2it.cats.adapter.master.entity.SSLProtocolEntity()));

        ResponseDTO r1 = connectionService.getScheduleList();
        ResponseDTO r2 = connectionService.getContentTypeList();
        ResponseDTO r3 = connectionService.getAuthTypeList();
        ResponseDTO r4 = connectionService.getApiMethodList();
        ResponseDTO r5 = connectionService.getSSLProtocolList();

        assertTrue(r1.isSuccess());
        assertTrue(r2.isSuccess());
        assertTrue(r3.isSuccess());
        assertTrue(r4.isSuccess());
        assertTrue(r5.isSuccess());
    }

    @Test
    void getExistingMappingOfIndexInfo_Success() {
        String connectionId = "connX";

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mapping = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mapping.setFriendlyName("FN");
        mapping.setChunkType("CH");
        MappingOfIndexEntity.ConnectionInfo ci = new MappingOfIndexEntity.ConnectionInfo();
        ci.setTopic("t1");
        ci.setCategorization("cat");
        mapping.setConnectionInfo(List.of(ci));

        MappingOfIndexEntity entity = new MappingOfIndexEntity();
        entity.setConnectionId(connectionId);
        entity.setDataLakeId("dl");
        entity.setDataLakeTitle("dt");
        entity.setDataLakeType("type");
        entity.setDataLakeEncryption(List.of("enc"));
        entity.setDataLakeCategory("cat");
        entity.setAdapterId("ad");
        entity.setRetentionPolicyId("retX");
        entity.setMappingIndexWithConnectionInfo(List.of(mapping));

        com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity ret = new com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity();
        ret.setRetentionDays(5);
        ret.setRetentionSize(12.0);
        ret.setArchivalEnable(true);

        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(entity));
        when(dataLakeRetentionPolicyRepository.findById("retX")).thenReturn(Optional.of(ret));

        ResponseDTO resp = connectionService.getExistingMappingOfIndexInfo(connectionId);
        assertTrue(resp.isSuccess());
        assertNotNull(resp.getData());
    }
    
    
    
    @Test
    void getSubDomainsWithAdapterTest() {

        String domainId = "domainId";
        
        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setId(domainId);
        domainEntity.setName("domainName");

        SubDomainEntity subDomainEntity = new SubDomainEntity();
        subDomainEntity.setDomainId(domainId);
        subDomainEntity.setId("uyid");
        subDomainEntity.setSubDomainName("subdomainName");

        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
        adapterEntity.setId("adapterId");
        adapterEntity.setTenantId("tenantId");
        adapterEntity.setAdapterName("adapterName");
        adapterEntity.setIcon("icon");

        List<SubDomainEntity> subDomainList = List.of(subDomainEntity);
        adapterEntity.setSubDomains(subDomainList);

        List<TenantAdapterEntity> adapters = List.of(adapterEntity);
        List<SubDomainEntity> subDomainListMock = List.of(subDomainEntity);


        when(domainRepository.findById(domainId)).thenReturn(Optional.of(domainEntity));
        when(subDomainRepository.findAllByDomainId(domainId)).thenReturn(subDomainListMock);

        ResponseDTO response = connectionService.getSubDomainsWithAdapter(domainId, true, null);


        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
   
        verify(domainRepository).findById(domainId);
        verify(subDomainRepository).findAllByDomainId(domainId);
    }
    
    
    @Test
    void getProtocolsByAdapterIdTest() {
    	String adapterId = "adapterId";
    	ProtocolEntity protocolEntity = new ProtocolEntity();
    	protocolEntity.setId("id");
    	protocolEntity.setProcessingTypeId("processingTypeId");
    	protocolEntity.setProtocolName("protocolName");
    	TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
        adapterEntity.setId("adapterId");
        adapterEntity.setTenantId("tenantId");
        adapterEntity.setAdapterName("adapterName");
        adapterEntity.setIcon("icon");
        adapterEntity.setProtocols(List.of(protocolEntity));
        
        when(adapterRepository.findById(anyString())).thenReturn(Optional.of(adapterEntity));
        
        ResponseDTO response = connectionService.getProtocolsByAdapterId(adapterId);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        
        verify(adapterRepository).findById(adapterId);
        
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
        
        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
            connectionService.getProtocolsByAdapterId(adapterId);
        });
        
        assertNotNull(thrown);
        assertEquals(thrown.getMessage(), "java.lang.IllegalArgumentException: Adapter doesn't exist");

    }


    @Test
    void getExistingConnectionInfoTest_Success() {
        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionID("connId");
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setIcon("icon");
        status.setName("ACTIVE");
        sourceConnector.setConnectionMasterStatus("ACTIVE");
        when(connectorRepo.findByConnectionID("connId")).thenReturn(sourceConnector);
        when(connectorMasterStatusRepo.findByName(anyString())).thenReturn(status);

        ResponseDTO response = connectionService.getExistingConnectionInfo("connId");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }

    @Test
    void getExistingConnectionInfoTest_NotFound() {
        when(connectorRepo.findByConnectionID("connId")).thenReturn(null);

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            connectionService.getExistingConnectionInfo("connId");
        });

        assertEquals("java.lang.IllegalArgumentException: Data not found.", exception.getMessage());
    }
    

    @Test
    void getExistingMappingOfIndexInfoTest_NotFound() {
        when(mappingOfIndexRepository.findByConnectionId("connId"))
            .thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            connectionService.getExistingMappingOfIndexInfo("connId");
        });

        assertEquals("java.lang.IllegalArgumentException: Data not found.", exception.getMessage());
    }
    
    
    @Test
    void getAllLogCategoryTest() {
        LogCategoryMaster category = new LogCategoryMaster();
        category.setId("1");
        category.setCategory("Error");
        
        when(logCategoryMasterRepository.findAll()).thenReturn(List.of(category));

        ResponseDTO response = connectionService.getAllLogCategory();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        assertEquals(1, ((List<?>)response.getData()).size());
    }

    @Test
    void getExistingConnectionInfoSuccessTest() {
        String connectionId = "connId";
        SourceConnector connector = new SourceConnector();
        connector.setConnectionID(connectionId);
        connector.setConnectionMasterStatus("NOT_STARTED");
        
        ConnectionMasterStatus status = new ConnectionMasterStatus();
        status.setName("NOT_STARTED");
        status.setIcon("icon.png");
        
        when(connectorRepo.findByConnectionID(connectionId)).thenReturn(connector);
        when(connectorMasterStatusRepo.findByName("NOT_STARTED")).thenReturn(status);

        ResponseDTO response = connectionService.getExistingConnectionInfo(connectionId);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }
    

    @Test
    void getSubDomainsWithAdapterForAllDomainTest() {
        String domainId = "allDomainId";
        
        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setId(domainId);
        domainEntity.setName("ALL");

        SubDomainEntity subDomainEntity = new SubDomainEntity();
        subDomainEntity.setId("subId");
        subDomainEntity.setSubDomainName("subdomainName");

        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
        adapterEntity.setId("adapterId");
        adapterEntity.setAdapterName("Test Adapter");
        adapterEntity.setSubDomains(List.of(subDomainEntity));

        when(domainRepository.findById(domainId)).thenReturn(Optional.of(domainEntity));
        when(adapterRepository.findByCustomAndStatus(eq(true), eq(true)))
            .thenReturn(List.of(adapterEntity));
        when(subDomainRepository.findAllById(Set.of("subId"))).thenReturn(List.of(subDomainEntity));

        ResponseDTO response = connectionService.getSubDomainsWithAdapter(domainId, true, null);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }
     
    
    @Test
    void getSubDomainsWithAdapterWithSearchKeyTest() {
        String domainId = "searchDomainId";
        String searchKey = "adapter";
        
        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setId(domainId);
        domainEntity.setName("domainName");

        SubDomainEntity subDomainEntity = new SubDomainEntity();
        subDomainEntity.setDomainId(domainId);
        subDomainEntity.setId("subId");
        subDomainEntity.setSubDomainName("subdomainName");

        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
        adapterEntity.setId("adapterId");
        adapterEntity.setAdapterName("Test Adapter");
        adapterEntity.setSubDomains(List.of(subDomainEntity));
        adapterEntity.setDomain(domainEntity);
        adapterEntity.setStatus(true);
        adapterEntity.setCustom(true);

        when(domainRepository.findById(domainId)).thenReturn(Optional.of(domainEntity));
        when(adapterRepository.findByDomainAndStatusAndCustom(domainEntity, true, true))
            .thenReturn(List.of(adapterEntity));
        when(subDomainRepository.findAllByDomainId(domainId)).thenReturn(List.of(subDomainEntity));

        ResponseDTO response = connectionService.getSubDomainsWithAdapter(domainId, true, searchKey);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }
    
    @Test
    void getSubDomainsWithAdapterForAllDomainTest1() {
        String domainId = "allDomainId";
        
        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setId(domainId);
        domainEntity.setName("ALL");

        SubDomainEntity subDomainEntity = new SubDomainEntity();
        subDomainEntity.setId("subId");
        subDomainEntity.setSubDomainName("subdomainName");

        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
        adapterEntity.setId("adapterId");
        adapterEntity.setAdapterName("Test Adapter");
        adapterEntity.setSubDomains(List.of(subDomainEntity));
        adapterEntity.setStatus(true);
        adapterEntity.setCustom(true);

        when(domainRepository.findById(domainId)).thenReturn(Optional.of(domainEntity));
        when(adapterRepository.findByCustomAndStatus(true, true))
            .thenReturn(List.of(adapterEntity));
        when(subDomainRepository.findAllById(Set.of("subId"))).thenReturn(List.of(subDomainEntity));

        ResponseDTO response = connectionService.getSubDomainsWithAdapter(domainId, true, null);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }
    
    
//    @Test
    void getExistingMappingOfIndexInfoSuccessTest() {

        String connectionId = "test-conn-123";

        MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingEntry = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        mappingEntry.setFriendlyName("test-index");
        mappingEntry.setChunkType("test-chunk");
        
        MappingOfIndexEntity.ConnectionInfo topicInfo = new MappingOfIndexEntity.ConnectionInfo();
        topicInfo.setTopic("test-topic");
        topicInfo.setCategorization("test-category");
        mappingEntry.setConnectionInfo(List.of(topicInfo));
        
        MappingOfIndexEntity entity = new MappingOfIndexEntity();
        entity.setConnectionId(connectionId);
        entity.setDataLakeId("data-lake-123");
        entity.setDataLakeTitle("Test Data Lake");
        entity.setDataLakeType("test-type");
        entity.setDataLakeEncryption(List.of("encryption1", "encryption2"));
        entity.setDataLakeCategory("test-category");
        entity.setAdapterId("adapter-123");
        entity.setMappingIndexWithConnectionInfo(List.of(mappingEntry));

        when(mappingOfIndexRepository.findByConnectionId(connectionId))
            .thenReturn(Optional.of(entity));

        ResponseDTO response = connectionService.getExistingMappingOfIndexInfo(connectionId);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        MappingOfIndexDTO resultDto = (MappingOfIndexDTO) response.getData();
        assertEquals(connectionId, resultDto.getConnectionId());
        assertEquals("data-lake-123", resultDto.getDataLakeId());
        assertEquals("Test Data Lake", resultDto.getDataLakeTitle());
        assertEquals("test-type", resultDto.getDataLakeType());
        assertEquals(List.of("encryption1", "encryption2"), resultDto.getDataLakeEncryption());
        assertEquals("test-category", resultDto.getDataLakeCategory());
        assertEquals("adapter-123", resultDto.getAdapterId());

        assertNotNull(resultDto.getMappingIndexWithTopics());
        assertEquals(1, resultDto.getMappingIndexWithTopics().size());
        
        MappingOfIndexDTO.IndexMappingDTO indexMapping = resultDto.getMappingIndexWithTopics().get("test-index");
        assertNotNull(indexMapping);
        assertEquals("test-chunk", indexMapping.getChunkType());

        assertNotNull(indexMapping.getTopics());
        assertEquals(1, indexMapping.getTopics().size());
        assertEquals("test-topic", indexMapping.getTopics().get(0).getTopic());
        assertEquals("test-category", indexMapping.getTopics().get(0).getCategorization());

        verify(mappingOfIndexRepository).findByConnectionId(connectionId);
    }
    

//    @Test
    void saveMappingOfIndexWithAssociatedTopics_NewIndex_Success() {
        String connectionId = "conn-123";
        String adapterId = "adapter-456";

        MappingOfIndexDTO dto = new MappingOfIndexDTO();
        dto.setConnectionId(connectionId);
        dto.setAdapterId(adapterId);
        dto.setDataLakeId("dl-123");
        dto.setDataLakeTitle("Test Data Lake");
        dto.setDataLakeType("test-type");
        dto.setDataLakeEncryption(List.of("enc-1", "enc-2"));
        dto.setDataLakeCategory("test-category");

        MappingOfIndexDTO.IndexMappingDTO indexMapping = new MappingOfIndexDTO.IndexMappingDTO();
        indexMapping.setChunkType("test-chunk");
        
        MappingOfIndexDTO.IndexMappingDTO.TopicsInfo topicInfo = new MappingOfIndexDTO.IndexMappingDTO.TopicsInfo();
        topicInfo.setTopic("test-topic");
        topicInfo.setCategorization("test-category");
        indexMapping.setTopics(List.of(topicInfo));
        
        dto.setMappingIndexWithTopics(Map.of("test-index", indexMapping));

        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.empty());
        when(indexCreationService.isFriendlyNameExistsInMappingOfIndex(anyString(), anyString()))
            .thenReturn(new ResponseDTO(true, false, null));
        when(indexCreationService.createIndex(null, connectionId, "test-chunk", "test-index",null))
            .thenReturn(Map.of(Constants.DATALAKE_INDEX_ID_FOR_INDEX, "index-789"));

        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
        adapterEntity.setId(adapterId);
        adapterEntity.setAdapterName("Test Adapter");
        adapterEntity.setOem("Test OEM");
        DomainEntity domain = new DomainEntity();
        domain.setName("Test Domain");
        adapterEntity.setTags(List.of(new TagEntity()));
        adapterEntity.setDomain(domain);
        
        SubDomainEntity subDomain = new SubDomainEntity();
        subDomain.setSubDomainName("Test Subdomain");
        adapterEntity.setSubDomains(List.of(subDomain));
        
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(adapterEntity));
        when(connectorRepo.findByConnectionID(connectionId)).thenReturn(new SourceConnector());

        ResponseDTO response = connectionService.saveMappingOfIndexWithAssociatedTopics(dto);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> responseData = (Map<String, Object>) response.getData();
        assertEquals(Constants.INDEX_CREATION_SUCCESS_MSG, responseData.get(Constants.MESSAGE_FOR_INDEX));
        assertEquals(Constants.INDEX_CREATION_SUCCESS_DESCRIPTION, responseData.get(Constants.DESCRIPTION_FOR_INDEX));
        assertEquals("Test OEM", responseData.get("oem"));
        assertEquals("Test Adapter", responseData.get("adapter_name"));
        assertEquals("Test Domain", responseData.get("domain"));

        verify(mappingOfIndexRepository).findByConnectionId(connectionId);

    }

    @Test
    void saveMappingOfIndexWithAssociatedTopics_UpdateExisting_Success() {
        String connectionId = "conn-321";
        String adapterId = "adapter-654";

        MappingOfIndexEntity.MappingIndexWithConnectionInfo existingMap = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
        existingMap.setFriendlyName("test-index");
        existingMap.setIndexName("index-old");

        MappingOfIndexEntity existingEntity = new MappingOfIndexEntity();
        existingEntity.setConnectionId(connectionId);
        existingEntity.setMappingIndexWithConnectionInfo(List.of(existingMap));
        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(existingEntity));

        MappingOfIndexDTO dto = new MappingOfIndexDTO();
        dto.setConnectionId(connectionId);
        dto.setAdapterId(adapterId);
        dto.setDataLakeId("dl-1");
        dto.setDataLakeCategory("cat");
        dto.setDataLakeEncryption(List.of());
        dto.setDataLakeTitle("title");
        dto.setDataLakeType("type");
        dto.setRetentionDays(10);
        dto.setRetentionSize(5.0);
        dto.setArchivalEnable(false);

        MappingOfIndexDTO.IndexMappingDTO idx = new MappingOfIndexDTO.IndexMappingDTO();
        idx.setChunkType("chunk");
        
        MappingOfIndexDTO.IndexMappingDTO.TopicsInfo topicInfo = new MappingOfIndexDTO.IndexMappingDTO.TopicsInfo();
        topicInfo.setTopic("SampleTopic");
        topicInfo.setCategorization("SampleCategorization");
        idx.setTopics(List.of(topicInfo));
        dto.setMappingIndexWithTopics(Map.of("test-index", idx));

        DataLakeRetentionPolicyEntity retention = new DataLakeRetentionPolicyEntity();
        retention.setTotalDataLakeSize(100);
        retention.setAvailableSize(50);
        when(dataLakeRetentionPolicyRepository.findByIsActive(true)).thenReturn(Optional.of(retention));
        when(retentionPolicyService.createAndUpdateRetentionPolicy(Mockito.any())).thenReturn("ret-2");

        when(indexCreationService.createIndex(Mockito.nullable(String.class), Mockito.eq(connectionId), Mockito.eq("chunk"), Mockito.eq("test-index"), Mockito.any())).thenReturn(Collections.emptyMap());

        TenantAdapterEntity ae = new TenantAdapterEntity();
        ae.setAdapterName("Adapter X");
        ae.setOem("OEM X");
        DomainEntity d = new DomainEntity(); d.setName("Domain X"); ae.setDomain(d);
        TagEntity t = new TagEntity(); t.setTagName("tag1"); ae.setTags(List.of(t));
        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub X"); ae.setSubDomains(List.of(sd));
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(ae));
        when(connectorRepo.findByConnectionID(connectionId)).thenReturn(new SourceConnector());
        when(pipelineRepository.findAllByConnectionId(connectionId)).thenReturn(List.of(new com.in2it.cats.adapter.entity.PipelineEntity()));

        ResponseDTO response = connectionService.saveMappingOfIndexWithAssociatedTopics(dto);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> resp = (Map<String, Object>) response.getData();
        assertEquals(Constants.INDEX_CREATION_UPDATE_MSG, resp.get(Constants.MESSAGE_FOR_INDEX));
    }
    
    @Test
    void saveMapping_newIndex_shouldReturnSuccessBranchAndUpdateConnectorStatus() {

        MappingOfIndexDTO dto = buildBaseDTO();

        when(mappingOfIndexRepository.findByConnectionId(dto.getConnectionId()))
                .thenReturn(Optional.empty());

        DataLakeRetentionPolicyEntity retention = new DataLakeRetentionPolicyEntity();
        retention.setTotalDataLakeSize(100);
        retention.setAvailableSize(80);
        retention.setActive(true);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true))
                .thenReturn(Optional.of(retention));

        when(retentionPolicyService.createAndUpdateRetentionPolicy(any()))
                .thenReturn("ret-123");

        when(indexCreationService.isFriendlyNameExistsInMappingOfIndex(
                anyString(), anyString()))
                .thenReturn(new ResponseDTO(true, false, null));

        when(indexCreationService.createIndex(
                anyString(),
                eq(dto.getConnectionId()),
                eq("chunk"),
                eq("test-index"),
                any()))
                .thenReturn(Map.of(Constants.DATALAKE_INDEX_ID_FOR_INDEX, "idx-1"));

        TenantAdapterEntity adapter = new TenantAdapterEntity();
        adapter.setId("adapter-1");
        adapter.setTenantId("tenant-1");
        adapter.setAdapterName("Test Adapter");
        adapter.setType("SOURCE");
        adapter.setStatus(true);
        adapter.setIcon("icon.png");
        adapter.setOem("OEM-TEST");
        adapter.setCustom(true);
        adapter.setCreatedDate(LocalDateTime.now());
        
        DomainEntity domain = new DomainEntity();
        domain.setName("Test Domain");
        adapter.setDomain(domain);
        SubDomainEntity subDomain = new SubDomainEntity();
        subDomain.setSubDomainName("Test SubDomain");
        adapter.setSubDomains(List.of(subDomain));
        TagEntity tag = new TagEntity();
        tag.setTagName("tag-1");
        adapter.setTags(List.of(tag));
        ProcessingTypeEntity processingType = new ProcessingTypeEntity();
        processingType.setProcessingName("Batch");
        adapter.setProcessingTypes(List.of(processingType));
        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setProtocolName("HTTP");
        adapter.setProtocols(List.of(protocol));
        HashMap<String, Object> protocolInfo = new HashMap<>();
        protocolInfo.put("url", "http://localhost");
        protocolInfo.put("auth", "basic");
        adapter.setProtocolInfo(protocolInfo);
        CategoryEntity category = new CategoryEntity();
        category.setCategoryName("Category-A");
        adapter.setCategory(category);
        
        when(adapterRepository.findById(dto.getAdapterId()))
                .thenReturn(Optional.of(adapter));

        SourceConnector sourceConnector = new SourceConnector();
        when(connectorRepo.findByConnectionID(dto.getConnectionId()))
                .thenReturn(sourceConnector);

        ResponseDTO response = connectionService.saveMappingOfIndexWithAssociatedTopics(dto);

        assertNotNull(response);
        assertTrue(response.isSuccess());

        Map<String, Object> data = (Map<String, Object>) response.getData();

        assertEquals(
                Constants.INDEX_CREATION_SUCCESS_MSG,
                data.get(Constants.MESSAGE_FOR_INDEX)
        );

        assertEquals(
                ConnectionStatusEnum.NOT_STARTED.getValue(),
                sourceConnector.getConnectionMasterStatus()
        );

        verify(connectorRepo, times(1)).save(sourceConnector);
    }

    
    private MappingOfIndexDTO buildBaseDTO() {
        MappingOfIndexDTO dto = new MappingOfIndexDTO();
        dto.setConnectionId("conn-1");
        dto.setAdapterId("adapter-1");
        dto.setDataLakeId("dl-1");
        dto.setDataLakeTitle("DL Title");
        dto.setDataLakeType("type");
        dto.setDataLakeCategory("cat");
        dto.setDataLakeEncryption(List.of("AES"));
        dto.setRetentionDays(10);
        dto.setRetentionSize(5.0);
        dto.setArchivalEnable(false);

        MappingOfIndexDTO.IndexMappingDTO indexDTO =
                new MappingOfIndexDTO.IndexMappingDTO();
        indexDTO.setChunkType("chunk");
        indexDTO.setTopics(new ArrayList<>());
        indexDTO.setLogGroup("SampleLogGroup");

        dto.setMappingIndexWithTopics(Map.of("test-index", indexDTO));
        return dto;
    }
    
    @Test
    void saveMapping_totalDataLakeSizeZero_memoryExceeded_shouldThrowException() {

        MappingOfIndexDTO dto = buildBaseDTO();
        dto.setRetentionSize(90.0);

        DataLakeRetentionPolicyEntity retention = new DataLakeRetentionPolicyEntity();
        retention.setTotalDataLakeSize(0);
        retention.setActive(true);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true))
                .thenReturn(Optional.of(retention));

        Map<String, Object> spaceMap = new HashMap<>();
        spaceMap.put(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE, "100 GB");

        when(dataLakeService.getAvailableSpace()).thenReturn(spaceMap);
        
        when(indexCreationService.isFriendlyNameExistsInMappingOfIndex(
                anyString(), anyString()))
                .thenReturn(new ResponseDTO(true, false, null));


        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> connectionService.saveMappingOfIndexWithAssociatedTopics(dto)
        );

        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    }


    @Test
    void saveMapping_newIndex_friendlyNameAlreadyExists_shouldThrowException() {
        MappingOfIndexDTO dto = buildBaseDTO();

        when(mappingOfIndexRepository.findByConnectionId("conn-1"))
                .thenReturn(Optional.empty());

        when(indexCreationService.isFriendlyNameExistsInMappingOfIndex(
                "test-index", "conn-1"))
                .thenReturn(new ResponseDTO(true, true, null));

        DataLakeRetentionPolicyEntity retention = new DataLakeRetentionPolicyEntity();
        retention.setTotalDataLakeSize(100);
        retention.setAvailableSize(80);

        when(dataLakeRetentionPolicyRepository.findByIsActive(true))
                .thenReturn(Optional.of(retention));

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> connectionService.saveMappingOfIndexWithAssociatedTopics(dto)
        );

        assertEquals("friendly.name.already.exists", ex.getErrorMsg());
    }

    @Test
    void getTopicListTest_KafkaConsumerInteraction() {

        String connectionId = "kafka-test-conn";
        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setConnectionID(connectionId);
        sourceConnector.setFormFields(List.of(
            Map.of(Constants.BOOTSTRAP_SERVERS, "kafka-broker:9092")
        ));

        PartitionInfo partition1 = new PartitionInfo("test-topic-1", 0, null, null, null);
        PartitionInfo partition2 = new PartitionInfo("test-topic-2", 0, null, null, null);
        Map<String, List<PartitionInfo>> mockTopics = Map.of(
            "test-topic-2", List.of(partition2),
            "test-topic-1", List.of(partition1)
        );

        when(connectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);

        try (MockedConstruction<KafkaConsumer> mockConsumer = Mockito.mockConstruction(KafkaConsumer.class, 
            (mock, context) -> {
                when(mock.listTopics()).thenReturn(mockTopics);
            })) {

            ResponseDTO response = connectionService.getTopicList(connectionId);

            assertNotNull(response);
            assertTrue(response.isSuccess());

            List<String> topicNames = (List<String>) response.getData();
            assertEquals(2, topicNames.size());
            assertEquals("test-topic-1", topicNames.get(0));
            assertEquals("test-topic-2", topicNames.get(1));

            assertEquals(1, mockConsumer.constructed().size());
            KafkaConsumer<?, ?> consumer = mockConsumer.constructed().get(0);
            verify(consumer, times(2)).listTopics();
        }


    }
}



    




