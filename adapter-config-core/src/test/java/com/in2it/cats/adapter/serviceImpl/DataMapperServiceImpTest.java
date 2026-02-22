package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.client.indices.GetMappingsRequest;
import org.elasticsearch.client.indices.GetMappingsResponse;
import org.elasticsearch.cluster.metadata.MappingMetadata;
import org.elasticsearch.common.bytes.BytesArray;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AvailableSchemasDTO;
import com.in2it.cats.adapter.dto.AvailableSchemasResponseDTO;
import com.in2it.cats.adapter.dto.CustomSchemaDTO;
import com.in2it.cats.adapter.dto.DataMapperDTO;
import com.in2it.cats.adapter.dto.DataPreviewDTO;
import com.in2it.cats.adapter.dto.DefaultHeadersDTO;
import com.in2it.cats.adapter.dto.IndexOverviewResponseDTO;
import com.in2it.cats.adapter.dto.ListOfSchemaDTO;
import com.in2it.cats.adapter.dto.MergeMapperTransformationDTO;
import com.in2it.cats.adapter.dto.PreviewDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RetentionPolicyDTO;
import com.in2it.cats.adapter.dto.SchemaHeaderDetailsDTO;
import com.in2it.cats.adapter.dto.SelectHeadersDTO;
import com.in2it.cats.adapter.dto.SelectHeadersResponseDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInfoRequestDTO;
import com.in2it.cats.adapter.dto.SelectedMapperInformationDTO;
import com.in2it.cats.adapter.dto.SplitMapperTransformationDTO;
import com.in2it.cats.adapter.dto.WareHouseIndexRequestDTO;
import com.in2it.cats.adapter.dto.WarehousePreviewData;
import com.in2it.cats.adapter.entity.CustomSchemaEntity;
import com.in2it.cats.adapter.entity.DataMapperEntity;
import com.in2it.cats.adapter.entity.DataMapperEntity.DestinationHeader;
import com.in2it.cats.adapter.entity.DataMapperEntity.HeaderInfo;
import com.in2it.cats.adapter.entity.DataMapperEntity.SchemaInfo;
import com.in2it.cats.adapter.entity.HeaderList;
import com.in2it.cats.adapter.entity.HeaderMappingList;
import com.in2it.cats.adapter.entity.Indices;
import com.in2it.cats.adapter.entity.MappingList;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.enums.CatExceptionMessageEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DefaultHeadersEntity;
import com.in2it.cats.adapter.master.entity.MasterSchemaEntity;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.CustomSchemaRepository;
import com.in2it.cats.adapter.repo.DataMapperRepository;
import com.in2it.cats.adapter.repo.DefaultHeadersRepository;
import com.in2it.cats.adapter.repo.MasterSchemaRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.v2.entity.ClassificationV2Entity;

@ExtendWith(MockitoExtension.class)
public class DataMapperServiceImpTest {

	@Mock
	private SchemaDetailsMasterRepository schemaDetailsMasterRepository;
	@Mock
	private CustomSchemaRepository customSchemaRepository;
	@Mock
	private ModelMapper mapper;
	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private DefaultHeadersRepository defaultHeadersRepository;
	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;
	@Mock
	private DataMapperRepository dataMapperRepository;
	@Mock
	private MasterSchemaRepository masterSchemaRepository;
	@Mock
	private SequenceGeneratorConfig sequenceGeneratorConfig;

	@Mock
	WarehouseIndexSetRepository warehouseIndexSetRepository;
	
	@InjectMocks
	DataMapperServiceImpl dataMapperServiceImpl;
	
	@Mock
	private IndicesClient indicesClient;
	
	private MockedStatic<ElasticIndexUtil> elasticIndexUtilMock;
	    
	    @BeforeEach
	    public void setup() {
	        elasticIndexUtilMock = Mockito.mockStatic(ElasticIndexUtil.class);
	    }

	    @AfterEach
	    public void teardown() {
	        elasticIndexUtilMock.close();
	    }
	    
	 
	@Test
	void getMasterSchemaListTest() {
		SchemaDetailsMaster master=new SchemaDetailsMaster();
		HeaderList headerList=new HeaderList();
		MappingList mappingList=new MappingList();
		mappingList.setMapperName("abc");
		headerList.setColumnName("abc");
		master.setHeaderList(Arrays.asList(headerList));
		master.setSchemaCategory("abc");
		master.setMappingList(Arrays.asList(mappingList));
		when(schemaDetailsMasterRepository.findAll()).thenReturn(Arrays.asList(master));
	
		ResponseDTO masterSchemaList = dataMapperServiceImpl.getMasterSchemaList(Arrays.asList("abc"));
		assertNotNull(masterSchemaList);
 
	}
	
	
	@Test
	void saveCustomSchemaTest() {
		  CustomSchemaDTO.DefaultHeaders header1 = new CustomSchemaDTO.DefaultHeaders();
	        header1.setFields("field1");
	        header1.setDataType("String");
	        header1.setDescription("This is field1");

	        CustomSchemaDTO.DefaultHeaders header2 = new CustomSchemaDTO.DefaultHeaders();
	        header2.setFields("field2");
	        header2.setDataType("Integer");
	        header2.setDescription("This is field2");

	        List<CustomSchemaDTO.DefaultHeaders> headersList = Arrays.asList(header1, header2);

	        CustomSchemaDTO dto = new CustomSchemaDTO();
	        dto.setPipelineId("pipeline-123");
	        dto.setNodeId("node-456");
	        dto.setSchemaName("TestSchema");
	        dto.setIsActive(true);
	        dto.setDescription("This is a test schema");
	        dto.setDefaultHeaders(headersList);
	        
	    
	        
	        CustomSchemaEntity.DefaultHeaders entityHeader = new CustomSchemaEntity().new DefaultHeaders();
	        entityHeader.setFields("name");
	        entityHeader.setDataType("String");
	        entityHeader.setDescription("Customer name");

	        CustomSchemaEntity savedEntity = new CustomSchemaEntity();
	        savedEntity.setPipelineId("pipeline-001");
	        savedEntity.setNodeId("node-001");
	        savedEntity.setSchemaName("CustomerSchema");
	        savedEntity.setIsActive(true);
	        savedEntity.setDescription("Schema for customer data");
	        savedEntity.setDefaultHeaders(List.of(entityHeader));
	       
	        when(customSchemaRepository.save(any(CustomSchemaEntity.class))).thenReturn(savedEntity);

	        ResponseDTO response = dataMapperServiceImpl.saveCustomSchema(dto);
	        
	        assertTrue(response.isSuccess());
	        assertNotNull(response.getData());
	        assertNull(response.getErrorInfo());
	}

	
	@Test
	public void testGetSchemaDetails_ValidRequest_ReturnsPaginatedResult() {
	    String schemaName = "CustomerSchema";
	    int page = 0, size = 2;

	    HeaderList header1 = new HeaderList();
	    HeaderList header2 = new HeaderList();
	    HeaderList header3 = new HeaderList();
	    List<HeaderList> headerList = Arrays.asList(header1, header2, header3);

	    SchemaDetailsMaster schemaDetailsMaster = new SchemaDetailsMaster();
	    schemaDetailsMaster.setHeaderList(headerList);

	    when(schemaDetailsMasterRepository.findBySchemaName(schemaName))
	            .thenReturn(Optional.of(schemaDetailsMaster));

	    when(mapper.map(any(HeaderList.class), eq(SchemaHeaderDetailsDTO.class)))
	            .thenAnswer(invocation -> new SchemaHeaderDetailsDTO());

	    ResponseDTO response = dataMapperServiceImpl.getSchemaDetails(schemaName, page, size);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(3, data.get(Constants.TOTAL_COUNT));
	    List<?> headers = (List<?>) data.get(Constants.SCHEMA_HEADERS_DETAIL);
	    assertEquals(2, headers.size());
	}

