//package com.in2it.cats.adapter.serviceImpl;
//
//import static org.junit.Assert.assertEquals;
//import static org.junit.Assert.assertNotNull;
//import static org.junit.Assert.assertTrue;
//import static org.junit.Assert.fail;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.ArgumentMatchers.eq;
//import static org.mockito.Mockito.doNothing;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//import org.elasticsearch.action.search.SearchRequest;
//import org.elasticsearch.action.search.SearchResponse;
//import org.elasticsearch.client.RequestOptions;
//import org.elasticsearch.client.RestHighLevelClient;
//import org.elasticsearch.search.SearchHit;
//import org.elasticsearch.search.aggregations.Aggregations;
//import org.elasticsearch.search.aggregations.bucket.histogram.ParsedDateHistogram;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.HttpStatus;
//import org.springframework.test.context.ContextConfiguration;
//
//import com.in2it.cats.adapter.constant.Constants;
//import com.in2it.cats.adapter.dto.GraphDetailsDTO;
//import com.in2it.cats.adapter.dto.GraphsSpecificDTO;
//import com.in2it.cats.adapter.dto.ResponseDTO;
//import com.in2it.cats.adapter.dto.WorkStationSearchQueryDTO;
//import com.in2it.cats.adapter.dto.WorkStationSearchQueryDTO.Filter;
//import com.in2it.cats.adapter.entity.DataLakeCategoryMaster;
//import com.in2it.cats.adapter.entity.DataWarehouseMaster;
//import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
//import com.in2it.cats.adapter.entity.WarehouseIndexSet;
//import com.in2it.cats.adapter.entity.WorkStationSearchQueryEntity;
//import com.in2it.cats.adapter.entity.WorkStationSearchQueryEntity.ElasticSearchFilter;
//import com.in2it.cats.adapter.entity.WorkStationSearchQueryEntity.ElasticSearchFilterGroup;
//import com.in2it.cats.adapter.entity.WorkStationSearchQueryEntity.ElasticSearchFilterGroup.LogicalEnum;
//import com.in2it.cats.adapter.exception.CatsCustomException;
//import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
//import com.in2it.cats.adapter.repo.DataWarehouseMasterRepository;
//import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
//import com.in2it.cats.adapter.repo.PipelineRepository;
//import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
//import com.in2it.cats.adapter.repo.WorkStationRepository;
//
//@SpringBootTest
//@ContextConfiguration(classes = WorkStationServiceTest.class)
//public class WorkStationServiceTest {
//
//	@InjectMocks
//	WorkStationServiceImpl workStationService;
//	@Mock
//	WorkStationRepository workStationRepository;
//
//	@Mock
//	RestHighLevelClient restHighLevelClient;
//
//	@Mock
//	MappingOfIndexRepository mappingOfIndexRepository;
//
//	@Mock
//	WarehouseIndexSetRepository warehouseIndexSetRepository;
//
//	@Mock
//	PipelineRepository pipelineRepository;
//
//	@Mock
//	DataWarehouseMasterRepository dataWarehouseMasterRepository;
//
//	@Mock
//	DataLakeCategoryMasterRepository dataLakeCategoryMasterRepository;
//
//	@Test
//	public void testSaveSearchQuery()
//	{
//
//
//		Filter filter1 = new Filter();
//		filter1.setField("field-1");
//		filter1.setValue("value-1");
//		Filter filter2 = new Filter();
//		filter2.setField("field-2");
//		filter2.setValue("value-2");
//		List<Filter> filters = Arrays.asList(filter1, filter2);
//		WorkStationSearchQueryDTO workStationSearch1 = new WorkStationSearchQueryDTO();
//		workStationSearch1.setMessage("message");
////		workStationSearch1.setLogical(WorkStationSearchQueryEntity.ElasticSearchFilterGroup.LogicalEnum.AND);
//		workStationSearch1.setLogical(com.in2it.cats.adapter.enums.LogicalEnum.AND);
//		workStationSearch1.setFilters(filters);
//		workStationSearch1.setGroups(new ArrayList<>());
//		WorkStationSearchQueryDTO workStationSearch2 = new WorkStationSearchQueryDTO();
//		workStationSearch1.setMessage("message");
////		workStationSearch1.setLogical(WorkStationSearchQueryEntity.ElasticSearchFilterGroup.LogicalEnum.AND);
//		workStationSearch1.setLogical(com.in2it.cats.adapter.enums.LogicalEnum.AND);
//		workStationSearch1.setFilters(filters);
//		workStationSearch1.setGroups(Arrays.asList(workStationSearch1));
//
//		List<WorkStationSearchQueryDTO> groups;
//		WorkStationSearchQueryDTO workStationSearchQueryDTO = new WorkStationSearchQueryDTO();
//		workStationSearchQueryDTO.setMessage("message");
////		workStationSearchQueryDTO.setLogical(WorkStationSearchQueryEntity.ElasticSearchFilterGroup.LogicalEnum.AND);
//		workStationSearchQueryDTO.setLogical(com.in2it.cats.adapter.enums.LogicalEnum.AND);
//		workStationSearchQueryDTO.setFilters(filters);
//		workStationSearchQueryDTO.setGroups(Arrays.asList(workStationSearch1, workStationSearch2));
//		ResponseDTO response = workStationService.saveSearchQuery(workStationSearchQueryDTO);
//		assertTrue(response.isSuccess());
//		assertEquals("Query save successfully", ((Map<String, String>)response.getData()).get(Constants.MESSAGE));
//	}
//
//
//	//@Test
////	/*public void testGetDataBySourceIdForGraphicalRepresentation() throws IOException {
//
////	//@Test
////	public void testGetDataBySourceIdForGraphicalRepresentation() throws IOException {
//
////	    GraphsSpecificDTO requestData = new GraphsSpecificDTO();
////	    requestData.setDataLakeIds(Arrays.asList("dataLakeId1"));
////	    requestData.setDateLakeIndexNames(Arrays.asList("index1"));
////	    requestData.setDataWarehouseIds(Arrays.asList("warehouseId1"));
////	    requestData.setDateWarehouseIndexNames(Arrays.asList("index2"));
////	    requestData.setStartTime("2025-01-01T00:00:00");
////	    requestData.setEndTime("2025-01-01T23:59:59");
////	    requestData.setKey("key1");
////
////	    Integer interval = 30;
////
////	    MappingOfIndexEntity mappingEntity = new MappingOfIndexEntity();
////	    mappingEntity.setDataLakeId("dataLakeId1");
//
//////	    mappingEntity.setIndexAndSavedIndexMapping(new HashMap<>() {{
//////	        put("index1", "index1");  // Simulate matching index
//////	    }});
//
////	  //  mappingEntity.setIndexAndSavedIndexMapping(new HashMap<>() {{
//////put("index1", "index1");  // Simulate matching index
////	  //  }});
//
////	    mappingEntity.setMappingIndexWithTopics(new HashMap<>() {{
//////	        put("topic1", new ArrayList<String>());
////	    }});
////
////	    List<MappingOfIndexEntity> mockMappingList = Arrays.asList(mappingEntity);
////	    when(mappingOfIndexRepository.findAll()).thenReturn(mockMappingList);
////
////	    WarehouseIndexSet warehouseEntity = new WarehouseIndexSet();
////	    warehouseEntity.setWarehouseId("warehouseId1");
//////	    warehouseEntity.setIndexName("index2");  // Simulate matching index
////	    List<WarehouseIndexSet> mockWarehouseList = Arrays.asList(warehouseEntity);
////	    when(warehouseIndexSetRepository.findAll()).thenReturn(mockWarehouseList);
////
////	    GraphDetailsDTO graphDetailsDTO = new GraphDetailsDTO();
////	    graphDetailsDTO.setCount(0);
////	    graphDetailsDTO.setOriginalTimeFormat("OriginalTimeFormate");
////	    graphDetailsDTO.setTimestamp(0);
////	    List<GraphDetailsDTO> mockGraphDetailsList = new ArrayList<>();
////	    mockGraphDetailsList.add(graphDetailsDTO);
////
////	    SearchResponse searchResponse = mock(org.elasticsearch.action.search.SearchResponse.class);
////	    RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
////	    org.elasticsearch.action.search.SearchRequest searchRequest = mock(org.elasticsearch.action.search.SearchRequest.class);
////	    ParsedDateHistogram parsedDateHistogram = mock(ParsedDateHistogram.class);
////	    when(restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT)).thenReturn(searchResponse);
////	    Aggregations aggregations = mock(Aggregations.class);
////
////	    when(searchResponse.getAggregations()).thenReturn(aggregations);
////	    when(searchResponse.getAggregations().get(anyString())).thenReturn(parsedDateHistogram);
////
////	    List<GraphDetailsDTO> result = workStationService.getDataBySourceIdForGraphicalRepresentation(requestData, interval);
////
////	    assertNotNull(result);
////
////	    assertEquals(0, result.size());
//
////	}*/
//
////	}
//
//
//	//@Test
////	public void testGetDataLakeIndex() {
////
////		List<String> dataWareHouseIds = new ArrayList<>();
////		dataWareHouseIds.add("dataWareHouseId-1");
////		dataWareHouseIds.add("dataWareHouseId-2");
////		dataWareHouseIds.add("dataWareHouseId-3");
////		List<WarehouseIndexSet> warehouseIndexSets = new ArrayList<>();
////		WarehouseIndexSet warehouseIndexSet = new WarehouseIndexSet();
////		warehouseIndexSet.setId("id");
//////		warehouseIndexSet.setIndexName("index-1");
////		warehouseIndexSet.setIndexPrefix("prefix");
////		warehouseIndexSet.setMaxSegments(0);
////		warehouseIndexSet.setNodeId("node_id");
////		warehouseIndexSet.setPipeline_id("pip_11");
////		warehouseIndexSet.setRefresh_interval(0);
////		warehouseIndexSet.setReplicas(0);
////		warehouseIndexSet.setShards(0);
////		warehouseIndexSet.setWarehouseId("warehouse_id");
////		warehouseIndexSet.setCreatedAt(LocalDateTime.now());
////		warehouseIndexSets.add(warehouseIndexSet);
////
////		List<DataWarehouseMaster> dataWarehouseMasters = new ArrayList<>();
////		DataWarehouseMaster dataWarehouse = new DataWarehouseMaster();
////		dataWarehouse.setId("id");
////		dataWarehouse.setCategory("category");
////		dataWarehouse.setIcon("icon");
////		dataWarehouse.setTitle("title");
////		dataWarehouse.setType("type");
////		dataWarehouseMasters.add(dataWarehouse);
////
////		when(warehouseIndexSetRepository.findAllByWarehouseId(dataWareHouseIds)).thenReturn(warehouseIndexSets);
////		when(dataWarehouseMasterRepository.findAllById(dataWareHouseIds)).thenReturn(dataWarehouseMasters);
////		ResponseDTO response = workStationService.getDataLakeIndex(dataWareHouseIds);
////		assertTrue(response.isSuccess());
////
////	}
//
//	 @Test
//	    public void testGetDataByIndexNameAndLogId_Success() throws IOException {
//	        String indexName = "logs";
//	        String logId = "log123";
//
//	        SearchResponse searchResponse = mock(SearchResponse.class);
//	        SearchHit searchHit = mock(SearchHit.class);
//
//	        Map<String, Object> hitData = new HashMap<>();
//	        hitData.put("key1", "value1");
//	        hitData.put("key2", "value2");
//
//	        when(searchHit.getSourceAsMap()).thenReturn(hitData);
//	        when(searchResponse.getHits()).thenReturn(new org.elasticsearch.search.SearchHits(new SearchHit[] { searchHit }, null, 1.0f));
//	        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);
//
//	        ResponseDTO response = workStationService.getDataByIndexNameAndLogId(indexName, logId);
//
//	        assertNotNull(response);
//	        assertTrue(response.isSuccess());
//	        assertEquals(hitData, response.getData());
//	    }
//
//	    //@Test
//	    public void testGetDataByIndexNameAndLogId_IOException() throws IOException {
//	        String indexName = "logs";
//	        String logId = "log123";
//
//	        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
//	            .thenThrow(new IOException("Error fetching logs"));
//
//	        try {
//	        	workStationService.getDataByIndexNameAndLogId(indexName, logId);
//	            fail("Expected exception to be thrown");
//	        } catch (CatsCustomException e) {
//	            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.toString(), e.getErrorCode());
//	        }
//	    }
//
//
//	  //  @Test
//	    public void testGetDataLakeIndexDropDown_Success() {
//	        List<String> dataLakeIds = Arrays.asList("id1", "id2");
//
//	        String[] encryption = new String[]{"encryption-1", "encryption-2", "encryption-3", "encryption-4", "encryption-5"};
//	        List<String> encryptionList = Arrays.asList("encryption-1", "encryption-2", "encryption-3", "encryption-4", "encryption-5");
//
//	        DataLakeCategoryMaster dataLakeCategoryMaster1 = new DataLakeCategoryMaster();
//	        dataLakeCategoryMaster1.setCategory("category-1");
//	        dataLakeCategoryMaster1.setIcon("icon-1");
//	        dataLakeCategoryMaster1.setId("id1");
//	        dataLakeCategoryMaster1.setTitle("title");
//	        dataLakeCategoryMaster1.setType("type");
//	        dataLakeCategoryMaster1.setEncryption(encryption);
//	        DataLakeCategoryMaster dataLakeCategoryMaster2 = new DataLakeCategoryMaster();
//	        dataLakeCategoryMaster2.setCategory("category-2");
//	        dataLakeCategoryMaster2.setIcon("icon-2");
//	        dataLakeCategoryMaster2.setId("id2");
//	        dataLakeCategoryMaster2.setTitle("title");
//	        dataLakeCategoryMaster2.setType("type");
//	        dataLakeCategoryMaster2.setEncryption(encryption);
//
//	        when(dataLakeCategoryMasterRepository.findById("id1")).thenReturn(Optional.of(dataLakeCategoryMaster1));
//	        when(dataLakeCategoryMasterRepository.findById("id2")).thenReturn(Optional.of(dataLakeCategoryMaster2));
//
//	        Map<String, List<String>> mappingIndexWithTopics = new HashMap<>();
//	        mappingIndexWithTopics.put("index1", Arrays.asList("topic_1","topic_2","topic_3"));
//	        mappingIndexWithTopics.put("index2", Arrays.asList("topic_4","topic_5","topic_6"));
//	        Map<String, String> indexAndSavedIndexMapping = new HashMap<>();
//	        indexAndSavedIndexMapping.put("index1","map1");
//	        indexAndSavedIndexMapping.put("index1","map2");
//	        indexAndSavedIndexMapping.put("index1","map3");
//	        indexAndSavedIndexMapping.put("index2","map4");
//	        indexAndSavedIndexMapping.put("index2","map5");
//	        indexAndSavedIndexMapping.put("index2","map6");
//
//	        MappingOfIndexEntity mapping1 = new MappingOfIndexEntity();
//	        mapping1.setAdapterId("adapter_id");
//	        mapping1.setConnectionId("connection_id");
//	        mapping1.setDataLakeCategory("dataLake");
//	        mapping1.setDataLakeEncryption(dataLakeIds);
//	        mapping1.setDataLakeId("dataLake_id");
//	        mapping1.setDataLakeTitle("dataLake_title");
//	        mapping1.setDataLakeType("dataLake_type");
//	        mapping1.setId("id1");
//	       // mapping1.setIndexAndSavedIndexMapping(indexAndSavedIndexMapping);
////	        mapping1.setMappingIndexWithTopics(mappingIndexWithTopics);
//
//	        MappingOfIndexEntity mapping2 = new MappingOfIndexEntity();
//	        mapping2.setAdapterId("adapter_id");
//	        mapping2.setConnectionId("connection_id");
//	        mapping2.setDataLakeCategory("dataLake");
//	        mapping2.setDataLakeEncryption(dataLakeIds);
//	        mapping2.setDataLakeId("dataLake_id");
//	        mapping2.setDataLakeTitle("dataLake_title");
//	        mapping2.setDataLakeType("dataLake_type");
//	        mapping2.setId("id2");
//	       // mapping2.setIndexAndSavedIndexMapping(indexAndSavedIndexMapping);
////	        mapping2.setMappingIndexWithTopics(mappingIndexWithTopics);
//
//	        when(mappingOfIndexRepository.findByDataLakeId("id1")).thenReturn(Arrays.asList(mapping1));
//	        when(mappingOfIndexRepository.findByDataLakeId("id2")).thenReturn(Arrays.asList(mapping2));
//
//	        List<LinkedHashMap<String, List<String>>> result = workStationService.getDataLakeIndexDropDown(dataLakeIds);
//
//	        assertNotNull(result);
//	        assertEquals(2, result.size());
//	    }
//
////	    @Test
////	    public void testGetDataLakeIndexDropDown_Success() {
////	        List<String> dataLakeIds = Arrays.asList("id1", "id2");
////
////	        String[] encryption = new String[]{"encryption-1", "encryption-2", "encryption-3", "encryption-4", "encryption-5"};
////	        List<String> encryptionList = Arrays.asList("encryption-1", "encryption-2", "encryption-3", "encryption-4", "encryption-5");
////
////	        DataLakeCategoryMaster dataLakeCategoryMaster1 = new DataLakeCategoryMaster();
////	        dataLakeCategoryMaster1.setCategory("category-1");
////	        dataLakeCategoryMaster1.setIcon("icon-1");
////	        dataLakeCategoryMaster1.setId("id1");
////	        dataLakeCategoryMaster1.setTitle("title");
////	        dataLakeCategoryMaster1.setType("type");
////	        dataLakeCategoryMaster1.setEncryption(encryption);
////	        DataLakeCategoryMaster dataLakeCategoryMaster2 = new DataLakeCategoryMaster();
////	        dataLakeCategoryMaster2.setCategory("category-2");
////	        dataLakeCategoryMaster2.setIcon("icon-2");
////	        dataLakeCategoryMaster2.setId("id2");
////	        dataLakeCategoryMaster2.setTitle("title");
////	        dataLakeCategoryMaster2.setType("type");
////	        dataLakeCategoryMaster2.setEncryption(encryption);
////
////	        when(dataLakeCategoryMasterRepository.findById("id1")).thenReturn(Optional.of(dataLakeCategoryMaster1));
////	        when(dataLakeCategoryMasterRepository.findById("id2")).thenReturn(Optional.of(dataLakeCategoryMaster2));
////
////	        Map<String, List<String>> mappingIndexWithTopics = new HashMap<>();
////	        mappingIndexWithTopics.put("index1", Arrays.asList("topic_1","topic_2","topic_3"));
////	        mappingIndexWithTopics.put("index2", Arrays.asList("topic_4","topic_5","topic_6"));
////	        Map<String, String> indexAndSavedIndexMapping = new HashMap<>();
////	        indexAndSavedIndexMapping.put("index1","map1");
////	        indexAndSavedIndexMapping.put("index1","map2");
////	        indexAndSavedIndexMapping.put("index1","map3");
////	        indexAndSavedIndexMapping.put("index2","map4");
////	        indexAndSavedIndexMapping.put("index2","map5");
////	        indexAndSavedIndexMapping.put("index2","map6");
////
////	        MappingOfIndexEntity mapping1 = new MappingOfIndexEntity();
////	        mapping1.setAdapterId("adapter_id");
////	        mapping1.setConnectionId("connection_id");
////	        mapping1.setDataLakeCategory("dataLake");
////	        mapping1.setDataLakeEncryption(dataLakeIds);
////	        mapping1.setDataLakeId("dataLake_id");
////	        mapping1.setDataLakeTitle("dataLake_title");
////	        mapping1.setDataLakeType("dataLake_type");
////	        mapping1.setId("id1");
////	       // mapping1.setIndexAndSavedIndexMapping(indexAndSavedIndexMapping);
//////	        mapping1.setMappingIndexWithTopics(mappingIndexWithTopics);
////
////	        MappingOfIndexEntity mapping2 = new MappingOfIndexEntity();
////	        mapping2.setAdapterId("adapter_id");
////	        mapping2.setConnectionId("connection_id");
////	        mapping2.setDataLakeCategory("dataLake");
////	        mapping2.setDataLakeEncryption(dataLakeIds);
////	        mapping2.setDataLakeId("dataLake_id");
////	        mapping2.setDataLakeTitle("dataLake_title");
////	        mapping2.setDataLakeType("dataLake_type");
////	        mapping2.setId("id2");
////	      //  mapping2.setIndexAndSavedIndexMapping(indexAndSavedIndexMapping);
//////	        mapping2.setMappingIndexWithTopics(mappingIndexWithTopics);
////
////	        when(mappingOfIndexRepository.findByDataLakeId("id1")).thenReturn(Arrays.asList(mapping1));
////	        when(mappingOfIndexRepository.findByDataLakeId("id2")).thenReturn(Arrays.asList(mapping2));
////
////	        List<LinkedHashMap<String, List<String>>> result = workStationService.getDataLakeIndexDropDown(dataLakeIds);
////
////	        assertNotNull(result);
////	        assertEquals(2, result.size());
////	    }
//
//
//	    @Test
//	    public void testGetDataLakeIndexDropDown_EmptyDataLake() {
//	        List<String> dataLakeIds = new ArrayList<>();
//
//	        List<LinkedHashMap<String, List<String>>> result = workStationService.getDataLakeIndexDropDown(dataLakeIds);
//
//	        assertNotNull(result);
//	        assertTrue(result.isEmpty());
//	        assertEquals(0 , result.size());
//	    }
//
//	    @Test
//	    public void testGetDataLakeIndexDropDown_NoCategoryFound() {
//	        List<String> dataLakeIds = Arrays.asList("lake1");
//
//	        when(dataLakeCategoryMasterRepository.findById("lake1")).thenReturn(Optional.empty());
//
//	        List<LinkedHashMap<String, List<String>>> result = workStationService.getDataLakeIndexDropDown(dataLakeIds);
//
//	        assertNotNull(result);
//	        assertEquals(1 , result.size());
//	    }
//
//	    @Test
//	    public void testGetDataLakeIndexDropDown_NoMappingsFound() {
//	        List<String> dataLakeIds = Arrays.asList("lake1");
//
//	        String[] encryption = new String[]{"encryption-1", "encryption-2", "encryption-3", "encryption-4", "encryption-5"};
//	        DataLakeCategoryMaster dataLakeCategoryMaster1 = new DataLakeCategoryMaster();
//	        dataLakeCategoryMaster1.setCategory("category-1");
//	        dataLakeCategoryMaster1.setIcon("icon-1");
//	        dataLakeCategoryMaster1.setId("id-1");
//	        dataLakeCategoryMaster1.setTitle("title");
//	        dataLakeCategoryMaster1.setType("type");
//	        dataLakeCategoryMaster1.setEncryption(encryption);
//	        when(dataLakeCategoryMasterRepository.findById("lake1")).thenReturn(Optional.of(dataLakeCategoryMaster1));
//
//	        when(mappingOfIndexRepository.findByDataLakeId("lake1")).thenReturn(Collections.emptyList());
//
//	        List<LinkedHashMap<String, List<String>>> result = workStationService.getDataLakeIndexDropDown(dataLakeIds);
//
//	        assertNotNull(result);
//	        assertEquals(1 , result.size());
//	    }
//
//	    @Test
//	    public void testGetAllWorkStation()
//	    {
//	    	int pageNumber=0;
//	    	int pageSize=1;
//
//	    	Pageable pageable = PageRequest.of(pageNumber, pageSize);
//			WorkStationSearchQueryEntity workStation = new WorkStationSearchQueryEntity();
//		    ElasticSearchFilterGroup elasticSearchGroup = new ElasticSearchFilterGroup();
//		    elasticSearchGroup.setLogical(LogicalEnum.AND);
//		    elasticSearchGroup.setGroups(Collections.emptyList());
//		    ElasticSearchFilter elasticSearchFilter = new ElasticSearchFilter();
//		    elasticSearchFilter.setField("field");
//		    elasticSearchFilter.setValue("value");
//
//			workStation.setFilters(elasticSearchGroup);
//			workStation.setId("id");
//			workStation.setMessage("message");
//			workStation.setCreatedDate(LocalDateTime.now().toString());
//			workStation.setUpdatedDate(LocalDateTime.now().toString());
//
//	        List<WorkStationSearchQueryEntity> pagedEntities = Arrays.asList(workStation);
//	        Page<WorkStationSearchQueryEntity> pagedData = new PageImpl<>(pagedEntities, pageable, pagedEntities.size());
//
//			when(workStationRepository.findAll(pageable)).thenReturn(pagedData);
//
//	    	Map<String,Object> response = workStationService.getAllWorkStation(pageNumber, pageSize);
//	    	List<WorkStationSearchQueryEntity> listWorkStation = (List<WorkStationSearchQueryEntity>) response.get(Constants.DATA_LAKE_GET_ALL_DATA);
//	    	assertNotNull(response);
//	    	assertEquals(1l, response.get(Constants.TOTAL_COUNT));
//	    	assertEquals(1, listWorkStation.size());
//	    	if(listWorkStation.size()>0)
//	    		assertEquals("id", listWorkStation.get(0).getId());
//
//
//		}
//
//	    @Test
//	    public void testDeleteWorkStation_Without_Exception()
//	    {
//	    	String workStationID = "id";
//
//			WorkStationSearchQueryEntity workStation = new WorkStationSearchQueryEntity();
//		    ElasticSearchFilterGroup elasticSearchGroup = new ElasticSearchFilterGroup();
//		    elasticSearchGroup.setLogical(LogicalEnum.AND);
//		    elasticSearchGroup.setGroups(Collections.emptyList());
//		    ElasticSearchFilter elasticSearchFilter = new ElasticSearchFilter();
//		    elasticSearchFilter.setField("field");
//		    elasticSearchFilter.setValue("value");
//
//			workStation.setFilters(elasticSearchGroup);
//			workStation.setId("id");
//			workStation.setMessage("message");
//			workStation.setCreatedDate(LocalDateTime.now().toString());
//			workStation.setUpdatedDate(LocalDateTime.now().toString());
//			when(workStationRepository.findById(workStationID)).thenReturn(Optional.of(workStation));
//			doNothing().when(workStationRepository).deleteById(workStationID);
//
//		    workStationRepository.deleteById(workStationID);
//
//			verify(workStationRepository).deleteById(workStationID);
//			String response = workStationService.deleteWorkStation(workStationID);
//			assertNotNull(response);
//			assertEquals("Work Station deleted successfully", response);
//
//		}
//
//
//	    @Test
//	    public void testDeleteWorkStation_With_Exception()
//	    {
//	    	String workStationID = "id";
//	    	 when(workStationRepository.findById(workStationID)).thenReturn(Optional.empty());
//
//	    	try {
//	    		workStationService.deleteWorkStation(workStationID);
//	    		fail("Expected exception to be thrown");
//	        } catch (CatsCustomException e) {
//	            assertEquals(HttpStatus.NOT_FOUND.toString(), e.getErrorCode());
//	        }
//
//
//	    }
//}
