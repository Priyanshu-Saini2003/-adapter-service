package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.client.TenantBackendClient;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.FilterDropDownCommanDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.HeaderMappingList;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity.HeaderMappings;
import com.in2it.cats.adapter.entity.NormalizationEntity.LookupSetting;
import com.in2it.cats.adapter.entity.OnboardTenantEntity;
import com.in2it.cats.adapter.entity.PipelineEntity;
import com.in2it.cats.adapter.entity.SourceConnectionEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.AdapterTypeClassEntity;
import com.in2it.cats.adapter.master.entity.CategoryEntity;
import com.in2it.cats.adapter.master.entity.ChunkTypeMaster;
import com.in2it.cats.adapter.master.entity.DomainEntity;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.master.entity.SubDomainEntity;
import com.in2it.cats.adapter.repo.AdapterClassTypeRepository;
import com.in2it.cats.adapter.repo.AlarmTypeMasterRepository;
import com.in2it.cats.adapter.repo.CategoryRepository;
import com.in2it.cats.adapter.repo.ChunkTypeMasterRepository;
import com.in2it.cats.adapter.repo.DomainRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.OnBoardingTenantRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.ProcessingTypeRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
import com.in2it.cats.adapter.repo.SubDomainRepository;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;
import com.in2it.cats.adapter.v2.entity.ParsingEntity;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
public class AdapterManagementServiceImplTest {
	@InjectMocks
	private AdapterManagementServiceImpl adapterManagementServiceImpl;
	@Mock
	private TenantBackendClient tenantBackendClient;
	@Mock
	private OnBoardingTenantRepository onBoardingTenantRepository;
	@Mock
	private DomainRepository domainRepository;
	@Mock
	private SubDomainRepository subDomainRepository;
	@Mock
	private CategoryRepository categoryRepository;
	@Mock
	private ChunkTypeMasterRepository chunkTypeMasterRepository;
	@Mock
	private ModelMapper mapper;
	@Mock
	private ProcessingTypeRepository processingTypeRepository;
	@Mock
	private AdapterClassTypeRepository adapterClassTypeRepository;
	@Mock
	private ProtocolRepository protocolRepository;
	@Mock
	private RuleSeverityMasterRepository ruleSeverityMasterRepository;
	@Mock
	private AlarmTypeMasterRepository alarmTypeMasterRepository;
	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;
	@Mock
	private PipelineRepository pipelineRepository;
	@Mock
	private HttpServletRequest request;