	@Test
	public void testGetSchemaDetails_InvalidPagination_ThrowsException() {
	    CatsCustomException ex = assertThrows(
	            CatsCustomException.class,
	            () -> dataMapperServiceImpl.getSchemaDetails("schema", -1, 0)
	    );
	    assertEquals("invalid.request.parameters", ex.getErrorMsg());
	}

	@Test
	public void testGetSchemaDetails_SchemaNotFound_ThrowsException() {
	    when(schemaDetailsMasterRepository.findBySchemaName("missing"))
	            .thenReturn(Optional.empty());

	    CatsCustomException ex = assertThrows(
	            CatsCustomException.class,
	            () -> dataMapperServiceImpl.getSchemaDetails("missing", 0, 10)
	    );
	    assertEquals(Constants.SCHEMA_DOSE_NOT_EXIST, ex.getErrorMsg());
	}

	@Test
	public void testGetSchemaDetails_EmptyHeaderList_ReturnsEmptyResponse() {
	    String schemaName = "EmptySchema";
	    SchemaDetailsMaster schemaDetailsMaster = new SchemaDetailsMaster();
	    schemaDetailsMaster.setHeaderList(Collections.emptyList());

	    when(schemaDetailsMasterRepository.findBySchemaName(schemaName))
	            .thenReturn(Optional.of(schemaDetailsMaster));

	    ResponseDTO response = dataMapperServiceImpl.getSchemaDetails(schemaName, 0, 10);
	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(0, data.get(Constants.TOTAL_COUNT));
	    assertTrue(((List<?>) data.get(Constants.SCHEMA_HEADERS_DETAIL)).isEmpty());
	}

	@Test
	public void testGetMapperList_ReturnsCorrectFieldCounts() {
	    String schema1 = "schemaA";
	    String schema2 = "schemaB";
	    List<String> schemaNames = List.of(schema1, schema2);

	    HeaderMappingList h1 = new HeaderMappingList();

	    MappingList mapper3 = new MappingList();
	    mapper3.setMapperName("MapperX");
	    mapper3.setHeaderMappingList(List.of(h1));

	    SchemaDetailsMaster sdm1 = new SchemaDetailsMaster();
	    sdm1.setSchemaName(schema1);
	    sdm1.setMappingList(List.of(mapper3));

	    SchemaDetailsMaster sdm2 = new SchemaDetailsMaster();
	    sdm2.setSchemaName(schema2);
	    sdm2.setMappingList(List.of(mapper3));

	    when(schemaDetailsMasterRepository.findAllBySchemaNameIn(schemaNames)).thenReturn(List.of(sdm1, sdm2));

	    ResponseDTO response = dataMapperServiceImpl.getMapperList(schemaNames);

	    assertTrue(response.isSuccess());
	    assertNull(response.getErrorInfo());

	    List<Map<String, Object>> resultList = (List<Map<String, Object>>) response.getData();
	    assertEquals(1, resultList.size());

	    Map<String, String> mapperFieldMap = new HashMap<>();
	    for (Map<String, Object> entry : resultList) {
	        mapperFieldMap.put(entry.get("mapper_name").toString(), entry.get("total_fields").toString());
	    }
	}

	@Test
	public void testSplitOperation_GeneratesScriptCorrectly() {
	    SplitMapperTransformationDTO dto = new SplitMapperTransformationDTO();
	    dto.setSourceHeader("fullName");
	    dto.setDelimiter(",");
	    LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
	    map.put("firstName", 0);
	    map.put("lastName", 1);
	    dto.setSplitHeaderIndexMapping(map);

	    ResponseDTO response = dataMapperServiceImpl.splitOperation(dto);

	    assertTrue(response.isSuccess());
	    String expectedScript = "var splitArray = obj['fullName'].split(','); obj['firstName'] = splitArray[0]; obj['lastName'] = splitArray[1];";
	    assertEquals(expectedScript, response.getData());
	    assertNull(response.getErrorInfo());
	}

	@Test
	public void testMergeOperation_GeneratesCorrectScript() {
	    MergeMapperTransformationDTO dto = new MergeMapperTransformationDTO();
	    ArrayList<String> sourceFields = new ArrayList<>();
	    sourceFields.add("firstName");
	    sourceFields.add("lastName");
	    dto.setSourceHeaderList(sourceFields);
	    dto.setDelimiter(", ");
	    dto.setDestinationHeader("fullName");

	    ResponseDTO response = dataMapperServiceImpl.mergeOperation(dto);

	    assertTrue(response.isSuccess());
	    String expectedScript = "var mergeData = obj['firstName'] + ', ' + obj['lastName'];" +
	            "obj['fullName'] = mergeData;";
	    assertEquals(expectedScript, response.getData());
	    assertNull(response.getErrorInfo());
	}

