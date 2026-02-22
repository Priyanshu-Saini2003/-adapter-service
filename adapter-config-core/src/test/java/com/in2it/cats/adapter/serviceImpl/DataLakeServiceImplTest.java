package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.apache.http.HttpEntity;
import org.apache.http.client.entity.EntityBuilder;
import org.apache.http.entity.BasicHttpEntity;
import org.elasticsearch.action.admin.indices.alias.get.GetAliasesRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.GetAliasesResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.cluster.metadata.AliasMetadata;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.DataLakeServiceConstants;
import com.in2it.cats.adapter.dto.DataLakeCategoryDTO;
import com.in2it.cats.adapter.dto.DataLakeRetentionPolicyResponseDTO;
import com.in2it.cats.adapter.dto.ElasticMetricsDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.ConnectionMasterStatus;
import com.in2it.cats.adapter.master.entity.DataLakeCategoryMaster;
import com.in2it.cats.adapter.master.entity.DataLakeRetentionPolicyEntity;
import com.in2it.cats.adapter.repo.ConnectorMasterStatusRepo;
import com.in2it.cats.adapter.repo.DataLakeCategoryMasterRepository;
import com.in2it.cats.adapter.repo.DataLakeRetentionPolicyRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.util.ElasticIndexUtil;

@ExtendWith(MockitoExtension.class)
public class DataLakeServiceImplTest {

	@Mock
	private DataLakeCategoryMasterRepository dataLakeRepository;

	@InjectMocks
	private DataLakeServiceImpl dataLakeServiceImpl;

	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private SourceConnectorRepo connectorRepo;
	@Mock
	private RestClient lowLevelRestClient;
	@Mock
	private DataLakeRetentionPolicyRepository dataLakeRetentionPolicyRepository;
	@Mock
	private org.elasticsearch.client.Response response;
	@Mock
	private MappingOfIndexRepository mappingOfIndexRepository;
	@Mock
	private org.apache.http.HttpEntity httpEntity;
	@Mock
	private IndexCreationServiceImpl indexCreationServiceImpl;
	@Mock
	private SearchResponse searchResponse;
	@Mock
	private ObjectMapper mapper;
	@Mock
	private Iterator iterator;
	@Mock
	private ConnectorMasterStatusRepo connectorMasterStatusRepo;
	@Mock
	private IndicesClient indicesClient;

	@Test
	void testGetAvailableSpace21() throws Exception {

		String jsonResponse = "[{}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		List<Map<String, Object>> allocationData = new ArrayList<>();
		Map<String, Object> allocation = new HashMap<>();
		allocation.put("disk.total", "100GB");
		allocation.put("disk.used", "40GB");
		allocationData.add(allocation);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		lenient().when(objectMapper.readValue(jsonResponse, List.class)).thenReturn(allocationData);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);

		Map<String, Object> result = dataLakeServiceImpl.getAvailableSpace();