	@Test
	void testOnBoardTenant_Success() {
		String tenantId = "12345";
		Integer productId = 1234;
		String productName = "Test Product";

		when(request.getAttribute(AdapterServiceConstants.TENANT_ID)).thenReturn(tenantId);
		when(request.getHeader(AdapterServiceConstants.PRODUCT_ID_KEY)).thenReturn("1234");
		when(request.getHeader(AdapterServiceConstants.PRODUCT_ID)).thenReturn("456");

		HashMap<String, Object> productDetails = new HashMap<>();
		productDetails.put(AdapterServiceConstants.PRODUCT_ID_KEY, productId);
		productDetails.put(AdapterServiceConstants.PRODUCT_NAME_KEY, productName);

		List<HashMap<String, Object>> productList = new ArrayList<>();
		productList.add(productDetails);

		HashMap<String, Object> getAllProductList = new HashMap<>();
		getAllProductList.put(AdapterServiceConstants.DATA_KEY, productList);

		when(tenantBackendClient.getProductList(AdapterServiceConstants.TEST, Long.parseLong(tenantId)))
				.thenReturn(getAllProductList);

		OnboardTenantEntity onboardTenantEntity = new OnboardTenantEntity();
		onboardTenantEntity.setProductName(productName);
		onboardTenantEntity.setAclTenantId(Long.parseLong(tenantId));
		onboardTenantEntity.setProductId(productId);
		onboardTenantEntity.setCurrentTimeStamp(LocalDateTime.now());

		when(onBoardingTenantRepository.findByProductId(productId)).thenReturn(Optional.empty());
		when(onBoardingTenantRepository.save(any(OnboardTenantEntity.class))).thenReturn(onboardTenantEntity);

		ResponseDTO response = adapterManagementServiceImpl.onBoardTenant(request, productId);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());
		assertEquals(productName, ((OnboardTenantEntity) response.getData()).getProductName());
	}

	@Test
	void testgetDomains() {
		DomainEntity domainEntity = new DomainEntity();
		domainEntity.setName("domain");
		when(domainRepository.findAll()).thenReturn(List.of(domainEntity));
		ResponseDTO resoseDto = adapterManagementServiceImpl.getDomains();
	}

	@Test
	void testgetDomains_IsStandered() {
		DomainEntity domainEntity = new DomainEntity();
		domainEntity.setName("domain");
		when(domainRepository.findAll()).thenReturn(List.of(domainEntity));
		ResponseDTO resoseDto = adapterManagementServiceImpl.getDomains(true);
	}

	@Test
	void testgetSubDomains() {
		SubDomainEntity sub = new SubDomainEntity();
		sub.setDomainId("BCGC_JV");
		when(subDomainRepository.findAllByDomainId("BCGC_JV")).thenReturn(List.of(sub));
		ResponseDTO resoseDto = adapterManagementServiceImpl.getSubDomains("BCGC_JV");

	}

	@Test
	void testgetCategories() {
		CategoryEntity category = new CategoryEntity();
		category.setCategoryName("category");
		when(categoryRepository.findAll()).thenReturn(List.of(category));
		ResponseDTO resoseDto = adapterManagementServiceImpl.getCategories();
	}

	@Test
	void testgetChunkType() {
		ChunkTypeMaster chunktype = new ChunkTypeMaster();
		when(chunkTypeMasterRepository.findAll()).thenReturn(List.of(chunktype));
		ResponseDTO resoseDto = adapterManagementServiceImpl.getChunkTypes();
	}

	@Test
	void testallFilterItems() {
		when(domainRepository.findAll()).thenReturn(List.of(new DomainEntity()));
		when(subDomainRepository.findAll()).thenReturn(List.of(new SubDomainEntity()));
		when(categoryRepository.findAll()).thenReturn(List.of(new CategoryEntity()));
		when(processingTypeRepository.findAll()).thenReturn(List.of(new ProcessingTypeEntity()));
		when(adapterClassTypeRepository.findAll()).thenReturn(List.of(new AdapterTypeClassEntity()));
		when(protocolRepository.findAll()).thenReturn(List.of(new ProtocolEntity()));

		ResponseDTO resoseDto = adapterManagementServiceImpl.allFilterItems();

		assertTrue(resoseDto.isSuccess());
	}

	@Test
	void testgetParserNodeDetails() {
		String nodeId = null;
		String pipelineId = "pipeline_id";
		NodeConfigurationDataEntity nodeconfig = new NodeConfigurationDataEntity();
		nodeconfig.setAction("Action");
		lenient().when(nodeConfigurationRepository.findByPipelineId(pipelineId)).thenReturn(List.of(nodeconfig));
		lenient().when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
				.thenReturn(Optional.of(nodeconfig));

		ResponseDTO resoseDto = adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);

	}

	@Test
	void testGetParserNodeDetails_InvalidNodeAndPipelineId() {

		String nodeId = null;
		String pipelineId = null;

		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);
		});

	}

	@Test
	void testGetParserNodeDetails_OnlyPipelineId_NoNodeConfig() {

		String nodeId = null;
		String pipelineId = "test-pipeline-id";

		when(nodeConfigurationRepository.findByPipelineId(pipelineId)).thenReturn(Collections.emptyList());

		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);
		});

	}

	@Test
	void testGetParserNodeDetails_OnlyPipelineId_ValidNodeConfig() {

		String nodeId = null;
		String pipelineId = "test-pipeline-id";
		NodeConfigurationDataEntity nodeConfig = mock(NodeConfigurationDataEntity.class);
		List<NodeConfigurationDataEntity> nodeConfigList = Collections.singletonList(nodeConfig);

		when(nodeConfigurationRepository.findByPipelineId(pipelineId)).thenReturn(nodeConfigList);

		ResponseDTO response = adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());

	}

	@Test
	void testGetParserNodeDetails_NodeIdAndPipelineId_ValidConfig() {

		String nodeId = "test-node-id";
		String pipelineId = "test-pipeline-id";
		NormalizationEntity normali = new NormalizationEntity();
		NormalizationEntity.HeaderMappings headerMappings = new NormalizationEntity.HeaderMappings();
		normali.setHeaderMappings(List.of(headerMappings));
		NodeConfigurationDataEntity nodeDetails = mock(NodeConfigurationDataEntity.class);
		nodeDetails.setSourceConnectionEntity(new SourceConnectionEntity());
		nodeDetails.setNodeId(nodeId);
		nodeDetails.setNormalizationEntity(normali);

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
				.thenReturn(Optional.of(nodeDetails));

		PipelineEntity pipelineEntity = mock(PipelineEntity.class);
		lenient().when(pipelineRepository.findByNodeIdInNodes(nodeId)).thenReturn(Optional.of(pipelineEntity));

		ResponseDTO response = adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);

		assertTrue(response.isSuccess());
		assertNotNull(response.getData());

	}

	@Test
	void testGetParserNodeDetails_NodeAndPipelineId_NotFound() {

		String nodeId = "test-node-id";
		String pipelineId = "test-pipeline-id";

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId)).thenReturn(Optional.empty());

		CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
			adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);
		});

		assertTrue(exception.getCause() instanceof IllegalArgumentException);
		IllegalArgumentException cause = (IllegalArgumentException) exception.getCause();
		assertEquals("No node details found for the given nodeId and pipelineId.", cause.getMessage());
	}

	@Test
	void testmapToNormalizeHeaderDTO() throws Exception {
		NodeConfigurationDataEntity configurationDataEntity = new NodeConfigurationDataEntity();
		NormalizationEntity normali = new NormalizationEntity();
		NormalizationEntity.HeaderMappings headerMappings = new NormalizationEntity.HeaderMappings();
		LookupSetting loookSetting = new LookupSetting();
		headerMappings.setLookupSetting(List.of(loookSetting));
		normali.setHeaderMappings(List.of(headerMappings));
		configurationDataEntity.setNormalizationEntity(normali);
		Method method = AdapterManagementServiceImpl.class.getDeclaredMethod("mapToNormalizeHeaderDTO",
				NodeConfigurationDataEntity.class);
		method.setAccessible(true);
		method.invoke(adapterManagementServiceImpl, configurationDataEntity);
	}

	@Test
	void testGetParserNodeDetails_NodeId_NULL() {

	    String nodeId = "node-1";
	    String pipelineId = "pipeline-1";

	    SourceConnectionEntity sourceConn = new SourceConnectionEntity();
	    ParsingEntity parsingEntity = new ParsingEntity();
	    NormalizationEntity normalizationEntity = new NormalizationEntity();
	    
	    normalizationEntity.setHeaderMappings(List.of(new NormalizationEntity.HeaderMappings()));
	    ClassificationV2Entity classificationV2Entity = new ClassificationV2Entity();
	    WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
	    DataMapperEntity dataMapperEntity = new DataMapperEntity();

	    NodeConfigurationDataEntity config1 = new NodeConfigurationDataEntity();
	    config1.setNodeId(nodeId);
	    config1.setSourceConnectionEntity(sourceConn);
	    config1.setParsingEntity(parsingEntity);
	    config1.setNormalizationEntity(normalizationEntity);
	    config1.setClassificationV2Entity(classificationV2Entity);
	    config1.setWarehouseIndexSetEntity(warehouseIndexSetEntity);
	    config1.setDataMapperEntity(dataMapperEntity);

	  lenient().  when(nodeConfigurationRepository.findByPipelineId(pipelineId))
	            .thenReturn(List.of(config1));

	    PipelineEntity pipelineEntity = new PipelineEntity();
	    pipelineEntity.setNodes(List.of(Map.of("id", nodeId)));
	    when(pipelineRepository.findByNodeIdInNodes(nodeId)).thenReturn(Optional.of(pipelineEntity));

	   lenient(). when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
	            .thenReturn(Optional.of(config1));

	    ResponseDTO response = adapterManagementServiceImpl.getParserNodeDetails(null, pipelineId);

	    assertTrue(response.isSuccess());
	    assertNotNull(response.getData());
	}

	@Test
	void testGetParserNodeDetails_NodeId_NOTNULL() {

	    String nodeId = "node-1";
	    String pipelineId = "pipeline-1";

	    SourceConnectionEntity sourceConn = new SourceConnectionEntity();
	    ParsingEntity parsingEntity = new ParsingEntity();
	    NormalizationEntity normalizationEntity = new NormalizationEntity();
	    
	    normalizationEntity.setHeaderMappings(List.of(new NormalizationEntity.HeaderMappings()));
	    ClassificationV2Entity classificationV2Entity = new ClassificationV2Entity();
	    WarehouseIndexSetEntity warehouseIndexSetEntity = new WarehouseIndexSetEntity();
	    DataMapperEntity dataMapperEntity = new DataMapperEntity();

	    NodeConfigurationDataEntity config1 = new NodeConfigurationDataEntity();
	    config1.setNodeId(nodeId);
	    config1.setSourceConnectionEntity(sourceConn);
	    config1.setParsingEntity(parsingEntity);
	    config1.setNormalizationEntity(normalizationEntity);
	    config1.setClassificationV2Entity(classificationV2Entity);
	    config1.setWarehouseIndexSetEntity(warehouseIndexSetEntity);
	    config1.setDataMapperEntity(dataMapperEntity);

	  lenient().  when(nodeConfigurationRepository.findByPipelineId(pipelineId))
	            .thenReturn(List.of(config1));

	    PipelineEntity pipelineEntity = new PipelineEntity();
	    pipelineEntity.setNodes(List.of(Map.of("id", nodeId)));
	    when(pipelineRepository.findByNodeIdInNodes(nodeId)).thenReturn(Optional.of(pipelineEntity));

	   lenient(). when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
	            .thenReturn(Optional.of(config1));

	    ResponseDTO response = adapterManagementServiceImpl.getParserNodeDetails(nodeId, pipelineId);

	    assertTrue(response.isSuccess());
	    assertNotNull(response.getData());
	}
}