	@Test
	public void testMergeOperation_ThrowsCustomExceptionOnNullFields() {
	    MergeMapperTransformationDTO dto = new MergeMapperTransformationDTO();
	    dto.setSourceHeaderList(null);
	    dto.setDelimiter(",");
	    dto.setDestinationHeader("fullName");

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.mergeOperation(dto);
	    });
	    assertEquals("script.error", ex.getErrorMsg());
	}

	@Test
	public void testGetDefaultHeaders_ReturnsPagedHeaders() {
	    int page = 0, size = 2;
	    PageRequest pageable = PageRequest.of(page, size);

	    DefaultHeadersEntity entity1 = new DefaultHeadersEntity();
	    DefaultHeadersEntity entity2 = new DefaultHeadersEntity();

	    List<DefaultHeadersEntity> entities = Arrays.asList(entity1, entity2);
	    Page<DefaultHeadersEntity> pageResult = new PageImpl<>(entities, pageable, 5);

	    when(defaultHeadersRepository.findAll(pageable)).thenReturn(pageResult);

	    DefaultHeadersDTO dto1 = new DefaultHeadersDTO();
	    DefaultHeadersDTO dto2 = new DefaultHeadersDTO();

	    when(mapper.map(entity1, DefaultHeadersDTO.class)).thenReturn(dto1);
	    when(mapper.map(entity2, DefaultHeadersDTO.class)).thenReturn(dto2);

	    ResponseDTO response = dataMapperServiceImpl.getDefaultHeaders(page, size);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(5L, data.get(Constants.TOTAL_COUNT));
	    List<?> headers = (List<?>) data.get(Constants.HTTP_HEADERS);
	    assertEquals(2, headers.size());
	    assertTrue(headers.contains(dto1));
	    assertTrue(headers.contains(dto2));
	}

	@Test
	public void testIsSchemaNameExists_ReturnsTrue() throws IOException {
	    String schemaName = "my_index";
	   lenient(). when(restHighLevelClient.indices()).thenReturn(indicesClient);

	    when(indicesClient.exists(any(GetIndexRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(true);

	    ResponseDTO response = dataMapperServiceImpl.isSchemaNameExists(schemaName);

	    assertTrue(response.isSuccess());
	    assertEquals(true, response.getData());
	    assertNull(response.getErrorInfo());
	}

	@Test
	public void testIsSchemaNameExists_ThrowsElasticCustomException() throws IOException {
	    String schemaName = "bad_index";

	    when(restHighLevelClient.indices()).thenReturn(indicesClient);

	    when(indicesClient.exists(any(GetIndexRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("connection error"));

	    ElasticCustomException ex = assertThrows(ElasticCustomException.class, () -> {
	        dataMapperServiceImpl.isSchemaNameExists(schemaName);
	    });

	    assertEquals("connection.error", ex.getErrorMsg());
	}

	@Test
	public void testIsUniqueAliasName_ThrowsException_WhenLengthLessThan8() {
	    String aliasName = "short gfgf";
	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.isUniqueAliasName(aliasName);
	    });

	    assertTrue(ex.getMessage().contains("must"));
	}

	@Test
	public void testIsUniqueAliasName_ThrowsException_WhenStartsWithDigit() {
	    String aliasName = "1invalidAlias";

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.isUniqueAliasName(aliasName);
	    });

	    assertTrue(ex.getMessage().contains("g"));
	}
	@Test
	public void testIsUniqueAliasName_ThrowsException_WhenInvalidChars() {
	    String aliasName = "valid$alias";

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.isUniqueAliasName(aliasName);
	    });
	}

	@Test
	public void testIsUniqueAliasName_ReturnsFalse_WhenAliasExists() throws IOException {
	    String aliasName = "validAlias";
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    when(indicesClient.existsAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(true);

	    ResponseDTO response = dataMapperServiceImpl.isUniqueAliasName(aliasName);

	    assertTrue(response.isSuccess());
	    assertEquals(false, response.getData());
	    assertNull(response.getErrorInfo());
	}

	@Test
	public void testIsUniqueAliasName_ReturnsTrue_WhenAliasDoesNotExist() throws IOException {
	    String aliasName = "validAlias";
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    when(indicesClient.existsAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(false);

	    ResponseDTO response = dataMapperServiceImpl.isUniqueAliasName(aliasName);

	    assertTrue(response.isSuccess());
	    assertEquals(true, response.getData());
	    assertNull(response.getErrorInfo());
	}

	@Test
	public void testIsUniqueAliasName_ThrowsElasticCustomException_WhenIOException() throws IOException {
	    String aliasName = "validAlias";
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    when(indicesClient.existsAlias(any(GetAliasesRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("connection failed"));

	    ElasticCustomException ex = assertThrows(ElasticCustomException.class, () -> {
	        dataMapperServiceImpl.isUniqueAliasName(aliasName);
	    });

	    assertTrue(ex.getMessage().contains("connection failed"));
	}

	@Test
	public void testGetSourceHeader_Success() throws IOException {
	    String pipelineId = "pipeline1";
	    String nodeId = "node1";
	    String sampleIndexName = "sample_index";
	    lenient(). when(restHighLevelClient.indices()).thenReturn(indicesClient);

	    NodeConfigurationDataEntity nodeConfigEntity = mock(NodeConfigurationDataEntity.class);
	    lenient().   when(nodeConfigEntity.getSampleIndexName()).thenReturn(sampleIndexName);
	    lenient(). when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId)).thenReturn(Optional.of(nodeConfigEntity));

	    GetMappingsResponse getMappingsResponse = mock(GetMappingsResponse.class);
	    MappingMetadata mappingMetadata = mock(MappingMetadata.class);

	    Map<String, Object> dummyProperties = new HashMap<>();
	    dummyProperties.put("field1", Collections.singletonMap("type", "text"));

	    lenient(). when(mappingMetadata.sourceAsMap()).thenReturn(Collections.singletonMap("properties", dummyProperties));

	    Map<String, MappingMetadata> mappingsMap = new HashMap<>();
	    mappingsMap.put(sampleIndexName, mappingMetadata);
	    lenient(). when(getMappingsResponse.mappings()).thenReturn(mappingsMap);

	    lenient().  when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(getMappingsResponse);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    SearchHits searchHits = mock(SearchHits.class);
	    SearchHit[] hitsArray = new SearchHit[1];
	    SearchHit hit = mock(SearchHit.class);

	    Map<String, Object> sourceMap = new HashMap<>();
	    sourceMap.put("field1", "value1");
	    sourceMap.put(Constants.CONFIG, "some config");

	    lenient(). when(hit.getSourceAsMap()).thenReturn(sourceMap);
	    hitsArray[0] = hit;

	    lenient().  when(searchHits.getHits()).thenReturn(hitsArray);
	    lenient().   when(searchHits.getAt(0)).thenReturn(hit);

	    lenient().   when(searchResponse.getHits()).thenReturn(searchHits);

	    lenient().  when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    ResponseDTO response = dataMapperServiceImpl.getSourceHeader(pipelineId, nodeId);

	    assertTrue(response.isSuccess());
	    List<Map<String, Object>> headerList = (List<Map<String, Object>>) response.getData();

	    assertNotNull(headerList);
	}
	@Test
	public void testGetSourceHeader_NoNodeConfiguration() {
	    String pipelineId = "pipeline1";
	    String nodeId = "node1";

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId)).thenReturn(Optional.empty());

	    ResponseDTO response = dataMapperServiceImpl.getSourceHeader(pipelineId, nodeId);

	    assertTrue(response.isSuccess());
	    List<Map<String, Object>> headerList = (List<Map<String, Object>>) response.getData();
	    assertNotNull(headerList);
	    assertTrue(headerList.isEmpty());

	    verify(nodeConfigurationRepository).findByNodeIdAndPipelineId(nodeId, pipelineId);
	    verifyNoInteractions(restHighLevelClient);
	}

	@Test
	public void testGetSourceHeader_ThrowsElasticCustomException_OnMappingIOException() throws IOException {
	    String pipelineId = "pipeline1";
	    String nodeId = "node1";
	    String sampleIndexName = "sample_index";
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    NodeConfigurationDataEntity nodeConfigEntity = mock(NodeConfigurationDataEntity.class);
	    when(nodeConfigEntity.getSampleIndexName()).thenReturn(sampleIndexName);
	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId)).thenReturn(Optional.of(nodeConfigEntity));

	    when(indicesClient.getMapping(any(GetMappingsRequest.class), eq(RequestOptions.DEFAULT))).thenThrow(new IOException("connection error"));

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.getSourceHeader(pipelineId, nodeId);
	    });
	}

	@Test
	public void testGetSourceHeader_ThrowsElasticCustomException_OnSearchIOException() throws IOException {
	    String pipelineId = "pipeline1";
	    String nodeId = "node1";
	    String sampleIndexName = "sample_index";

	    NodeConfigurationDataEntity nodeConfigEntity = mock(NodeConfigurationDataEntity.class);
	    when(nodeConfigEntity.getSampleIndexName()).thenReturn(sampleIndexName);
	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId)).thenReturn(Optional.of(nodeConfigEntity));
	    MappingMetadata mappingMetadata = mock(MappingMetadata.class);

	    Map<String, MappingMetadata> mappingsMap = new HashMap<>();
	    mappingsMap.put(sampleIndexName, mappingMetadata);

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.getSourceHeader(pipelineId, nodeId);
	    });
	}

	@Test
	public void testSaveDataMapper_WithExistingNode_Success() throws IOException {
	    DataMapperDTO dto = new DataMapperDTO();
	    dto.setNodeId("node1");
	    dto.setPipelineId("pipeline1");
	    dto.setPreviousNodeId("prevNode");

	    NodeConfigurationDataEntity existingNode = mock(NodeConfigurationDataEntity.class);
	    DataMapperEntity existingDataMapperEntity = mock(DataMapperEntity.class);
	    lenient().when(existingNode.getDataMapperEntity()).thenReturn(existingDataMapperEntity);
	    when(existingNode.getSampleIndexName()).thenReturn("sampleIndex");

	    when(nodeConfigurationRepository.findByNodeId(dto.getNodeId())).thenReturn(Optional.of(existingNode));

	    DataMapperEntity mappedEntity = mock(DataMapperEntity.class);
	    when(mapper.map(dto, DataMapperEntity.class)).thenReturn(mappedEntity);

	    when(dataMapperRepository.save(any(DataMapperEntity.class))).thenReturn(mappedEntity);

	    DataMapperServiceImpl spyService = Mockito.spy(dataMapperServiceImpl);
	    doReturn("customIndex").when(spyService).executeTransformationAndSave(dto);

	    ResponseDTO response = spyService.saveDataMapper(dto);

	    verify(dataMapperRepository).save(mappedEntity);
	    assertTrue(response.isSuccess());
	    assertEquals("Fields mapped successfully!!!", response.getData());
	}

	@Test
	public void testSaveDataMapper_ThrowsCatsCustomException_OnIOException() throws IOException {
	    DataMapperDTO dto = new DataMapperDTO();
	    dto.setNodeId("node1");
	    dto.setPipelineId("pipeline1");

	    NodeConfigurationDataEntity existingNode = mock(NodeConfigurationDataEntity.class);
	    lenient(). when(nodeConfigurationRepository.findByNodeId(dto.getNodeId())).thenReturn(Optional.of(existingNode));

	    DataMapperEntity mappedEntity = mock(DataMapperEntity.class);
	    when(mapper.map(dto, DataMapperEntity.class)).thenReturn(mappedEntity);
	    when(dataMapperRepository.save(any(DataMapperEntity.class))).thenReturn(mappedEntity);

	    DataMapperServiceImpl spyService = Mockito.spy(dataMapperServiceImpl);
	    doThrow(new IOException("IO error")).when(spyService).executeTransformationAndSave(dto);

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        spyService.saveDataMapper(dto);
	    });

	    assertEquals("transformation.unsupported", ex.getErrorMsg());
	}

	    
	@Test
	void test_dataForSelectHeadersOnBasisOfSchema_success_withPaginationAndSearch() {
	    SelectHeadersDTO dto = new SelectHeadersDTO();
	    dto.setNodeId("node-1");
	    dto.setPipelineId("pipeline-1");
	    dto.setSchemaName("test-schema");
	    dto.setPageNumber(0);
	    dto.setPageSize(10);
	    dto.setRequestFieldType("custom");
	    dto.setSearchKey("Name");

	    DestinationHeader header1 = new DestinationHeader();
	    header1.setDestinationName("Name1");
	    header1.setDestinationData("Sample Data 1");
	    header1.setDescription("Description 1");
	    header1.setDestinationDataType("String");
	    header1.setDestinationCustom(true);

	    DestinationHeader header2 = new DestinationHeader();
	    header2.setDestinationName("Age1");
	    header2.setDestinationData("Sample Data 2");
	    header2.setDescription("Description 2");
	    header2.setDestinationDataType("Integer");
	    header2.setDestinationCustom(false);

	    HeaderInfo headerInfo = new HeaderInfo();
	    headerInfo.setDestinationHeaders(List.of(header1, header2));

	    SchemaInfo schemaInfo = new SchemaInfo();
	    schemaInfo.setSchemaName("test-schema");
	    schemaInfo.setDataMappingInfo(List.of(headerInfo));

	    DataMapperEntity entity = new DataMapperEntity();
	    entity.setSchemas(List.of(schemaInfo));

	    when(dataMapperRepository.findByNodeIdAndPipelineId("node-1", "pipeline-1")).thenReturn(Optional.of(entity));

	    ResponseDTO responseDTO = dataMapperServiceImpl.dataForSelectHeadersOnBasisOfSchema(dto);

	    assertTrue(responseDTO.isSuccess());
	    SelectHeadersResponseDTO result = (SelectHeadersResponseDTO) responseDTO.getData();

	    assertEquals(1, result.getCustomFieldsCount());
	}

	@Test
	void test_dataPreviewForSchema_success() throws IOException {
	    DataPreviewDTO dto = new DataPreviewDTO();
	    dto.setNodeId("node-123");
	    dto.setPipelineId("pipe-456");
	    dto.setPageNumber(0);
	    dto.setPageSize(2);
	    dto.setSchemaName("schemaX");

	    NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
	    config.setSampleIndexName("sample-index");
	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node-123", "pipe-456")).thenReturn(Optional.of(config));

	    SearchResponse mockSearchResponse = mock(SearchResponse.class);
	    SearchHits hits = mock(SearchHits.class);
	    SearchHit hit1 = mock(SearchHit.class);
	    SearchHit hit2 = mock(SearchHit.class);

	    Map<String, Object> map1 = new HashMap<>();
	    map1.put("field1", "value1");
	    when(hit1.getSourceAsMap()).thenReturn(map1);

	    Map<String, Object> map2 = new HashMap<>();
	    map2.put("field2", "value2");
	    when(hit2.getSourceAsMap()).thenReturn(map2);

	    when(hits.getTotalHits()).thenReturn(new TotalHits(2, TotalHits.Relation.EQUAL_TO));
	    when(hits.getHits()).thenReturn(new SearchHit[] { hit1, hit2 });

	    when(mockSearchResponse.getHits()).thenReturn(hits);
	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(mockSearchResponse);

	    ResponseDTO response = dataMapperServiceImpl.dataPreviewForSchema(dto);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(2L, data.get(Constants.TOTAL_COUNT));

	    List<Map<String, Object>> previewData = (List<Map<String, Object>>) data.get(Constants.PREVIEW_DATA);
	    assertEquals(2, previewData.size());
	    assertEquals("value1", previewData.get(0).get("field1"));
	    assertEquals("value2", previewData.get(1).get("field2"));
	}

	@Test
	void test_dataPreviewForSchema_whenNodeConfigNotFound_throwsCatsCustomException() {
	    DataPreviewDTO dto = new DataPreviewDTO();
	    dto.setNodeId("unknown");
	    dto.setPipelineId("pipe");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("unknown", "pipe")).thenReturn(Optional.empty());

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.dataPreviewForSchema(dto);
	    });

	    assertEquals(CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), ex.getErrorCode());
	}

	@Test
	void test_dataPreviewForSchema_whenElasticFails_throwsCatsCustomException() throws IOException {
	    DataPreviewDTO dto = new DataPreviewDTO();
	    dto.setNodeId("node");
	    dto.setPipelineId("pipe");
	    dto.setSchemaName("schemaX");

	    NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
	    config.setSampleIndexName("sample-index");

	    lenient(). when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node", "pipe")).thenReturn(Optional.of(config));
	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenThrow(new IOException("Elasticsearch is down"));

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.dataPreviewForSchema(dto);
	    });

	}

	@Test
	void testSelectedMapperInfo_returnsData_whenSchemaAndMapperExist() {
	    SelectedMapperInfoRequestDTO requestDTO = new SelectedMapperInfoRequestDTO();
	    requestDTO.setSchemaName("TestSchema");
	    requestDTO.setMapperName("TestMapper");

	    HeaderMappingList header1 = new HeaderMappingList();
	    header1.setSourceColumnName("src1");
	    header1.setDestinationColumnName("dest1");
	    header1.setDescription("desc1");

	    HeaderMappingList header2 = new HeaderMappingList();
	    header2.setSourceColumnName("src2");
	    header2.setDestinationColumnName("dest2");
	    header2.setDescription("desc2");

	    MappingList mappingList = new MappingList();
	    mappingList.setMapperName("TestMapper");
	    mappingList.setHeaderMappingList(List.of(header1, header2));

	    SchemaDetailsMaster schemaDetailsMaster = new SchemaDetailsMaster();
	    schemaDetailsMaster.setSchemaName("TestSchema");
	    schemaDetailsMaster.setMappingList(List.of(mappingList));

	    when(schemaDetailsMasterRepository.findBySchemaName("TestSchema"))
	        .thenReturn(Optional.of(schemaDetailsMaster));

	    ResponseDTO response = dataMapperServiceImpl.selectedMapperInfo(requestDTO);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(2, data.get(Constants.TOTAL_COUNT));

	    List<SelectedMapperInformationDTO> dtoList = (List<SelectedMapperInformationDTO>) data.get(Constants.DATA_KEY);
	    assertEquals(2, dtoList.size());
	    assertEquals("src1", dtoList.get(0).getMappedField());
	    assertEquals("dest1", dtoList.get(0).getSchemaHeader());
	    assertEquals("desc1", dtoList.get(0).getDescription());
	}

	@Test
	void testSelectedMapperInfo_returnsEmpty_whenMapperNotFound() {
	    SelectedMapperInfoRequestDTO requestDTO = new SelectedMapperInfoRequestDTO();
	    requestDTO.setSchemaName("TestSchema");
	    requestDTO.setMapperName("NonExistingMapper");

	    MappingList mappingList = new MappingList();
	    mappingList.setMapperName("SomeOtherMapper");

	    SchemaDetailsMaster schemaDetailsMaster = new SchemaDetailsMaster();
	    schemaDetailsMaster.setSchemaName("TestSchema");
	    schemaDetailsMaster.setMappingList(List.of(mappingList));

	    when(schemaDetailsMasterRepository.findBySchemaName("TestSchema"))
	        .thenReturn(Optional.of(schemaDetailsMaster));

	    ResponseDTO response = dataMapperServiceImpl.selectedMapperInfo(requestDTO);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(0, data.get(Constants.TOTAL_COUNT));
	    assertTrue(((List<?>) data.get(Constants.DATA_KEY)).isEmpty());
	}

	@Test
	void testSelectedMapperInfo_throwsException_whenSchemaNotFound() {
	    SelectedMapperInfoRequestDTO requestDTO = new SelectedMapperInfoRequestDTO();
	    requestDTO.setSchemaName("UnknownSchema");
	    requestDTO.setMapperName("AnyMapper");

	    when(schemaDetailsMasterRepository.findBySchemaName("UnknownSchema"))
	        .thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.selectedMapperInfo(requestDTO);
	    });

	    assertEquals(CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), exception.getErrorCode());
	}

	    
	@Test
	void testAvailableSchemasForSelection_throwsWhenDataMapperNotFound() {
	    AvailableSchemasDTO dto = new AvailableSchemasDTO();
	    dto.setPreviousNodeId("node1");
	    dto.setPipelineId("pipe1");

	   lenient(). when(dataMapperRepository.findByNodeIdAndPipelineId("node1", "pipe1"))
	        .thenReturn(Optional.empty());

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.availableSchemasForSelection(dto);
	    });

	    assertEquals(CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), ex.getErrorCode());
	}

	@Test
	void testAvailableSchemasForSelection_throwsWhenSchemaInfoListEmpty() {
	    AvailableSchemasDTO dto = new AvailableSchemasDTO();
	    dto.setPreviousNodeId("node1");
	    dto.setPipelineId("pipe1");

	    DataMapperEntity entity = new DataMapperEntity();
	    entity.setSchemas(Collections.emptyList());

	   lenient(). when(dataMapperRepository.findByNodeIdAndPipelineId("node1", "pipe1"))
	        .thenReturn(Optional.of(entity));

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () -> {
	        dataMapperServiceImpl.availableSchemasForSelection(dto);
	    });

	    assertEquals(CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), ex.getErrorCode());
	}

	@Test
	void testAvailableSchemasForSelection_returnsFilteredSchemas() {
	    AvailableSchemasDTO dto = new AvailableSchemasDTO();
	    dto.setPreviousNodeId("node1");
	    dto.setPipelineId("pipe1");
	    dto.setSearchKey("schem");

	    SchemaInfo s1 = new SchemaInfo();
	    s1.setSchemaName("SchemaOne");
	    SchemaInfo s2 = new SchemaInfo();
	    s2.setSchemaName("AnotherSchema");
	    SchemaInfo s3 = new SchemaInfo();
	    s3.setSchemaName("Unrelated");

	    DataMapperEntity entity = new DataMapperEntity();
	    entity.setSchemas(List.of(s1, s2, s3));

	   lenient(). when(dataMapperRepository.findByNodeIdAndPipelineId("node1", "pipe1"))
	        .thenReturn(Optional.of(entity));
	    when(nodeConfigurationRepository
				.findByNodeIdAndPipelineId(anyString(),anyString())).thenReturn(Optional.of(new NodeConfigurationDataEntity()));

	    ResponseDTO response = dataMapperServiceImpl.availableSchemasForSelection(dto);
	    assertTrue(response.isSuccess());

	    @SuppressWarnings("unchecked")
	    List<AvailableSchemasResponseDTO> schemas = (List<AvailableSchemasResponseDTO>) response.getData();

	}

	@Test
	void testAvailableSchemasForSelection_noSearchKey_returnsAllSchemas() {
	    AvailableSchemasDTO dto = new AvailableSchemasDTO();
	    dto.setPreviousNodeId("node1");
	    dto.setPipelineId("pipe1");
	    dto.setSearchKey(null);

	    SchemaInfo s1 = new SchemaInfo();
	    s1.setSchemaName("SchemaA");
	    SchemaInfo s2 = new SchemaInfo();
	    s2.setSchemaName("SchemaB");

	    DataMapperEntity entity = new DataMapperEntity();
	    entity.setSchemas(List.of(s1, s2));

	   lenient(). when(dataMapperRepository.findByNodeIdAndPipelineId("node1", "pipe1"))
	        .thenReturn(Optional.of(entity));

	 lenient().   when(masterSchemaRepository.findByFriendlyName(anyString()))
	        .thenReturn(Optional.empty());
	    when(nodeConfigurationRepository
				.findByNodeIdAndPipelineId(anyString(),anyString())).thenReturn(Optional.of(new NodeConfigurationDataEntity()));

	    ResponseDTO response = dataMapperServiceImpl.availableSchemasForSelection(dto);
	    assertTrue(response.isSuccess());

	    @SuppressWarnings("unchecked")
	    List<AvailableSchemasResponseDTO> schemas = (List<AvailableSchemasResponseDTO>) response.getData();
	}

	@Test
	void createWarehouseSchema_shouldCreateNewWarehouseIndexSet() {
	    WareHouseIndexRequestDTO dto = new WareHouseIndexRequestDTO();
	    dto.setPipelineId("pipe1");
	    dto.setConnectionId("conn1");
	    dto.setWarehouseId("wh1");
	    dto.setNodeId("node1");
	    dto.setPreviousNodeId("prevNode");

	    WareHouseIndexRequestDTO.Indices schema1 = new WareHouseIndexRequestDTO.Indices();
	    schema1.setSchemaName("sample_cs");
	    schema1.setCustom(true);
	    schema1.setProcessDataInsert(true);
	    dto.setSchemas(List.of(schema1));

	    when(warehouseIndexSetRepository.findByPipelineId("pipe1")).thenReturn(null);

	    when(sequenceGeneratorConfig.generateId(anyString(), anyString(), anyString(), eq(true)))
	        .thenReturn("12345");
	    RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
	    retentionPolicyDTO.setWarehouseIndex(true);
	    elasticIndexUtilMock
	    .when(() -> ElasticIndexUtil.checkAndCreateIndex(anyString(), anyString(), any(RetentionPolicyDTO.class)))
	    .thenReturn(true);


	    when(warehouseIndexSetRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
	    when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.empty());
	    when(nodeConfigurationRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

	    ResponseDTO response = dataMapperServiceImpl.createWarehouseSchema(dto);

	    assertTrue(response.isSuccess());
	    assertEquals("warehouse schema created successfully", response.getData());

	    verify(warehouseIndexSetRepository, times(1)).save(any(WarehouseIndexSetEntity.class));
	    verify(nodeConfigurationRepository, times(1)).save(any(NodeConfigurationDataEntity.class));
	}

	@Test
	void getPreviewData_success() throws IOException {
	    String nodeId = "node1";
	    String pipelineId = "pipe1";
	    String schemaName = "schemaA";

	    NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
	    nodeConfig.setSampleIndexName("sample_index");
	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
	        .thenReturn(Optional.of(nodeConfig));

	    Map<String, Object> sourceMap = new HashMap<>();
	    sourceMap.put("field1", "value1");
	    sourceMap.put("field2", null);

	    ObjectMapper mapper = new ObjectMapper();
	    SearchHit hit1 = new SearchHit(1);
	    hit1.sourceRef(new BytesArray(mapper.writeValueAsBytes(sourceMap)));

	    SearchHits hits = new SearchHits(new SearchHit[]{hit1}, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);
	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(hits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	        .thenReturn(searchResponse);

	    PreviewDataRequestDTO requestDTO = new PreviewDataRequestDTO();
	    requestDTO.setNodeId(nodeId);
	    requestDTO.setPipelineId(pipelineId);
	    requestDTO.setSchemaName(schemaName);

	    ResponseDTO response = dataMapperServiceImpl.getPreviewData(requestDTO, 0, 10);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(1L, data.get(Constants.COUNT));
	    List<Map<String, Object>> previewData = (List<Map<String, Object>>) data.get(Constants.PREVIEW_DATA);

	    assertEquals(1, previewData.size());
	    Map<String, Object> resultMap = previewData.get(0);
	    assertEquals("value1", resultMap.get("field1"));
	    assertFalse(resultMap.containsKey("field2"));
	}

	@Test
	void getPreviewData_nodeConfigNotFound_throwsException() {

	    PreviewDataRequestDTO requestDTO = new PreviewDataRequestDTO();
	    requestDTO.setNodeId("nodeX");
	    requestDTO.setPipelineId("pipeX");
	    requestDTO.setSchemaName("schemaX");

	    CatsCustomException ex = assertThrows(CatsCustomException.class,
	        () -> dataMapperServiceImpl.getPreviewData(requestDTO, 0, 10));
	    assertEquals(CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), ex.getErrorCode());
	}

	@Test
	void getPreviewData_searchThrowsIOException_throwsElasticCustomException() throws IOException {
	    NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
	    nodeConfig.setSampleIndexName("sample_index");
	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(anyString(), anyString()))
	        .thenReturn(Optional.of(nodeConfig));

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	        .thenThrow(new IOException("ES is down"));

	    PreviewDataRequestDTO requestDTO = new PreviewDataRequestDTO();
	    requestDTO.setNodeId("node1");
	    requestDTO.setPipelineId("pipe1");
	    requestDTO.setSchemaName("schema1");

	    ElasticCustomException ex = assertThrows(ElasticCustomException.class,
	        () -> dataMapperServiceImpl.getPreviewData(requestDTO, 0, 10));
	    assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
	}

	@Test
	void getWarehouseIndexOverview_success() {
	    String pipelineId = "pipeline123";
	    int page = 0;
	    int size = 2;

	    Indices index1 = new Indices();
	    index1.setIndexName("index_1");
	    index1.setAlias("schema1");
	    index1.setCustom(true);
	    index1.setProcessDataInsert(true);

	    Indices index2 = new Indices();
	    index2.setIndexName("index_2");
	    index2.setAlias("schema2");
	    index2.setCustom(false);
	    index2.setProcessDataInsert(true);

	    Indices index3 = new Indices();
	    index3.setIndexName("index_3");
	    index3.setAlias("schema3");
	    index3.setCustom(true);
	    index3.setProcessDataInsert(false);

	    WarehouseIndexSetEntity warehouseIndexSet = new WarehouseIndexSetEntity();
	    warehouseIndexSet.setIndicesList(Arrays.asList(index1, index2, index3));

	    when(warehouseIndexSetRepository.findByPipelineId(pipelineId)).thenReturn(warehouseIndexSet);

	    ResponseDTO response = dataMapperServiceImpl.getWarehouseIndexOverview(pipelineId, page, size);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();

	    assertEquals(2, data.get(Constants.TOTAL_COUNT));

	    List<IndexOverviewResponseDTO> indices = (List<IndexOverviewResponseDTO>) data.get(Constants.INDICES);
	    assertEquals(2, indices.size());

	    assertEquals("index_1", indices.get(0).getIndexId());
	    assertEquals("schema1", indices.get(0).getSchemaName());
	    assertEquals(Constants.CUSTOM, indices.get(0).getSchemaType());

	    assertEquals("index_2", indices.get(1).getIndexId());
	    assertEquals("schema2", indices.get(1).getSchemaName());
	    assertEquals(Constants.MASTER, indices.get(1).getSchemaType());
	}

	@Test
	void getWarehouseIndexOverview_schemaNotFound() {
	    String pipelineId = "missing-pipeline";
	    when(warehouseIndexSetRepository.findByPipelineId(pipelineId)).thenReturn(null);

	    CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
	        dataMapperServiceImpl.getWarehouseIndexOverview(pipelineId, 0, 10)
	    );

	    assertEquals(CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getErrorCode(), exception.getErrorCode());
	}

	@Test
	void getSchemaHeaderDetails_validSchema_returnsHeaders() {
	    String schemaName = "schema_test";

	    HeaderList header1 = new HeaderList();
	    header1.setColumnName("col1");
	    header1.setDataType("string");
	    header1.setActive(true);
	    header1.setColumnDescription("description 1");

	    HeaderList header2 = new HeaderList();
	    header2.setColumnName("col2");
	    header2.setDataType("int");
	    header2.setActive(false);
	    header2.setColumnDescription("description 2");

	    SchemaDetailsMaster schemaDetailsMaster = new SchemaDetailsMaster();
	    schemaDetailsMaster.setHeaderList(List.of(header1, header2));

	    when(schemaDetailsMasterRepository.findBySchemaName(schemaName)).thenReturn(Optional.of(schemaDetailsMaster));

	    ResponseDTO response = dataMapperServiceImpl.getSchemaHeaderDetails(schemaName);

	    assertTrue(response.isSuccess());
	    Map<String, Object> responseMap = (Map<String, Object>) response.getData();

	    List<SchemaHeaderDetailsDTO> headerDetails = (List<SchemaHeaderDetailsDTO>) responseMap.get(Constants.SCHEMA_HEADERS_DETAIL);
	    assertEquals(2, headerDetails.size());

	    SchemaHeaderDetailsDTO dto1 = headerDetails.get(0);
	    assertEquals("col1", dto1.getColumnName());
	    assertEquals("string", dto1.getDataType());
	    assertTrue(dto1.isActive());
	    assertEquals("description 1", dto1.getColumnDescription());
	}

	@Test
	void getSchemaHeaderDetails_blankSchemaName_throwsException() {
	    CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
	        dataMapperServiceImpl.getSchemaHeaderDetails(" ")
	    );

	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	    assertEquals("invalid.request.parameters", exception.getErrorMsg());
	}

	@Test
	void getSchemaHeaderDetails_schemaNotFound_throwsException() {
	    String schemaName = "not_found";
	    when(schemaDetailsMasterRepository.findBySchemaName(schemaName)).thenReturn(Optional.empty());

	    CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
	        dataMapperServiceImpl.getSchemaHeaderDetails(schemaName)
	    );

	    assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
	    assertEquals(Constants.SCHEMA_DOSE_NOT_EXIST, exception.getErrorMsg());
	}

	@Test
	void getPreviewDataForWareHouse_success() throws IOException {
	    String nodeId = "node-1";
	    String pipelineId = "pipeline-1";
	    String schemaName = "test-schema";

	    NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
	    nodeConfig.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(nodeId, pipelineId))
	        .thenReturn(Optional.of(nodeConfig));

	    Map<String, Object> sourceMap = new HashMap<>();
	    sourceMap.put("field1", "value1");
	    sourceMap.put("field2", null);

	    SearchHit hit = mock(SearchHit.class);
	    when(hit.getSourceAsMap()).thenReturn(sourceMap);

	    SearchHits searchHits = new SearchHits(new SearchHit[]{hit}, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	        .thenReturn(searchResponse);

	    WarehousePreviewData dto = new WarehousePreviewData();
	    dto.setPipelineId(pipelineId);
	    dto.setPreviousNodeId(nodeId);
	    dto.setSchemaName(schemaName);

	    ResponseDTO response = dataMapperServiceImpl.getPreviewDataForWareHouse(dto, 0, 10);

	    assertTrue(response.isSuccess());
	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(1L, data.get(Constants.COUNT));
	    List<Map<String, Object>> previewData = (List<Map<String, Object>>) data.get(Constants.PREVIEW_DATA);
	    assertEquals(1, previewData.size());
	    assertEquals("value1", previewData.get(0).get("field1"));
	    assertFalse(previewData.get(0).containsKey("field2"));
	}


	@Test
	void getPreviewDataForWareHouse_nodeNotFound_throwsException() {
	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(anyString(), anyString()))
	        .thenReturn(Optional.empty());

	    WarehousePreviewData dto = new WarehousePreviewData();
	    dto.setPipelineId("pipe");
	    dto.setPreviousNodeId("node");
	    dto.setSchemaName("schema");

	    CatsCustomException ex = assertThrows(CatsCustomException.class, () ->
	        dataMapperServiceImpl.getPreviewDataForWareHouse(dto, 0, 10)
	    );

	    assertEquals(CatExceptionMessageEnum.DATA_NOT_FOUND.getErrorCode(), ex.getErrorCode());
	}

	@Test
	void getPreviewDataForWareHouse_elasticThrowsIOException_throwsElasticCustomException() throws IOException {
	    NodeConfigurationDataEntity config = new NodeConfigurationDataEntity();
	    config.setSampleIndexName("sample_index");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId(anyString(), anyString()))
	        .thenReturn(Optional.of(config));

	    lenient(). when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	        .thenThrow(new IOException("ES down"));

	    WarehousePreviewData dto = new WarehousePreviewData();
	    dto.setPipelineId("pipe");
	    dto.setPreviousNodeId("node");
	    dto.setSchemaName("schema");

	    ElasticCustomException ex = assertThrows(ElasticCustomException.class, () ->
	        dataMapperServiceImpl.getPreviewDataForWareHouse(dto, 0, 10)
	    );

	    assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
	}

	@Test
	void executeTransformationAndSave_success() throws IOException {
	    DataMapperDTO dto = new DataMapperDTO();
	    dto.setNodeId("node123");
	    dto.setPreviousNodeId("prevNode123");
	    dto.setPipelineId("pipeline123");

	    DataMapperDTO.SchemaInfoDTO schema = new DataMapperDTO.SchemaInfoDTO();
	    schema.setSchemaName("test_schema");

	    DataMapperDTO.HeaderInfoDTO headerInfo = new DataMapperDTO.HeaderInfoDTO();

	    DataMapperDTO.SourceHeaderDTO sourceHeader = new DataMapperDTO.SourceHeaderDTO();
	    sourceHeader.setSourceName("firstName");

	    DataMapperDTO.DestinationHeaderDTO destHeader = new DataMapperDTO.DestinationHeaderDTO();
	    destHeader.setDestinationName("fullName");

	    headerInfo.setSourceHeaders(List.of(sourceHeader));
	    headerInfo.setDestinationHeaders(List.of(destHeader));
	    headerInfo.setDataTransformation(null);

	    schema.setDataMappingInfo(List.of(headerInfo));
	    dto.setSchemas(List.of(schema));

	    NodeConfigurationDataEntity nodeConfigEntity = new NodeConfigurationDataEntity();
	    nodeConfigEntity.setSampleIndexName("source_index");

	    when(nodeConfigurationRepository.findByNodeIdAndPipelineId("prevNode123", "pipeline123"))
	        .thenReturn(Optional.of(nodeConfigEntity));

	    Map<String, Object> sourceDoc = new HashMap<>();
	    sourceDoc.put("firstName", "John");

	    SearchHit searchHit = mock(SearchHit.class);
	    when(searchHit.getSourceAsMap()).thenReturn(sourceDoc);

	    SearchHits searchHits = new SearchHits(new SearchHit[]{searchHit}, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);
	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);
	    when(searchResponse.getScrollId()).thenReturn("dummy-scroll-id");

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

	    SearchHits emptyHits = new SearchHits(new SearchHit[0], new TotalHits(0, TotalHits.Relation.EQUAL_TO), 1.0f);
	    SearchResponse emptyResponse = mock(SearchResponse.class);
	    when(emptyResponse.getHits()).thenReturn(emptyHits);
	    when(emptyResponse.getScrollId()).thenReturn("dummy-scroll-id");
	    when(restHighLevelClient.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(emptyResponse);

	    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
	    when(restHighLevelClient.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);

	    BulkResponse bulkResponse = mock(BulkResponse.class);
	    when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);

	    String resultIndexName = dataMapperServiceImpl.executeTransformationAndSave(dto);

	    assertNotNull(resultIndexName);
	    assertTrue(resultIndexName.contains("node123_"));
	}

	@Test
	void saveMasterShema_success_withReflection() throws Exception {
		 RetentionPolicyDTO retentionPolicyDTO = new RetentionPolicyDTO();
		    retentionPolicyDTO.setWarehouseIndex(true);
		    elasticIndexUtilMock.when(() ->
		    ElasticIndexUtil.checkAndCreateIndex(
		        anyString(),
		        anyString(),
		        any(RetentionPolicyDTO.class)
		    )
		).thenReturn(true);


	    Method method = DataMapperServiceImpl.class.getDeclaredMethod("saveMasterShema", String.class);
	    method.setAccessible(true);

	    String result = (String) method.invoke(dataMapperServiceImpl, "MySchema");
	    assertNotNull(result);
	}
	
	@Test
    void executeTransformationAndSave_shouldThrow_WhenNodeConfigMissing() throws Exception {
        DataMapperDTO dto = new DataMapperDTO();
        dto.setPreviousNodeId("prev1");
        dto.setPipelineId("pipe1");
        dto.setNodeId("nodeX");

        when(nodeConfigurationRepository
                .findByNodeIdAndPipelineId("prev1", "pipe1"))
                .thenReturn(Optional.empty());

        CatsCustomException ex = assertThrows(CatsCustomException.class,
                () -> dataMapperServiceImpl.executeTransformationAndSave(dto));

        assertEquals("node.id.error", ex.getErrorMsg());
    }
	
	@Test
    void getSchemaHeder_validSchema_returnsHeaderList() {
        String schemaName = "SCHEMA1";

        HeaderList h1 = new HeaderList();
        h1.setColumnName("col1");

        HeaderList h2 = new HeaderList();
        h2.setColumnName("col2");

        SchemaDetailsMaster master = new SchemaDetailsMaster();
        master.setHeaderList(List.of(h1, h2));

        when(schemaDetailsMasterRepository.findBySchemaName(schemaName))
                .thenReturn(Optional.of(master));

        ResponseDTO response = dataMapperServiceImpl.getSchemaHeder(schemaName);

        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(List.of("col1", "col2"), data.get("header"));
    }
	
	@Test
    void getSchemaHeder_blankSchema_throwsException() {
        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataMapperServiceImpl.getSchemaHeder("   ")
        );
        assertEquals("invalid.request.parameters", ex.getErrorMsg());
    }
	
	@Test
    void getSchemaHeder_schemaNotFound_throwsException() {
        String schemaName = "UNKNOWN";

        when(schemaDetailsMasterRepository.findBySchemaName(schemaName))
                .thenReturn(Optional.empty());

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataMapperServiceImpl.getSchemaHeder(schemaName)
        );

        assertEquals(Constants.SCHEMA_DOSE_NOT_EXIST, ex.getErrorMsg());
    }
	
