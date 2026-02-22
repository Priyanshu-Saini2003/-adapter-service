package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.AdapterDTO;
import com.in2it.cats.adapter.dto.AdapterDTOs;
import com.in2it.cats.adapter.dto.AdapterIconDTO;
import com.in2it.cats.adapter.dto.AwsRegionDTO;
import com.in2it.cats.adapter.dto.CategoryDTO;
import com.in2it.cats.adapter.dto.DomainDTO;
import com.in2it.cats.adapter.dto.FilterDTO;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
import com.in2it.cats.adapter.dto.ProtocolDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SubDomainDTO;
import com.in2it.cats.adapter.dto.TagDTO;
import com.in2it.cats.adapter.entity.OnboardTenantEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.AdapterIconEntity;
import com.in2it.cats.adapter.master.entity.AdapterOemMaster;
import com.in2it.cats.adapter.master.entity.AwsRegionEntity;
import com.in2it.cats.adapter.master.entity.CategoryEntity;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.master.entity.TagEntity;
import com.in2it.cats.adapter.repo.AdapterIconRepository;
import com.in2it.cats.adapter.repo.AdapterOemMasterRepository;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.AdapterTagRepository;
import com.in2it.cats.adapter.repo.AwsRegionRepository;
import com.in2it.cats.adapter.repo.OnBoardingTenantRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.service.SnmpConnectionService;
import com.in2it.cats.adapter.v2.dto.AdapterViewDTO;

import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogStreamsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogStreamsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.LogStream;

@ExtendWith(MockitoExtension.class)
public class AdpterServiceImplTest {
	
	@InjectMocks
	private AdpterServiceImpl adapterServiceImpl;
	
	@Mock
    private AdapterRepository adapterRepository;

    @Mock
    private OnBoardingTenantRepository onboardTenantRepository;
    
    @Mock
    private AdapterTagRepository adapterTagRepository; 
    
    @Mock
    private ModelMapper mapper;
    
    @Mock
    private AdapterStreamServiceImpl adapterStreamServiceImpl;
    
    @Mock
    private MongoTemplate mongoTemplate;
    
    @Mock
    private AdapterIconRepository adapterIconRepository;
    
    @Mock
    private AdapterOemMasterRepository adapterOemMasterRepository;
    
    @Mock
    private SourceConnectorRepo sourceConnectorRepo;
    
    @Mock
    private AwsRegionRepository awsRegionRepository;
    
    @Mock
    private SnmpConnectionService snmpConnectionService;

    @Mock
    private CloudWatchLogsClient cloudWatchLogsClient;
    
    @Mock
    private ValueOperations<String, Object> valueOperations;
    
    @Mock
    private ObjectMapper objectMapper;
    
    @Mock
    private RedisTemplate<String, Object> redisTemplate;


    @Test
    void saveAdapter_ShouldSaveAndReturnResponseDTO() {

        AdapterDTO adapterDTO = new AdapterDTO();
        adapterDTO.setAdapterName("TestAdapter");
        
        DomainDTO domainDTO = new DomainDTO();
        domainDTO.setId("SampleDomainId");
        domainDTO.setName("SampleName");
        adapterDTO.setDomain(domainDTO);
        
        CategoryDTO categoryDTO = new CategoryDTO();
        categoryDTO.setId("SampleCategoryId");
        categoryDTO.setCategoryName("SampleCategoryName");
        adapterDTO.setCategory(categoryDTO);
        
        adapterDTO.setProductName("SampleProductName");
        
        SubDomainDTO subDomainDTO = new SubDomainDTO();
        subDomainDTO.setId("SampleSubDomainId");
        subDomainDTO.setDomainId("SampleDomainId");
        subDomainDTO.setSubDomainName("SampleSubDomainName");
        adapterDTO.setSubDomains(List.of(subDomainDTO));
        
        TagDTO tagDTO = new TagDTO();
        tagDTO.setId("SampleTagId");
        tagDTO.setTagName("SampleTagName");
        adapterDTO.setTags(List.of(tagDTO));
        
        adapterDTO.setType("SampleType");
        
        ProcessingTypeDTO processingTypeDTO = new ProcessingTypeDTO();
        processingTypeDTO.setId("SampleProcessingTypeId");
        processingTypeDTO.setImage("SampleImage.jpg");
        processingTypeDTO.setProcessingName("SampleProcessingTypeName");
        adapterDTO.setProcessingTypes(List.of(processingTypeDTO));
        
        ProtocolDTO protocolDTO = new ProtocolDTO();
        protocolDTO.setId("SampleProtocolId");
        protocolDTO.setProcessingTypeId("SampleProcessingTypeId");
        protocolDTO.setProtocolName("SampleProtocolName");
        adapterDTO.setProtocols(List.of(protocolDTO));
        
        adapterDTO.setProtocolsInfo(new HashMap<String,Object>());
        adapterDTO.setIcon("SampleIcon.png");
        adapterDTO.setOem("SampleOEM");
        adapterDTO.setId("SampleAdapterDTOId");
        adapterDTO.setTenantId("SampleTenantId");
        adapterDTO.setStatus(true);
        adapterDTO.setCustom(true);
        
        OnboardTenantEntity onboardTenantEntity = new OnboardTenantEntity();
        onboardTenantEntity.setId("SampleOnboardTenantId");
        onboardTenantEntity.setAclTenantId(1234L);
        onboardTenantEntity.setProductName("SampleProductName");
        onboardTenantEntity.setProductId(12);
        onboardTenantEntity.setCurrentTimeStamp(LocalDateTime.now());

        when(onboardTenantRepository.findByProductNameIgnoreCase("SampleProductName")).thenReturn(Optional.of(onboardTenantEntity));

        TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
        tenantAdapterEntity.setId("SampleTenatAdapterId");
        tenantAdapterEntity.setTenantId("SampleTenatId");
        tenantAdapterEntity.setAdapterName("SampleAdapterName");
        
        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setId("SampleDomainId");
        domainEntity.setName("SampleDomainName");
        tenantAdapterEntity.setDomain(domainEntity);
        
        SubDomainEntity subDomainEntity = new SubDomainEntity();
        subDomainEntity.setId("SampleSubDomainId");
        subDomainEntity.setDomainId("SampleDomainId");
        subDomainEntity.setSubDomainName("SampleSubDomainName");
        tenantAdapterEntity.setSubDomains(List.of(subDomainEntity));
        
        TagEntity tagEntity = new TagEntity();
        tagEntity.setId("SampleId");
        tagEntity.setTagName("SampleTagName");
        tenantAdapterEntity.setTags(List.of(tagEntity));
        
        tenantAdapterEntity.setType("SampleType");
        
        ProcessingTypeEntity processingTypeEntity = new ProcessingTypeEntity();
        processingTypeEntity.setId("SampleProcessingTypeId");
        processingTypeEntity.setProcessingName("SampleProcessingTypeName");
        processingTypeEntity.setImage("SampleImage.jpg");
        tenantAdapterEntity.setProcessingTypes(List.of(processingTypeEntity));
        
        ProtocolEntity protocolEntity = new ProtocolEntity();
        protocolEntity.setId("SampleProtocolId");
        protocolEntity.setProcessingTypeId("SampleProcessingTypeId");
        protocolEntity.setProtocolName("SampleProtocolName");
        tenantAdapterEntity.setProtocols(List.of(protocolEntity));
        
        tenantAdapterEntity.setProtocolInfo(new HashMap<String,Object>());
        
        CategoryEntity categoryEntity = new CategoryEntity();
        categoryEntity.setId("SampleCategoryId");
        categoryEntity.setCategoryName("SampleCategoryName");
        tenantAdapterEntity.setCategory(categoryEntity);
        
        tenantAdapterEntity.setStatus(true);
        tenantAdapterEntity.setIcon("SampleIcon.jpg");
        tenantAdapterEntity.setCreatedDate(LocalDateTime.now());
        tenantAdapterEntity.setOem("SampleOEM");
        tenantAdapterEntity.setCustom(true);
        
        when(mapper.map(categoryDTO, CategoryEntity.class)).thenReturn(categoryEntity);
        when(mapper.map(domainDTO, DomainEntity.class)).thenReturn(domainEntity);
        when(mapper.map(subDomainDTO, SubDomainEntity.class)).thenReturn(subDomainEntity);
        when(mapper.map(protocolDTO, ProtocolEntity.class)).thenReturn(protocolEntity);
        when(mapper.map(processingTypeDTO, ProcessingTypeEntity.class)).thenReturn(processingTypeEntity);

        
        when(adapterTagRepository.findAll()).thenReturn(List.of(tagEntity));
        when(adapterRepository.save(any(TenantAdapterEntity.class))).thenReturn(tenantAdapterEntity);
        
        ResponseDTO response = adapterServiceImpl.saveAdapter(adapterDTO);

        assertTrue(response.isSuccess());
        assertEquals(tenantAdapterEntity, response.getData());

        ArgumentCaptor<TenantAdapterEntity> captor = ArgumentCaptor.forClass(TenantAdapterEntity.class);
        verify(adapterRepository).save(captor.capture());
        TenantAdapterEntity captured = captor.getValue();

        assertEquals("TestAdapter", captured.getAdapterName());
        assertEquals("SampleOnboardTenantId", captured.getTenantId());
        assertEquals(categoryEntity, captured.getCategory());
        assertEquals(domainEntity, captured.getDomain());
        assertTrue(captured.isCustom());
        assertTrue(captured.isStatus());
        assertEquals(1, captured.getSubDomains().size());
        assertEquals(1, captured.getProtocols().size());
        assertEquals(1, captured.getProcessingTypes().size());
    }
    