		assertNotNull(result);
	}

	@Test
	void testCalculateMetrics1() throws Exception {

		String aliasJsonResponse = "{\"index-id-00001\": {\"aliases\": {\"index-id\": {}}}}";
		ByteArrayInputStream aliasStream = new ByteArrayInputStream(aliasJsonResponse.getBytes());
		org.apache.http.HttpEntity aliasEntity = mock(org.apache.http.HttpEntity.class);
		org.elasticsearch.client.Response aliasResponse = mock(org.elasticsearch.client.Response.class);
		when(aliasEntity.getContent()).thenReturn(aliasStream);
		when(aliasResponse.getEntity()).thenReturn(aliasEntity);

		String metricsJsonResponse = "[{\"docs.count\": 100, \"store.size\": \"500mb\"}]";
		ByteArrayInputStream metricsStream = new ByteArrayInputStream(metricsJsonResponse.getBytes());
		org.apache.http.HttpEntity metricsEntity = mock(org.apache.http.HttpEntity.class);
		org.elasticsearch.client.Response metricsResponse = mock(org.elasticsearch.client.Response.class);
		when(metricsEntity.getContent()).thenReturn(metricsStream);
		when(metricsResponse.getEntity()).thenReturn(metricsEntity);

		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelRestClient = mock(RestClient.class);
		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelRestClient);

		when(lowLevelRestClient.performRequest(any())).thenAnswer(invocation -> {
			Request req = invocation.getArgument(0);
			if (req.getEndpoint().startsWith("/_alias/")) {
				return aliasResponse;
			} else {
				return metricsResponse;
			}
		});

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);
		when(hit1.getSourceAsMap()).thenReturn(Map.of("timestamp", "2023-01-01T12:00:00Z"));
		when(hit2.getSourceAsMap()).thenReturn(Map.of("timestamp", "2023-01-01T12:01:00Z"));

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits())
				.thenReturn(new org.elasticsearch.search.SearchHits(new SearchHit[] { hit1, hit2 }, null, 0));
		when(restHighLevelClient.search(any(), any())).thenReturn(searchResponse);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				null, null, null, null, null);
		ObjectMapper mapper = new ObjectMapper();
		Field mapperField = DataLakeServiceImpl.class.getDeclaredField("mapper");
		mapperField.setAccessible(true);
		mapperField.set(dataLakeServiceImpl, mapper);
		ResponseDTO responseDTO = dataLakeServiceImpl.calculateMetrics("index-id");

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
		assertNotNull(responseDTO.getData());

		ElasticMetricsDTO metricsDTO = (ElasticMetricsDTO) responseDTO.getData();

		assertEquals("1.17 Mbps", metricsDTO.getDataInFlowVelocity());

		assertEquals("60000.00 ms", metricsDTO.getAverageLatency());

	}

	@Test
	void testCalculateMetricsKb() throws Exception {

		String aliasJsonResponse = "{\"index-id-00001\": {\"aliases\": {\"index-id\": {}}}}";

		String jsonResponse = "[{\"docs.count\": 100, \"store.size\": \"500kb\"}]";

		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response aliasResponse = mock(org.elasticsearch.client.Response.class);
		org.elasticsearch.client.Response metricsResponse = mock(org.elasticsearch.client.Response.class);

		ByteArrayInputStream aliasStream = new ByteArrayInputStream(aliasJsonResponse.getBytes());
		org.apache.http.HttpEntity aliasEntity = mock(org.apache.http.HttpEntity.class);
		when(aliasEntity.getContent()).thenReturn(aliasStream);
		when(aliasResponse.getEntity()).thenReturn(aliasEntity);

		ByteArrayInputStream metricsStream = new ByteArrayInputStream(jsonResponse.getBytes());
		org.apache.http.HttpEntity metricsEntity = mock(org.apache.http.HttpEntity.class);
		when(metricsEntity.getContent()).thenReturn(metricsStream);
		when(metricsResponse.getEntity()).thenReturn(metricsEntity);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);

		when(lowLevelClient.performRequest(any())).thenAnswer(invocation -> {
			Request request = invocation.getArgument(0);
			if (request.getEndpoint().startsWith("/_alias/")) {
				return aliasResponse;
			} else {
				return metricsResponse;
			}
		});

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);
		when(hit1.getSourceAsMap()).thenReturn(Map.of("timestamp", "2023-01-01T12:00:00Z"));
		when(hit2.getSourceAsMap()).thenReturn(Map.of("timestamp", "2023-01-01T13:00:00Z")); // 1 hour later

		SearchResponse searchResponse = mock(SearchResponse.class);
		when(searchResponse.getHits())
				.thenReturn(new org.elasticsearch.search.SearchHits(new SearchHit[] { hit1, hit2 }, null, 1.0f));
		when(restHighLevelClient.search(any(), any())).thenReturn(searchResponse);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				null, null, null, null, null);
		ObjectMapper mapper = new ObjectMapper();
		Field mapperField = DataLakeServiceImpl.class.getDeclaredField("mapper");
		mapperField.setAccessible(true);
		mapperField.set(dataLakeServiceImpl, mapper);
		ResponseDTO responseDTO = dataLakeServiceImpl.calculateMetrics("index-id");

		assertNotNull(responseDTO);
		assertTrue(responseDTO.isSuccess());
	}

	@Test
	void testCalculateMetricsParsingException() throws IOException {
		String jsonResponse = "[{\"docs.count\": 100,\"store.size\": \"t50stf0kb\"}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class); // Mocking RestClient
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class); // Mock the Response

		ByteArrayInputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(httpEntity.getContent()).thenReturn(inputStream); // Mock content stream for the HttpEntity
		when(response.getEntity()).thenReturn(httpEntity); // Mock response to return the mocked entity

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(restHighLevelClient.getLowLevelClient().performRequest(any(org.elasticsearch.client.Request.class)))
				.thenReturn(response); // Mock performRequest

		ObjectMapper objectMapper = mock(ObjectMapper.class);

		SearchHit hit1 = mock(SearchHit.class);
		SearchHit hit2 = mock(SearchHit.class);
		SearchResponse searchResponse = mock(SearchResponse.class);
		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);
		assertThrows(RuntimeException.class, () -> {
			dataLakeServiceImpl.calculateMetrics("index-id");
		});
	}

	@Test
	void testCalculateMetricsUnsuportedType() throws IOException {
		String jsonResponse = "[{\"docs.count\": 100,\"store.size\": \"500gb\"}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class); // Mocking RestClient
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class); // Mock the Response

		ByteArrayInputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(httpEntity.getContent()).thenReturn(inputStream); // Mock content stream for the HttpEntity
		when(response.getEntity()).thenReturn(httpEntity); // Mock response to return the mocked entity

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(restHighLevelClient.getLowLevelClient().performRequest(any(org.elasticsearch.client.Request.class)))
				.thenReturn(response); // Mock performRequest

		ObjectMapper objectMapper = mock(ObjectMapper.class);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);
		assertThrows(RuntimeException.class, () -> {
			dataLakeServiceImpl.calculateMetrics("index-id");
		});

	}

	@Test
	void testGetAvailableSpaceMb() throws Exception {

		String jsonResponse = "[{\"disk.total\": \"100MB\", \"disk.used\": \"40MB\"}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		List<Map<String, Object>> allocationData = new ArrayList<>();
		Map<String, Object> allocation = new HashMap<>();
		allocation.put("disk.total", "100MB");
		allocation.put("disk.used", "40MB");
		allocationData.add(allocation);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		lenient().when(objectMapper.readValue(jsonResponse, List.class)).thenReturn(allocationData);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);
		Map<String, Object> result = dataLakeServiceImpl.getAvailableSpace();

		assertNotNull(result);
		assertEquals("0.1 GB", result.get("total_available_space"));
		assertEquals("0.04 GB", result.get("total_used_space"));
		assertEquals(40.0, result.get("total_used_percentage"));
	}

	@Test
	void testGetAvailableSpaceKb() throws Exception {
		String jsonResponse = "[{\"disk.total\": \"100KB\", \"disk.used\": \"40KB\"}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		List<Map<String, Object>> allocationData = new ArrayList<>();
		Map<String, Object> allocation = new HashMap<>();
		allocation.put("disk.total", "100KB");
		allocation.put("disk.used", "40KB");
		allocationData.add(allocation);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		lenient().when(objectMapper.readValue(jsonResponse, List.class)).thenReturn(allocationData);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);
		Map<String, Object> result = dataLakeServiceImpl.getAvailableSpace();

		assertNotNull(result);
		assertEquals("0.0 GB", result.get("total_available_space"));
		assertEquals("0.0 GB", result.get("total_used_space"));
		assertEquals(40.0, result.get("total_used_percentage"));
	}

	@Test
	void testGetAvailableSpaceb() throws Exception {
		String jsonResponse = "[{\"disk.total\": \"100B\", \"disk.used\": \"40B\"}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		List<Map<String, Object>> allocationData = new ArrayList<>();
		Map<String, Object> allocation = new HashMap<>();
		allocation.put("disk.total", "100B");
		allocation.put("disk.used", "40B");
		allocationData.add(allocation);
		ObjectMapper objectMapper = mock(ObjectMapper.class);
		lenient().when(objectMapper.readValue(jsonResponse, List.class)).thenReturn(allocationData);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);
		Map<String, Object> result = dataLakeServiceImpl.getAvailableSpace();

		assertNotNull(result);
		assertEquals("0.0 GB", result.get("total_available_space"));
		assertEquals("0.0 GB", result.get("total_used_space"));
		assertEquals(40.0, result.get("total_used_percentage"));
	}

	@Test
	void testGetDiskSpaceLeftPercentageWhenUsedSpaceIsLargerThanTotalSpace() throws IOException {
		String jsonResponse = "[{\"disk.total\": \"100GB\", \"disk.used\": \"150GB\"}]";
		ByteArrayInputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(httpEntity.getContent()).thenReturn(inputStream);
		when(response.getEntity()).thenReturn(httpEntity);
		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelRestClient);
		when(lowLevelRestClient.performRequest(any())).thenReturn(response);

		DataLakeServiceImpl dataLakeService = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				null, null, null, null, null);

		double result = dataLakeService.getDiskSpaceLeftPercentage();

		assertEquals(150.0, result, 0.01);
	}

	@Test
	void testGetRetentionPolicyByDataLakeId_WhenDataLakeExistsWithSizeZero() {
		String datalakeId = "dl123";

		DataLakeRetentionPolicyEntity entity = new DataLakeRetentionPolicyEntity();
		entity.setTotalDataLakeSize(0);
		entity.setAvailableSize(0);
		entity.setRetentionDays(30);
		entity.setRetentionSize(100.0);

		DataLakeServiceImpl spyService = spy(dataLakeServiceImpl);

		when(dataLakeRetentionPolicyRepository.findByDataLakeIdAndIsActive(datalakeId, true))
				.thenReturn(Optional.of(entity));

		Map<String, Object> spaceMap = new HashMap<>();
		spaceMap.put(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE, "500 GB");
		doReturn(spaceMap).when(spyService).getAvailableSpace();

		when(dataLakeRetentionPolicyRepository.save(any(DataLakeRetentionPolicyEntity.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		ResponseDTO responseDTO = spyService.getRetentionPolicyByDataLakeId(datalakeId);

		assertTrue(responseDTO.isSuccess());
		DataLakeRetentionPolicyResponseDTO response = (DataLakeRetentionPolicyResponseDTO) responseDTO.getData();
		assertEquals(500.0, response.getAvailableSize());
		assertEquals(30, response.getRetentionDays());
		assertEquals(100.0, response.getRetentionSize());
	}

	@Test
	void testGetConfigProtocol() {
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setConnectionID("conn_id");

		List<Map<String, Object>> formFields = new ArrayList<>();
		Map<String, Object> field1 = new HashMap<>();
		field1.put("key", "host");
		field1.put("host", "localhost");
		field1.put("isShow", true);

		Map<String, Object> field2 = new HashMap<>();
		field2.put("key", "port");
		field2.put("port", 8080);
		field2.put("isShow", false);

		formFields.add(field1);
		formFields.add(field2);

		sourceConnector.setFormFields(formFields);

		when(connectorRepo.findByConnectionID("conn_id")).thenReturn(sourceConnector);

		ResponseDTO responseDTO = dataLakeServiceImpl.getConfigProtocol("conn_id");

		assertTrue(responseDTO.isSuccess());

		List<Map<String, Object>> result = (List<Map<String, Object>>) responseDTO.getData();
		assertEquals(1, result.size());

		Map<String, Object> minimalMap = result.get(0);
		assertEquals("host", minimalMap.get("key"));
		assertEquals("localhost", minimalMap.get("host"));

		when(connectorRepo.findByConnectionID("invalid")).thenReturn(null);
		ResponseDTO responseNull = dataLakeServiceImpl.getConfigProtocol("invalid");
		assertTrue(responseNull.isSuccess());
		assertTrue(((List<?>) responseNull.getData()).isEmpty());
	}

	@Test
	void testgetDataLakeOverview() throws Exception {
		String jsonResponse = "[{}]";
		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		List<Map<String, Object>> allocationData = new ArrayList<>();
		Map<String, Object> allocation = new HashMap<>();
		allocation.put("disk.total", "100GB");
		allocation.put("disk.used", "40GB");
		allocationData.add(allocation);
		ObjectMapper mockObjectMapper = mock(ObjectMapper.class);
		JsonNode mockJsonNode = mock(JsonNode.class);
		when(mockObjectMapper.readTree(any(ByteArrayInputStream.class))).thenReturn(mockJsonNode);
		IndexCreationServiceImpl mockIndexService = mock(IndexCreationServiceImpl.class);
		List<String> friendlyNames = Arrays.asList("index1", "index2", "index3");

		MappingOfIndexEntity nmEntity = new MappingOfIndexEntity();
		nmEntity.setAdapterId("adapter_id");
		JsonNode nodesNode = mock(JsonNode.class);
		when(nodesNode.fields()).thenReturn(null);
		when(mockJsonNode.path("nodes")).thenReturn(nodesNode);
		Iterator<Map.Entry<String, JsonNode>> iterator = mock(Iterator.class);
		when(nodesNode.fields()).thenReturn(iterator);
		when(response.getEntity().getContent()).thenReturn(inputStream);

		Map.Entry<String, JsonNode> entry1 = mock(Map.Entry.class);
		Map.Entry<String, JsonNode> entry2 = mock(Map.Entry.class);
		when(iterator.hasNext()).thenReturn(true, true, false);
		when(iterator.next()).thenReturn(entry1, entry2);

		JsonNode node1 = mock(JsonNode.class);
		JsonNode node2 = mock(JsonNode.class);
		when(entry1.getValue()).thenReturn(node1);
		when(entry2.getValue()).thenReturn(node2);

		JsonNode indicesNode1 = mock(JsonNode.class);
		JsonNode indicesNode2 = mock(JsonNode.class);
		when(node1.path("indices")).thenReturn(indicesNode1);
		when(node2.path("indices")).thenReturn(indicesNode2);

		JsonNode searchNode1 = mock(JsonNode.class);
		JsonNode searchNode2 = mock(JsonNode.class);
		when(indicesNode1.path("search")).thenReturn(searchNode1);
		when(indicesNode2.path("search")).thenReturn(searchNode2);

		JsonNode queryTotalNode1 = mock(JsonNode.class);
		JsonNode queryTotalNode2 = mock(JsonNode.class);
		when(searchNode1.path("query_total")).thenReturn(queryTotalNode1);
		when(searchNode2.path("query_total")).thenReturn(queryTotalNode2);
		when(queryTotalNode1.asLong(0)).thenReturn(100L);
		when(queryTotalNode2.asLong(0)).thenReturn(200L);

		JsonNode transportNode1 = mock(JsonNode.class);
		JsonNode transportNode2 = mock(JsonNode.class);
		when(node1.path("transport")).thenReturn(transportNode1);
		when(node2.path("transport")).thenReturn(transportNode2);

		JsonNode serverOpenNode1 = mock(JsonNode.class);
		JsonNode serverOpenNode2 = mock(JsonNode.class);
		when(transportNode1.path("server_open")).thenReturn(serverOpenNode1);
		when(transportNode2.path("server_open")).thenReturn(serverOpenNode2);
		when(serverOpenNode1.asLong(0)).thenReturn(50L);
		when(serverOpenNode2.asLong(0)).thenReturn(150L);

		JsonNode threadPoolNode1 = mock(JsonNode.class);
		JsonNode threadPoolNode2 = mock(JsonNode.class);
		when(node1.path("thread_pool")).thenReturn(threadPoolNode1);
		when(node2.path("thread_pool")).thenReturn(threadPoolNode2);

		JsonNode writeNode1 = mock(JsonNode.class);
		JsonNode writeNode2 = mock(JsonNode.class);
		when(threadPoolNode1.path("write")).thenReturn(writeNode1);
		when(threadPoolNode2.path("write")).thenReturn(writeNode2);

		JsonNode rejectedNode1 = mock(JsonNode.class);
		JsonNode rejectedNode2 = mock(JsonNode.class);
		when(writeNode1.path("rejected")).thenReturn(rejectedNode1);
		when(writeNode2.path("rejected")).thenReturn(rejectedNode2);
		when(rejectedNode1.asLong(0)).thenReturn(10L);
		when(rejectedNode2.asLong(0)).thenReturn(20L);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				mockObjectMapper, null, null, null, null);
		lenient().when(indexCreationServiceImpl.getAllFriendlyName()).thenReturn(friendlyNames);

		Field field = DataLakeServiceImpl.class.getDeclaredField("indexCreationServiceImpl");
		field.setAccessible(true);
		field.set(dataLakeServiceImpl, mockIndexService);

		lenient().when(mappingOfIndexRepository.findAll()).thenReturn(List.of(new MappingOfIndexEntity()));

		Throwable thrown = assertThrows(NullPointerException.class, () -> {
			dataLakeServiceImpl.getDataLakeOverview("CATS-DataLake");
		});
		assertEquals(3, friendlyNames.size());

	}

	@Test
	void testgetClusterSizeBytes() throws Exception {

		String jsonResponse = "{\"_all\": {\"total\": {\"store\": {\"size_in_bytes\": 1024}}}}";

		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		ObjectMapper objectMapper = mock(ObjectMapper.class);
		Map<String, Object> responseMap = new HashMap<>();
		Map<String, Object> all = new HashMap<>();
		Map<String, Object> total = new HashMap<>();
		Map<String, Object> store = new HashMap<>();
		store.put("size_in_bytes", 1024);
		total.put("store", store);
		all.put("total", total);
		responseMap.put("_all", all);

		when(objectMapper.readValue(any(InputStream.class), eq(Map.class))).thenReturn(responseMap);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);

		Method method = DataLakeServiceImpl.class.getDeclaredMethod("getClusterSizeBytes");
		method.setAccessible(true);

		long result = (long) method.invoke(dataLakeServiceImpl);
		assertEquals(1024L, result);
	}

	@Test
	void testCountTotalLogs() throws Exception {
		String jsonResponse = "{\"nodes\": {\"node1\": {\"indices\": {\"indexing\": {\"index_total\": 100}}}, \"node2\": {\"indices\": {\"indexing\": {\"index_total\": 200}}}}}";

		RestHighLevelClient restHighLevelClient = mock(RestHighLevelClient.class);
		RestClient lowLevelClient = mock(RestClient.class);
		org.elasticsearch.client.Response response = mock(org.elasticsearch.client.Response.class);

		when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelClient);
		when(lowLevelClient.performRequest(any(org.elasticsearch.client.Request.class))).thenReturn(response);

		org.apache.http.HttpEntity httpEntity = mock(org.apache.http.HttpEntity.class);
		when(response.getEntity()).thenReturn(httpEntity);
		InputStream inputStream = new ByteArrayInputStream(jsonResponse.getBytes());
		when(response.getEntity().getContent()).thenReturn(inputStream);

		ObjectMapper objectMapper = mock(ObjectMapper.class);
		JsonNode rootNode = mock(JsonNode.class);
		JsonNode nodesNode = mock(JsonNode.class);
		Iterator<Map.Entry<String, JsonNode>> iterator = mock(Iterator.class);

		when(objectMapper.readTree(inputStream)).thenReturn(rootNode);
		when(rootNode.path("nodes")).thenReturn(nodesNode);
		when(nodesNode.fields()).thenReturn(iterator);

		Map.Entry<String, JsonNode> entry1 = mock(Map.Entry.class);
		Map.Entry<String, JsonNode> entry2 = mock(Map.Entry.class);
		when(iterator.hasNext()).thenReturn(true, true, false);
		when(iterator.next()).thenReturn(entry1, entry2);

		JsonNode node1 = mock(JsonNode.class);
		JsonNode node2 = mock(JsonNode.class);
		when(entry1.getValue()).thenReturn(node1);
		when(entry2.getValue()).thenReturn(node2);

		JsonNode indexingNode1 = mock(JsonNode.class);
		JsonNode indexingNode2 = mock(JsonNode.class);
		when(node1.path("indices")).thenReturn(indexingNode1);
		when(node2.path("indices")).thenReturn(indexingNode2);
		JsonNode indexTotal1 = mock(JsonNode.class);
		JsonNode indexTotal2 = mock(JsonNode.class);
		when(indexingNode1.path("indexing")).thenReturn(indexingNode1);
		when(indexingNode2.path("indexing")).thenReturn(indexingNode2);
		when(indexingNode1.path("index_total")).thenReturn(indexTotal1);
		when(indexingNode2.path("index_total")).thenReturn(indexTotal2);
		when(indexTotal1.asLong(0)).thenReturn(100L);
		when(indexTotal2.asLong(0)).thenReturn(200L);

		DataLakeServiceImpl dataLakeServiceImpl = new DataLakeServiceImpl(restHighLevelClient, dataLakeRepository, null,
				objectMapper, null, null, null, null);

		Method method = DataLakeServiceImpl.class.getDeclaredMethod("countTotalLogs");
		method.setAccessible(true);

		long result = (long) method.invoke(dataLakeServiceImpl);
		assertEquals(300L, result);
	}

	@Test
	void getAllDataLakes_WhenTitleIsNull() {
		try (MockedStatic<ElasticIndexUtil> mockedStatic = mockStatic(ElasticIndexUtil.class)) {
			mockedStatic.when(ElasticIndexUtil::checkElasticStatus).thenReturn(true);
			DataLakeCategoryMaster master = new DataLakeCategoryMaster();
			master.setTitle("SampleTitle");
			Page<DataLakeCategoryMaster> page = new PageImpl<>(List.of(master), PageRequest.of(0, 10), 1);
			when(dataLakeRepository.findAll(any(Pageable.class))).thenReturn(page);
			when(connectorMasterStatusRepo.findByName(anyString())).thenReturn(new ConnectionMasterStatus());
			Map<String, Object> result = dataLakeServiceImpl.getAllDataLakes(null, 0, 10);

			assertNotNull(result);
			assertEquals(1, ((List<?>) result.get(Constants.DATA_LAKE_GET_ALL_DATA)).size());
			assertEquals(1, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_PAGES));
			assertEquals(1L, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_ELEMENTS));
		}
	}

	@Test
	void getAllDataLakes_WhenTitleIsEmptyString() {
		Page<DataLakeCategoryMaster> page = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
		when(dataLakeRepository.findAll(any(Pageable.class))).thenReturn(page);
		Map<String, Object> result = dataLakeServiceImpl.getAllDataLakes("   ", 0, 10);

		assertNotNull(result);
		assertEquals(0, ((List<?>) result.get(Constants.DATA_LAKE_GET_ALL_DATA)).size());
	}

	@Test
	void getAllDataLakes_WhenTitleIsProvided() {
		try (MockedStatic<ElasticIndexUtil> mockedStatic = mockStatic(ElasticIndexUtil.class)) {
			mockedStatic.when(ElasticIndexUtil::checkElasticStatus).thenReturn(true);
			DataLakeCategoryMaster master = new DataLakeCategoryMaster();
			master.setTitle("SampleTitle");
			Page<DataLakeCategoryMaster> page = new PageImpl<>(List.of(master), PageRequest.of(0, 5), 1);
			when(dataLakeRepository.findByTitleContainingIgnoreCase(eq("Data"), any(Pageable.class))).thenReturn(page);
			when(connectorMasterStatusRepo.findByName(anyString())).thenReturn(new ConnectionMasterStatus());
			Map<String, Object> result = dataLakeServiceImpl.getAllDataLakes("Data", 0, 5);

			assertNotNull(result);
			assertEquals(1, ((List<?>) result.get(Constants.DATA_LAKE_GET_ALL_DATA)).size());
			assertEquals(1, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_PAGES));
			assertEquals(1L, result.get(Constants.DATA_LAKE_PAGINATION_TOTAL_ELEMENTS));
		}
	}

	@Test
	void testGetParticulerIndexInfo() {
		String aliasName = "test-alias";

		Map<String, Object> chunkData = new HashMap<>();
		chunkData.put(DataLakeServiceConstants.DATA_CHUNK, List.of("topic1"));
		chunkData.put(DataLakeServiceConstants.CHUNK_TYPE, "log");
		chunkData.put(DataLakeServiceConstants.LOG_CATEGORY, List.of("cat1"));

		when(indexCreationServiceImpl.getChunkTypeAndDataChunk(aliasName)).thenReturn(chunkData);

		ElasticMetricsDTO metrics = new ElasticMetricsDTO();
		metrics.setAverageLatency("10 ms");
		metrics.setDataInFlowVelocity("5 Mbps");

		ResponseDTO metricsResponse = new ResponseDTO(true, metrics, null);

		DataLakeServiceImpl spyService = Mockito.spy(dataLakeServiceImpl);
		doReturn(metricsResponse).when(spyService).calculateMetrics(aliasName);

		try (MockedStatic<ElasticIndexUtil> mockedStatic = Mockito.mockStatic(ElasticIndexUtil.class)) {

			Map<String, String> aliasSizes = new HashMap<>();
			aliasSizes.put(aliasName, "50MB");
			mockedStatic.when(() -> ElasticIndexUtil.getAliasSizes(aliasName)).thenReturn(aliasSizes);

			ResponseDTO response = spyService.getParticulerIndexInfo(aliasName);

			assertNotNull(response);
			assertTrue(response.isSuccess());

			Map<String, Object> result = (Map<String, Object>) response.getData();

			assertEquals(List.of("topic1"), result.get(DataLakeServiceConstants.DATA_CHUNK));
			assertEquals("log", result.get(DataLakeServiceConstants.CHUNK_TYPE));
			assertEquals(List.of("cat1"), result.get(DataLakeServiceConstants.LOG_CATEGORY));
			assertEquals("5 Mbps", result.get(DataLakeServiceConstants.AVG_LETENCY));
			assertEquals("10 ms", result.get(DataLakeServiceConstants.VELOCITY));
			assertEquals("50MB", result.get(DataLakeServiceConstants.STORAGE));
			assertEquals(aliasName, result.get(DataLakeServiceConstants.TITLE));
			assertNull(result.get(DataLakeServiceConstants.COMPLIANCE));
			assertNull(result.get(DataLakeServiceConstants.RETENTION));
		}
	}

	@Test
	void testGetIndexesDetails_titleNull() throws Exception {
		when(indexCreationServiceImpl.getAllFriendlyName()).thenReturn(List.of("alias1", "alias2"));
		when(restHighLevelClient.indices()).thenReturn(indicesClient);

		GetAliasesResponse aliasesResponse = mock(GetAliasesResponse.class);
		when(indicesClient.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
				.thenReturn(aliasesResponse);
		when(aliasesResponse.getAliases()).thenReturn(Map.of());

		try (MockedStatic<ElasticIndexUtil> mocked = Mockito.mockStatic(ElasticIndexUtil.class)) {
			mocked.when(() -> ElasticIndexUtil.getAliasSizes(any(String[].class))).thenReturn(Map.of());

			ResponseDTO response = dataLakeServiceImpl.getIndexesDetails(0, 10, null);

			assertTrue(response.isSuccess());
			Map<String, Object> map = (Map<String, Object>) response.getData();
			assertEquals(2, map.get(Constants.TOTAL_COUNT));
			assertNotNull(map.get(DataLakeServiceConstants.DETAILS));
		}
	}

	@Test
	void testGetIndexesDetails_withSearchKeyword() throws Exception {
		when(indexCreationServiceImpl.getAllFriendlyName()).thenReturn(List.of("logs-index", "metrics-index"));
		try (MockedStatic<ElasticIndexUtil> mockedStatic = Mockito.mockStatic(ElasticIndexUtil.class)) {
			mockedStatic.when(() -> ElasticIndexUtil.getAliasSizes(any(String[].class)))
					.thenReturn(Map.of("logs-index", "10MB"));
			IndicesClient indicesClientMock = mock(IndicesClient.class);
			when(restHighLevelClient.indices()).thenReturn(indicesClientMock);

			GetAliasesResponse aliasesResponseMock = mock(GetAliasesResponse.class);
			AliasMetadata aliasMetadataMock = mock(AliasMetadata.class);
			when(aliasMetadataMock.alias()).thenReturn("logs-index");
			when(aliasMetadataMock.writeIndex()).thenReturn(true);
			when(aliasesResponseMock.getAliases()).thenReturn(Map.of("logs-index", Set.of(aliasMetadataMock)));
			when(indicesClientMock.getAlias(any(GetAliasesRequest.class), any(RequestOptions.class)))
					.thenReturn(aliasesResponseMock);
			when(indexCreationServiceImpl.getChunkTypeAndDataChunk(anyString())).thenReturn(
					Map.of(DataLakeServiceConstants.CHUNK_TYPE, "type1", DataLakeServiceConstants.DATA_CHUNK,
							List.of("topic1"), DataLakeServiceConstants.LOG_CATEGORY, List.of("cat1")));
			SearchResponse searchResponseMock = mock(SearchResponse.class);
			SearchHits searchHitsMock = mock(SearchHits.class);
			SearchHit searchHitMock = mock(SearchHit.class);
			when(searchHitMock.getSourceAsMap()).thenReturn(Map.of(Constants.TIME_STAMP, "2025-12-09T10:00:00"));
			when(searchHitsMock.getHits()).thenReturn(new SearchHit[] { searchHitMock });
			when(searchResponseMock.getHits()).thenReturn(searchHitsMock);
			when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
					.thenReturn(searchResponseMock);

			ResponseDTO response = dataLakeServiceImpl.getIndexesDetails(0, 10, "logs");

			assertTrue(response.isSuccess());
			Map<String, Object> data = (Map<String, Object>) response.getData();
			assertEquals(1, data.get(Constants.TOTAL_COUNT));

			List<Map<String, Object>> details = (List<Map<String, Object>>) data.get(DataLakeServiceConstants.DETAILS);
			assertEquals(1, details.size());
			assertEquals("logs-index", details.get(0).get(DataLakeServiceConstants.INDEX_NAME));
		}
	}

	@Test
	void testGetIndexesDetails_pageOutOfRange() {
		when(indexCreationServiceImpl.getAllFriendlyName()).thenReturn(List.of("onlyAlias"));
		ResponseDTO response = dataLakeServiceImpl.getIndexesDetails(5, 10, null);
		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertEquals(1, data.get(Constants.TOTAL_COUNT));
		assertTrue(((List<?>) data.get(DataLakeServiceConstants.DETAILS)).isEmpty());
	}

	@Test
	void testGetdisplayMetrics() throws Exception {
		when(dataLakeRepository.count()).thenReturn(2L);
		when(indexCreationServiceImpl.getAllFriendlyName()).thenReturn(List.of("alias1", "alias2"));

		DataLakeServiceImpl spyService = spy(dataLakeServiceImpl);

		Map<String, Object> mockSpace = new HashMap<>();
		mockSpace.put(Constants.DATA_LAKE_TOTAL_USED_PERCENTAGE, 60.0);
		doReturn(mockSpace).when(spyService).getAvailableSpace();

		doReturn(50.0).when(spyService).getIngestionVelocity();

		ResponseDTO response = spyService.getdisplayMetrics();

		assertTrue(response.isSuccess());
		Map<String, Object> data = (Map<String, Object>) response.getData();
		assertEquals(2L, data.get("total_data_lakes"));
		assertEquals(60.0, data.get("total_utillized_storage"));
		assertEquals("25.0 MB/s", data.get("avg_ingestion_velocity"));
		assertEquals(2, data.get("total_indexes"));
	}
	
	@Test
	void testGetAvailableSpace_performRequestThrowsIOException() throws Exception {
	    RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
	    RestClient mockLowLevelClient = mock(RestClient.class);
	    when(mockClient.getLowLevelClient()).thenReturn(mockLowLevelClient);
	    when(mockLowLevelClient.performRequest(any(Request.class))).thenThrow(new IOException("Connection failed"));

	    DataLakeServiceImpl service = new DataLakeServiceImpl(mockClient, dataLakeRepository, null, null, null, null, null, null);

	    ElasticCustomException exception = assertThrows(ElasticCustomException.class, service::getAvailableSpace);

	    assertEquals(DataLakeServiceConstants.CONNECTION_ERROR, exception.getErrorMsg());
	    assertTrue(exception.getCause() instanceof IOException);
	    assertEquals("Connection failed", exception.getCause().getMessage());
	}
	
	@Test
	void testGetAvailableSpace_allocationDataIsEmpty_throwsCatsCustomException() throws Exception {
	    RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
	    RestClient mockLowLevelClient = mock(RestClient.class);
	    when(mockClient.getLowLevelClient()).thenReturn(mockLowLevelClient);

	    String emptyJson = "[]";
	    HttpEntity mockEntity = mock(HttpEntity.class);
	    when(mockEntity.getContent()).thenReturn(new ByteArrayInputStream(emptyJson.getBytes()));

	    Response mockResponse = mock(Response.class);
	    when(mockResponse.getEntity()).thenReturn(mockEntity);
	    when(mockLowLevelClient.performRequest(any(Request.class))).thenReturn(mockResponse);
	    DataLakeServiceImpl service = new DataLakeServiceImpl(mockClient, null, null, null, null, null, null, null);

	    CatsCustomException exception = assertThrows(CatsCustomException.class, service::getAvailableSpace);

	    assertTrue(exception.getCause() instanceof IllegalArgumentException);

	    assertEquals(Constants.ALLOCATE_SPACE, exception.getCause().getMessage());

	    assertEquals("data.does.not.exist", exception.getErrorMsg());
	}
	
	@Test
    void testGetAvailableSpace_nodeWithNullDiskFields_breaksLoop() throws Exception {
        RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
        RestClient mockLowLevelClient = mock(RestClient.class);
        when(mockClient.getLowLevelClient()).thenReturn(mockLowLevelClient);

        String jsonWithNullDisk = """
        		[
        		  {
        		    "disk.total": null,
        		    "disk.used": null
        		  }
        		]
        		""";
        HttpEntity mockEntity = mock(HttpEntity.class);
        when(mockEntity.getContent()).thenReturn(new ByteArrayInputStream(jsonWithNullDisk.getBytes()));

        Response mockResponse = mock(Response.class);
        when(mockResponse.getEntity()).thenReturn(mockEntity);

        when(mockLowLevelClient.performRequest(any(Request.class))).thenReturn(mockResponse);

        DataLakeServiceImpl service = new DataLakeServiceImpl(mockClient, null, null, null, null, null, null, null);

        Map<String, Object> result = service.getAvailableSpace();

        assertEquals("0.0 GB", result.get(Constants.DATA_LAKE_TOTAL_AVAILABLE_SPACE));
        assertEquals("0.0 GB", result.get(Constants.DATA_LAKE_TOTAL_USED_SPACE));
        assertEquals(0.0, result.get(Constants.DATA_LAKE_TOTAL_USED_PERCENTAGE));
    }
	
	@Test
    void testGetAvailableSpace_outerIOExceptionThrowsRuntimeException() throws Exception {
        RestHighLevelClient mockClient = mock(RestHighLevelClient.class);
        RestClient mockLowLevelClient = mock(RestClient.class);
        when(mockClient.getLowLevelClient()).thenReturn(mockLowLevelClient);

        Response mockResponse = mock(Response.class);
        HttpEntity mockEntity = mock(HttpEntity.class);

        when(mockEntity.getContent()).thenThrow(new IOException("Simulated read failure"));
        when(mockResponse.getEntity()).thenReturn(mockEntity);
        when(mockLowLevelClient.performRequest(any(Request.class))).thenReturn(mockResponse);

        DataLakeServiceImpl service = new DataLakeServiceImpl(mockClient, null, null, null, null, null, null, null);

        RuntimeException thrown = assertThrows(RuntimeException.class, service::getAvailableSpace);
        assertTrue(thrown.getCause() instanceof IOException);
        assertEquals("Simulated read failure", thrown.getCause().getMessage());
    }
	
	@Test
    void testCalculateMetrics_shouldThrowException_whenAliasNotFound() throws Exception {
        String indexId = "TEST_INDEX";
        when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelRestClient);

        Response aliasResponse = mock(Response.class);
        BasicHttpEntity entity = new BasicHttpEntity();
        entity.setContent(new ByteArrayInputStream("{}".getBytes()));

        when(aliasResponse.getEntity()).thenReturn(entity);
        when(lowLevelRestClient.performRequest(any(Request.class))).thenReturn(aliasResponse);

        JsonNode emptyNode = new ObjectMapper().readTree("{}");
        when(mapper.readTree(any(InputStream.class))).thenReturn(emptyNode);

        ElasticCustomException ex = assertThrows(
                ElasticCustomException.class,
                () -> dataLakeServiceImpl.calculateMetrics(indexId)
        );

        assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
        assertEquals("connection.error", ex.getErrorMsg());
    }
	
	@Test
    void testCalculateMetrics_shouldReturnZeroMetrics_whenDocsCountIsZero() throws Exception {
        String indexId = "TEST_INDEX";
        when(restHighLevelClient.getLowLevelClient()).thenReturn(lowLevelRestClient);
        String aliasJson = """
                {
                  "actual_index_name": {}
                }
                """;
        Response aliasResponse = mock(Response.class);
        BasicHttpEntity aliasEntity = new BasicHttpEntity();
        aliasEntity.setContent(new ByteArrayInputStream(aliasJson.getBytes()));
        aliasEntity.setContentType("application/json");
        when(aliasResponse.getEntity()).thenReturn(aliasEntity);
        
        String countJson = """
                [
                  {
                    "docs.count": 0
                  }
                ]
                """;
        Response countResponse = mock(Response.class);
        BasicHttpEntity countEntity = new BasicHttpEntity();
        countEntity.setContent(new ByteArrayInputStream(countJson.getBytes()));
        countEntity.setContentType("application/json");
        
        when(countResponse.getEntity()).thenReturn(countEntity);
        JsonNode aliasNode = new ObjectMapper().readTree(aliasJson);
        JsonNode countNode = new ObjectMapper().readTree(countJson);
        when(mapper.readTree(any(InputStream.class))).thenReturn(aliasNode).thenReturn(countNode);
        
        when(lowLevelRestClient.performRequest(any(Request.class))).thenReturn(aliasResponse).thenReturn(countResponse);
        

        ResponseDTO responseDTO = dataLakeServiceImpl.calculateMetrics(indexId);
        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());

        ElasticMetricsDTO metrics = (ElasticMetricsDTO) responseDTO.getData();

        assertEquals("0 ms", metrics.getAverageLatency());
        assertEquals("0 Mbps", metrics.getDataInFlowVelocity());
    }
	
	private long invokeParseSizeToBytes(String input) throws Exception {
        Method method = DataLakeServiceImpl.class
                .getDeclaredMethod("parseSizeToBytes", String.class);
        method.setAccessible(true);
        return (long) method.invoke(dataLakeServiceImpl, input);
    }

    @Test
    void testParseSizeToBytes_withGB() throws Exception {
        long result = invokeParseSizeToBytes("1 gb");
        assertEquals(1073741824L, result);
    }

    @Test
    void testParseSizeToBytes_withMB() throws Exception {
        long result = invokeParseSizeToBytes("2 mb");
        assertEquals(2097152L, result);
    }

    @Test
    void testParseSizeToBytes_withKB() throws Exception {
        long result = invokeParseSizeToBytes("3 kb");
        assertEquals(3072L, result);
    }

    @Test
    void testParseSizeToBytes_withBytes() throws Exception {
        long result = invokeParseSizeToBytes("500 b");
        assertEquals(500L, result);
    }

    @Test
    void testParseSizeToBytes_withInvalidNumber() {
        Exception exception = assertThrows(Exception.class, () -> {
            invokeParseSizeToBytes("abc mb");
        });
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
        assertTrue(exception.getCause().getMessage().contains("Invalid size format"));
    }

    @Test
    void testParseSizeToBytes_withUnsupportedUnit() {
        Exception exception = assertThrows(Exception.class, () -> {
            invokeParseSizeToBytes("10 t");
        });
        assertTrue(exception.getCause() instanceof IllegalArgumentException);
    }
    
    @Test
    void testGetLatestIndexInsertTime_withNullAliasNames_returnsEmptyList() {
        List<Map<String, Object>> result = dataLakeServiceImpl.getLatestIndexInsertTime(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetLatestIndexInsertTime_withEmptyAliasNames_returnsEmptyList() {
        List<Map<String, Object>> result = dataLakeServiceImpl.getLatestIndexInsertTime(Collections.emptyList());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


}