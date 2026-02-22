//package com.in2it.cats.adapter.serviceImpl;
//
//import static org.junit.Assert.assertFalse;
//import static org.junit.Assert.assertNull;
//import static org.junit.Assert.assertThrows;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyInt;
//import static org.mockito.ArgumentMatchers.anyLong;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.doThrow;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.times;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.io.File;
//import java.io.IOException;
//import java.lang.reflect.Method;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.Set;
//import java.util.stream.Stream;
//
//import org.bson.Document;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.params.ParameterizedTest;
//import org.junit.jupiter.params.provider.Arguments;
//import org.junit.jupiter.params.provider.MethodSource;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.modelmapper.ModelMapper;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.data.mongodb.core.MongoTemplate;
//import org.springframework.data.mongodb.core.aggregation.Aggregation;
//import org.springframework.data.mongodb.core.aggregation.AggregationResults;
//import org.springframework.http.HttpStatus;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.in2it.cats.adapter.client.TenantBackendClient;
//import com.in2it.cats.adapter.constant.Constants;
//import com.in2it.cats.adapter.dto.AdapterDTO;
//import com.in2it.cats.adapter.dto.AdapterDTOs;
//import com.in2it.cats.adapter.dto.AdapterIconDTO;
//import com.in2it.cats.adapter.dto.CategoryDTO;
//import com.in2it.cats.adapter.dto.ConnectionFilterDTO;
//import com.in2it.cats.adapter.dto.ConnectionInfoParameters;
//import com.in2it.cats.adapter.dto.ConnectionListDTO;
//import com.in2it.cats.adapter.dto.ConnectionStatus;
//import com.in2it.cats.adapter.dto.ConnectionStatus.StatusCount;
//import com.in2it.cats.adapter.dto.DataClassificationDetailsDTO;
//import com.in2it.cats.adapter.dto.DomainDTO;
//import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
//import com.in2it.cats.adapter.dto.FilterDTO;
//import com.in2it.cats.adapter.dto.FilterDropDownCommanDTO;
//import com.in2it.cats.adapter.dto.MasterDataDTO;
//import com.in2it.cats.adapter.dto.NormalizeHeaderDTO;
//import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
//import com.in2it.cats.adapter.dto.ProtocolDTO;
//import com.in2it.cats.adapter.dto.ResponseDTO;
//import com.in2it.cats.adapter.dto.SubDomainDTO;
//import com.in2it.cats.adapter.dto.SubDomainResponseDTO;
//import com.in2it.cats.adapter.dto.TagDTO;
//import com.in2it.cats.adapter.entity.AdapterIconEntity;
//import com.in2it.cats.adapter.entity.AdapterOemMaster;
//import com.in2it.cats.adapter.entity.AdapterTypeClassEntity;
//import com.in2it.cats.adapter.entity.AlarmTypeMaster;
////import com.in2it.cats.adapter.entity.BucketsEntity;
//import com.in2it.cats.adapter.entity.CategoryEntity;
//import com.in2it.cats.adapter.entity.ChunkTypeMaster;
//import com.in2it.cats.adapter.entity.ClassificationEntity;
//import com.in2it.cats.adapter.entity.ConfigData;
//import com.in2it.cats.adapter.entity.ConnectionMasterStatus;
//import com.in2it.cats.adapter.entity.ConnectorEntity;
//import com.in2it.cats.adapter.entity.DomainEntity;
//import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
//import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
//import com.in2it.cats.adapter.entity.NormalizationEntity;
//import com.in2it.cats.adapter.entity.OnboardTenantEntity;
//import com.in2it.cats.adapter.entity.PipelineEntity;
//import com.in2it.cats.adapter.entity.ProcessingTypeEntity;
////import com.in2it.cats.adapter.entity.ProtocolCounter;
//import com.in2it.cats.adapter.entity.ProtocolEntity;
//import com.in2it.cats.adapter.entity.RuleSeverityMaster;
//import com.in2it.cats.adapter.entity.SourceConnectionEntity;
//import com.in2it.cats.adapter.entity.SourceConnector;
//import com.in2it.cats.adapter.entity.StreamInfoEntity;
//import com.in2it.cats.adapter.entity.SubDomainEntity;
//import com.in2it.cats.adapter.entity.TagEntity;
//import com.in2it.cats.adapter.entity.TenantAdapterEntity;
//import com.in2it.cats.adapter.enums.ApplicationNameEnum;
//import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
//import com.in2it.cats.adapter.exception.CatsCustomException;
//import com.in2it.cats.adapter.repo.AdapterClassTypeRepository;
//import com.in2it.cats.adapter.repo.AdapterIconRepository;
//import com.in2it.cats.adapter.repo.AdapterOemMasterRepository;
//import com.in2it.cats.adapter.repo.AdapterRepository;
//import com.in2it.cats.adapter.repo.AdapterTagRepository;
//import com.in2it.cats.adapter.repo.AlarmTypeMasterRepository;
////import com.in2it.cats.adapter.repo.BucketsRepository;
//import com.in2it.cats.adapter.repo.CategoryRepository;
//import com.in2it.cats.adapter.repo.ChunkTypeMasterRepository;
//import com.in2it.cats.adapter.repo.ConfigDataRepository;
//import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
//import com.in2it.cats.adapter.repo.ConnectorRepository;
//import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
//import com.in2it.cats.adapter.repo.DomainRepository;
//import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
//import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
//import com.in2it.cats.adapter.repo.OnBoardingTenantRepository;
//import com.in2it.cats.adapter.repo.PipelineRepository;
//import com.in2it.cats.adapter.repo.ProcessingTypeRepository;
////import com.in2it.cats.adapter.repo.ProtocolCounterRepository;
//import com.in2it.cats.adapter.repo.ProtocolRepository;
//import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
//import com.in2it.cats.adapter.repo.SourceConnectorRepo;
//import com.in2it.cats.adapter.repo.StreamRepository;
//import com.in2it.cats.adapter.repo.SubDomainRepository;
//import com.in2it.cats.adapter.service.ScdfIntegrationService;
//import com.in2it.cats.adapter.v2.dto.AdapterViewDTO;
//
//import jakarta.servlet.http.HttpServletRequest;
//
//@SpringBootTest
//@ContextConfiguration(classes = AdpterServiceTest.class)
//public class AdpterServiceTest {
//    @InjectMocks
//    private AdpterServiceImpl adapterService;
//
//    @InjectMocks
//    private AdapterManagementServiceImpl managementServiceImpl;
//
//    @Mock
//    private AdapterStreamServiceImpl adapterStreamService;
//
//    @InjectMocks
//    private AdapterConnectionServiceImpl adapterConnectionServiceImpl ;
//
//    @InjectMocks
//    private ConnectorServiceImpl connectorService;
//    @Mock
//    private AdapterRepository adapterRepository;
//    @Mock
//    private OnBoardingTenantRepository onBoardingTenantRepository;
//    @Mock
//    private AdapterTagRepository adapterTagRepository;
//    @Mock
//    private ConnectorRepository connectorRepository;
//    @Mock
//    private TenantBackendClient tenantBackendClient;
//    @Mock
//    private DomainRepository domainRepository;
//    @Mock
//    private SubDomainRepository subDomainRepository;
//    @Mock
//    private CategoryRepository categoryRepository;
//    @Mock
//    private ProcessingTypeRepository processingTypeRepository;
//    @Mock
//    private AdapterClassTypeRepository adapterClassTypeRepository;
//    @Mock
//    private ProtocolRepository protocolRepository;
//    @Mock
//    private ConnectorMasterStatusRepo connectorMasterStatusRepo;
//    @Mock
//    private MongoTemplate mongoTemplate;
//    @Mock
//    MappingOfIndexRepository mappingOfIndexRepository;
//    @Mock
//    DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
//    @Mock
//    SourceConnectorRepo sourceConnectorRepo;
//    @Mock
//    ConfigDataRepository configDataRepository;
//    @Mock
//    ScdfIntegrationService scdfIntegrationService;
//    @Mock
//    StreamRepository streamRepository;
//    //	@Mock
////	ProtocolCounterRepository protocolCounterRepository;
//    @Mock
//    private AdapterIconRepository adapterIconRepository;
//    @Mock
//    ModelMapper mapper;
//    @Mock
//    private MultipartFile file;
//    @Mock
//    private File mockFile;
//    @Mock
//    private MultipartFile keyStore;
//    @Mock
//    private MultipartFile trustStore;
//    @Mock
//    private MultipartFile tlsCertFile;
//    @Mock
//    private MultipartFile certificateFile;
//    @Mock
//    RuleSeverityMasterRepository ruleSeverityMasterRepository;
//    @Mock
//    AlarmTypeMasterRepository alarmTypeMasterRepository;
//    @Mock
//    NodeConfigurationRepository nodeConfigurationRepository;
//    @Mock
//    PipelineRepository pipelineRepository;
//    //	@Mock
////	BucketsRepository bucketsRepository;
//    @Mock
//    AdapterOemMasterRepository adapterOemMasterRepository;
//    @Mock
//    ChunkTypeMasterRepository chunkTypeMasterRepository;
//
//
//    private NodeConfigurationDataEntity nodeConfig;
//    private PipelineEntity pipelineEntity;
//    private Map<String, Object> nodeMap;
//
//    @BeforeEach
//    void setUp() {
//        nodeConfig = new NodeConfigurationDataEntity();
//        nodeConfig.setNodeId("node1");
//        nodeConfig.setPipelineId("pipeline1");
//
//
//        pipelineEntity = new PipelineEntity();
//        nodeMap = new HashMap<>();
//        nodeMap.put("id", "node1");
//        nodeMap.put("type", "parser");
//        pipelineEntity.setNodes(List.of(nodeMap));
//    }
//    @Test
//    public void testSaveAdapter() {
//
//        AdapterDTO adapterDTO = new AdapterDTO();
//        adapterDTO.setAdapterName("TestAdapter");
//        adapterDTO.setProductName("iSense");
//
//        TagDTO tag = new TagDTO();
//        tag.setTagName("5G");
//        adapterDTO.setTags(List.of(tag));
//
//        // Set processing types
//        ProcessingTypeDTO processingTypeDTO = new ProcessingTypeDTO();
//        processingTypeDTO.setProcessingName("RealTime");
//        adapterDTO.setProcessingTypes(List.of(processingTypeDTO));
//
//        SubDomainDTO subDomainDTO1 = new SubDomainDTO();
//        subDomainDTO1.setId("id_1");
//        subDomainDTO1.setDomainId("domain_id_1");
//        subDomainDTO1.setSubDomainName("sub-domain_1");
//        SubDomainDTO subDomainDTO2 = new SubDomainDTO();
//        subDomainDTO2.setId("id_2");
//        subDomainDTO2.setDomainId("domain_id_2");
//        subDomainDTO2.setSubDomainName("sub-domain_2");
//        List<SubDomainDTO> subDomains = Arrays.asList(subDomainDTO1, subDomainDTO2);
//        adapterDTO.setSubDomains(subDomains);
//
//        ProtocolDTO protocolDTO1 = new ProtocolDTO("id_1", "protocol_1", "type_1");
//        ProtocolDTO protocolDTO2 = new ProtocolDTO("id_2", "protocol_2", "type_2");
//        List<ProtocolDTO> protocols = Arrays.asList(protocolDTO1, protocolDTO2);
//        adapterDTO.setProtocols(protocols);
//
//        TenantAdapterEntity adapterObj = new TenantAdapterEntity();
//        adapterObj.setAdapterName("TestAdapter");
//
//        OnboardTenantEntity tenantObj = new OnboardTenantEntity();
//        tenantObj.setProductName("iSense");
//
//        ProcessingTypeEntity processingTypeEntity = new ProcessingTypeEntity();
//        processingTypeEntity.setProcessingName("RealTime");
//
//        when(adapterRepository.save(any())).thenReturn(adapterObj);
//        when(onBoardingTenantRepository.findByProductNameIgnoreCase("iSense"))
//                .thenReturn(Optional.of(tenantObj));
//        when(mapper.map(any(ProcessingTypeDTO.class), eq(ProcessingTypeEntity.class)))
//                .thenReturn(processingTypeEntity);
//
//        ResponseDTO response = adapterService.saveAdapter(adapterDTO);
//        TenantAdapterEntity responseData = (TenantAdapterEntity) response.getData();
//
//        assertEquals(true, response.isSuccess());
//        assertEquals("TestAdapter", responseData.getAdapterName());
//    }
//
//    @Test
//    public void testSaveAdapterWithNullOrEmptyProductName() {
//        AdapterDTO adapterDTO = new AdapterDTO();
//        adapterDTO.setAdapterName("TestAdapter");
//        adapterDTO.setProductName("");
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            adapterService.saveAdapter(adapterDTO);
//        });
//        assertEquals(HttpStatus.NOT_FOUND.toString(), thrown.getErrorCode());
//        assertEquals("tenant.does.not.exist", thrown.getErrorMsg());
//    }
//
//    @Test
//    public void testSaveAdapterWithTenantNotFound() {
//        AdapterDTO adapterDTO = new AdapterDTO();
//        adapterDTO.setAdapterName("TestAdapter");
//        adapterDTO.setProductName("NonExistentProduct");
//        when(onBoardingTenantRepository.findByProductNameIgnoreCase("NonExistentProduct")).thenReturn(Optional.empty());
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            adapterService.saveAdapter(adapterDTO);
//        });
//        assertEquals(HttpStatus.NOT_FOUND.toString(), thrown.getErrorCode());
//        assertEquals("tenant.does.not.exist", thrown.getErrorMsg());
//    }
//
//    @Test
//    public void testSaveAdapterWithExistingTag() {
//        AdapterDTO adapterDTO = new AdapterDTO();
//        adapterDTO.setAdapterName("TestAdapter");
//        adapterDTO.setProductName("iSense");
//        TagDTO tag = new TagDTO();
//        tag.setTagName("5G");
//        adapterDTO.setTags(List.of(tag));
//
//        ProcessingTypeDTO processingTypeDTO = new ProcessingTypeDTO();
//        processingTypeDTO.setProcessingName("RealTime");
//        adapterDTO.setProcessingTypes(List.of(processingTypeDTO));
//
//        SubDomainDTO subDomainDTO1 = new SubDomainDTO();
//        subDomainDTO1.setId("id_1");
//        subDomainDTO1.setDomainId("domain_id_1");
//        subDomainDTO1.setSubDomainName("sub-domain_1");
//        SubDomainDTO subDomainDTO2 = new SubDomainDTO();
//        subDomainDTO2.setId("id_2");
//        subDomainDTO2.setDomainId("domain_id_2");
//        subDomainDTO2.setSubDomainName("sub-domain_2");
//        List<SubDomainDTO> subDomains = Arrays.asList(subDomainDTO1, subDomainDTO2);
//        adapterDTO.setSubDomains(subDomains);
//
//        ProtocolDTO protocolDTO1 = new ProtocolDTO("id_1", "protocol_1", "type_1");
//        ProtocolDTO protocolDTO2 = new ProtocolDTO("id_2", "protocol_2", "type_2");
//        List<ProtocolDTO> protocols = Arrays.asList(protocolDTO1, protocolDTO2);
//        adapterDTO.setProtocols(protocols);
//
//        TagEntity existingTag = new TagEntity();
//        existingTag.setTagName("5G");
//        when(adapterTagRepository.findAll()).thenReturn(List.of(existingTag));
//        OnboardTenantEntity tenantObj = new OnboardTenantEntity();
//        tenantObj.setProductName("iSense");
//        when(onBoardingTenantRepository.findByProductNameIgnoreCase("iSense")).thenReturn(Optional.of(tenantObj));
//        TenantAdapterEntity adapterObj = new TenantAdapterEntity();
//        adapterObj.setAdapterName("TestAdapter");
//        adapterObj.setTags(List.of(existingTag));
//        when(adapterRepository.save(any())).thenReturn(adapterObj);
//        ResponseDTO response = adapterService.saveAdapter(adapterDTO);
//        TenantAdapterEntity responseData = (TenantAdapterEntity) response.getData();
//        assertEquals(true, response.isSuccess());
//        assertEquals("TestAdapter", responseData.getAdapterName());
//        assertEquals(existingTag, responseData.getTags().get(0), "The existing tag should be reused");
//    }
//
//    @Test
//    public void testOnBoardTenant() {
//
//        HttpServletRequest request = mock(HttpServletRequest.class);
//
//        OnboardTenantEntity onboardTenantEntity = new OnboardTenantEntity();
//        onboardTenantEntity.setProductName("iSense");
//
//        HashMap<String, Object> responseMap = new HashMap<>();
//        responseMap.put("product_id", 1234);
//        responseMap.put("product_name", "iSense");
//
//        List<HashMap<String, Object>> data = new ArrayList<>();
//        data.add(responseMap);
//
//        HashMap<String, Object> allProductList = new HashMap<>();
//        allProductList.put("data", data);
//
//        when(tenantBackendClient.getProductList(anyString(), anyLong())).thenReturn(allProductList);
//        when(request.getAttribute(anyString())).thenReturn("12345");
//        when(request.getHeader(anyString())).thenReturn("1234");
//
//        ResponseDTO response = managementServiceImpl.onBoardTenant(request, 12);
//        OnboardTenantEntity responseData = (OnboardTenantEntity) response.getData();
//
//        assertEquals(true, response.isSuccess());
//
//    }
//
//    @Test
//    public void testOnBoardTenantTenantIdNull() {
//        HttpServletRequest request = mock(HttpServletRequest.class);
//        when(request.getAttribute("tenantId")).thenReturn(null);
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            managementServiceImpl.onBoardTenant(request, 1);
//        });
//        assertEquals(HttpStatus.UNAUTHORIZED.toString(), thrown.getErrorCode());
//        assertEquals("tenant.does.not.exist", thrown.getErrorMsg());
//    }
//
//    @Test
//    public void testOnBoardTenantGetProductListException() {
//        HttpServletRequest request = mock(HttpServletRequest.class);
//        when(request.getAttribute("tenantId")).thenReturn("1");
//        when(request.getHeader("product_id")).thenReturn("1");
//        when(tenantBackendClient.getProductList(any(), anyLong())).thenThrow(new RuntimeException("Backend error"));
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            managementServiceImpl.onBoardTenant(request, 1);
//        });
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
//        assertEquals("default.error.msg", thrown.getErrorMsg());
//    }
//
//    @Test
//    public void testOnBoardTenantTenantAlreadyExists() {
//        HttpServletRequest request = mock(HttpServletRequest.class);
//        when(request.getAttribute("tenantId")).thenReturn("1");
//        when(request.getHeader("product_id")).thenReturn("1");
//        OnboardTenantEntity existingTenant = new OnboardTenantEntity();
//        existingTenant.setProductId(1);
//        when(onBoardingTenantRepository.findByProductId(1)).thenReturn(Optional.of(existingTenant));
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            managementServiceImpl.onBoardTenant(request, 1);
//        });
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), thrown.getErrorCode());
//        assertEquals("tenant.already.exist", thrown.getErrorMsg());
//    }
//
//    @Test
//    public void testIsAdapterExist() {
//        TenantAdapterEntity adapterObj = new TenantAdapterEntity();
//        adapterObj.setAdapterName("TestAdapter");
//        Optional<TenantAdapterEntity> adapterObjList = Optional.of(adapterObj);
//
//        when(adapterRepository.findByAdapterName(anyString())).thenReturn(adapterObjList);
//
//        ResponseDTO response = adapterService.isAdapterExist(anyString());
//        boolean responseData = (boolean) response.getData();
//        assertEquals(true, response.isSuccess());
//        assertEquals(true, responseData);
//    }
//
//    @Test
//    public void testIsAdapterExistWhenAdapterDoesNotExist() {
//        String adapterName = "NonExistingAdapter";
//        when(adapterRepository.findByAdapterName(adapterName)).thenReturn(Optional.empty());
//        ResponseDTO response = adapterService.isAdapterExist(adapterName);
//        assertTrue(response.isSuccess());
//        assertFalse((Boolean) response.getData());
//    }
//
//    @Test
//    public void testGetDomains() {
//
//        DomainEntity domain = new DomainEntity();
//        domain.setName("Domain1");
//        List<DomainEntity> domains = new ArrayList<>();
//        domains.add(domain);
//
//        when(domainRepository.findAll()).thenReturn(domains);
//
//        ResponseDTO response = managementServiceImpl.getDomains(false);
//        List<DropDownDataResponseDTO> responseData = (List<DropDownDataResponseDTO>) response.getData();
//        assertEquals(true, response.isSuccess());
//        assertEquals("Domain1", responseData.get(0).getName());
//    }
//
//    @Test
//    public void testGetSubDomains() {
//        SubDomainEntity subDomain = new SubDomainEntity();
//        subDomain.setSubDomainName("SubDomain1");
//        List<SubDomainEntity> subDomains = new ArrayList<>();
//        subDomains.add(subDomain);
//
//        when(subDomainRepository.findAllByDomainId(anyString())).thenReturn(subDomains);
//
//        ResponseDTO response = managementServiceImpl.getSubDomains(anyString());
//        List<SubDomainResponseDTO> responseData = (List<SubDomainResponseDTO>) response.getData();
//
//        assertEquals(true, response.isSuccess());
//        assertEquals("SubDomain1", responseData.get(0).getName());
//    }
//
//    @Test
//    public void testGetCategories() {
//        CategoryEntity category = new CategoryEntity();
//        category.setCategoryName("Category1");
//        List<CategoryEntity> categories = new ArrayList<>();
//        categories.add(category);
//
//        when(categoryRepository.findAll()).thenReturn(categories);
//
//        ResponseDTO response = managementServiceImpl.getCategories();
//        List<DropDownDataResponseDTO> responseData = (List<DropDownDataResponseDTO>) response.getData();
//        assertEquals(true, response.isSuccess());
//        assertEquals("Category1", responseData.get(0).getName());
//    }
//
//    @Test
//    public void testUpdateAdapterStatus() {
//        TenantAdapterEntity adapterObj = new TenantAdapterEntity();
//        adapterObj.setAdapterName("Adapter1");
//        adapterObj.setId("12345");
//        Optional<TenantAdapterEntity> adapterOptionalObj = Optional.of(adapterObj);
//        TenantAdapterEntity updatedAdapterObj = new TenantAdapterEntity();
//        updatedAdapterObj.setAdapterName("AdapterTest1");
//        updatedAdapterObj.setId("12345");
//
//        when(adapterRepository.findById(anyString())).thenReturn(adapterOptionalObj);
//
//        when(adapterRepository.save(any())).thenReturn(updatedAdapterObj);
//        boolean currStatus = true;
//
//        ResponseDTO response = adapterService.updateAdapterStatus(anyString(), currStatus);
//        String responseData = (String) response.getData();
//        assertEquals(true, response.isSuccess());
//        assertEquals("AdapterStatus updated to " + currStatus + " Successfully", responseData);
//    }
//
//    @Test
//    public void testUpdateAdapterStatusWhenAdapterNotFound() {
//        String adapterId = "nonExistingAdapterId";
//        boolean currStatus = true;
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            adapterService.updateAdapterStatus(adapterId, currStatus);
//        });
//        assertEquals(HttpStatus.NOT_FOUND.toString(), thrown.getErrorCode());
//        assertEquals("data.does.not.exist", thrown.getErrorMsg());
//    }
//
//    @Test
//    public void testAllFilterItems() {
//
//        List<CategoryEntity> categories = new ArrayList<>();
//        CategoryEntity category = new CategoryEntity();
//        category.setCategoryName("Category1");
//        categories.add(category);
//
//        List<DomainEntity> domains = new ArrayList<>();
//        DomainEntity domain = new DomainEntity();
//        domain.setName("Domain1");
//        domains.add(domain);
//        List<SubDomainEntity> subDomains = new ArrayList<>();
//        SubDomainEntity subDomain = new SubDomainEntity();
//        subDomain.setSubDomainName("SubDomain1");
//        subDomains.add(subDomain);
//
//        List<ProcessingTypeEntity> processingTypes = new ArrayList<>();
//        ProcessingTypeEntity processingTypeObj = new ProcessingTypeEntity();
//        processingTypeObj.setProcessingName("ProcessingType1");
//        processingTypes.add(processingTypeObj);
//
//        List<AdapterTypeClassEntity> adapterTypes = new ArrayList<>();
//        AdapterTypeClassEntity adapterTypeObj = new AdapterTypeClassEntity();
//        adapterTypeObj.setName("AdapterType1");
//        adapterTypes.add(adapterTypeObj);
//
//        List<ProtocolEntity> protocols = new ArrayList<>();
//        ProtocolEntity protocol = new ProtocolEntity();
//        protocol.setProtocolName("Protocol1");
//        protocols.add(protocol);
//
//        when(domainRepository.findAll()).thenReturn(domains);
//        when(subDomainRepository.findAll()).thenReturn(subDomains);
//        when(categoryRepository.findAll()).thenReturn(categories);
//        when(processingTypeRepository.findAll()).thenReturn(processingTypes);
//        when(adapterClassTypeRepository.findAll()).thenReturn(adapterTypes);
//        when(protocolRepository.findAll()).thenReturn(protocols);
//
//        ResponseDTO response = managementServiceImpl.allFilterItems();
//
//        Map<String, List<FilterDropDownCommanDTO>> responseData = (Map<String, List<FilterDropDownCommanDTO>>) response
//                .getData();
//
//        assertEquals(true, response.isSuccess());
//
//    }
//
//    @Test
//    public void testConnectionFilterItems() {
//        List<DomainEntity> domains = new ArrayList<>();
//        DomainEntity domain = new DomainEntity();
//        domain.setId("domainId");
//        domain.setName("Domain1");
//        domains.add(domain);
//        List<SubDomainEntity> subDomains = new ArrayList<>();
//        SubDomainEntity subDomain = new SubDomainEntity();
//        subDomain.setId("subDomainId");
//        subDomain.setSubDomainName("SubDomain1");
//        subDomains.add(subDomain);
//        List<TenantAdapterEntity> connectionTypes = new ArrayList<>();
//        TenantAdapterEntity connectionType = new TenantAdapterEntity();
//        connectionType.setId("adapterId");
//        connectionType.setAdapterName("Adapter1");
//        connectionTypes.add(connectionType);
//        List<ProtocolEntity> protocols = new ArrayList<>();
//        ProtocolEntity protocol = new ProtocolEntity();
//        protocol.setId("protocolId");
//        protocol.setProtocolName("Protocol1");
//        protocols.add(protocol);
//        List<ConnectionMasterStatus> allStatus = new ArrayList<>();
//        ConnectionMasterStatus status = new ConnectionMasterStatus();
//        status.setId("statusId");
//        status.setName("Not started");
//        allStatus.add(status);
//        when(domainRepository.findAll()).thenReturn(domains);
//        when(subDomainRepository.findAll()).thenReturn(subDomains);
//        when(adapterRepository.findAll()).thenReturn(connectionTypes);
//        when(protocolRepository.findAll()).thenReturn(protocols);
//        when(connectorMasterStatusRepo.findAll()).thenReturn(allStatus);
//        ResponseDTO response = adapterConnectionServiceImpl.connectionFilterItems();
//        Map<String, List<FilterDropDownCommanDTO>> responseData = (Map<String, List<FilterDropDownCommanDTO>>) response
//                .getData();
//        assertTrue(response.isSuccess());
//        assertNotNull(responseData);
//        List<FilterDropDownCommanDTO> domainList = responseData.get(Constants.DOMAINS);
//        assertNotNull(domainList);
//        assertEquals(1, domainList.size());
//        List<FilterDropDownCommanDTO> subDomainList = responseData.get(Constants.SUBDOMAINS);
//        assertNotNull(subDomainList);
//        assertEquals(1, subDomainList.size());
//        List<FilterDropDownCommanDTO> connectionTypeList = responseData.get(Constants.CONNECTION_TYPE);
//        assertNull(connectionTypeList);
////		assertEquals(1, connectionTypeList.size());
////		List<FilterDropDownCommanDTO> protocolList = responseData.get(Constants.PROTOCOL);
////		assertNotNull(protocolList);
////		assertEquals(1, protocolList.size());
////		List<FilterDropDownCommanDTO> statusList = responseData.get(Constants.STATUS_CAPITALIZE);
////		assertNotNull(statusList);
////		assertEquals(1, statusList.size());
//    }
//
//    @Test
//    public void getAllConnectionDetailsTest() {
//
//        int sourceConnectorsCount = 0;
//        when(sourceConnectorRepo.findAll()).thenReturn(new ArrayList<>(Collections.nCopies(sourceConnectorsCount, new SourceConnector())));
//
//        List<StatusCount> statusCounts = new ArrayList<>();
//
//        StatusCount notStartedStatus = new StatusCount();
//        notStartedStatus.setName(Constants.NOT_STARTED);
//        notStartedStatus.setCount(3);
//        statusCounts.add(notStartedStatus);
//
//        StatusCount pausedStatus = new StatusCount();
//        pausedStatus.setName(Constants.PAUSED);
//        pausedStatus.setCount(2);
//        statusCounts.add(pausedStatus);
//
//        StatusCount errorStatus = new StatusCount();
//        errorStatus.setName(Constants.ERROR);
//        errorStatus.setCount(1);
//        statusCounts.add(errorStatus);
//
//        StatusCount liveStatus = new StatusCount();
//        liveStatus.setName(Constants.LIVE);
//        liveStatus.setCount(4);
//        statusCounts.add(liveStatus);
//
//        AggregationResults<StatusCount> aggregationResults = new AggregationResults<>(statusCounts, new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq("tenant_source"), eq(StatusCount.class))).thenReturn(aggregationResults);
//
//        ConnectionStatus responseStatus = adapterConnectionServiceImpl.getAllConnectionDetails();
//
//        assertNotNull(responseStatus);
//        assertEquals(sourceConnectorsCount, responseStatus.getTotalConnection());
//        assertEquals(3, responseStatus.getNotStarted());
//        assertEquals(2, responseStatus.getPaused());
//        assertEquals(1, responseStatus.getError());
//        assertEquals(4, responseStatus.getLive());
//    }
//
//    @Test
//    public void testGetConnectorWithNullProtocolIds() {
//        List<String> protocolIds = null;
//        ResponseDTO response = connectorService.getConnector(protocolIds);
//        assertTrue(response.isSuccess());
//        assertTrue(((List<?>) response.getData()).isEmpty());
//    }
//
//    @Test
//    public void testGetConnectorWithEmptyProtocolIds() {
//        List<String> protocolIds = new ArrayList<>();
//        ResponseDTO response = connectorService.getConnector(protocolIds);
//        assertTrue(response.isSuccess());
//        assertTrue(((List<?>) response.getData()).isEmpty());
//    }
//
//    @Test
//    public void testGetConnectorWithNoMatchingConnectors() {
//        List<String> protocolIds = List.of("protocol3", "protocol4");
//        when(connectorRepository.findAllByProtocolId(protocolIds)).thenReturn(new ArrayList<>());
//        ResponseDTO response = connectorService.getConnector(protocolIds);
//        assertTrue(response.isSuccess());
//        assertTrue(((List<?>) response.getData()).isEmpty());
//    }
//
//    @Test
//    public void testGetConnectorWithConnectorsWithoutFormFields() {
//        List<String> protocolIds = List.of("protocol1");
//        ConnectorEntity connector = new ConnectorEntity();
//        connector.setFormFields(new ArrayList<>());
//        when(connectorRepository.findAllByProtocolId(protocolIds)).thenReturn(List.of(connector));
//        ResponseDTO response = connectorService.getConnector(protocolIds);
//        assertTrue(response.isSuccess());
//        assertEquals(1, ((List<?>) response.getData()).size());
//        ConnectorEntity returnedConnector = (ConnectorEntity) ((List<?>) response.getData()).get(0);
//        assertTrue(returnedConnector.getFormFields().isEmpty());
//    }
//
//    @Test
//    public void testGetConnectorWithFormFieldsSorting() {
//        List<String> protocolIds = List.of("protocol1");
//        ConnectorEntity connector = new ConnectorEntity();
//        connector.setFormFields(List.of(
//                Map.of("isManadatory", true, "fieldName", "field1"),
//                Map.of("isManadatory", false, "fieldName", "field2")
//        ));
//        when(connectorRepository.findAllByProtocolId(protocolIds)).thenReturn(List.of(connector));
//        ResponseDTO response = connectorService.getConnector(protocolIds);
//        assertTrue(response.isSuccess());
//        assertEquals(1, ((List<?>) response.getData()).size());
//        ConnectorEntity returnedConnector = (ConnectorEntity) ((List<?>) response.getData()).get(0);
//        assertTrue((Boolean) ((Map<?, ?>) returnedConnector.getFormFields().get(0)).get("isManadatory"));
//        assertFalse((Boolean) ((Map<?, ?>) returnedConnector.getFormFields().get(1)).get("isManadatory"));
//    }
//
//    @Test
//    public void testDeleteAdapterWhenAdapterExists() {
//        String adapterId = "existingAdapterId";
//        TenantAdapterEntity existingAdapter = new TenantAdapterEntity();
//        existingAdapter.setId(adapterId);
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(existingAdapter));
//        ResponseDTO response = adapterService.deleteAdapter(adapterId);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        Map<String, String> responseData = (Map<String, String>) response.getData();
//        assertEquals("Adapter Deleted Successfully", responseData.get("message"));
//        assertEquals("The Adapter has been permanently removed. Any workflows or processes linked to it may no longer function as expected", responseData.get("description"));
//        verify(adapterRepository, times(1)).deleteById(adapterId);
//    }
//
//    @Test
//    public void testDeleteAdapterWhenAdapterDoesNotExist() {
//        String adapterId = "nonExistingAdapterId";
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            adapterService.deleteAdapter(adapterId);
//        });
//        assertEquals(HttpStatus.NOT_FOUND.toString(), thrown.getErrorCode());
//        assertEquals("data.does.not.exist", thrown.getErrorMsg());
//        verify(adapterRepository, never()).deleteById(anyString());
//    }
//
////	@Test
////	public void testDeleteConnectionDetailsWhenConnectionExists() {
////		String connectionId = "existingConnectionId";
////		SourceConnector existingSource = new SourceConnector();
////		existingSource.setId(connectionId);
////		when(sourceConnectorRepo.findById(connectionId)).thenReturn(Optional.of(existingSource));
////		boolean result = adapterService.deleteConnectionDetails(connectionId);
////		assertTrue(result);
////		verify(sourceConnectorRepo, times(1)).deleteById(connectionId);
////	}
//
//    @Test
//    public void testDeleteConnectionDetailsWhenConnectionDoesNotExist() {
//        String connectionId = "nonExistingConnectionId";
//        when(sourceConnectorRepo.findById(connectionId)).thenReturn(Optional.empty());
//        CatsCustomException thrown = assertThrows(CatsCustomException.class, () -> {
//            adapterConnectionServiceImpl.deleteConnectionDetails(connectionId);
//        });
//        assertEquals(HttpStatus.NOT_FOUND.toString(), thrown.getErrorCode());
//        assertEquals("data.does.not.exist", thrown.getErrorMsg());
//        verify(sourceConnectorRepo, never()).deleteById(anyString());
//    }
//
//
////	@Test
////
////	public void testStartStreamingSuccessfulDeployment1() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////
////		Map<String, IndexMaping> indexMappingWithTopics = new HashMap<>();
////		IndexMaping indexMaping = new IndexMaping();
////		indexMaping.setChunkType("chunckType");
////		indexMaping.setTopics(Arrays.asList("topic1", "topic2"));
////		indexMappingWithTopics.put("key1", indexMaping);
////		mappingEntity.setMappingIndexWithTopics(indexMappingWithTopics);
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.indexname", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName(anyString())).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
//////		assertEquals("Deploy Sucessfully", response.get("message"));
//////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
//
////	@Test
////
////	public void testStartStreamingSuccessfulDeployment2() {
////	    String connectionId = "connection123";
////	    SourceConnector sourceConnector = new SourceConnector();
////	    sourceConnector.setConnectionID(connectionId);
////	    sourceConnector.setProtocolId("protocol123");
////	    ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////	    connectionMasterStatus.setName("Draft");
////	    sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////	    MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////	    ProtocolEntity protocolEntity = new ProtocolEntity();
////	    protocolEntity.setProtocolName("Active MQ");
////
////	    StreamInfoEntity streamInfo = new StreamInfoEntity();
////	    streamInfo.setStreamName("stream1");
////	    streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////
////	    ConfigData kafkaConfig = new ConfigData();
////	    kafkaConfig.setProperties(new HashMap<>(Map.of(
////	            "application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////	            "deployment", new HashMap<>(Map.of("key2", "value2"))
////	    )));
////
////	    ConfigData elasticConfig = new ConfigData();
////	    elasticConfig.setProperties(new HashMap<>(Map.of(
////	            "application", new HashMap<>(Map.of("elastic.destination.logid", "value3")),
////	            "deployment", new HashMap<>(Map.of("key3", "value4"))
////	    )));
////
////	    when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////	    when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////	    when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////	    when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////	    when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////	    when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////
////	    HashMap<String, String> response = adapterService.startStreaming(connectionId);
////
////	    assertEquals("Deploy Sucessfully", response.get("message"));
////	    verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
//
//
////	@Test
////
////	public void testStartStreamingSuccessfulDeployment3() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("spring.cloud.stream.bindings.messageSaved-in-0.destination", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
//
////	@Test
////	public void testStartStreamingSuccessfulDeployment4() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.source_name", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
////	@Test
////	public void testStartStreamingSuccessfulDeployment5() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.source_ip", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
////	@Test
////	public void testStartStreamingSuccessfulDeployment7() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.reciever_name", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
////	@Test
////	public void testStartStreamingSuccessfulDeployment8() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.reciever_port", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
//
////	@Test
////	public void testStartStreamingConnectorNotFound() {
////		String connectionId = "connection123";
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);
////		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
////			adapterService.startStreaming(connectionId);
////		});
////		assertEquals("connector.not.exist", exception.getErrorMsg());
////		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
////	}
//
////	@Test
////	public void testStartStreamingProtocolNotFound() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(new MappingOfIndexEntity()));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.empty());
////		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
////			adapterService.startStreaming(connectionId);
////		});
//////		assertEquals("protocol.not.exist", exception.getErrorMsg());
//////		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
////	}
//
////	@Test
//
////
//////	@Test
////	public void testStartStreamingSuccessfulDeployment4() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.source_name", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
////
//////	@Test
////	public void testStartStreamingSuccessfulDeployment5() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.source_ip", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
////
//////	@Test
////	public void testStartStreamingSuccessfulDeployment7() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.reciever_name", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
////
//////	@Test
////	public void testStartStreamingSuccessfulDeployment8() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		StreamInfoEntity streamInfo = new StreamInfoEntity();
////		streamInfo.setStreamName("stream1");
////		streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.reciever_port", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////		HashMap<String, String> response = adapterService.startStreaming(connectionId);
////		assertEquals("Deploy Sucessfully", response.get("message"));
////		verify(scdfIntegrationService, times(1)).deployStream(eq("stream1"), anyMap());
////	}
////
////	@Test
////	public void testStartStreamingConnectorNotFound() {
////		String connectionId = "connection123";
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);
////		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
////			adapterService.startStreaming(connectionId);
////		});
////		assertEquals("connector.not.exist", exception.getErrorMsg());
////		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
////	}
////
////	@Test
////	public void testStartStreamingProtocolNotFound() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(new MappingOfIndexEntity()));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.empty());
////		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
////			adapterService.startStreaming(connectionId);
////		});
//////		assertEquals("protocol.not.exist", exception.getErrorMsg());
//////		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
////	}
////
////	@Test
////	public void testStartStreamingStreamNotCreated() {
////		String connectionId = "connection123";
////		SourceConnector sourceConnector = new SourceConnector();
////		sourceConnector.setConnectionID(connectionId);
////		sourceConnector.setProtocolId("protocol123");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connectionMasterStatus.setName("Draft");
////		sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////		MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunckType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		protocolEntity.setProtocolName("Active MQ");
////		ConfigData kafkaConfig = new ConfigData();
////		kafkaConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("key1", "value1", "external.kafka.bootstrap.servers", "server1")),
////				"deployment", new HashMap<>(Map.of("key2", "value2"))
////		)));
////		ConfigData elasticConfig = new ConfigData();
////		elasticConfig.setProperties(new HashMap<>(Map.of(
////				"application", new HashMap<>(Map.of("elastic.destination.reciever_port", "value3")),
////				"deployment", new HashMap<>(Map.of("key3", "value4"))
////		)));
////		when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////		when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////		when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////		when(configDataRepository.findByType("Active MQ")).thenReturn(kafkaConfig);
////		when(configDataRepository.findByType(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(elasticConfig);
////
////		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
////			adapterService.startStreaming(connectionId);
////		});
//    ////		assertEquals("stream.not.created", exception.getErrorMsg());
//    ////		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
////	}
//
//
////	@Test
//
////	public void testStartStreamingPropertyParsingException() {
////	    String connectionId = "connection123";
////	    SourceConnector sourceConnector = new SourceConnector();
////	    sourceConnector.setConnectionID(connectionId);
////	    sourceConnector.setProtocolId("protocol123");
////
////	    ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////	    connectionMasterStatus.setName("Draft");
////	    sourceConnector.setConnectionMasterStatus(connectionMasterStatus);
////
////	    MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    Map<String, IndexMaping> indexMap = new HashMap<>();
////	    IndexMaping indexMaping = new IndexMaping();
////	    indexMaping.setChunkType("chunkType");
////	    indexMaping.setTopics(List.of("topic1", "topic2"));
////	    indexMap.put("index1", indexMaping);
////	    mappingEntity.setMappingIndexWithTopics(indexMap);
////
////	    StreamInfoEntity streamInfo = new StreamInfoEntity();
////	    streamInfo.setStreamName("stream1");
////	    streamInfo.setApplicationNames(List.of("sourceApp:version", "sinkApp:version"));
////
////	    ProtocolEntity protocolEntity = new ProtocolEntity();
////	    protocolEntity.setProtocolName("Active MQ");
////
////	    ConfigData validConfigData = new ConfigData();
////	    HashMap<String, Object> properties = new HashMap<>();
////	    HashMap<String, String> value1 = new HashMap<>();
////	    value1.put("key1", "value1");
////	    value1.put("key2", "value2");
////	    HashMap<String, String> value2 = new HashMap<>();
////	    value2.put("key1", "value1");
////	    value2.put("key2", "value2");
////
////	    properties.put("application", value1);
////	    properties.put("deployment", value2);
////	    validConfigData.setProperties(properties);
////	    validConfigData.setId("id_1");
////	    validConfigData.setType("type_1");
////
////	    when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
////	    when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mappingEntity));
////	    when(streamRepository.findByStreamName("index1")).thenReturn(streamInfo);
////	    when(protocolRepository.findById("protocol123")).thenReturn(Optional.of(protocolEntity));
////	    when(configDataRepository.findByType(anyString())).thenReturn(validConfigData);
////
////	    doThrow(new RuntimeException("Deployment failed")).when(scdfIntegrationService).deployStream(anyString(), anyMap());
////
////	    CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
////	        adapterService.startStreaming(connectionId);
////	    });
////
////	    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), exception.getErrorCode());
////	    assertEquals("core.srv.issue", exception.getErrorMsg());
////	}
//
//
//
//    @Test
//    public void testGetAllAdapterIcons() {
//        AdapterIconEntity iconEntity1 = new AdapterIconEntity();
//        iconEntity1.setId("1");
//        iconEntity1.setIconName("123");
//        iconEntity1.setIconUrl("test123");
//        AdapterIconEntity iconEntity2 = new AdapterIconEntity();
//        iconEntity2.setId("2");
//        iconEntity2.setIconName("1234");
//        iconEntity2.setIconUrl("test1234");
//        List<AdapterIconEntity> adapterIconEntities = Arrays.asList(
//                iconEntity1,iconEntity2
//        );
//        when(adapterIconRepository.findAll()).thenReturn(adapterIconEntities);
//        AdapterIconDTO iconDto1 = new AdapterIconDTO();
//        iconDto1.setId("1");
//        iconDto1.setIconName("123");
//        iconDto1.setIconUrl("test123");
//        AdapterIconDTO iconDto2 = new AdapterIconDTO();
//        iconDto2.setId("2");
//        iconDto2.setIconName("1234");
//        iconDto2.setIconUrl("test1234");
//        when(mapper.map(adapterIconEntities.get(0), AdapterIconDTO.class)).thenReturn(iconDto1);
//        when(mapper.map(adapterIconEntities.get(1), AdapterIconDTO.class)).thenReturn(iconDto2);
//        List<AdapterIconDTO> result = adapterService.getAllAdapterIcons();
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals("1", result.get(0).getId());
//        assertEquals("123", result.get(0).getIconName());
//        assertEquals("test123", result.get(0).getIconUrl());
//        assertEquals("2", result.get(1).getId());
//        assertEquals("1234", result.get(1).getIconName());
//        assertEquals("test1234", result.get(1).getIconUrl());
//        verify(adapterIconRepository, times(1)).findAll();
//        verify(mapper, times(1)).map(adapterIconEntities.get(0), AdapterIconDTO.class);
//        verify(mapper, times(1)).map(adapterIconEntities.get(1), AdapterIconDTO.class);
//    }
//
//    @Test
//    public void testFilterConnectionWithValidInput() {
//        ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
//        filterDTO.setDomain(Arrays.asList("domain1", "domain2"));
//        filterDTO.setSubDomain(Arrays.asList("subDomain1", "subDomain2"));
//        //filterDTO.setConnectionType(Arrays.asList("connectionType1"));
//        filterDTO.setProtocol(Arrays.asList("protocol1"));
//        filterDTO.setStatus(Arrays.asList("507f191e810c19729de860ea", "507f191e810c19729de860eb"));
//        int pageNo = 0;
//        int pageSize = 10;
//        String connectionName = "TestConnection";
//        List<SourceConnector> mockSourceConnectors = new ArrayList<>();
//        SourceConnector connector = new SourceConnector();
//        connector.setId("507f191e810c19729de860ea");
//        connector.setConnectionID("TestConnectionID");
//        connector.setConnectionName("TestConnectionName");
//        connector.setDomainId("domain1");
//        connector.setSubDomainId("subDomain1");
//        mockSourceConnectors.add(connector);
//        Document countResult = new Document();
//        countResult.put(Constants.TOTAL, 1);
//        AggregationResults<SourceConnector> connectionAggregationResults =
//                new AggregationResults<>(mockSourceConnectors, new Document());
//        AggregationResults<Document> countAggregationResults =
//                new AggregationResults<>(Collections.singletonList(countResult), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(SourceConnector.class)))
//                .thenReturn(connectionAggregationResults);
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(Document.class)))
//                .thenReturn(countAggregationResults);
//        ResponseDTO response = adapterConnectionServiceImpl.filterConnection(filterDTO, pageNo, pageSize, connectionName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<ConnectionListDTO> connectionList = (List<ConnectionListDTO>) data.get(Constants.FILTER_DATA);
//        assertNotNull(connectionList);
//        assertEquals(1, connectionList.size());
//        assertEquals("TestConnectionName", connectionList.get(0).getConnectionName());
//    }
//
////	@Test
//
////	public void testFilterConnectionAdapterIdPresent() {
////		ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
////		filterDTO.setDomain(Arrays.asList("domain1", "domain2"));
////		filterDTO.setSubDomain(Arrays.asList("subDomain1", "subDomain2"));
////		filterDTO.setConnectionType(Arrays.asList("connectionType1"));
////		filterDTO.setProtocol(Arrays.asList("protocol1"));
////		filterDTO.setStatus(Arrays.asList("507f191e810c19729de860ea", "507f191e810c19729de860eb"));
////		int pageNo = 0;
////		int pageSize = 10;
////		String connectionName = "TestConnection";
////		List<SourceConnector> mockSourceConnectors = new ArrayList<>();
////		SourceConnector connector = new SourceConnector();
////		connector.setId("507f191e810c19729de860ea");
////		connector.setAdapterId("1234567899");
////		connector.setProtocolId("PQWE");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connector.setConnectionMasterStatus(connectionMasterStatus);
////		connector.setConnectionID("TestConnectionID");
////		connector.setConnectionName("TestConnectionName");
////		connector.setDomainId("domain1");
////		connector.setSubDomainId("subDomain1");
////		mockSourceConnectors.add(connector);
////		Document countResult = new Document();
////		countResult.put(Constants.TOTAL, 1);
////		AggregationResults<SourceConnector> connectionAggregationResults =
////				new AggregationResults<>(mockSourceConnectors, new Document());
////		AggregationResults<Document> countAggregationResults =
////				new AggregationResults<>(Collections.singletonList(countResult), new Document());
////		when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(SourceConnector.class)))
////				.thenReturn(connectionAggregationResults);
////		when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(Document.class)))
////				.thenReturn(countAggregationResults);
////		TenantAdapterEntity adapter = new TenantAdapterEntity();
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		MappingOfIndexEntity datalakeInfo = new MappingOfIndexEntity();
////		Map<String,String> mapping = new HashMap<>();
////		mapping.put("KEY","VALUE");
////		datalakeInfo.setIndexAndSavedIndexMapping(mapping);
////		datalakeInfo.setDataLakeTitle("datalakeName");
////		datalakeInfo.setDataLakeId("TESTDL123");
////		DataLakeCategoryMaster dataLakeCategoryMaster = new DataLakeCategoryMaster();
////		when(adapterRepository.findById("1234567899")).thenReturn(Optional.of(adapter));
////		when(protocolRepository.findById("PQWE")).thenReturn(Optional.of(protocolEntity));
////		when(mappingOfIndexRepository.findByConnectionId("TestConnectionID")).thenReturn(Optional.of(datalakeInfo));
////		when(dataLakeCategoryMasterRepository.findById("TESTDL123")).thenReturn(Optional.of(dataLakeCategoryMaster));
////		ResponseDTO response = adapterService.filterConnection(filterDTO, pageNo, pageSize, connectionName);
////		assertNotNull(response);
////		assertTrue(response.isSuccess());
////		assertNotNull(response.getData());
////		LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();
////		assertEquals(1, data.get(Constants.COUNT));
////		List<ConnectionListDTO> connectionList = (List<ConnectionListDTO>) data.get(Constants.FILTER_DATA);
////		assertNotNull(connectionList);
////		assertEquals(1, connectionList.size());
////		assertEquals("TestConnectionName", connectionList.get(0).getConnectionName());
////	}
//
////	public void testFilterConnectionAdapterIdPresent() {
////		ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
////		filterDTO.setDomain(Arrays.asList("domain1", "domain2"));
////		filterDTO.setSubDomain(Arrays.asList("subDomain1", "subDomain2"));
////		filterDTO.setConnectionType(Arrays.asList("connectionType1"));
////		filterDTO.setProtocol(Arrays.asList("protocol1"));
////		filterDTO.setStatus(Arrays.asList("507f191e810c19729de860ea", "507f191e810c19729de860eb"));
////		int pageNo = 0;
////		int pageSize = 10;
////		String connectionName = "TestConnection";
////		List<SourceConnector> mockSourceConnectors = new ArrayList<>();
////		SourceConnector connector = new SourceConnector();
////		connector.setId("507f191e810c19729de860ea");
////		connector.setAdapterId("1234567899");
////		connector.setProtocolId("PQWE");
////		ConnectionMasterStatus connectionMasterStatus = new ConnectionMasterStatus();
////		connector.setConnectionMasterStatus(connectionMasterStatus);
////		connector.setConnectionID("TestConnectionID");
////		connector.setConnectionName("TestConnectionName");
////		connector.setDomainId("domain1");
////		connector.setSubDomainId("subDomain1");
////		mockSourceConnectors.add(connector);
////		Document countResult = new Document();
////		countResult.put(Constants.TOTAL, 1);
////		AggregationResults<SourceConnector> connectionAggregationResults =
////				new AggregationResults<>(mockSourceConnectors, new Document());
////		AggregationResults<Document> countAggregationResults =
////				new AggregationResults<>(Collections.singletonList(countResult), new Document());
////		when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(SourceConnector.class)))
////				.thenReturn(connectionAggregationResults);
////		when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(Document.class)))
////				.thenReturn(countAggregationResults);
////		TenantAdapterEntity adapter = new TenantAdapterEntity();
////		ProtocolEntity protocolEntity = new ProtocolEntity();
////		MappingOfIndexEntity datalakeInfo = new MappingOfIndexEntity();
////		Map<String,String> mapping = new HashMap<>();
////		mapping.put("KEY","VALUE");
////		//datalakeInfo.setIndexAndSavedIndexMapping(mapping);
////		datalakeInfo.setDataLakeTitle("datalakeName");
////		datalakeInfo.setDataLakeId("TESTDL123");
////		DataLakeCategoryMaster dataLakeCategoryMaster = new DataLakeCategoryMaster();
////		when(adapterRepository.findById("1234567899")).thenReturn(Optional.of(adapter));
////		when(protocolRepository.findById("PQWE")).thenReturn(Optional.of(protocolEntity));
////		when(mappingOfIndexRepository.findByConnectionId("TestConnectionID")).thenReturn(Optional.of(datalakeInfo));
////		when(dataLakeCategoryMasterRepository.findById("TESTDL123")).thenReturn(Optional.of(dataLakeCategoryMaster));
////		ResponseDTO response = adapterService.filterConnection(filterDTO, pageNo, pageSize, connectionName);
////		assertNotNull(response);
////		assertTrue(response.isSuccess());
////		assertNotNull(response.getData());
////		LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();
////		assertEquals(1, data.get(Constants.COUNT));
////		List<ConnectionListDTO> connectionList = (List<ConnectionListDTO>) data.get(Constants.FILTER_DATA);
////		assertNotNull(connectionList);
////		assertEquals(1, connectionList.size());
////		assertEquals("TestConnectionName", connectionList.get(0).getConnectionName());
////	}
//
//
//    @Test
//    public void testFilterConnectionRegexPattern() {
//        ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
//        filterDTO.setDomain(Arrays.asList("domain1", "domain2"));
//        filterDTO.setSubDomain(Arrays.asList("subDomain1", "subDomain2"));
//        //filterDTO.setConnectionType(Arrays.asList("connectionType1"));
//        filterDTO.setProtocol(Arrays.asList("protocol1"));
//        filterDTO.setStatus(Arrays.asList("507f191e810c19729de860ea", "507f191e810c19729de860eb"));
//        int pageNo = 0;
//        int pageSize = 10;
//        String connectionName = "***";
//        List<SourceConnector> mockSourceConnectors = new ArrayList<>();
//        SourceConnector connector = new SourceConnector();
//        connector.setId("507f191e810c19729de860ea");
//        connector.setConnectionID("TestConnectionID");
//        connector.setConnectionName("TestConnectionName");
//        connector.setDomainId("domain1");
//        connector.setSubDomainId("subDomain1");
//        mockSourceConnectors.add(connector);
//        Document countResult = new Document();
//        countResult.put(Constants.TOTAL, 1);
//        AggregationResults<SourceConnector> connectionAggregationResults =
//                new AggregationResults<>(mockSourceConnectors, new Document());
//        AggregationResults<Document> countAggregationResults =
//                new AggregationResults<>(Collections.singletonList(countResult), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(SourceConnector.class)))
//                .thenReturn(connectionAggregationResults);
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(Document.class)))
//                .thenReturn(countAggregationResults);
//        ResponseDTO response = adapterConnectionServiceImpl.filterConnection(filterDTO, pageNo, pageSize, connectionName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    public void testFilterConnectionWhenConnectionIsNull() {
//        ConnectionFilterDTO filterDTO = new ConnectionFilterDTO();
//        filterDTO.setDomain(Arrays.asList("domain1", "domain2"));
//        filterDTO.setSubDomain(Arrays.asList("subDomain1", "subDomain2"));
//        //	filterDTO.setConnectionType(Arrays.asList("connectionType1"));
//        filterDTO.setProtocol(Arrays.asList("protocol1"));
//        filterDTO.setStatus(Arrays.asList("507f191e810c19729de860ea", "507f191e810c19729de860eb"));
//        int pageNo = 0;
//        int pageSize = 10;
//        String connectionName = "TestConnection";
//        List<SourceConnector> mockSourceConnectors = new ArrayList<>();
//        SourceConnector connector = new SourceConnector();
//        Document countResult = new Document();
//        countResult.put(Constants.TOTAL, 0);
//        AggregationResults<SourceConnector> connectionAggregationResults =
//                new AggregationResults<>(mockSourceConnectors, new Document());
//        AggregationResults<Document> countAggregationResults =
//                new AggregationResults<>(Collections.singletonList(countResult), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(SourceConnector.class)))
//                .thenReturn(connectionAggregationResults);
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(SourceConnector.class), eq(Document.class)))
//                .thenReturn(countAggregationResults);
//        ResponseDTO response = adapterConnectionServiceImpl.filterConnection(filterDTO, pageNo, pageSize, connectionName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    public void testFilterAdapterWithValidInputs() {
//        FilterDTO filterDTO = new FilterDTO();
//        filterDTO.setDomain(Collections.singletonList("507f191e810c19729de860ea"));
//        filterDTO.setCategory(Collections.singletonList("507f191e810c19729de860eb"));
//        filterDTO.setProtocol(Collections.singletonList("507f191e810c19729de860ec"));
//        filterDTO.setProcessingType(Collections.singletonList("507f191e810c19729de860ed"));
//        filterDTO.setSubDomain(Collections.singletonList("507f191e810c19729de860ee"));
//        filterDTO.setStatus(Collections.singletonList(true));
//        filterDTO.setType("TypeA");
//        String adapterName = "Adapter1";
//        int pageNo = 0;
//        int pageSize = 10;
//        TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
//        tenantAdapterEntity.setId("507f191e810c19729de860ea");
//        tenantAdapterEntity.setAdapterName("Adapter1");
//        CategoryEntity categoryEntity = new CategoryEntity();
//        categoryEntity.setCategoryName("Category1");
//        tenantAdapterEntity.setCategory(categoryEntity);
//        DomainEntity domainEntity = new DomainEntity();
//        domainEntity.setName("Domain1");
//        tenantAdapterEntity.setDomain(domainEntity);
//        SubDomainEntity subDomainEntity = new SubDomainEntity();
//        subDomainEntity.setSubDomainName("SubDomain1");
//        tenantAdapterEntity.setSubDomains(Collections.singletonList(subDomainEntity));
//        ProcessingTypeEntity processingTypeEntity = new ProcessingTypeEntity();
//        processingTypeEntity.setProcessingName("ProcessingType1");
//        tenantAdapterEntity.setProcessingTypes(Collections.singletonList(processingTypeEntity));
//        ProtocolEntity protocolEntity = new ProtocolEntity();
//        protocolEntity.setProtocolName("Protocol1");
//        tenantAdapterEntity.setProtocols(Collections.singletonList(protocolEntity));
//        TagEntity tagEntity = new TagEntity();
//        tagEntity.setTagName("Tag1");
//        tenantAdapterEntity.setTags(Collections.singletonList(tagEntity));
//        tenantAdapterEntity.setStatus(true);
//        tenantAdapterEntity.setType("TypeA");
//        List<TenantAdapterEntity> mockTenantAdapterList = new ArrayList<>();
//        mockTenantAdapterList.add(tenantAdapterEntity);
//        AggregationResults<TenantAdapterEntity> aggregationResults = new AggregationResults<>(mockTenantAdapterList, new Document());
//        Document countResult = new Document();
//        countResult.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAggregationResults = new AggregationResults<>(Collections.singletonList(countResult), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(aggregationResults);
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAggregationResults);
//        ResponseDTO response = adapterService.filterAdapter(filterDTO, pageNo, pageSize, adapterName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<AdapterDTOs> adapterList = (List<AdapterDTOs>) data.get(Constants.FILTER_DATA);
//        assertNotNull(adapterList);
//        assertEquals(1, adapterList.size());
//        AdapterDTOs adapterDTO = adapterList.get(0);
//        assertEquals("Adapter1", adapterDTO.getAdapterName());
//        assertEquals("Domain1", adapterDTO.getDomain());
//        assertEquals("Category1", adapterDTO.getCategory());
//        assertEquals(Collections.singletonList("SubDomain1"), adapterDTO.getSubDomains());
//        assertEquals(Collections.singletonList("ProcessingType1"), adapterDTO.getProcessingType());
//        assertEquals(Collections.singletonList("Protocol1"), adapterDTO.getProtocols());
//        assertEquals(Collections.singletonList("Tag1"), adapterDTO.getTags());
//        assertTrue(adapterDTO.isStatus());
//        assertEquals("TypeA", adapterDTO.getType());
//    }
//
//    @Test
//    public void testFilterAdapterMatchesRegexPattern() {
//        FilterDTO filterDTO = new FilterDTO();
//        filterDTO.setDomain(Collections.singletonList("507f191e810c19729de860ea"));
//        filterDTO.setCategory(Collections.singletonList("507f191e810c19729de860eb"));
//        filterDTO.setProtocol(Collections.singletonList("507f191e810c19729de860ec"));
//        filterDTO.setProcessingType(Collections.singletonList("507f191e810c19729de860ed"));
//        filterDTO.setSubDomain(Collections.singletonList("507f191e810c19729de860ee"));
//        filterDTO.setStatus(Collections.singletonList(true));
//        filterDTO.setType("TypeA");
//        String adapterName = "***";
//        int pageNo = 0;
//        int pageSize = 10;
//        TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
//        tenantAdapterEntity.setId("507f191e810c19729de860ea");
//        tenantAdapterEntity.setAdapterName("Adapter1");
//        CategoryEntity categoryEntity = new CategoryEntity();
//        categoryEntity.setCategoryName("Category1");
//        tenantAdapterEntity.setCategory(categoryEntity);
//        DomainEntity domainEntity = new DomainEntity();
//        domainEntity.setName("Domain1");
//        tenantAdapterEntity.setDomain(domainEntity);
//        SubDomainEntity subDomainEntity = new SubDomainEntity();
//        subDomainEntity.setSubDomainName("SubDomain1");
//        tenantAdapterEntity.setSubDomains(Collections.singletonList(subDomainEntity));
//        ProcessingTypeEntity processingTypeEntity = new ProcessingTypeEntity();
//        processingTypeEntity.setProcessingName("ProcessingType1");
//        tenantAdapterEntity.setProcessingTypes(Collections.singletonList(processingTypeEntity));
//        ProtocolEntity protocolEntity = new ProtocolEntity();
//        protocolEntity.setProtocolName("Protocol1");
//        tenantAdapterEntity.setProtocols(Collections.singletonList(protocolEntity));
//        TagEntity tagEntity = new TagEntity();
//        tagEntity.setTagName("Tag1");
//        tenantAdapterEntity.setTags(Collections.singletonList(tagEntity));
//        tenantAdapterEntity.setStatus(true);
//        tenantAdapterEntity.setType("TypeA");
//        List<TenantAdapterEntity> mockTenantAdapterList = new ArrayList<>();
//        mockTenantAdapterList.add(tenantAdapterEntity);
//        AggregationResults<TenantAdapterEntity> aggregationResults = new AggregationResults<>(mockTenantAdapterList, new Document());
//        Document countResult = new Document();
//        countResult.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAggregationResults = new AggregationResults<>(Collections.singletonList(countResult), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(aggregationResults);
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAggregationResults);
//        ResponseDTO response = adapterService.filterAdapter(filterDTO, pageNo, pageSize, adapterName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    public void testFilterAdapterWithEmptyResults() {
//        FilterDTO filterDTO = new FilterDTO();
//        String adapterName = "Adapter1";
//        int pageNo = 0;
//        int pageSize = 10;
//        AggregationResults<TenantAdapterEntity> emptyAggregationResults =
//                new AggregationResults<>(Collections.emptyList(), new Document());
//        Document countResult = new Document();
//        countResult.put(Constants.TOTAL, 0);
//        AggregationResults<Document> countAggregationResults =
//                new AggregationResults<>(Collections.singletonList(countResult), new Document());
//
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(emptyAggregationResults);
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAggregationResults);
//        ResponseDTO response = adapterService.filterAdapter(filterDTO, pageNo, pageSize, adapterName);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        LinkedHashMap<String, Object> data = (LinkedHashMap<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        List<AdapterDTOs> adapterList = (List<AdapterDTOs>) data.get(Constants.FILTER_DATA);
//        assertNotNull(adapterList);
//        assertTrue(adapterList.isEmpty());
//    }
//
//    @Test
//    public void testGetConnectorWithNonMapFormField() {
//        List<String> protocolIds = Collections.singletonList("someProtocolId");
//        ConnectorEntity connector = new ConnectorEntity();
//        connector.setFormFields(Collections.singletonList("NonMapFormField"));
//        List<ConnectorEntity> mockConnectorList = Collections.singletonList(connector);
//        when(connectorRepository.findAllByProtocolId(protocolIds)).thenReturn(mockConnectorList);
//        ResponseDTO response = connectorService.getConnector(protocolIds);
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//        assertEquals(1, ((List<?>) response.getData()).size());
//        ConnectorEntity returnedConnector = (ConnectorEntity) ((List<?>) response.getData()).get(0);
//        assertEquals(1, returnedConnector.getFormFields().size());
//        assertEquals("NonMapFormField", returnedConnector.getFormFields().get(0));
//    }
//
//    @Test
//    public void testOnBoardTenantWithProductNotFound() {
//        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
//        String tenantId = "12345";
//        String productId = "999";
//        when(mockRequest.getAttribute("tenantId")).thenReturn(tenantId);
//        when(mockRequest.getHeader("product_id")).thenReturn(productId);
//        HashMap<String, Object> mockProductListResponse = new HashMap<>();
//        List<HashMap<String, Object>> productList = new ArrayList<>();
//        HashMap<String, Object> productDetails = new HashMap<>();
//        productDetails.put(Constants.PRODUCT_ID_KEY, 100);
//        productDetails.put(Constants.PRODUCT_NAME_KEY, "ProductA");
//        productList.add(productDetails);
//        mockProductListResponse.put(Constants.DATA_KEY, productList);
//        when(tenantBackendClient.getProductList(anyString(), anyLong())).thenReturn(mockProductListResponse);
//        when(onBoardingTenantRepository.findByProductId(anyInt())).thenReturn(Optional.empty());
//        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
//            managementServiceImpl.onBoardTenant(mockRequest, 999);
//        });
//        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
//        assertEquals("tenant.does.not.exist", exception.getErrorMsg());
//        assertEquals(Constants.TENANT_NAME_IS_NULL, ((IllegalArgumentException) exception.getCause()).getMessage());
//    }
//
//    @Test
//    void testSaveFileToDisk() throws IOException {
//        adapterStreamService.sourceURL = "testDirectory";
//        when(file.getOriginalFilename()).thenReturn("testFile.txt");
//        String filePath = "testDirectory/testFile.txt";
//        File destFile = new File(filePath);
//        doNothing().when(file).transferTo(any(File.class));
////		String result = connectorService.saveFileToDisk(file, "testAdapter");
////		assertNotNull(result);
////		verify(file, times(1)).getOriginalFilename();
////		verify(file, times(1)).transferTo(any(File.class));
////		File directory = new File("testDirectory/testAdapter");
////		assertTrue(directory.exists());
//    }
//
//    @Test
//    void testSaveFileToDisk_CreateDirectoryFails() throws IOException {
//        adapterStreamService.sourceURL = "testDirectory";
//        when(file.getOriginalFilename()).thenReturn("testFile.txt");
//        doThrow(new IOException("File transfer failed")).when(file).transferTo(any(File.class));
//        assertThrows(RuntimeException.class, () -> {
//            connectorService.saveFileToDisk(file, "testAdapter");
//        });
//    }
//
//    @Test
//    void testSaveFileToDisk_FileTransferFails() throws IOException {
//        adapterStreamService.sourceURL = "testDirectory";
//        when(file.getOriginalFilename()).thenReturn("testFile.txt");
//        doThrow(new IOException("Folder is not found")).when(file).transferTo(any(File.class));
//        assertThrows(RuntimeException.class, () -> {
//            connectorService.saveFileToDisk(file, "testAdapter");
//        });
//    }
//
////	@Test
////	void testSaveSourceConnector_Success() throws IOException {
////		String mockSourceURL = "/mock/upload/directory";
////		String sourceDetails = "{\n" +
////				"  \"formFields\": [\n" +
////				"    {\"connection_label\": \"TestConnection\", \"" + Constants.TRUSTORE + "\": \"\", \"" + Constants.KEYSTORE + "\": \"\"}\n" +
////				"  ],\n" +
////				"  \"domainId\": \"domain123\",\n" +
////				"  \"subDomainId\": \"subdomain456\",\n" +
////				"  \"protocolId\": \"protocol789\",\n" +
////				"  \"adapterId\": \"adapter001\"\n" +
////				"}";
////		String protocolName = "Kafka Streams";
////		TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
////		adapterEntity.setAdapterName("TestAdapter");
////		when(adapterRepository.findById("adapter001")).thenReturn(Optional.of(adapterEntity));
////		ProtocolCounter protocolCounter = new ProtocolCounter();
////		protocolCounter.setProtocol("KAFKA");
////		protocolCounter.setCounter(10);
////		when(protocolCounterRepository.findById("KAFKA")).thenReturn(Optional.of(protocolCounter));
////		when(keyStore.isEmpty()).thenReturn(false);
////		when(keyStore.getOriginalFilename()).thenReturn("keystore.jks");
////		doNothing().when(keyStore).transferTo(any(File.class));
////		when(trustStore.isEmpty()).thenReturn(false);
////		when(trustStore.getOriginalFilename()).thenReturn("truststore.jks");
////		doNothing().when(trustStore).transferTo(any(File.class));
////		when(tlsCertFile.isEmpty()).thenReturn(true);
////		when(certificateFile.isEmpty()).thenReturn(true);
////		String adapterName = adapterEntity.getAdapterName();
////		AdpterServiceImpl adapterServiceSpy = spy(adapterService);
////		doReturn("/mock/upload/directory/mockFilePath").when(adapterServiceSpy).saveFileToDisk(any(MultipartFile.class), eq(adapterName));
////		ResponseDTO response = adapterServiceSpy.saveSourceConnector(keyStore, trustStore, tlsCertFile, certificateFile, sourceDetails, protocolName, null, null);
////		assertNotNull(response);
////		assertTrue(response.isSuccess());
////		assertNotNull(response.getData());
////		Map<String, Object> responseData = (Map<String, Object>) response.getData();
////		assertEquals("Connection Created Successfully", responseData.get(Constants.MESSAGE));
////	}
//
////	@Test
////	void testSaveSourceConnector_WithTlsAndCertificateFiles() throws IOException {
////		String mockSourceURL = "/mock/upload/directory";
////		String sourceDetails = "{\n" +
////				"  \"formFields\": [\n" +
////				"    {\"connection_label\": \"TestConnection\", \"" + Constants.TRUSTORE + "\": \"\", \"" + Constants.KEYSTORE + "\": \"\", \"" + Constants.TLS_CERT_FILE + "\": \"\", \"" + Constants.CERTIFCATE_FILE + "\": \"\"}\n" +
////				"  ],\n" +
////				"  \"domainId\": \"domain123\",\n" +
////				"  \"subDomainId\": \"subdomain456\",\n" +
////				"  \"protocolId\": \"protocol789\",\n" +
////				"  \"adapterId\": \"adapter001\"\n" +
////				"}";
////
////		String protocolName = "Kafka Streams";
////		TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
////		adapterEntity.setAdapterName("TestAdapter");
////		when(adapterRepository.findById("adapter001")).thenReturn(Optional.of(adapterEntity));
////
////		ProtocolCounter protocolCounter = new ProtocolCounter();
////		protocolCounter.setProtocol("KAFKA");
////		protocolCounter.setCounter(10);
////		when(protocolCounterRepository.findById("KAFKA")).thenReturn(Optional.of(protocolCounter));
////
////		when(keyStore.isEmpty()).thenReturn(false);
////		when(keyStore.getOriginalFilename()).thenReturn("keystore.jks");
////		doNothing().when(keyStore).transferTo(any(File.class));
////
////		when(trustStore.isEmpty()).thenReturn(false);
////		when(trustStore.getOriginalFilename()).thenReturn("truststore.jks");
////		doNothing().when(trustStore).transferTo(any(File.class));
////
////		when(tlsCertFile.isEmpty()).thenReturn(false);
////		when(tlsCertFile.getOriginalFilename()).thenReturn("tlsCert.pem");
////		doNothing().when(tlsCertFile).transferTo(any(File.class));
////
////		when(certificateFile.isEmpty()).thenReturn(false);
////		when(certificateFile.getOriginalFilename()).thenReturn("certificate.crt");
////		doNothing().when(certificateFile).transferTo(any(File.class));
////
////		String adapterName = adapterEntity.getAdapterName();
////		AdpterServiceImpl adapterServiceSpy = spy(adapterService);
////
////		doReturn(mockSourceURL + "/keystore.jks").when(adapterServiceSpy).saveFileToDisk(keyStore, adapterName);
////		doReturn(mockSourceURL + "/truststore.jks").when(adapterServiceSpy).saveFileToDisk(trustStore, adapterName);
////		doReturn(mockSourceURL + "/tlsCert.pem").when(adapterServiceSpy).saveFileToDisk(tlsCertFile, adapterName);
////		doReturn(mockSourceURL + "/certificate.crt").when(adapterServiceSpy).saveFileToDisk(certificateFile, adapterName);
////
////		ResponseDTO response = adapterServiceSpy.saveSourceConnector(
////				keyStore, trustStore, tlsCertFile, certificateFile, sourceDetails, protocolName, null, null
////		);
////
////		assertNotNull(response);
////		assertTrue(response.isSuccess());
////		assertNotNull(response.getData());
////
////		Map<String, Object> responseData = (Map<String, Object>) response.getData();
////		assertEquals("Connection Created Successfully", responseData.get(Constants.MESSAGE));
////
////	}
//
//
////	@Test
////	void testSaveSourceConnectorProtocolNameException() throws IOException {
////		String mockSourceURL = "/mock/upload/directory";
////		String sourceDetails = "{\n" +
////				"  \"formFields\": [\n" +
////				"    {\"connection_label\": \"TestConnection\", \"" + Constants.TRUSTORE + "\": \"\", \"" + Constants.KEYSTORE + "\": \"\"}\n" +
////				"  ],\n" +
////				"  \"domainId\": \"domain123\",\n" +
////				"  \"subDomainId\": \"subdomain456\",\n" +
////				"  \"protocolId\": \"protocol789\",\n" +
////				"  \"adapterId\": \"adapter001\"\n" +
////				"}";
////		TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
////		adapterEntity.setAdapterName("TestAdapter");
////		when(adapterRepository.findById("adapter001")).thenReturn(Optional.of(adapterEntity));
////		ProtocolCounter protocolCounter = new ProtocolCounter();
////		protocolCounter.setProtocol("KAFKA");
////		protocolCounter.setCounter(10);
////		when(protocolCounterRepository.findById("KAFKA")).thenReturn(Optional.of(protocolCounter));
////		when(keyStore.isEmpty()).thenReturn(false);
////		when(keyStore.getOriginalFilename()).thenReturn("keystore.jks");
////		doNothing().when(keyStore).transferTo(any(File.class));
////		when(trustStore.isEmpty()).thenReturn(false);
////		when(trustStore.getOriginalFilename()).thenReturn("truststore.jks");
////		doNothing().when(trustStore).transferTo(any(File.class));
////		when(tlsCertFile.isEmpty()).thenReturn(true);
////		when(certificateFile.isEmpty()).thenReturn(true);
////		String adapterName = adapterEntity.getAdapterName();
////		AdpterServiceImpl adapterServiceSpy = spy(adapterService);
////		doReturn("/mock/upload/directory/mockFilePath").when(adapterServiceSpy).saveFileToDisk(any(MultipartFile.class), eq(adapterName));
////		Exception exception = assertThrows(IllegalArgumentException.class, () -> {
////			adapterServiceSpy.saveSourceConnector(keyStore, trustStore, tlsCertFile, certificateFile, sourceDetails, "jhhhhh", null, null);
////		});
////	}
//
//    @Test
//    void testSaveSourceConnector_InvalidProtocol() {
//        // Given
//        String sourceDetails = "{\n" +
//                "  \"formFields\": [\n" +
//                "    {\"connection_label\": \"TestConnection\", \"" + Constants.TRUSTORE + "\": \"\", \"" + Constants.KEYSTORE + "\": \"\"}\n" +
//                "  ],\n" +
//                "  \"domainId\": \"domain123\",\n" +
//                "  \"subDomainId\": \"subdomain456\",\n" +
//                "  \"protocolId\": \"protocol789\",\n" +
//                "  \"adapterId\": \"adapter001\"\n" +
//                "}";
//        String invalidProtocolName = "InvalidProtocol";
//
//        // Mock the behavior to throw NoSuchElementException when invalid protocol is provided
//        when(protocolRepository.findByProcessingTypeId(invalidProtocolName))
//                .thenReturn(Collections.emptyList());
//
//        // When/Then
//        assertThrows(CatsCustomException.class, () -> {
//            connectorService.saveSourceConnector(null, null, null, null, sourceDetails, invalidProtocolName, null, null);
//        });
//
//        // Verify the protocol repository was called with the invalid protocol name
////	    verify(protocolRepository).findByProcessingTypeId(invalidProtocolName);
//    }
//
//    @Test
//    void testSaveSourceConnector_MissingAdapter() {
//        String sourceDetails = "{\n" +
//                "  \"formFields\": [\n" +
//                "    {\"connection_label\": \"TestConnection\", \"" + Constants.TRUSTORE + "\": \"\", \"" + Constants.KEYSTORE + "\": \"\"}\n" +
//                "  ],\n" +
//                "  \"domainId\": \"domain123\",\n" +
//                "  \"subDomainId\": \"subdomain456\",\n" +
//                "  \"protocolId\": \"protocol789\",\n" +
//                "  \"adapterId\": \"adapter001\"\n" +
//                "}";
//        String protocolName = "Kafka";
//        when(adapterRepository.findById("missingAdapter")).thenReturn(Optional.empty());
//        assertThrows(CatsCustomException.class, () -> {
//            connectorService.saveSourceConnector(null, null, null, null, sourceDetails, protocolName, null, null);
//        });
//    }
//
//
//    @Test
//    void  testGetAllRuleSeverity() {
//        List<RuleSeverityMaster> ruleSeverityMasters=new ArrayList<>();
//        when(ruleSeverityMasterRepository.findAll()).thenReturn(ruleSeverityMasters);
//        List<RuleSeverityMaster> allRuleSeverity = managementServiceImpl.getAllRuleSeverity();
//        assertNotNull(allRuleSeverity);
//    }
//
//    @Test
//    void testGetAllAlarmType() {
//        List<AlarmTypeMaster> alarmTypeMasters=new ArrayList<>();
//        when( alarmTypeMasterRepository.findAll()).thenReturn(alarmTypeMasters);
//
//        List<AlarmTypeMaster> allAlarmType = managementServiceImpl.getAllAlarmType();
//        assertNotNull(allAlarmType);
//    }
//
//    @Test
//    void getParserNodeDetails_ShouldThrowException_WhenBothIdsAreNull() {
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> managementServiceImpl.getParserNodeDetails(null, null));
//
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//    }
//
//    @Test
//    void getParserNodeDetails_ShouldThrowException_WhenBothIdsAreEmpty() {
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> managementServiceImpl.getParserNodeDetails("", ""));
//
//        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//    }
//
//    // @Test
////   void getParserNodeDetails_ShouldReturnPipelineData_WhenOnlyPipelineIdProvided() {
////       nodeConfig.setSourceConnectionEntity(mock(SourceConnectionEntity.class));
////
////       BucketsEntity buckets = new BucketsEntity();
////       nodeConfig.setBucketsEntity(buckets);
////
////       NormalizationEntity normalization = new NormalizationEntity();
////       normalization.setHeaderMappings(new ArrayList<>());
////       nodeConfig.setNormalizationEntity(normalization);
////
////       ClassificationEntity classification = new ClassificationEntity();
////       classification.setDetails(new ArrayList<>());
////       nodeConfig.setClassificationEntity(classification);
////
////       WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
////       nodeConfig.setWarehouseIndexSetEntity(warehouseIndexSet);
////
////       when(nodeConfigurationRepository.findByPipelineId("pipeline1"))
////           .thenReturn(List.of(nodeConfig));
////       when(pipelineRepository.findByNodeIdInNodes("node1"))
////           .thenReturn(Optional.of(pipelineEntity));
////
////       ResponseDTO response = adapterService.getParserNodeDetails(null, "pipeline1");
////
////       assertTrue(response.isSuccess());
////       Map<String, Object> result = (Map<String, Object>) response.getData();
////       assertNotNull(result.get("source"));
////       assertNotNull(result.get("buckets"));
////       assertNotNull(result.get("normalization"));
////   }
//
//    @Test
//    void getParserNodeDetails_ShouldThrowException_WhenPipelineNotFound() {
//        when(nodeConfigurationRepository.findByPipelineId("pipeline1"))
//                .thenReturn(Collections.emptyList());
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> managementServiceImpl.getParserNodeDetails(null, "pipeline1"));
//
//        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//    }
//
////   @Test
////   void getParserNodeDetails_ShouldReturnNodeData_WhenBothIdsProvided() {
////       nodeConfig.setSourceConnectionEntity(mock(SourceConnectionEntity.class));
////
////       BucketsEntity buckets = new BucketsEntity();
////       nodeConfig.setBucketsEntity(buckets);
////
////       NormalizationEntity normalization = new NormalizationEntity();
////       normalization.setHeaderMappings(new ArrayList<>());
////       nodeConfig.setNormalizationEntity(normalization);
////
////       ClassificationEntity classification = new ClassificationEntity();
////       classification.setDetails(new ArrayList<>());
////       nodeConfig.setClassificationEntity(classification);
////
////       WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
////       nodeConfig.setWarehouseIndexSetEntity(warehouseIndexSet);
////
////       when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
////           .thenReturn(Optional.of(nodeConfig));
////       when(pipelineRepository.findByNodeIdInNodes("node1"))
////           .thenReturn(Optional.of(pipelineEntity));
////
////       ResponseDTO response = adapterService.getParserNodeDetails("node1", "pipeline1");
////
////       assertTrue(response.isSuccess());
////       Map<String, Object> result = (Map<String, Object>) response.getData();
////       assertNotNull(result.get("source"));
////       assertNotNull(result.get("buckets"));
////       assertNotNull(result.get("normalization"));
////       assertNotNull(result.get("classification"));
////       assertNotNull(result.get("warehouseIndexSet"));
////   }
//
//    @Test
//    void getParserNodeDetails_ShouldThrowException_WhenNodeNotFoundInPipeline() {
//        nodeConfig.setSourceConnectionEntity(mock(SourceConnectionEntity.class));
//
//        when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
//                .thenReturn(Optional.of(nodeConfig));
//        when(pipelineRepository.findByNodeIdInNodes(anyString()))
//                .thenReturn(Optional.empty());
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> managementServiceImpl.getParserNodeDetails("node1", "pipeline1"));
//
//        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//    }
//
//    @Test
//    void getParserNodeDetails_ShouldThrowException_WhenNodeConfigNotFound() {
//        when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
//                .thenReturn(Optional.empty());
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> managementServiceImpl.getParserNodeDetails("node1", "pipeline1"));
//
//        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
//        assertEquals("data.does.not.exist", exception.getErrorMsg());
//    }
//
////   @Test
////   void getParserNodeDetails_ShouldHandlePartialData_WhenSomeFieldsAreNull() {
////
////       nodeConfig.setSourceConnectionEntity(mock(SourceConnectionEntity.class));
////       nodeConfig.setBucketsEntity(new BucketsEntity());
////
////       when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "pipeline1"))
////           .thenReturn(Optional.of(nodeConfig));
////       when(pipelineRepository.findByNodeIdInNodes("node1"))
////           .thenReturn(Optional.of(pipelineEntity));
////
////       ResponseDTO response = adapterService.getParserNodeDetails("node1", "pipeline1");
////
////       assertTrue(response.isSuccess());
////       Map<String, Object> result = (Map<String, Object>) response.getData();
////       assertNotNull(result.get("source"));
////       assertNotNull(result.get("buckets"));
////       assertNull(result.get("normalization"));
////       assertNull(result.get("classification"));
////       assertNull(result.get("warehouseIndexSet"));
////   }
//
////   @Test
////   void testSaveParserRule_AllScenarios() {
////
////	   ParsingDTO validParsingDTO = new ParsingDTO();
////       validParsingDTO.setNodeId("node1");
////       validParsingDTO.setPipelineId("pipeline1");
////       validParsingDTO.setPreviousNodeId("prevNode1");
////       validParsingDTO.setParsingBuckets(Arrays.asList(mock(ParsingDTO.ParsingBucket.class)));
////
////       BucketsEntity existingBuckets = new BucketsEntity();
////       existingBuckets.setNodeId("node1");
////
////       NodeConfigurationDataEntity existingConfig = new NodeConfigurationDataEntity();
////       existingConfig.setNodeId("node1");
////       existingConfig.setBucketsEntity(existingBuckets);
////       existingConfig.setSampleIndexName("sampleIndex");
////
////	   org.junit.jupiter.api.Assertions.assertThrows(CatsCustomException.class, () -> adapterService.saveParserRule(null),
////           "Should throw CatsCustomException when ParsingDTO is null");
////
////       ParsingDTO noNodeIdDTO = new ParsingDTO();
////       org.junit.jupiter.api.Assertions.assertThrows(CatsCustomException.class, () -> adapterService.saveParserRule(noNodeIdDTO),
////           "Should throw CatsCustomException when nodeId is null");
////
////       ParsingDTO emptyBucketsDTO = new ParsingDTO();
////       emptyBucketsDTO.setNodeId("node1");
////       org.junit.jupiter.api.Assertions.assertThrows(CatsCustomException.class, () -> adapterService.saveParserRule(emptyBucketsDTO),
////           "Should throw CatsCustomException when parsingBuckets is empty");
////
////       when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.empty());
////       when(bucketsRepository.save(any(BucketsEntity.class))).thenReturn(existingBuckets);
////       when(nodeConfigurationRepository.save(any(NodeConfigurationDataEntity.class))).thenReturn(existingConfig);
////
////       ResponseDTO newConfigResponse = adapterService.saveParserRule(validParsingDTO);
////       assertTrue(newConfigResponse.isSuccess(), "New config should be saved successfully");
////       assertNotNull(newConfigResponse.getData(), "Response should contain saved data");
////
////       when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(existingConfig));
////       when(bucketsRepository.save(any(BucketsEntity.class))).thenReturn(existingBuckets);
////       when(nodeConfigurationRepository.save(any(NodeConfigurationDataEntity.class))).thenReturn(existingConfig);
////
////       ResponseDTO updateResponse = adapterService.saveParserRule(validParsingDTO);
////       assertTrue(updateResponse.isSuccess(), "Existing config should be updated successfully");
////
////       NodeConfigurationDataEntity noBucketsConfig = new NodeConfigurationDataEntity();
////       noBucketsConfig.setNodeId("node1");
////       when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(noBucketsConfig));
////       org.junit.jupiter.api.Assertions.assertThrows(CatsCustomException.class, () -> adapterService.saveParserRule(validParsingDTO),
////           "Should throw CatsCustomException when existing config has no buckets");
////
////       when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(existingConfig));
////       when(bucketsRepository.save(any(BucketsEntity.class))).thenThrow(new RuntimeException("DB error"));
////       org.junit.jupiter.api.Assertions.assertThrows(CatsCustomException.class, () -> adapterService.saveParserRule(validParsingDTO),
////           "Should throw CatsCustomException when repository save fails");
////   }
//
//    @Test
//    void testGetAdapterOEMs() {
//        AdapterOemMaster oem1 = new AdapterOemMaster();
//        AdapterOemMaster oem2 = new AdapterOemMaster();
//        oem1.setId("id_1");
//        oem1.setName("oem_1");
//        oem2.setId("id_2");
//        oem2.setName("oem_2");
//        List<AdapterOemMaster> mockOemList = Arrays.asList(oem1, oem2);
//
//        MasterDataDTO dto1 = new MasterDataDTO();
//        MasterDataDTO dto2 = new MasterDataDTO();
//        dto1.setId("id_1");
//        dto1.setName("oem_1");
//        dto2.setId("id_2");
//        dto2.setName("oem_2");
//        when(adapterOemMasterRepository.findAll()).thenReturn(mockOemList);
//        when(mapper.map(oem1, MasterDataDTO.class)).thenReturn(dto1);
//        when(mapper.map(oem2, MasterDataDTO.class)).thenReturn(dto2);
//
//        ResponseDTO result = adapterService.getAdapterOEMs();
//
//        assertTrue(result.isSuccess());
//        assertNull(result.getErrorInfo());
//
//        @SuppressWarnings("unchecked")
//        List<MasterDataDTO> responseData = (List<MasterDataDTO>) result.getData();
//        assertNotNull(responseData);
//        assertEquals(2, responseData.size());
//
//    }
//    @Test
//    void testGetChunkTypes() {
//        MasterDataDTO masterDataDTO = new MasterDataDTO();
//        masterDataDTO.setId("id");
//        masterDataDTO.setName("name");
//        ChunkTypeMaster chunkTypeMaster = new ChunkTypeMaster();
//        chunkTypeMaster.setId("id");
//        chunkTypeMaster.setName("name");
//
//        when(chunkTypeMasterRepository.findAll()).thenReturn(Arrays.asList(chunkTypeMaster));
//
//        ResponseDTO response = managementServiceImpl.getChunkTypes();
//        assertNotNull(response);
//        assertEquals(((List<ChunkTypeMaster>)response.getData()).size(), 1);
//    }
//
//
//
////   =============================================================================================================
//
//    @Test
//    void getParserNodeDetails_shouldThrowExceptionWhenBothNodeIdAndPipelineIdAreEmpty() {
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> managementServiceImpl.getParserNodeDetails(null, null));
//        ;
//        assertEquals("400 BAD_REQUEST", exception.getErrorCode());
//    }
//
//    @Test
//    void getParserNodeDetails_shouldReturnNodeDetailsForPipelineId() {
//        String pipelineId = "pipeline123";
//        String nodeId = null;
//
//        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
//        nodeConfig.setNodeId("node123");
//        nodeConfig.setPipelineId(pipelineId);
//
//
//        when(nodeConfigurationRepository.findByPipelineId(pipelineId))
//                .thenReturn(List.of(nodeConfig));
//
//        ResponseDTO response = managementServiceImpl.getParserNodeDetails(nodeId, pipelineId);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//
//    }
//
//    @Test
//    void getParserNodeDetails_shouldReturnNodeDetailsForNodeIdAndPipelineId() {
//        String pipelineId = "pipeline123";
//        String nodeId = "node123";
//
//        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
//        nodeConfig.setNodeId(nodeId);
//        nodeConfig.setPipelineId(pipelineId);
//
//        when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
//                .thenReturn(Optional.of(nodeConfig));
//
//        ResponseDTO response = managementServiceImpl.getParserNodeDetails(nodeId, pipelineId);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//    }
//
//
//
////   ===============================================================
//
//    @Test
//    void disableAdapterConnections_shouldReturnEmptySetWhenNoConnectorsFound() {
//        String adapterId = "adapter123";
//        when(sourceConnectorRepo.findByAdapterId(adapterId)).thenReturn(Collections.emptyList());
//
//        Set<String> result = adapterService.disableAdapterConnections(adapterId);
//
//        assertTrue(result.isEmpty());
//    }
//
//
//    @Test
//    void disableAdapterConnections_shouldDisableConnectionsAndReturnLiveConnectionIds() {
//
//        String adapterId = "adapter123";
//
//        SourceConnector connector1 = new SourceConnector();
//        connector1.setConnectionID("conn1");
//        connector1.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        connector1.setAdapterId(adapterId);
//
//        SourceConnector connector2 = new SourceConnector();
//        connector2.setConnectionID("conn2");
//        connector2.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
//        connector2.setAdapterId(adapterId);
//
//        MappingOfIndexEntity mapping = new MappingOfIndexEntity();
//        MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingTopic = new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
//        mappingTopic.setFriendlyName("stream1");
//        mapping.setMappingIndexWithConnectionInfo(List.of(mappingTopic));
//
//        when(sourceConnectorRepo.findByAdapterId(adapterId)).thenReturn(List.of(connector1, connector2));
//        when(mappingOfIndexRepository.findAllByConnectionIdIn(Set.of("conn1"))).thenReturn(List.of(mapping));
//        doNothing().when(scdfIntegrationService).unDeployStream(anyString());
//
//        Set<String> result = adapterService.disableAdapterConnections(adapterId);
//
//        assertEquals(1, result.size());
//        assertTrue(result.contains("conn1"));
//
////       verify(scdfIntegrationService, times(1)).unDeployStream("stream1");
//    }
//
//
////   ========================================================================================================
//
//
//
//    @Test
//    void getAdapterById_shouldThrowExceptionWhenAdapterNotFound() {
//        String adapterId = "non-existent";
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.empty());
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> adapterService.getAdapterById(adapterId));
//
//        assertEquals("404 NOT_FOUND", exception.getErrorCode());
//    }
//
//
//    @Test
//    void getAdapterById_shouldReturnAdapterDetails() {
//        String adapterId = "adapter123";
//
//        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
//        adapterEntity.setId(adapterId);
//        adapterEntity.setAdapterName("Test Adapter");
//        adapterEntity.setCustom(true);
//        adapterEntity.setStatus(true);
//        adapterEntity.setIcon("test-icon");
//        adapterEntity.setOem("Test OEM");
//        adapterEntity.setType("Test Type");
//        adapterEntity.setProtocolInfo(new HashMap<>());
//
//        DomainEntity domain = new DomainEntity();
//        domain.setId("domain123");
//        domain.setName("Test Domain");
//        adapterEntity.setDomain(domain);
//
//        CategoryEntity category = new CategoryEntity();
//        category.setId("category123");
//        category.setCategoryName("Test Category");
//        adapterEntity.setCategory(category);
//
//        SubDomainEntity subDomain1 = new SubDomainEntity();
//        subDomain1.setId("subdomain1");
//        subDomain1.setDomainId("domain123");
//        subDomain1.setSubDomainName("Subdomain 1");
//        adapterEntity.setSubDomains(List.of(subDomain1));
//
//        TagEntity tag1 = new TagEntity();
//        tag1.setId("tag1");
//        tag1.setTagName("Tag 1");
//        adapterEntity.setTags(List.of(tag1));
//
//        ProcessingTypeEntity processingType1 = new ProcessingTypeEntity();
//        processingType1.setId("proc1");
//        processingType1.setProcessingName("Processing 1");
//        processingType1.setImage("image1");
//        adapterEntity.setProcessingTypes(List.of(processingType1));
//
//        ProtocolEntity protocol1 = new ProtocolEntity();
//        protocol1.setId("proto1");
//        protocol1.setProtocolName("Protocol 1");
//        protocol1.setProcessingTypeId("proc1");
//        adapterEntity.setProtocols(List.of(protocol1));
//
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(adapterEntity));
//
//        ResponseDTO response = adapterService.getAdapterById(adapterId);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//
//        // Verify the response content
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals(adapterId, dto.getId());
//        assertEquals("Test Adapter", dto.getAdapterName());
//        assertEquals("Test Domain", dto.getDomain().getName());
//        assertEquals("Test Category", dto.getCategory().getCategoryName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
////   ============================================================================================================
//
//    @Test
//    void isDisableConnection_shouldDisableConnection() {
//        String connectionId = "conn123";
//        boolean isDisable = true;
//
//        SourceConnector source = new SourceConnector();
//        source.setConnectionID(connectionId);
//        source.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//
//        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);
//        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.empty());
//
//        ResponseDTO response = adapterConnectionServiceImpl.isDisableConnection(connectionId, isDisable);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Connection Disable", ((Map)response.getData()).get("title"));
//        verify(sourceConnectorRepo, times(1)).save(source);
//    }
//
//
//    @Test
//    void isDisableConnection_shouldEnableConnection() {
//
//        String connectionId = "conn123";
//        String adapterId = "adapter123";
//        boolean isDisable = false;
//
//        SourceConnector source = new SourceConnector();
//        source.setConnectionID(connectionId);
//        source.setAdapterId(adapterId);
//        source.setConnectionMasterStatus(ConnectionStatusEnum.CONNECTION_DISABLE.getValue());
//
//        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
//        adapterEntity.setId(adapterId);
//        adapterEntity.setAdapterName("Test Adapter");
//
//        ProtocolEntity protocolEntity = new ProtocolEntity();
//        protocolEntity.setProtocolName("KAFKA");
//
//        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(adapterEntity));
//        when(protocolRepository.findById(anyString())).thenReturn(Optional.of(protocolEntity));
//        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(new MappingOfIndexEntity()));
//        when(streamRepository.findAllByConnectionId(connectionId)).thenReturn(Collections.emptyList());
//
//        ResponseDTO response = adapterConnectionServiceImpl.isDisableConnection(connectionId, isDisable);
//        assertTrue(response.isSuccess());
//    }
//
//    @Test
//    void getInputConnectionById_shouldThrowExceptionWhenConnectionNotFound() {
//        String id = "non-existent";
//        when(sourceConnectorRepo.findById(id)).thenReturn(Optional.empty());
//
//        CatsCustomException exception = assertThrows(CatsCustomException.class,
//                () -> adapterConnectionServiceImpl.getInputConnectionById(id));
//
//        assertEquals("404 NOT_FOUND", exception.getErrorCode());
//    }
//
//    @Test
//    void getInputConnectionById_shouldReturnConnectionDetails() {
//        String id = "conn123";
//        SourceConnector connection = new SourceConnector();
//        connection.setId(id);
//
//        when(sourceConnectorRepo.findById(id)).thenReturn(Optional.of(connection));
//
//        ResponseDTO response = adapterConnectionServiceImpl.getInputConnectionById(id);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//
//    }
//
//
//    @Test
//    void discardConnection_shouldDiscardConnectionSuccessfully() {
//        String connectionId = "conn123";
//        SourceConnector connection = new SourceConnector();
//        connection.setConnectionID(connectionId);
//        connection.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//
//        StreamInfoEntity streamInfo = new StreamInfoEntity();
//        streamInfo.setStreamName("test-stream");
//
//        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(connection);
//        when(streamRepository.findByConnectionId(connectionId)).thenReturn(streamInfo);
//        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.empty());
//
//        ResponseDTO response = adapterConnectionServiceImpl.discardConnection(connectionId);
//
//        assertTrue(response.isSuccess());
//        verify(sourceConnectorRepo, times(1)).deleteByConnectionID(connectionId);
//        verify(mappingOfIndexRepository, times(1)).findByConnectionId(connectionId);
////       verify(scdfIntegrationService, times(1)).unDeployStream("test-stream");
//    }
//
//
//    @Test
//    void getAdapterViewById_shouldReturnAdapterViewDetails() {
//
//        String adapterId = "adapter123";
//
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setAdapterName("Test Adapter");
//
//        DomainEntity domain = new DomainEntity();
//        domain.setName("Test Domain");
//        adapter.setDomain(domain);
//
//        CategoryEntity category = new CategoryEntity();
//        category.setCategoryName("Test Category");
//        adapter.setCategory(category);
//
//        SubDomainEntity subDomain1 = new SubDomainEntity();
//        subDomain1.setSubDomainName("Subdomain 1");
//        SubDomainEntity subDomain2 = new SubDomainEntity();
//        subDomain2.setSubDomainName("Subdomain 2");
//        adapter.setSubDomains(Arrays.asList(subDomain1, subDomain2));
//
//        TagEntity tag1 = new TagEntity();
//        tag1.setTagName("Tag 1");
//        TagEntity tag2 = new TagEntity();
//        tag2.setTagName("Tag 2");
//        adapter.setTags(Arrays.asList(tag1, tag2));
//
//        ProcessingTypeEntity processingType1 = new ProcessingTypeEntity();
//        processingType1.setProcessingName("Processing 1");
//        ProcessingTypeEntity processingType2 = new ProcessingTypeEntity();
//        processingType2.setProcessingName("Processing 2");
//        adapter.setProcessingTypes(Arrays.asList(processingType1, processingType2));
//
//        ProtocolEntity protocol1 = new ProtocolEntity();
//        protocol1.setProtocolName("Protocol 1");
//        ProtocolEntity protocol2 = new ProtocolEntity();
//        protocol2.setProtocolName("Protocol 2");
//        adapter.setProtocols(Arrays.asList(protocol1, protocol2));
//
//        adapter.setOem("Test OEM");
//        adapter.setProtocolInfo(new HashMap<>());
//
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(adapter));
//
//        ResponseDTO response = adapterService.getAdapterViewById(adapterId);
//
//        assertTrue(response.isSuccess());
//        assertNotNull(response.getData());
//
//        AdapterViewDTO dto = (AdapterViewDTO) response.getData();
//        assertEquals("Test Adapter", dto.adapterName());
//        assertEquals("Test Category", dto.category());
//        assertEquals("Test Domain", dto.Domain());
//
//    }
//
//
//    @Test
//    void deleteConnectionDetails_shouldDeleteConnectionAndAssociatedData() {
//        String connectionId = "conn123";
//        SourceConnector source = new SourceConnector();
//        source.setConnectionID(connectionId);
//        source.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//
//        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(source);
//        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(new MappingOfIndexEntity()));
//
//        ResponseDTO response = adapterConnectionServiceImpl.deleteConnectionDetails(connectionId);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Connection Deleted", ((Map)response.getData()).get("title"));
//        verify(sourceConnectorRepo, times(1)).save(source);
//
//    }
//
//    @Test
//    void saveSourceConnector_shouldUpdateExistingConnection() throws Exception {
//        String sourceDetails = "{\"formFields\":[{\"title\":\"Updated Connection\"}],\"domainId\":\"domain123\",\"subDomainId\":\"subdomain123\",\"protocolId\":\"protocol123\",\"adapterId\":\"adapter123\"}";
//        String protocolName = "KAFKA";
//        String connectionId = "existing-conn";
//        String id = "existing-id";
//
//        TenantAdapterEntity adapterEntity = new TenantAdapterEntity();
//        adapterEntity.setAdapterName("TestAdapter");
//
//        SourceConnector existing = new SourceConnector();
//        existing.setConnectionID(connectionId);
//        existing.setId(id);
//
//        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(existing);
//        when(adapterRepository.findById(anyString())).thenReturn(Optional.of(adapterEntity));
//
//        ResponseDTO response = connectorService.saveSourceConnector(keyStore, trustStore, tlsCertFile, certificateFile, sourceDetails, protocolName, connectionId, id);
//
//        assertTrue(response.isSuccess());
//        assertEquals("Connection Updated Successfully!", ((Map)response.getData()).get("message"));
//        verify(sourceConnectorRepo, times(1)).save(any(SourceConnector.class));
//    }
//
//
//
////   =============================================================================================================
//
//    private static Stream<Arguments> streamingTestCases() {
//        return Stream.of(
//                // protocolName, chunkType, expectedProcessorType
//                Arguments.of("Kafka Streams", "JSON", ApplicationNameEnum.JSON_PROCESSOR),
//                Arguments.of("Kafka Streams", "SYSLOG", ApplicationNameEnum.SYSLOG_PROCESSOR),
//                Arguments.of("Kafka Streams", "XML", ApplicationNameEnum.XML_TO_JSON_PROCESSOR),
//                Arguments.of("Active MQ", "JSON", ApplicationNameEnum.JSON_PROCESSOR),
//                Arguments.of("HTTP", "SYSLOG", ApplicationNameEnum.SYSLOG_PROCESSOR)
//        );
//    }
//
//    private ConfigData createConfigData(String type) {
//        ConfigData config = new ConfigData();
//        HashMap<String, Object> props = new HashMap<>();
//
//        HashMap<String, String> appProps = new HashMap<>();
//        appProps.put("spring.cloud.stream.bindings.output.destination", "test-destination");
//        appProps.put("spring.cloud.stream.bindings.input.destination", "test-input");
//
//        HashMap<String, String> deployProps = new HashMap<>();
//        deployProps.put("memory", "1024m");
//        deployProps.put("cpu", "2");
//
//        props.put("application", appProps);
//        props.put("deployment", deployProps);
//        config.setProperties(props);
//        config.setType(type);
//
//        return config;
//    }
//
//    @ParameterizedTest
//    @MethodSource("streamingTestCases")
//    void startStreaming_shouldSuccessfullyDeployStreamForVariousProtocols(
//            String protocolName,
//            String chunkType,
//            ApplicationNameEnum expectedProcessorType
//    ) {
//
//        String connectionId = "conn-123";
//        String adapterId = "adapter-123";
//        String protocolId = "proto-123";
//        String streamName = "test-stream";
//
//        SourceConnector sourceConnector = new SourceConnector();
//        sourceConnector.setConnectionID(connectionId);
//        sourceConnector.setAdapterId(adapterId);
//        sourceConnector.setProtocolId(protocolId);
//        sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
//        sourceConnector.setFormFields(Collections.singletonList(Map.of("key", "value")));
//
//        TenantAdapterEntity tenantAdapter = new TenantAdapterEntity();
//        tenantAdapter.setAdapterName("TestAdapter");
//
//        DomainEntity domain = new DomainEntity();
//        domain.setName("TestDomain");
//        tenantAdapter.setDomain(domain);
//
//        SubDomainEntity subDomain = new SubDomainEntity();
//        subDomain.setSubDomainName("TestSubDomain");
//        tenantAdapter.setSubDomains(Collections.singletonList(subDomain));
//        tenantAdapter.setOem("TestOEM");
//
//        ProtocolEntity protocolEntity = new ProtocolEntity();
//        protocolEntity.setProtocolName(protocolName);
//
//        MappingOfIndexEntity mapping = new MappingOfIndexEntity();
//        MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingTopic =
//                new MappingOfIndexEntity.MappingIndexWithConnectionInfo();
//        mappingTopic.setIndexName("test-index");
//        mappingTopic.setFriendlyName(streamName);
//        mappingTopic.setChunkType(chunkType);
//
//        MappingOfIndexEntity.ConnectionInfo topicInfo =
//                new MappingOfIndexEntity.ConnectionInfo();
//        topicInfo.setTopic("test-topic");
//        topicInfo.setCategorization("test-category");
//        mappingTopic.setConnectionInfo(Collections.singletonList(topicInfo));
//        mapping.setMappingIndexWithConnectionInfo(Collections.singletonList(mappingTopic));
//
//        // Mock StreamInfo
//        StreamInfoEntity streamInfo = new StreamInfoEntity();
//        streamInfo.setStreamName(streamName);
//        streamInfo.setApplicationNames(Arrays.asList(
//                "source-app:source",
//                "processor-app:processor",
//                "sink-app:sink"
//        ));
//
//        ConfigData sourceConfig = createConfigData(protocolName);
//        ConfigData processorConfig = createConfigData(expectedProcessorType.getValue());
//        ConfigData sinkConfig = createConfigData(ApplicationNameEnum.SINK_ELASTIC.getValue());
//
//        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);
//        when(adapterRepository.findById(adapterId)).thenReturn(Optional.of(tenantAdapter));
//        when(protocolRepository.findById(protocolId)).thenReturn(Optional.of(protocolEntity));
//        when(mappingOfIndexRepository.findByConnectionId(connectionId)).thenReturn(Optional.of(mapping));
//        when(streamRepository.findAllByConnectionId(connectionId)).thenReturn(Collections.singletonList(streamInfo));
//
//        when(configDataRepository.findByTypeIn(List.of("sfsfsdf"))).thenAnswer(invocation -> {
//            List<String> types = invocation.getArgument(0);
//            List<ConfigData> configs = new ArrayList<>();
//
//            if (types.contains(protocolName)) {
//                configs.add(sourceConfig);
//            }
//            if (types.contains(expectedProcessorType.getValue())) {
//                configs.add(processorConfig);
//            }
//            if (types.contains(ApplicationNameEnum.SINK_ELASTIC.getValue())) {
//                configs.add(sinkConfig);
//            }
//
//            return configs;
//        });
//
//        doNothing().when(scdfIntegrationService).deployStream("Kafka Stream", new HashMap<>());
//
//        HashMap<String, String> response = adapterStreamService.startStreaming(connectionId);
//
////       assertEquals("Deploy Successfully", response.get("message"));
//
////       verify(sourceConnectorRepo).findByConnectionID(connectionId);
////       verify(adapterRepository).findById(adapterId);
////       verify(protocolRepository).findById(protocolId);
////       verify(mappingOfIndexRepository).findByConnectionId(connectionId);
////       verify(streamRepository).findAllByConnectionId(connectionId);
////       verify(sourceConnectorRepo).save(sourceConnector);
////
////       assertEquals(ConnectionStatusEnum.LIVE.getValue(), sourceConnector.getConnectionMasterStatus());
//    }
//
//
//
//    @Test
//    void testGetFinalSCDFProperties() throws Exception {
//        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
//                "getFinalSCDFProperties",
//                HashMap.class, StreamInfoEntity.class, int.class, HashMap.class
//        );
//        method.setAccessible(true);
//
//        HashMap<String, Object> properties = new HashMap<>();
//        HashMap<String, String> appProps = new HashMap<>();
//        appProps.put("testKey", "testValue");
//        HashMap<String, String> deployProps = new HashMap<>();
//        deployProps.put("memory", "1024m");
//        properties.put("application", appProps);
//        properties.put("deployment", deployProps);
//
//        StreamInfoEntity streamInfo = new StreamInfoEntity();
//        streamInfo.setApplicationNames(List.of("app1:type1", "app2:type2"));
//
//        HashMap<String, String> finalProperties = new HashMap<>();
//
//        HashMap<String, String> result = (HashMap<String, String>) method.invoke(
//                adapterStreamService,
//                properties, streamInfo, 0, finalProperties
//        );
//
//        assertEquals("testValue", result.get("app.app1.testKey"));
//        //  assertFalse(result.get("deployer.app1.memory").endsWith("1024m"));
//    }
//
//    @Test
//    void testHandleKafkaProperties() throws Exception {
//        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
//                "handleKafkaProperties",
//                HashMap.class, SourceConnector.class, ConnectionInfoParameters.class
//        );
//        method.setAccessible(true);
//
//        HashMap<String, String> props = new HashMap<>();
//        props.put("external.kafka.bootstrap.servers", "bootstrapKey");
//        props.put("spring.cloud.stream.bindings.internalProducer-out-0.destination", "");
//        props.put("external.kafka.topic.id", "");
//
//        SourceConnector connector = new SourceConnector();
//        connector.setFormFields(List.of(
//                Map.of("bootstrapKey", "kafka:9092"),
//                Map.of("groupKey", "testGroup")
//        ));
//
//        ConnectionInfoParameters connectionInfo = new ConnectionInfoParameters(
//                "alias", "JSON", "domain", List.of(), "oem", "cat1:type1", List.of("topic1"),"connectionName"
//        );
//
//        HashMap<String, String> result = (HashMap<String, String>) method.invoke(
//                adapterStreamService,
//                props, connector, connectionInfo
//        );
//
//        assertEquals("kafka:9092", result.get("external.kafka.bootstrap.servers"));
//        assertTrue(result.get("spring.cloud.stream.bindings.internalProducer-out-0.destination").endsWith("-source"));
//        assertEquals("topic1", result.get("external.kafka.topic.id"));
//
//    }
//
//   // @Test
//    void testGetConnectionDetails() throws Exception {
//        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
//                "getConnectionDetails",
//                ConnectionInfoParameters.class
//        );
//        method.setAccessible(true);
//
//        ConnectionInfoParameters params = new ConnectionInfoParameters(
//                "testAlias", "JSON", "testDomain",
//                List.of("sub1", "sub2"), "testOEM",
//                "cat1:type1", List.of("topic1"),"connectionName"
//        );
//
//        String result = (String) method.invoke(adapterStreamService, params);
//
//        assertNotNull(result);
//        assertTrue(result.length() > 0);
//    }
//
//   // @Test
//    void testHandleActiveMqProperties() throws Exception {
//        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
//                "handleActiveMqProperties",
//                HashMap.class, SourceConnector.class, List.class, String.class
//        );
//        method.setAccessible(true);
//
//        HashMap<String, String> props = new HashMap<>();
//        props.put("spring.activemq.broker-url", "urlKey");
//        props.put("active-mq.topic", "");
//
//        SourceConnector connector = new SourceConnector();
//        connector.setFormFields(List.of(Map.of("urlKey", "tcp://localhost:61616")));
//
//        List<String> topics = List.of("topic1", "topic2");
//
//        HashMap<String, String> result = (HashMap<String, String>) method.invoke(
//                adapterStreamService,
//                props, connector, topics, "index1"
//        );
//
//        assertEquals("tcp://localhost:61616", result.get("spring.activemq.broker-url"));
//        assertEquals("topic1,topic2", result.get("active-mq.topic"));
//    }
//
//    //@Test
//    void testHandleSinkElasticProperties() throws Exception {
//        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
//                "handleSinkElasticProperties",
//                HashMap.class, String.class, SourceConnector.class
//        );
//        method.setAccessible(true);
//
//        HashMap<String, String> props = new HashMap<>();
//        SourceConnector connector = new SourceConnector();
//        connector.setConnectionID("conn123");
//
//        HashMap<String, String> result = (HashMap<String, String>) method.invoke(
//                adapterStreamService,
//                props, List.of("topic1"), "index1", connector
//        );
//
//        assertEquals(null, result.get("elastic.destination.logid"));
//        assertEquals("false", result.get("elastic.destination.ismulti.warehouse"));
//    }
//
//  //  @Test
//    void testHandleProcessorProperties() throws Exception {
//        Method method = AdapterStreamServiceImpl.class.getDeclaredMethod(
//                "handleProcessorProperties",
//                HashMap.class, List.class, String.class, SourceConnector.class
//        );
//        method.setAccessible(true);
//
//        HashMap<String, String> props = new HashMap<>();
//
//        HashMap<String, String> result = (HashMap<String, String>) method.invoke(
//                adapterStreamService,
//                props, List.of("topic1"), "index1", new SourceConnector()
//        );
//
//        assertEquals(null, result.get("spring.cloud.stream.bindings.transformMessage-out-0.destination"));
//    }
//
//
//
//    @Test
//    void testMapToNormalizeHeaderDTO() throws Exception {
//
//        AdapterManagementServiceImpl myMapper = new AdapterManagementServiceImpl();
//        NodeConfigurationDataEntity nodeConfig = createMockNodeConfig();
//
//        Method method = AdapterManagementServiceImpl.class.getDeclaredMethod("mapToNormalizeHeaderDTO", NodeConfigurationDataEntity.class);
//        method.setAccessible(true);
//
//        NormalizeHeaderDTO result = (NormalizeHeaderDTO) method.invoke(myMapper, nodeConfig);
//
//        assertNotNull(result);
//        assertEquals("node-1", result.getNodeId());
//        assertEquals("pipeline-1", result.getPipelineId());
//        assertEquals("prev-node-1", result.getPreviousNodeId());
//        assertEquals(1, result.getNormalizationSetting().size());
//
//        NormalizeHeaderDTO.NormalizationSetting setting = result.getNormalizationSetting().get(0);
//        assertEquals("Header1", setting.getHeaderName());
//        assertEquals("String", setting.getDataType());
//        assertEquals("someValue", setting.getDataValue());
//    }
//
//   // @Test
////    void testMapToDataClassificationDTOList() throws Exception {
////
////        AdpterServiceImpl myMapper = new AdpterServiceImpl();
////        List<ClassificationEntity.ConfigurationDetails> detailsList = createMockClassificationDetails();
////
////        Method method = AdpterServiceImpl.class.getDeclaredMethod("mapToDataClassificationDTOList", List.class);
////        method.setAccessible(true);
////
////        List<DataClassificationDetailsDTO> result = (List<DataClassificationDetailsDTO>) method.invoke(myMapper, detailsList);
////
////        assertNotNull(result);
////        assertEquals(1, result.size());
////
////        DataClassificationDetailsDTO dto = result.get(0);
////        assertEquals("CatSearch1", dto.getCatSearchStr());
////        assertEquals(1, dto.getHeaders().size());
////        assertEquals("header1", dto.getHeaders().get(0).getHeaderName());
////        assertEquals("String", dto.getHeaders().get(0).getHeaderDataType());
////    }
//
//    private NodeConfigurationDataEntity createMockNodeConfig() {
//        NodeConfigurationDataEntity node = new NodeConfigurationDataEntity();
//        node.setNodeId("node-1");
//        node.setPipelineId("pipeline-1");
//        node.setPreviousNodeId("prev-node-1");
//
//        NormalizationEntity.HeaderMappings mapping = new NormalizationEntity.HeaderMappings();
//        mapping.setHeaderName("Header1");
//        mapping.setMappedHeaderName("MappedHeader1");
//        mapping.setDataType("String");
//        mapping.setDataValue("someValue");
//
//        mapping.setThousandSeparator(true);
//        mapping.setLocalValue("en-US");
//        mapping.setNormalizationLogicType("DEFAULT");
//
//        NormalizationEntity.LookupSetting lookup = new NormalizationEntity.LookupSetting();
//        lookup.setDefaultValue("Default");
//        lookup.setLookupValue("Value");
//
//        mapping.setLookupSetting(List.of(lookup));
//
//        NormalizationEntity normalizationEntity = new NormalizationEntity();
//        normalizationEntity.setHeaderMappings(List.of(mapping));
//        node.setNormalizationEntity(normalizationEntity);
//
//        return node;
//    }
//
//    private List<ClassificationEntity.ConfigurationDetails> createMockClassificationDetails() {
//        ClassificationEntity.HeaderData header = new ClassificationEntity.HeaderData();
//        header.setHeaderName("header1");
//        header.setHeaderDataType("String");
//        header.setActive(true);
//        header.setFieldName("field1");
//        header.setIsSelected(true);
//
//        ClassificationEntity.QueryData query = new ClassificationEntity.QueryData();
//        query.setLogic("AND");
//        query.setHeader("header1");
//        query.setCondition("equals");
//
//        query.setShowSuggestion(true);
//        query.setSuggestedKeywords(List.of("sugg1"));
//        query.setUploadFile(false);
//
//        ClassificationEntity.MetricType mt = new ClassificationEntity.MetricType();
//        mt.setMetricTypeName("Type1");
//        mt.setIsCustom(true);
//
//        ClassificationEntity.MetricCategory mc = new ClassificationEntity.MetricCategory();
//        mc.setMetricCategoryName("Category1");
//        mc.setIsCustom(false);
//        mc.setMetricType(List.of(mt));
//
//        ClassificationEntity.ConfigurationDetails details = new ClassificationEntity.ConfigurationDetails();
//        details.setHeaders(List.of(header));
//        details.setQueryData(List.of(query));
//        details.setMetricesCategory(List.of(mc));
//        details.setCatSearchStr("CatSearch1");
//        details.setGroupBy("groupBy1");
//
//        return List.of(details);
//    }
//
//
//    @Test
//    void testUpdateAdapter_Success() {
//        AdapterDTO adapterDTO = createMockAdapterDTO();
//        TenantAdapterEntity existingAdapter = new TenantAdapterEntity();
//        existingAdapter.setId(adapterDTO.getId());
//
//        when(adapterRepository.findById(adapterDTO.getId())).thenReturn(Optional.of(existingAdapter));
//        when(adapterRepository.save(any(TenantAdapterEntity.class))).thenReturn(existingAdapter);
//
//        ResponseDTO response = adapterService.updateAdapter(adapterDTO);
//
//        assertNotNull(response);
//        assertTrue(response.isSuccess());
//        verify(adapterRepository).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    void testUpdateAdapter_AdapterNotFound() {
//
//        AdapterDTO adapterDTO = createMockAdapterDTO();
//        when(adapterRepository.findById(adapterDTO.getId())).thenReturn(Optional.empty());
//
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
//            adapterService.updateAdapter(adapterDTO);
//        });
//
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//
//    }
//    @Test
//    public void testFilterAdapterWithResultsAndCount1() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName1() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons1() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs1() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections1() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess1() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound1() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess1() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound1() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline1() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount12() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName12() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons12() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs12() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections12() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess2() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound2() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess2222222222() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//        AdapterViewDTO view = (AdapterViewDTO) resp.getData();
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound2() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline2() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount2() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName2() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons2() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs2() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections2() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess22() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound22() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess22222222222() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//        AdapterViewDTO view = (AdapterViewDTO) resp.getData();
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound22() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline22() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount22() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName22() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons22() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs22() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections22() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess222() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound222() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess3() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound222() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline222() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount222() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName222() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons222() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs222() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections222() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess222223() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound2222() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess33() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//        AdapterViewDTO view = (AdapterViewDTO) resp.getData();
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound2222() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline2222() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount22222() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName22222() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons22222() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs22222() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections2222() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess2222222() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound22222() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess22222() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound222222() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline222222() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount22222222() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName2222222222() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons222222() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs222222() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections22222() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess22222() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound3() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess56() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound3() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline33() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount33() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName4() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons7() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs5() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections6() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess8() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound9() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess0() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound0() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline0() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//
//    @Test
//    public void testFilterAdapterWithResultsAndCount() {
//        FilterDTO filter = new FilterDTO();
//        int page = 0;
//        int size = 10;
//
//        TenantAdapterEntity ta = new TenantAdapterEntity();
//        ta.setId("a1");
//        ta.setAdapterName("AdapterX");
//        CategoryEntity ce = new CategoryEntity();
//        ce.setCategoryName("Cat");
//        ta.setCategory(ce);
//        DomainEntity de = new DomainEntity();
//        de.setName("Dom");
//        ta.setDomain(de);
//        ta.setSubDomains(List.of());
//        ta.setProcessingTypes(List.of());
//        ta.setProtocols(List.of());
//        ta.setTags(List.of());
//        ta.setStatus(true);
//        ta.setType("CUSTOM");
//
//        AggregationResults<TenantAdapterEntity> listAgg = new AggregationResults<>(List.of(ta), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(TenantAdapterEntity.class)))
//                .thenReturn(listAgg);
//
//        Document countDoc = new Document();
//        countDoc.put(Constants.TOTAL, 1);
//        AggregationResults<Document> countAgg = new AggregationResults<>(List.of(countDoc), new Document());
//        when(mongoTemplate.aggregate(any(Aggregation.class), eq(TenantAdapterEntity.class), eq(Document.class)))
//                .thenReturn(countAgg);
//
//        ResponseDTO response = adapterService.filterAdapter(filter, page, size, null);
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(1, data.get(Constants.COUNT));
//        List<?> list = (List<?>) data.get(Constants.FILTER_DATA);
//        assertEquals(1, list.size());
//    }
//
//    @Test
//    public void testFilterAdapterWithOnlySpecialCharsInName() {
//        FilterDTO filter = new FilterDTO();
//        ResponseDTO response = adapterService.filterAdapter(filter, 0, 10, "@@@###");
//        assertTrue(response.isSuccess());
//        Map<String, Object> data = (Map<String, Object>) response.getData();
//        assertEquals(0, data.get(Constants.COUNT));
//        assertNotNull(data.get(Constants.FILTER_DATA));
//    }
//
//    @Test
//    public void testGetAllAdapterIcons0() {
//        AdapterIconEntity entity = new AdapterIconEntity();
//        AdapterIconDTO dto = new AdapterIconDTO();
//        when(adapterIconRepository.findAll()).thenReturn(List.of(entity));
//        when(mapper.map(any(AdapterIconEntity.class), eq(AdapterIconDTO.class))).thenReturn(dto);
//        List<AdapterIconDTO> icons = adapterService.getAllAdapterIcons();
//        assertNotNull(icons);
//        assertEquals(1, icons.size());
//    }
//
//    @Test
//    public void testGetAdapterOEMs0() {
//        AdapterOemMaster oem = new AdapterOemMaster();
//        MasterDataDTO dto = new MasterDataDTO();
//        when(adapterOemMasterRepository.findAll()).thenReturn(List.of(oem));
//        when(mapper.map(any(AdapterOemMaster.class), eq(MasterDataDTO.class))).thenReturn(dto);
//        ResponseDTO response = adapterService.getAdapterOEMs();
//        assertTrue(response.isSuccess());
//        List<?> data = (List<?>) response.getData();
//        assertEquals(1, data.size());
//    }
//
//    @Test
//    public void testDisableAdapterConnections() {
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        SourceConnector paused = new SourceConnector();
//        paused.setConnectionID("c2");
//        paused.setConnectionMasterStatus(ConnectionStatusEnum.PAUSED.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live, paused));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        Set<String> result = adapterService.disableAdapterConnections("a1");
//        assertEquals(Set.of("c1"), result);
//        verify(adapterStreamService, times(1)).stopStreams(eq(Set.of("s1")));
//        verify(sourceConnectorRepo, times(1)).saveAll(any());
//    }
//
//    @Test
//    public void testGetAdapterByIdSuccess() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setId("a1");
//        entity.setAdapterName("Adapter1");
//        entity.setTenantId("t1");
//        entity.setCustom(true);
//        DomainEntity domain = new DomainEntity();
//        domain.setId("d1");
//        domain.setName("Domain");
//        entity.setDomain(domain);
//        SubDomainEntity sd = new SubDomainEntity();
//        sd.setId("sd1");
//        sd.setDomainId("d1");
//        sd.setSubDomainName("Sub");
//        entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity();
//        tag.setId("tg1");
//        tag.setTagName("tag");
//        entity.setTags(List.of(tag));
//        entity.setType("CUSTOM");
//        ProcessingTypeEntity pte = new ProcessingTypeEntity();
//        pte.setId("p1");
//        pte.setProcessingName("proc");
//        entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity();
//        pe.setId("pr1");
//        pe.setProtocolName("proto");
//        pe.setProcessingTypeId("p1");
//        entity.setProtocols(List.of(pe));
//        CategoryEntity cat = new CategoryEntity();
//        cat.setId("c1");
//        cat.setCategoryName("cat");
//        entity.setCategory(cat);
//        entity.setStatus(true);
//        entity.setIcon("icon");
//        entity.setOem("OEM");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO response = adapterService.getAdapterById("a1");
//        assertTrue(response.isSuccess());
//        AdapterDTO dto = (AdapterDTO) response.getData();
//        assertEquals("Adapter1", dto.getAdapterName());
//        assertEquals("Domain", dto.getDomain().getName());
//        assertEquals(1, dto.getSubDomains().size());
//        assertEquals(1, dto.getTags().size());
//        assertEquals(1, dto.getProcessingTypes().size());
//        assertEquals(1, dto.getProtocols().size());
//    }
//
//    @Test
//    public void testGetAdapterByIdNotFound() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testGetAdapterViewByIdSuccess() {
//        TenantAdapterEntity entity = new TenantAdapterEntity();
//        entity.setAdapterName("Adapter1");
//        CategoryEntity cat = new CategoryEntity(); cat.setCategoryName("Cat"); entity.setCategory(cat);
//        DomainEntity dom = new DomainEntity(); dom.setName("Dom"); entity.setDomain(dom);
//        SubDomainEntity sd = new SubDomainEntity(); sd.setSubDomainName("Sub"); entity.setSubDomains(List.of(sd));
//        TagEntity tag = new TagEntity(); tag.setTagName("T"); entity.setTags(List.of(tag));
//        ProcessingTypeEntity pte = new ProcessingTypeEntity(); pte.setProcessingName("P"); entity.setProcessingTypes(List.of(pte));
//        ProtocolEntity pe = new ProtocolEntity(); pe.setProtocolName("Proto"); entity.setProtocols(List.of(pe));
//        entity.setOem("OEM");
//        entity.setProtocolInfo(new LinkedHashMap<>());
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(entity));
//
//        ResponseDTO resp = adapterService.getAdapterViewById("a1");
//        assertTrue(resp.isSuccess());
//
//    }
//
//    @Test
//    public void testGetAdapterViewByIdNotFound() {
//        when(adapterRepository.findById("missing")).thenReturn(Optional.empty());
//        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> adapterService.getAdapterViewById("missing"));
//        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
//        assertEquals("data.does.not.exist", ex.getErrorMsg());
//    }
//
//    @Test
//    public void testUpdateAdapterStatusDisablingCallsPipeline() {
//        TenantAdapterEntity adapter = new TenantAdapterEntity();
//        adapter.setId("a1");
//        when(adapterRepository.findById("a1")).thenReturn(Optional.of(adapter));
//
//        SourceConnector live = new SourceConnector();
//        live.setConnectionID("c1");
//        live.setConnectionMasterStatus(ConnectionStatusEnum.LIVE.getValue());
//        when(sourceConnectorRepo.findByAdapterId("a1")).thenReturn(List.of(live));
//        when(adapterStreamService.getStreamNamesFromConnectionIds(any())).thenReturn(Set.of("s1"));
//
//        ResponseDTO resp = adapterService.updateAdapterStatus("a1", false);
//        assertTrue(resp.isSuccess());
//        verify(adapterStreamService, times(1)).disablePipeline(eq(Set.of("c1")));
//        verify(adapterRepository, times(1)).save(any(TenantAdapterEntity.class));
//    }
//private AdapterDTO createMockAdapterDTO() {
//        AdapterDTO dto = new AdapterDTO();
//        dto.setId("id");
//        dto.setCustom(true);
//        dto.setAdapterName("MyAdapter");
//        dto.setOem("OEM");
//        dto.setIcon("icon.png");
//        dto.setStatus(true);
//
//        DomainDTO domain = new DomainDTO();
//        domain.setId("id");
//        domain.setName("Domain");
//        dto.setDomain(domain);
//
//        SubDomainDTO subDomain = new SubDomainDTO();
//        subDomain.setId("id");
//        subDomain.setDomainId("id");
//        subDomain.setSubDomainName("SubDomain1");
//        dto.setSubDomains(List.of(subDomain));
//
//        TagDTO tag = new TagDTO();
//        tag.setId("id");
//        tag.setTagName("Tag1");
//        dto.setTags(List.of(tag));
//
//        CategoryDTO category = new CategoryDTO();
//        category.setId("id");
//        category.setCategoryName("Analytics");
//        dto.setCategory(category);
//
//        ProcessingTypeDTO pt = new ProcessingTypeDTO();
//        pt.setId("id");
//        pt.setProcessingName("Batch");
//        pt.setImage("batch.png");
//        dto.setProcessingTypes(List.of(pt));
//
//        ProtocolDTO protocol = new ProtocolDTO();
//        protocol.setId("id");
//        protocol.setProtocolName("HTTP");
//        protocol.setProcessingTypeId("id");
//        dto.setProtocols(List.of(protocol));
//
//        return dto;
//    }
//
//}