    @Test
    void saveAdapter_CreateNewTag_WhenTagDoesNotExist() {
    	AdapterDTO adapterDTO = new AdapterDTO();
        adapterDTO.setAdapterName("TestAdapter");
        
        adapterDTO.setProductName("SampleProductName");
        
        SubDomainDTO subDomainDTO = new SubDomainDTO();
        subDomainDTO.setId("SampleSubDomainId");
        subDomainDTO.setDomainId("SampleDomainId");
        subDomainDTO.setSubDomainName("SampleSubDomainName");
        adapterDTO.setSubDomains(List.of(subDomainDTO));
        
        TagDTO tagDTO = new TagDTO();
        tagDTO.setId("SampleTagId");
        tagDTO.setTagName("SampleTagName");
        adapterDTO.setTags(List.of(tagDTO));
        
        ProcessingTypeDTO processingTypeDTO = new ProcessingTypeDTO();
        processingTypeDTO.setId("SampleProcessingTypeId");
        processingTypeDTO.setImage("SampleImage.jpg");
        processingTypeDTO.setProcessingName("SampleProcessingTypeName");
        adapterDTO.setProcessingTypes(List.of(processingTypeDTO));
        
        ProtocolDTO protocolDTO = new ProtocolDTO();
        protocolDTO.setId("SampleProtocolId");
        protocolDTO.setProcessingTypeId("SampleProcessingTypeId");
        protocolDTO.setProtocolName("SampleProtocolName");
        adapterDTO.setProtocols(List.of(protocolDTO));
        
        OnboardTenantEntity onboardTenantEntity = new OnboardTenantEntity();
        onboardTenantEntity.setId("SampleOnboardTenantId");
        onboardTenantEntity.setCurrentTimeStamp(LocalDateTime.now());

        when(onboardTenantRepository.findByProductNameIgnoreCase("SampleProductName")).thenReturn(Optional.of(onboardTenantEntity));

        when(adapterTagRepository.findAll()).thenReturn(Collections.emptyList());
        TagEntity savedTag = new TagEntity();
        savedTag.setId("GeneratedTagId");
        savedTag.setTagName("SampleTagName");
        when(adapterTagRepository.save(any(TagEntity.class))).thenReturn(savedTag);
        when(adapterRepository.save(any(TenantAdapterEntity.class))).thenReturn(new TenantAdapterEntity());
        
        ResponseDTO response = adapterServiceImpl.saveAdapter(adapterDTO);

        assertTrue(response.isSuccess());
        assertEquals(new TenantAdapterEntity(), response.getData());

        ArgumentCaptor<TenantAdapterEntity> captor = ArgumentCaptor.forClass(TenantAdapterEntity.class);
        verify(adapterRepository).save(captor.capture());
        TenantAdapterEntity captured = captor.getValue();

        assertEquals("TestAdapter", captured.getAdapterName());
        assertEquals("SampleOnboardTenantId", captured.getTenantId());
        assertTrue(captured.isCustom());
        assertTrue(captured.isStatus());
        assertEquals(1, captured.getSubDomains().size());
        assertEquals(1, captured.getProtocols().size());
        assertEquals(1, captured.getProcessingTypes().size());
    }

    @Test
    void saveAdapter_ShouldThrowException_WhenTenantNotFound() {

        AdapterDTO dto = new AdapterDTO();
        dto.setProductName("SampleInvalidTenant");

        when(onboardTenantRepository.findByProductNameIgnoreCase("SampleInvalidTenant")).thenReturn(Optional.empty());

        CatsCustomException ex = assertThrows(CatsCustomException.class,() -> adapterServiceImpl.saveAdapter(dto));

        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
        assertEquals(AdapterServiceConstants.TENANT_DOES_NOT_EXIST, ex.getErrorMsg());
    }
    