//	@Test
    void getListSchemaHeder_validSchemas_returnsMergedHeaders() {

        ListOfSchemaDTO request = new ListOfSchemaDTO();
        request.setSchemaName(List.of("SCHEMA1", "SCHEMA2"));

        HeaderList h1 = new HeaderList(); h1.setColumnName("col1");
        HeaderList h2 = new HeaderList(); h2.setColumnName("col2");

        SchemaDetailsMaster s1 = new SchemaDetailsMaster();
        s1.setHeaderList(List.of(h1));

        SchemaDetailsMaster s2 = new SchemaDetailsMaster();
        s2.setHeaderList(List.of(h2));

        when(schemaDetailsMasterRepository.findAllBySchemaNameIn(request.getSchemaName()))
                .thenReturn(List.of(s1, s2));

        ResponseDTO response = dataMapperServiceImpl.getListSchemaHeder(request);

        assertTrue(response.isSuccess());
        Map<String, Object> data = (Map<String, Object>) response.getData();
        assertEquals(List.of("col1", "col2"), data.get("header"));
    }
	
	@Test
    void getListSchemaHeder_nullInput_throwsException() {
        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataMapperServiceImpl.getListSchemaHeder(null)
        );
        assertEquals("invalid.request.parameters", ex.getErrorMsg());
    }
	
	@Test
    void getListSchemaHeder_emptyList_throwsException() {
        ListOfSchemaDTO req = new ListOfSchemaDTO();
        req.setSchemaName(List.of()); // empty list

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataMapperServiceImpl.getListSchemaHeder(req)
        );

        assertEquals("invalid.request.parameters", ex.getErrorMsg());
    }
	
	@Test
    void createWarehouseSchema_shouldFallbackToMasterSchema_WhenSaveMasterReturnsNull() {

        WareHouseIndexRequestDTO dto = new WareHouseIndexRequestDTO();
        dto.setConnectionId("conn1");
        dto.setPipelineId("pipe1");
        dto.setWarehouseId("WH1");
        dto.setNodeId("nodeB");

        WareHouseIndexRequestDTO.Indices schema = new WareHouseIndexRequestDTO.Indices();
        schema.setSchemaName("mySchema");
        schema.setCustom(true);
        schema.setProcessDataInsert(true);
        dto.setSchemas(List.of(schema));

        Mockito.when(warehouseIndexSetRepository.findByPipelineId("pipe1"))
                .thenReturn(null);

        MasterSchemaEntity masterEntity = new MasterSchemaEntity();
        masterEntity.setIndexName("fallback-index");
        Mockito.when(masterSchemaRepository.findByFriendlyName("myschema"))
                .thenReturn(Optional.of(masterEntity));

        Mockito.when(nodeConfigurationRepository.findByNodeId("nodeB"))
                .thenReturn(Optional.empty());

        ResponseDTO response = dataMapperServiceImpl.createWarehouseSchema(dto);

        assertTrue(response.isSuccess());
    }
	
	@Test
    void availableSchemasForSelection_shouldThrow_WhenSchemaInfoListEmpty() {

        AvailableSchemasDTO dto = new AvailableSchemasDTO();
        dto.setPreviousNodeId("node-1");
        dto.setPipelineId("pipe-1");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        DataMapperEntity dataMapperEntity = new DataMapperEntity();
        dataMapperEntity.setSchemas(Collections.emptyList()); // EMPTY_LIST

        nodeConfig.setDataMapperEntity(dataMapperEntity);
        nodeConfig.setClassificationV2Entity(null);

        Mockito.when(nodeConfigurationRepository
                .findByNodeIdAndPipelineId(dto.getPreviousNodeId(), dto.getPipelineId()))
                .thenReturn(Optional.of(nodeConfig));

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataMapperServiceImpl.availableSchemasForSelection(dto)
        );

        assertEquals(CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getErrorCode(), ex.getErrorCode());
    }


    @Test
    void availableSchemasForSelection_shouldReturnSchemas_WhenDataMapperEntityHasData() {

        AvailableSchemasDTO dto = new AvailableSchemasDTO();
        dto.setPreviousNodeId("node-1");
        dto.setPipelineId("pipe-1");
        dto.setSearchKey("log");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();

        DataMapperEntity dataMapperEntity = new DataMapperEntity();
        SchemaInfo s1 = new SchemaInfo("log_schema1", "SampleDesc", false, false, "SampleMapperName1", null);
        SchemaInfo s2 = new SchemaInfo("log_schema2", "SampleDesc", false, false, "SampleMapperName2", null);

        dataMapperEntity.setSchemas(List.of(s1, s2));

        nodeConfig.setDataMapperEntity(dataMapperEntity);
        nodeConfig.setClassificationV2Entity(null);

        Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(dto.getPreviousNodeId(), dto.getPipelineId()))
                .thenReturn(Optional.of(nodeConfig));

        MasterSchemaEntity master = new MasterSchemaEntity();
        master.setIndexName("index-log");

        Mockito.when(masterSchemaRepository.findByFriendlyName("log_schema1"))
                .thenReturn(Optional.of(master));

        Mockito.when(masterSchemaRepository.findByFriendlyName("log_schema2"))
                .thenReturn(Optional.empty());

        ResponseDTO responseDTO = dataMapperServiceImpl.availableSchemasForSelection(dto);

        List<?> data = (List<?>) responseDTO.getData();

        assertEquals(2, data.size());

        AvailableSchemasResponseDTO r1 = (AvailableSchemasResponseDTO) data.get(0);
        AvailableSchemasResponseDTO r2 = (AvailableSchemasResponseDTO) data.get(1);

        assertEquals("log_schema1", r1.getSchemaName());
        assertFalse(r1.isCustom());
        assertEquals("index-log", r1.getIndexName());

        assertEquals("log_schema2", r2.getSchemaName());
        assertTrue(r2.isCustom());
        assertNull(r2.getIndexName());
    }


    @Test
    void availableSchemasForSelection_shouldThrow_WhenClassificationSchemasEmpty() {

        AvailableSchemasDTO dto = new AvailableSchemasDTO();
        dto.setPreviousNodeId("node-1");
        dto.setPipelineId("pipe-1");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setDataMapperEntity(null);

        ClassificationV2Entity classification = new ClassificationV2Entity();
        classification.setSelectedSchemas(Collections.emptyList());

        nodeConfig.setClassificationV2Entity(classification);

        Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(dto.getPreviousNodeId(), dto.getPipelineId()))
                .thenReturn(Optional.of(nodeConfig));

        CatsCustomException ex = assertThrows(
                CatsCustomException.class,
                () -> dataMapperServiceImpl.availableSchemasForSelection(dto)
        );

        assertEquals(CatExceptionMessageEnum.SCHEMA_INFO_NOT_FOUND.getErrorCode(), ex.getErrorCode());
    }


    @Test
    void availableSchemasForSelection_shouldReturnSchemasFromClassification() {

        AvailableSchemasDTO dto = new AvailableSchemasDTO();
        dto.setPreviousNodeId("node-1");
        dto.setPipelineId("pipe-1");

        NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
        nodeConfig.setDataMapperEntity(null);

        ClassificationV2Entity.Schema schema = new ClassificationV2Entity.Schema();
        schema.setSchemaId("schema-id-123");
        schema.setSchemaName("my_schema_cs");

        ClassificationV2Entity classEntity = new ClassificationV2Entity();
        classEntity.setSelectedSchemas(List.of(schema));

        nodeConfig.setClassificationV2Entity(classEntity);

        Mockito.when(nodeConfigurationRepository.findByNodeIdAndPipelineId(dto.getPreviousNodeId(), dto.getPipelineId()))
                .thenReturn(Optional.of(nodeConfig));

        ResponseDTO response = dataMapperServiceImpl.availableSchemasForSelection(dto);

        List<?> list = (List<?>) response.getData();

        assertEquals(1, list.size());

        AvailableSchemasResponseDTO item = (AvailableSchemasResponseDTO) list.get(0);

        assertEquals("my_schema_cs", item.getSchemaName());
        assertTrue(item.isCustom());
        assertEquals("schema-id-123", item.getIndexName());
    }

}