    @Test
    void isAdapterExist_ShouldReturnTrue_WhenAdapterExists() {
    	TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
    	String adapterName="SampleAdapterName";
    	when(adapterRepository.findByAdapterName(adapterName)).thenReturn(Optional.of(tenantAdapterEntity));
    	ResponseDTO response = adapterServiceImpl.isAdapterExist(adapterName);
    	assertTrue(response.isSuccess());
        assertNull(response.getErrorInfo());
    }
    
    @Test
    void isAdapterExist_ShouldReturnFalse_WhenAdapterDoesNotExist() {
    	String adapterName="SampleAdapterName";
    	when(adapterRepository.findByAdapterName(adapterName)).thenReturn(Optional.empty());
    	ResponseDTO response = adapterServiceImpl.isAdapterExist(adapterName);
    	assertTrue(response.isSuccess());
        assertNull(response.getErrorInfo());
    }
    
    @Test
    void updateAdapterStatusTest_WhenAdapterExist_AndCurrStatusTrue() {
    	String adapterId = "SampleAdapterId";
    	boolean currStatus = true;
    	TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
    	tenantAdapterEntity.setAdapterName("SampleAdapterName");
    	when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(tenantAdapterEntity));
    	ResponseDTO response = adapterServiceImpl.updateAdapterStatus(adapterId, currStatus);
    	assertTrue(response.isSuccess());
    	assertNull(response.getErrorInfo());
    }
    
    @Test
    void updateAdapterStatusTest_WhenAdapterExist_AndCurrStatusFalse() {
    	String adapterId = "SampleAdapterId";
    	boolean currStatus = false;
    	TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
    	tenantAdapterEntity.setAdapterName("SampleAdapterName");
    	when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(tenantAdapterEntity));
    	AdpterServiceImpl spyService = spy(adapterServiceImpl);
    	lenient().doReturn(Set.of("S1","S2")).when(spyService).disableAdapterConnections(adapterId);
    	ResponseDTO response = spyService.updateAdapterStatus(adapterId, currStatus);
    	assertTrue(response.isSuccess());
    	assertNull(response.getErrorInfo());
    }
    
    @Test
    void updateAdapterStatusTest_WhenAdapterDoesNotExist_ShouldThrowException() {
    	String adapterId = "SampleAdapterId";
    	boolean currStatus = false;
    	when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
    	CatsCustomException exception = assertThrows(CatsCustomException.class,() -> adapterServiceImpl.updateAdapterStatus(adapterId, currStatus));
    	
    	assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, exception.getErrorMsg());
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertEquals(AdapterServiceConstants.ADAPTER_NAME_IS_NULL, exception.getCause().getMessage());
    	
    }
    
    @Test
    void filterAdapter_shouldReturnFilteredResultSuccessfully() {
        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setDomain(List.of("65ffab2390abc12345678900"));
        filterDTO.setStatus(List.of(true));

        int pageNo = 0;
        int pageSize = 10;
        String adapterNameSearch = "Test";
        DomainEntity domainEntity = new DomainEntity();
        domainEntity.setName("Security");

        CategoryEntity category = new CategoryEntity();
        category.setCategoryName("Network");

        SubDomainEntity sub = new SubDomainEntity();
        sub.setSubDomainName("Firewall");

        ProcessingTypeEntity pt = new ProcessingTypeEntity();
        pt.setProcessingName("RealTime");

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setProtocolName("HTTPS");

        TagEntity tag = new TagEntity();
        tag.setTagName("Critical");

        TenantAdapterEntity tenant = new TenantAdapterEntity();
        tenant.setId("A1");
        tenant.setAdapterName("Test Adapter");
        tenant.setOem("Cisco");
        tenant.setStatus(true);
        tenant.setCategory(category);
        tenant.setDomain(domainEntity);
        tenant.setSubDomains(List.of(sub));
        tenant.setProcessingTypes(List.of(pt));
        tenant.setProtocols(List.of(protocol));
        tenant.setTags(List.of(tag));

        AggregationResults<TenantAdapterEntity> mockPagedResults =new AggregationResults<>(List.of(tenant), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class),Mockito.eq(TenantAdapterEntity.class),Mockito.eq(TenantAdapterEntity.class))).thenReturn(mockPagedResults);

        Document countDoc = new Document();
        countDoc.put("total", 1);

        AggregationResults<Document> mockCountResult = new AggregationResults<>(List.of(countDoc), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class),Mockito.eq(TenantAdapterEntity.class),Mockito.eq(Document.class))).thenReturn(mockCountResult);

        ResponseDTO response = adapterServiceImpl.filterAdapter(filterDTO, pageNo, pageSize, adapterNameSearch);

        assertTrue(response.isSuccess());
        
        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();

        assertEquals(1, data.get("count"));

        List<?> results = (List<?>) data.get("filterData");
        assertEquals(1, results.size());

        AdapterDTOs dto = (AdapterDTOs) results.get(0);
        assertEquals("Test Adapter", dto.getAdapterName());
        assertEquals("Cisco", dto.getOem());
        assertEquals("Network", dto.getCategory());
        assertEquals("Security", dto.getDomain());
        assertEquals(List.of("Firewall"), dto.getSubDomains());
        assertEquals(List.of("RealTime"), dto.getProcessingType());
        assertEquals(List.of("HTTPS"), dto.getProtocols());
        assertEquals(List.of("Critical"), dto.getTags());
    }
    
    @Test
    void filterAdapter_shouldReturnEmptyWhenAdapterNameHasOnlySpecialCharacters() {

        FilterDTO filterDTO = new FilterDTO();
        String adapterNames = "@#$%^&*";

        ResponseDTO response = adapterServiceImpl.filterAdapter(filterDTO, 0, 10, adapterNames);
        assertTrue(response.isSuccess());

        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();

        assertEquals(0, data.get("count"));
        assertEquals(0, ((List<?>) data.get("filterData")).size());

    }
    
    @Test
    void filterAdapter_shouldApplyAllFiltersCorrectly() {

        FilterDTO filterDTO = new FilterDTO();
        filterDTO.setCategory(List.of("65ffab2390abc12345678901"));
        filterDTO.setProcessingType(List.of("65ffab2390abc12345678902"));
        filterDTO.setProtocol(List.of("65ffab2390abc12345678903"));
        filterDTO.setType("ADAPTER");
        filterDTO.setSubDomain(List.of("65ffab2390abc12345678904"));

        int pageNo = 0;
        int pageSize = 10;

        CategoryEntity category = new CategoryEntity();
        category.setCategoryName("Network");

        ProcessingTypeEntity pt = new ProcessingTypeEntity();
        pt.setProcessingName("Streaming");

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setProtocolName("TCP");

        SubDomainEntity sub = new SubDomainEntity();
        sub.setSubDomainName("Router");

        DomainEntity domain = new DomainEntity();
        domain.setName("Infra");

        TenantAdapterEntity tenant = new TenantAdapterEntity();
        tenant.setId("T1");
        tenant.setCategory(category);
        tenant.setProcessingTypes(List.of(pt));
        tenant.setProtocols(List.of(protocol));
        tenant.setSubDomains(List.of(sub));
        tenant.setDomain(domain);
        tenant.setAdapterName("Adapter123");
        tenant.setOem("Cisco");
        tenant.setStatus(true);
        tenant.setType("ADAPTER");

        AggregationResults<TenantAdapterEntity> mockPageResult = new AggregationResults<>(List.of(tenant), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(TenantAdapterEntity.class))).thenReturn(mockPageResult);

        Document countDoc = new Document("total", 1);
        AggregationResults<Document> countResult = new AggregationResults<>(List.of(countDoc), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(Document.class))).thenReturn(countResult);

        ResponseDTO response =adapterServiceImpl.filterAdapter(filterDTO, pageNo, pageSize, "");

        assertTrue(response.isSuccess());

        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();
        assertEquals(1, data.get("count"));

        List<AdapterDTOs> list = (List<AdapterDTOs>) data.get("filterData");

        assertEquals(1, list.size());

        AdapterDTOs dto = list.get(0);

        assertEquals("Adapter123", dto.getAdapterName());
        assertEquals("Cisco", dto.getOem());
        assertEquals("Network", dto.getCategory());
        assertEquals("Infra", dto.getDomain());
        assertEquals(List.of("Router"), dto.getSubDomains());
        assertEquals(List.of("Streaming"), dto.getProcessingType());
        assertEquals(List.of("TCP"), dto.getProtocols());
        assertEquals("ADAPTER", dto.getType());
    }
    
    @Test
    void filterAdapter_shouldReturnZeroCountWhenCountResultIsNull() {
        FilterDTO filterDTO = new FilterDTO();
        CategoryEntity category = new CategoryEntity();
        category.setCategoryName("Network");

        ProcessingTypeEntity pt = new ProcessingTypeEntity();
        pt.setProcessingName("Streaming");

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setProtocolName("TCP");

        SubDomainEntity sub = new SubDomainEntity();
        sub.setSubDomainName("Router");

        DomainEntity domain = new DomainEntity();
        domain.setName("Infra");

        TenantAdapterEntity entity = new TenantAdapterEntity();
        entity.setId("T1");
        entity.setCategory(category);
        entity.setProcessingTypes(List.of(pt));
        entity.setProtocols(List.of(protocol));
        entity.setSubDomains(List.of(sub));
        entity.setDomain(domain);

        AggregationResults<TenantAdapterEntity> mockListResult =new AggregationResults<>(List.of(entity), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(TenantAdapterEntity.class))).thenReturn(mockListResult);

        AggregationResults<Document> emptyCountResult = new AggregationResults<>(List.of(), new Document());
        
        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(Document.class))).thenReturn(emptyCountResult);

        ResponseDTO response = adapterServiceImpl.filterAdapter(filterDTO, 0, 10, "");

        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();

        assertEquals(0, data.get("count"));
    }

    @Test
    void filterAdapter_shouldConvertLongTotalCountToInteger() {
        FilterDTO filterDTO = new FilterDTO();

        CategoryEntity category = new CategoryEntity();
        category.setCategoryName("Network");
        
        ProcessingTypeEntity pt = new ProcessingTypeEntity();
        pt.setProcessingName("Streaming");

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setProtocolName("TCP");

        SubDomainEntity sub = new SubDomainEntity();
        sub.setSubDomainName("Router");

        DomainEntity domain = new DomainEntity();
        domain.setName("Infra");
        
        TenantAdapterEntity entity = new TenantAdapterEntity();
        entity.setId("T1");
        entity.setCategory(category);
        entity.setProcessingTypes(List.of(pt));
        entity.setProtocols(List.of(protocol));
        entity.setSubDomains(List.of(sub));
        entity.setDomain(domain);
        
        AggregationResults<TenantAdapterEntity> mockListResult =new AggregationResults<>(List.of(entity), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(TenantAdapterEntity.class))).thenReturn(mockListResult);

        Document countDoc = new Document(Constants.TOTAL, 5L);
        AggregationResults<Document> mockCountResult = new AggregationResults<>(List.of(countDoc), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(Document.class))).thenReturn(mockCountResult);

        ResponseDTO response = adapterServiceImpl.filterAdapter(filterDTO, 0, 10, "");

        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();

        assertEquals(5, data.get("count"));
    }

    @Test
    void filterAdapter_shouldReturnEarlyWhenTenantAdapterListIsEmpty() {
        FilterDTO filterDTO = new FilterDTO();
        AggregationResults<TenantAdapterEntity> emptyListResult = new AggregationResults<>(List.of(), new Document());

        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class),  Mockito.eq(TenantAdapterEntity.class))).thenReturn(emptyListResult);

        AggregationResults<Document> emptyCountResult = new AggregationResults<>(List.of(), new Document());
        
        when(mongoTemplate.aggregate(any(Aggregation.class), Mockito.eq(TenantAdapterEntity.class), Mockito.eq(Document.class))).thenReturn(emptyCountResult);

        ResponseDTO response = adapterServiceImpl.filterAdapter(filterDTO, 0, 10, "");

        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();

        assertEquals(0, data.get("count"));
        assertTrue(((List<?>) data.get("filterData")).isEmpty());

    }

    @Test
    void deleteAdapter_shouldDeleteSuccessfully() {
        String adapterId = "adapter123";
        TenantAdapterEntity entity = new TenantAdapterEntity();

        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(entity));

        ResponseDTO result = adapterServiceImpl.deleteAdapter(adapterId);

        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        Map<String,String> response = (Map<String, String>) result.getData();

        assertEquals(AdapterServiceConstants.ADAPTER_DELETE_SUCCESS_MESSAGE,
                response.get(AdapterServiceConstants.MESSAGE));

        assertEquals(AdapterServiceConstants.ADAPTER_DELETE_SUCCESS_DESCRIPTION,
                response.get(AdapterServiceConstants.DESCRIPTION));

        verify(adapterRepository).deleteById(adapterId);
        verify(adapterRepository).findById(adapterId);
    }

    @Test
    void deleteAdapter_shouldThrowException_WhenAdapterDoesNotExist() {
        String adapterId = "missingAdapter";

        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());

        CatsCustomException exception = assertThrows(CatsCustomException.class,() -> adapterServiceImpl.deleteAdapter(adapterId)
        );

        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, exception.getErrorMsg());

        verify(adapterRepository).findById(adapterId);
    }
    
    @Test
    void getAllAdapterIcons_ShouldReturnMappedList() {
        AdapterIconEntity icon1 = new AdapterIconEntity();
        icon1.setId("SampleID1");
        icon1.setIconName("SampleIcon1");

        AdapterIconEntity icon2 = new AdapterIconEntity();
        icon2.setId("SampleID2");
        icon2.setIconName("SampleIcon2");

        List<AdapterIconEntity> entityList = List.of(icon1, icon2);

        AdapterIconDTO dto1 = new AdapterIconDTO();
        dto1.setId("SampleAdapterIdDTO1");
        dto1.setIconName("SampleIconName1");

        AdapterIconDTO dto2 = new AdapterIconDTO();
        dto2.setId("SampleAdapterIdDTO2");
        dto2.setIconName("SampleIconName2");

        when(adapterIconRepository.findAll()).thenReturn(entityList);
        when(mapper.map(icon1, AdapterIconDTO.class)).thenReturn(dto1);
        when(mapper.map(icon2, AdapterIconDTO.class)).thenReturn(dto2);

        List<AdapterIconDTO> result = adapterServiceImpl.getAllAdapterIcons();

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals("SampleIconName1", result.get(0).getIconName());
        assertEquals("SampleIconName2", result.get(1).getIconName());

        verify(adapterIconRepository).findAll();
        verify(mapper).map(icon1, AdapterIconDTO.class);
        verify(mapper).map(icon2, AdapterIconDTO.class);
    }

    @Test
    void getAllAdapterIcons_ShouldReturnEmptyList_WhenNoIconsFound() {
        when(adapterIconRepository.findAll()).thenReturn(List.of());

        List<AdapterIconDTO> result = adapterServiceImpl.getAllAdapterIcons();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(adapterIconRepository).findAll();
    }
    
    @Test
    void getAdapterOEMs_ShouldReturnMappedOEMList() {
        AdapterOemMaster oem1 = new AdapterOemMaster();
        oem1.setId("1");
        oem1.setName("OEM_A");

        AdapterOemMaster oem2 = new AdapterOemMaster();
        oem2.setId("2");
        oem2.setName("OEM_B");

        List<AdapterOemMaster> masterList = List.of(oem1, oem2);

        MasterDataDTO dto1 = new MasterDataDTO();
        dto1.setId("1");
        dto1.setName("OEM_A");

        MasterDataDTO dto2 = new MasterDataDTO();
        dto2.setId("2");
        dto2.setName("OEM_B");

        when(adapterOemMasterRepository.findAll()).thenReturn(masterList);
        when(mapper.map(oem1, MasterDataDTO.class)).thenReturn(dto1);
        when(mapper.map(oem2, MasterDataDTO.class)).thenReturn(dto2);

        // Act
        ResponseDTO result = adapterServiceImpl.getAdapterOEMs();

        // Assert
        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        List<MasterDataDTO> responseList = (List<MasterDataDTO>) result.getData();

        assertEquals(2, responseList.size());
        assertEquals("OEM_A", responseList.get(0).getName());
        assertEquals("OEM_B", responseList.get(1).getName());

        verify(adapterOemMasterRepository).findAll();
        verify(mapper).map(oem1, MasterDataDTO.class);
        verify(mapper).map(oem2, MasterDataDTO.class);
    }

    @Test
    void getAdapterOEMs_ShouldReturnEmptyList_WhenNoOEMsFound() {
        when(adapterOemMasterRepository.findAll()).thenReturn(List.of());

        ResponseDTO result = adapterServiceImpl.getAdapterOEMs();

        assertTrue(result.isSuccess());
        assertNotNull(result.getData());

        List<MasterDataDTO> responseList = (List<MasterDataDTO>) result.getData();
        assertTrue(responseList.isEmpty());

        verify(adapterOemMasterRepository).findAll();
    }
    
    @Test
    void disableAdapterConnections_ShouldReturnEmptySet_WhenNoConnectorsFound() {
        String adapterId = "A1";

        when(sourceConnectorRepo.findByAdapterId(adapterId)).thenReturn(List.of());

        Set<String> result = adapterServiceImpl.disableAdapterConnections(adapterId);

        assertTrue(result.isEmpty());
        verify(sourceConnectorRepo).findByAdapterId(adapterId);
        verify(adapterStreamServiceImpl, never()).stopStreams(any());
        verify(sourceConnectorRepo, never()).saveAll(any());
    }


    @Test
    void disableAdapterConnections_ShouldDisableAllConnectors_WhenNoneAreLive() {
        String adapterId = "A1";

        SourceConnector c1 = new SourceConnector();
        c1.setConnectionID("C1");
        c1.setConnectionMasterStatus(ConnectionStatusEnum.ADAPTER_DISABLE.getValue());

        SourceConnector c2 = new SourceConnector();
        c2.setConnectionID("C2");
        c2.setConnectionMasterStatus(ConnectionStatusEnum.ADAPTER_DISABLE.getValue());

        List<SourceConnector> connectors = List.of(c1, c2);

        when(sourceConnectorRepo.findByAdapterId(adapterId)).thenReturn(connectors);

        Set<String> result = adapterServiceImpl.disableAdapterConnections(adapterId);

        assertTrue(result.isEmpty());

        verify(sourceConnectorRepo).findByAdapterId(adapterId);
        verify(adapterStreamServiceImpl, never()).stopStreams(any());
        verify(sourceConnectorRepo).saveAll(connectors);

        assertEquals(ConnectionStatusEnum.ADAPTER_DISABLE.getValue(), c1.getConnectionMasterStatus());
        assertEquals(ConnectionStatusEnum.ADAPTER_DISABLE.getValue(), c2.getConnectionMasterStatus());
    }


    @Test
    void disableAdapterConnections_ShouldStopStreamsAndDisableConnectors_WhenLiveConnectionsExist() {
        String adapterId = "A1";

        SourceConnector live1 = new SourceConnector();
        live1.setConnectionID("L1");
        live1.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());

        SourceConnector stopped = new SourceConnector();
        stopped.setConnectionID("L2");
        stopped.setConnectionMasterStatus(ConnectionStatusEnum.ADAPTER_DISABLE.getValue());

        List<SourceConnector> connectors = List.of(live1, stopped);

        when(sourceConnectorRepo.findByAdapterId(adapterId)).thenReturn(connectors);

        Set<String> liveIds = Set.of("L1");
        when(adapterStreamServiceImpl.getStreamNamesFromConnectionIds(liveIds)).thenReturn(Set.of("Stream1"));

        Set<String> result = adapterServiceImpl.disableAdapterConnections(adapterId);

        assertEquals(1, result.size());
        assertTrue(result.contains("L1"));

        verify(sourceConnectorRepo).findByAdapterId(adapterId);

        verify(adapterStreamServiceImpl).getStreamNamesFromConnectionIds(liveIds);
        verify(adapterStreamServiceImpl).stopStreams(Set.of("Stream1"));
        verify(sourceConnectorRepo).saveAll(connectors);

        assertEquals(ConnectionStatusEnum.ADAPTER_DISABLE.getValue(), live1.getConnectionMasterStatus());
        assertEquals(ConnectionStatusEnum.ADAPTER_DISABLE.getValue(), stopped.getConnectionMasterStatus());
    }
    
    @Test
    void getAdapterById_WhenAdapterExists_ShouldReturnDTO() {
        String adapterId = "A1";

        DomainEntity domain = new DomainEntity();
        domain.setId("D1");
        domain.setName("Security");

        SubDomainEntity sub1 = new SubDomainEntity();
        sub1.setId("S1");
        sub1.setDomainId("D1");
        sub1.setSubDomainName("Firewall");

        TagEntity tag = new TagEntity();
        tag.setId("T1");
        tag.setTagName("Critical");

        ProcessingTypeEntity pt = new ProcessingTypeEntity();
        pt.setId("PT1");
        pt.setProcessingName("Batch");
        pt.setImage("img.png");

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setId("P1");
        protocol.setProtocolName("TCP");
        protocol.setProcessingTypeId("PT1");
        
        CategoryEntity category = new CategoryEntity();
        category.setId("C1");
        category.setCategoryName("Network");

        TenantAdapterEntity entity = new TenantAdapterEntity();
        entity.setId(adapterId);
        entity.setTenantId("TENANT_1");
        entity.setAdapterName("Adapter-X");
        entity.setCustom(true);
        entity.setOem("OEM-1");
        entity.setIcon("icon.png");
        entity.setType("Streaming");
        entity.setStatus(true);
        entity.setDomain(domain);
        entity.setSubDomains(List.of(sub1));
        entity.setTags(List.of(tag));
        entity.setProcessingTypes(List.of(pt));
        entity.setProtocols(List.of(protocol));
        entity.setProtocolInfo(new HashMap<String,Object>());
        entity.setCategory(category);
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(entity));
        ResponseDTO response = adapterServiceImpl.getAdapterById(adapterId);
        assertTrue(response.isSuccess());
        AdapterDTO dto = (AdapterDTO) response.getData();
        assertEquals("Adapter-X", dto.getAdapterName());
        assertEquals("TENANT_1", dto.getTenantId());
        assertEquals("Streaming", dto.getType());
        assertEquals("OEM-1", dto.getOem());
        assertEquals("icon.png", dto.getIcon());
        assertEquals(true, dto.isCustom());
        assertEquals(true, dto.isStatus());
        assertEquals("Security", dto.getDomain().getName());
        assertEquals(1, dto.getSubDomains().size());
        assertEquals("Firewall", dto.getSubDomains().get(0).getSubDomainName());
        assertEquals(1, dto.getTags().size());
        assertEquals("Critical", dto.getTags().get(0).getTagName());
        assertEquals("Batch", dto.getProcessingTypes().get(0).getProcessingName());
        assertEquals("TCP", dto.getProtocols().get(0).getProtocolName());
        assertEquals("Network", dto.getCategory().getCategoryName());
        verify(adapterRepository).findById(adapterId);
    }

    @Test
    void getAdapterById_WhenAdapterNotExist_ShouldThrowException() {
        String adapterId = "UnknownId";
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
        CatsCustomException ex = assertThrows(CatsCustomException.class,() -> adapterServiceImpl.getAdapterById(adapterId));
        assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
        verify(adapterRepository).findById(adapterId);
    }
    
    @Test
    void updateAdapter_WhenAdapterExists_ShouldUpdateSuccessfully() {
        String adapterId = "A1";
        TenantAdapterEntity existing = new TenantAdapterEntity();
        existing.setId(adapterId);
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(existing));
        AdapterDTO dto = new AdapterDTO();
        dto.setId(adapterId);
        dto.setCustom(true);
        dto.setAdapterName("Adapter-X");
        dto.setOem("OEM-1");
        dto.setIcon("ICON-X");
        dto.setStatus(true);
        dto.setProtocolsInfo(new HashMap<String,Object>());
        DomainDTO domainDTO = new DomainDTO();
        domainDTO.setId("D1");
        domainDTO.setName("Security");
        dto.setDomain(domainDTO);
        
        SubDomainDTO sd = new SubDomainDTO();
        sd.setId("SD1");
        sd.setDomainId("D1");
        sd.setSubDomainName("Firewall");
        dto.setSubDomains(List.of(sd));

        TagDTO tag = new TagDTO("T1", "Critical");
        dto.setTags(List.of(tag));

        CategoryDTO cat = new CategoryDTO();
        cat.setId("C1");
        cat.setCategoryName("Network");
        dto.setCategory(cat);

        ProcessingTypeDTO pt = new ProcessingTypeDTO();
        pt.setId("PT1");
        pt.setProcessingName("Batch");
        pt.setImage("IMG1");
        dto.setProcessingTypes(List.of(pt));

        ProtocolDTO protocol = new ProtocolDTO();
        protocol.setId("P1");
        protocol.setProtocolName("TCP");
        protocol.setProcessingTypeId("PT1");
        dto.setProtocols(List.of(protocol));

        ResponseDTO response = adapterServiceImpl.updateAdapter(dto);

        assertTrue(response.isSuccess());
        Map<String, String> respMap = (Map<String, String>) response.getData();
        assertEquals(AdapterServiceConstants.ADAPTER_UPDATED_MSG, respMap.get(AdapterServiceConstants.MSG));

        assertEquals("Adapter-X", existing.getAdapterName());
        assertEquals("OEM-1", existing.getOem());
        assertEquals("ICON-X", existing.getIcon());
        assertTrue(existing.isStatus());
        assertTrue(existing.isCustom());
        assertEquals("D1", existing.getDomain().getId());
        assertEquals("Security", existing.getDomain().getName());
        assertEquals(1, existing.getSubDomains().size());
        assertEquals("Firewall", existing.getSubDomains().get(0).getSubDomainName());
        assertEquals(1, existing.getTags().size());
        assertEquals("Critical", existing.getTags().get(0).getTagName());
        assertEquals("C1", existing.getCategory().getId());
        assertEquals("Batch", existing.getProcessingTypes().get(0).getProcessingName());
        assertEquals("TCP", existing.getProtocols().get(0).getProtocolName());
        verify(adapterRepository).save(existing);
    }

    @Test
    void updateAdapter_WhenAdapterNotExist_ShouldThrowException() {
        String adapterId = "Invalid";
        AdapterDTO dto = new AdapterDTO();
        dto.setId(adapterId);
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
        CatsCustomException ex = assertThrows(CatsCustomException.class,() -> adapterServiceImpl.updateAdapter(dto));
        assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
        verify(adapterRepository).findById(adapterId);
        verify(adapterRepository, never()).save(any());
    }

    @Test
    void getAdapterViewById_ShouldReturnAdapterViewDTO_WhenAdapterExists() {
        String adapterId = "A1";
        CategoryEntity category = new CategoryEntity();
        category.setId("C1");
        category.setCategoryName("Network");

        DomainEntity domain = new DomainEntity();
        domain.setId("D1");
        domain.setName("Security");

        SubDomainEntity sd1 = new SubDomainEntity();
        sd1.setSubDomainName("SIEM");

        SubDomainEntity sd2 = new SubDomainEntity();
        sd2.setSubDomainName("EDR");

        TagEntity t1 = new TagEntity();
        t1.setTagName("Critical");

        TagEntity t2 = new TagEntity();
        t2.setTagName("Cloud");

        ProcessingTypeEntity p1 = new ProcessingTypeEntity();
        p1.setProcessingName("RealTime");

        ProcessingTypeEntity p2 = new ProcessingTypeEntity();
        p2.setProcessingName("Batch");

        ProtocolEntity proto1 = new ProtocolEntity();
        proto1.setProtocolName("HTTPS");

        ProtocolEntity proto2 = new ProtocolEntity();
        proto2.setProtocolName("SFTP");

        TenantAdapterEntity entity = new TenantAdapterEntity();
        entity.setId(adapterId);
        entity.setAdapterName("Cisco Adapter");
        entity.setCategory(category);
        entity.setDomain(domain);
        entity.setOem("CISCO");

        entity.setSubDomains(List.of(sd1, sd2));
        entity.setTags(List.of(t1, t2));
        entity.setProcessingTypes(List.of(p1, p2));
        entity.setProtocols(List.of(proto1, proto2));
        entity.setProtocolInfo(new HashMap<String,Object>());

        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(entity));

        ResponseDTO response = adapterServiceImpl.getAdapterViewById(adapterId);

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        AdapterViewDTO dto = (AdapterViewDTO) response.getData();

        assertEquals("Cisco Adapter", dto.getAdapterName());
        assertEquals("Network", dto.getCategory());
        assertEquals("Security", dto.getDomain());
        assertEquals(List.of("SIEM", "EDR"), dto.getSubDomain());
        assertEquals(List.of("Critical", "Cloud"), dto.getTags());
        assertEquals(List.of("RealTime", "Batch"), dto.getProcessingType());
        assertEquals(List.of("HTTPS", "SFTP"), dto.getProtocols());
    }

    @Test
    void getAdapterViewById_ShouldThrowException_WhenAdapterNotFound() {
        String adapterId = "INVALID";
        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
        CatsCustomException exception =assertThrows(CatsCustomException.class,() -> adapterServiceImpl.getAdapterViewById(adapterId));
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        assertEquals(AdapterServiceConstants.DATA_DOES_NOT_EXIST, exception.getErrorMsg());
        verify(adapterRepository).findById(adapterId);
    }

    @Test
    void getAwsRegions_ShouldReturnListOfAwsRegionDTOs() {
        AwsRegionEntity region1 = new AwsRegionEntity();
        region1.setId("us-east-1");

        AwsRegionEntity region2 = new AwsRegionEntity();
        region2.setId("eu-west-1");

        List<AwsRegionEntity> entityList = List.of(region1, region2);

        when(awsRegionRepository.findAll()).thenReturn(entityList);

        AwsRegionDTO dto1 = new AwsRegionDTO();
        dto1.setCodeName("us-east-1");

        AwsRegionDTO dto2 = new AwsRegionDTO();
        dto2.setCodeName("eu-west-1");

        when(mapper.map(region1, AwsRegionDTO.class)).thenReturn(dto1);
        when(mapper.map(region2, AwsRegionDTO.class)).thenReturn(dto2);
        ResponseDTO response = adapterServiceImpl.getAwsRegions();

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());

        List<AwsRegionDTO> dtoList = (List<AwsRegionDTO>) response.getData();

        assertEquals(2, dtoList.size());

        verify(awsRegionRepository).findAll();
        verify(mapper).map(region1, AwsRegionDTO.class);
        verify(mapper).map(region2, AwsRegionDTO.class);
    }
    
    @Test
    void getLogStreams_ShouldReturnLogStreams_WhenSuccess() throws Exception {

        String connectionId = "C1";
        String logGroup = "my-log-group";

        Map<String, Object> field1 = Map.of("credential_access_key", "AK");
        Map<String, Object> field2 = Map.of("credential_secret_key", "SK");
        Map<String, Object> field3 = Map.of("aws_region", "us-east-1");
        Map<String, Object> field4 = Map.of("cloudwatch_endpoint", "ce");
        Map<String, Object> field5 = Map.of("role_arn", "ra");
        List<Map<String, Object>> formFields = List.of(field1, field2, field3, field4, field5);

        SourceConnector connector = new SourceConnector();
        connector.setFormFields(formFields);

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(connector);
        when(snmpConnectionService.getAwsCloudWatchClient(any())).thenReturn(cloudWatchLogsClient);

        LogStream s1 = LogStream.builder().logStreamName("stream-1").build();
        LogStream s2 = LogStream.builder().logStreamName("stream-2").build();

        DescribeLogStreamsResponse response = DescribeLogStreamsResponse.builder().logStreams(List.of(s1, s2)).build();

        when(cloudWatchLogsClient.describeLogStreams(any(DescribeLogStreamsRequest.class))).thenReturn(response);

        ResponseDTO result = adapterServiceImpl.getLogStreams(connectionId, logGroup);

        assertTrue(result.isSuccess());
        List<String> list = (List<String>) result.getData();
        assertEquals(2, list.size());
        assertEquals("stream-1", list.get(0));

        verify(sourceConnectorRepo).findByConnectionID(connectionId);
        verify(snmpConnectionService).getAwsCloudWatchClient(any());
    }

    @Test
    void getLogStreams_ShouldThrowException_WhenAWSFails() {

        String connectionId = "C1";
        String logGroup = "my-log-group";

        SourceConnector connector = new SourceConnector();
        connector.setFormFields(List.of(Map.of("credential_access_key", "A")));

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(connector);
        when(snmpConnectionService.getAwsCloudWatchClient(any())).thenThrow(new RuntimeException("AWS failure"));

        CatsCustomException ex = assertThrows(CatsCustomException.class,() -> adapterServiceImpl.getLogStreams(connectionId, logGroup));

        assertTrue(ex.getMessage().contains("Failed to fetch CloudWatch log streams"));
    }

    @Test
    void getLogGroups_ShouldReturnGroups_WhenSuccess() {

        String connectionId = "C1";

        SourceConnector connector = new SourceConnector();
        connector.setFormFields(List.of(Map.of("aws_region", "us-east-1")));

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(connector);

        Map<Boolean, List<String>> resultMap = new HashMap<>();
        resultMap.put(true, List.of("group-1", "group-2"));

        when(snmpConnectionService.testCloudWatchConnection(any())).thenReturn(resultMap);

        ResponseDTO result = adapterServiceImpl.getLogGroups(connectionId);

        assertTrue(result.isSuccess());
        List<String> groups = (List<String>) result.getData();
        assertEquals(2, groups.size());
        assertEquals("group-1", groups.get(0));

        verify(sourceConnectorRepo).findByConnectionID(connectionId);
    }

    @Test
    void getLogGroups_ShouldThrowException_WhenTestConnectionFails() {

        String connectionId = "C1";

        SourceConnector connector = new SourceConnector();
        connector.setFormFields(List.of(Map.of("aws_region", "us-east-1")));

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(connector);

        Map<Boolean, List<String>> failureMap = Map.of(false, List.of("error"));

        when(snmpConnectionService.testCloudWatchConnection(any())).thenReturn(failureMap);

        assertThrows(CatsCustomException.class,() -> adapterServiceImpl.getLogGroups(connectionId));
        
    }
    
    @Test
    void getViewConnectionLogsMetrics_success() throws Exception {
        String connectionName = "conn1";
        String sourceKey = Constants.CONNECTION + ":" + connectionName + ":" + Constants.SOURCE;
        String sinkKey   = Constants.CONNECTION + ":" + connectionName + ":" + Constants.SINK;
        String sourceJson = """
                {
                  "TOTAL_PROCESSED_COUNT": "100",
                  "DLQ_COUNT": "5"
                }
                """;

        String sinkJson = """
                {
                  "PASS_COUNT": "80",
                  "DLQ_COUNT": "2"
                }
                """;

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(sourceKey)).thenReturn(sourceJson);
        when(valueOperations.get(sinkKey)).thenReturn(sinkJson);

        Map<String, String> sourceMap = Map.of(Constants.TOTAL_PROCESSED_COUNT, "100",Constants.DLQ_COUNT, "5");

        Map<String, String> sinkMap = Map.of(Constants.PASS_COUNT, "80",Constants.DLQ_COUNT, "2");

        when(objectMapper.readValue(eq(sourceJson), any(TypeReference.class))).thenReturn(sourceMap);
        when(objectMapper.readValue(eq(sinkJson), any(TypeReference.class))).thenReturn(sinkMap);

        ResponseDTO response = adapterServiceImpl.getViewConnectionLogsMetrics(connectionName);

        assertTrue(response.isSuccess());
        Map<String, Long> metrics = (Map<String, Long>) response.getData();
        assertEquals(100L, metrics.get(Constants.TOTAL_LOGS_COUNT));
        assertEquals(80L, metrics.get(Constants.LOGS_INGESTED_COUNT));
        assertEquals(7L, metrics.get(Constants.INGESTION_ISSUES_COUNT));
    }

    @Test
    void getViewConnectionLogsMetrics_nullRedisData() {
    	when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);
        ResponseDTO response = adapterServiceImpl.getViewConnectionLogsMetrics("conn2");
        Map<String, Long> metrics = (Map<String, Long>) response.getData();
        assertEquals(0L, metrics.get(Constants.TOTAL_LOGS_COUNT));
        assertEquals(0L, metrics.get(Constants.LOGS_INGESTED_COUNT));
        assertEquals(0L, metrics.get(Constants.INGESTION_ISSUES_COUNT));
    }

    @Test
    void getViewConnectionLogsMetrics_invalidJson() throws Exception {
    	when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn("invalid-json");
        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenThrow(new RuntimeException("JSON error"));
        ResponseDTO response = adapterServiceImpl.getViewConnectionLogsMetrics("conn3");
        Map<String, Long> metrics = (Map<String, Long>) response.getData();
        assertEquals(0L, metrics.get(Constants.TOTAL_LOGS_COUNT));
        assertEquals(0L, metrics.get(Constants.LOGS_INGESTED_COUNT));
        assertEquals(0L, metrics.get(Constants.INGESTION_ISSUES_COUNT));
    }

    @Test
    void getViewConnectionLogsMetrics_nonNumericValues() throws Exception {
        String json = """
                {
                  "TOTAL_PROCESSED_COUNT": "abc",
                  "PASS_COUNT": "",
                  "DLQ_COUNT": "xyz"
                }
                """;
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(json);

        Map<String, String> map = Map.of(
                Constants.TOTAL_PROCESSED_COUNT, "abc",
                Constants.PASS_COUNT, "",
                Constants.DLQ_COUNT, "xyz"
        );

        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(map);
        ResponseDTO response = adapterServiceImpl.getViewConnectionLogsMetrics("conn4");
        Map<String, Long> metrics = (Map<String, Long>) response.getData();
        assertEquals(0L, metrics.get(Constants.TOTAL_LOGS_COUNT));
        assertEquals(0L, metrics.get(Constants.LOGS_INGESTED_COUNT));
        assertEquals(0L, metrics.get(Constants.INGESTION_ISSUES_COUNT));
    }

    @Test
    void getViewConnectionLogsMetrics_blankJson() {
    	when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(" ");
        ResponseDTO response = adapterServiceImpl.getViewConnectionLogsMetrics("conn5");
        Map<String, Long> metrics = (Map<String, Long>) response.getData();
        assertEquals(0L, metrics.get(Constants.TOTAL_LOGS_COUNT));
        assertEquals(0L, metrics.get(Constants.LOGS_INGESTED_COUNT));
        assertEquals(0L, metrics.get(Constants.INGESTION_ISSUES_COUNT));
    }

}
