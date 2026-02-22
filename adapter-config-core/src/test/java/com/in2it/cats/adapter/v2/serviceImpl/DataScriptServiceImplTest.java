package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.UUIDUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataScriptDTO;
import com.in2it.cats.adapter.dto.IndexDataRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.enums.ScriptLanguage;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.DefaultScriptMasterEntity;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.v2.DataScriptRepository;
import com.in2it.cats.adapter.repo.v2.DefaultScriptMasterRepository;
import com.in2it.cats.adapter.util.ElasticIndexUtil;
import com.in2it.cats.adapter.util.ScriptUtil;
import com.in2it.cats.adapter.v2.dto.ScriptLanguageResponseDTO;
import com.in2it.cats.adapter.v2.dto.ScriptResponse;
import com.in2it.cats.adapter.v2.dto.ValidateScriptRequestDTO;
import com.in2it.cats.adapter.v2.entity.DataScriptEntity;

@ExtendWith(MockitoExtension.class)
public class DataScriptServiceImplTest {
	@InjectMocks
	private DataScriptServiceImpl dataScriptServiceImpl;

	@Mock
	private DefaultScriptMasterRepository defaultScriptMasterRepository;
	@Mock
	private ModelMapper mapper;
	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;
	@Mock
	private DataScriptRepository dataScriptRepository;
	@Mock
	private DataParsingServiceImpl dataParsingServiceImpl;
	@Mock
	private ObjectMapper objectMapper;
	@Mock
	private RestHighLevelClient restHighLevelClient;

	@Test
	void getSourceDataWithTimestamp_nodeConfigEmpty_createsAndParses() throws Exception {
		CustomIndexDataRequestDTO customIndexDataRequestDTO = new CustomIndexDataRequestDTO();
		customIndexDataRequestDTO.setNodeId("node1");
		customIndexDataRequestDTO.setPipelineId("p1");
		customIndexDataRequestDTO.setPreviousNodeId("prev");
		customIndexDataRequestDTO.setIndexName("SampleIndexName");
		customIndexDataRequestDTO.setPage(0);
		customIndexDataRequestDTO.setSize(10);
		customIndexDataRequestDTO.setParseType(false);
		customIndexDataRequestDTO.setSearchAfterKey("SampleSearchAfterKey");

		NodeConfigurationDataEntity nodeConfigurationDataEntity = new NodeConfigurationDataEntity();
		nodeConfigurationDataEntity.setId("SampleId");
		nodeConfigurationDataEntity.setSampleIndexName("SampleIndexname");

		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfigurationDataEntity));

		DataScriptEntity savedScript = new DataScriptEntity();
		savedScript.setId("SampleDataScriptId");
		savedScript.setSourceIndexName("SampleSourceIndexName");
		nodeConfigurationDataEntity.setDataScriptEntity(savedScript);
		when(dataScriptRepository.findById(nodeConfigurationDataEntity.getDataScriptEntity().getId()))
				.thenReturn(Optional.of(savedScript));

		try (MockedStatic<ElasticIndexUtil> elasticMock = mockStatic(ElasticIndexUtil.class);
				MockedStatic<UUIDUtils> uuidMock = mockStatic(UUIDUtils.class)) {

			uuidMock.when(UUIDUtils::generateId).thenReturn("generated");
			elasticMock.when(() -> ElasticIndexUtil.customIndexCreation(Mockito.any(String.class))).thenReturn(true);

			Map<String, Object> row = new HashMap<>();
			row.put("message", "m");
			row.put("logid", "lid");
			row.put("timestamp", "ts");
			Map<String, Object> dataMap = new HashMap<>();
			dataMap.put(Constants.TOTAL_COUNT, 1L);
			dataMap.put(Constants.ROWS, new ArrayList<>());
			ResponseDTO parsingResp = new ResponseDTO(true, dataMap, null);

			elasticMock.when(() -> ElasticIndexUtil.transferData(anyString(), anyString(), anyLong(), anyLong()))
					.thenReturn(true);
			IndexDataRequestDTO indexDataRequestDTO = new IndexDataRequestDTO();
			indexDataRequestDTO.setSearchName("SampleSearchName");
			when(dataParsingServiceImpl.getIndexDataWithTimestamp(any(IndexDataRequestDTO.class)))
					.thenReturn(parsingResp);
			when(objectMapper.convertValue(eq(parsingResp.getData()), eq(Map.class))).thenReturn(dataMap);
			ResponseDTO resp = dataScriptServiceImpl.getSourceDataWithTimestamp(customIndexDataRequestDTO);

			assertTrue(resp.isSuccess());
			assertNotNull(resp.getData());
		}

	}

	@Test
	void getAllScriptLanguages_returnsMappedList() {
		DefaultScriptMasterEntity d = new DefaultScriptMasterEntity();
		when(defaultScriptMasterRepository.findAll()).thenReturn(List.of(d));
		when(mapper.map(eq(d), eq(ScriptLanguageResponseDTO.class))).thenReturn(new ScriptLanguageResponseDTO());

		ResponseDTO resp = dataScriptServiceImpl.getAllScriptLanguages();

		assertTrue(resp.isSuccess());
		assertNotNull(resp.getData());
	}

	@Test
	void getScriptedData_handlesRestException_and_returnsEmpty() throws Exception {
		when(nodeConfigurationRepository.findByNodeId("n1")).thenReturn(Optional.of(new NodeConfigurationDataEntity() {
			{
				setSampleIndexName("sidx");
			}
		}));

		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenThrow(new IOException("fail"));

		ResponseDTO resp = dataScriptServiceImpl.getScriptedData("n1", 1, 10);

		assertTrue(resp.isSuccess());
		Map<?, ?> data = (Map<?, ?>) resp.getData();
		assertEquals(0, data.get(Constants.TOTAL_COUNT));
		assertTrue(((List<?>) data.get(Constants.ROWS)).isEmpty());
	}

	@Test
	void getScriptedData_parsesHitsIntoJsonNodes() throws Exception {
		NodeConfigurationDataEntity node = new NodeConfigurationDataEntity();
		node.setSampleIndexName("sidx");
		when(nodeConfigurationRepository.findByNodeId("n2")).thenReturn(Optional.of(node));

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		SearchHit hit = mock(SearchHit.class);
		when(hit.getSourceAsString()).thenReturn(
				"{\"message\":\"m\",\"logid\":\"l\",\"timestamp\":\"t\",\"config\":{},\"scripted\":{\"a\":1}}");
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });
		when(searchResponse.getHits()).thenReturn(hits);
		org.elasticsearch.search.SearchHits totalHitsObj = hits; // reuse
		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenReturn(searchResponse);

		ResponseDTO resp = dataScriptServiceImpl.getScriptedData("n2", 1, 10);

		assertTrue(resp.isSuccess());
		Map<?, ?> data = (Map<?, ?>) resp.getData();
		assertTrue(((List<?>) data.get(Constants.ROWS)).size() > 0);
	}

	@Test
	void testAndRunScript_processes_batches_and_handles_bulk_exceptions() throws Exception {
		ValidateScriptRequestDTO req = new ValidateScriptRequestDTO();
		req.setNodeId("nTest");
		req.setScript("script");
		req.setLanguage("groovy");

		NodeConfigurationDataEntity node = new NodeConfigurationDataEntity();
		node.setSampleIndexName("sidx");
		when(nodeConfigurationRepository.findByNodeId("nTest")).thenReturn(Optional.of(node));

		SearchResponse resp1 = mock(SearchResponse.class);
		SearchHits hits1 = mock(SearchHits.class);
		SearchHit hit1 = mock(SearchHit.class);
		when(hit1.getId()).thenReturn("1");
		when(hit1.getSourceAsMap()).thenReturn(new HashMap<String, Object>() {
			{
				put("f", "v");
			}
		});
		when(hit1.getSortValues()).thenReturn(new Object[] { 123L });
		when(hits1.getHits()).thenReturn(new SearchHit[] { hit1 });
		when(resp1.getHits()).thenReturn(hits1);

		SearchResponse resp2 = mock(SearchResponse.class);
		SearchHits hits2 = mock(SearchHits.class);
		when(hits2.getHits()).thenReturn(new SearchHit[] {});
		when(resp2.getHits()).thenReturn(hits2);

		when(restHighLevelClient.search(any(), any(RequestOptions.class))).thenReturn(resp1, resp2);

		try (MockedStatic<ScriptUtil> scriptMock = mockStatic(ScriptUtil.class)) {
			ScriptResponse sr = new ScriptResponse(true, Map.of("field", "val"), "SampleError", 2L);
			scriptMock.when(() -> ScriptUtil.executeScript(anyString(), anyMap(), any())).thenReturn(sr);

			BulkResponse bulkResponse = mock(BulkResponse.class);
			when(bulkResponse.hasFailures()).thenReturn(false);
			when(restHighLevelClient.bulk(any(BulkRequest.class), any(RequestOptions.class))).thenReturn(bulkResponse);

			ResponseDTO out = dataScriptServiceImpl.testAndRunScript(req);

			assertTrue(out.isSuccess());
			assertEquals("script applied successfully..", out.getData());
		}
	}

	@Test
	void processDocument_docIsNull_returnsNull() throws Exception {
		SearchHit hit = mock(SearchHit.class);
		when(hit.getSourceAsMap()).thenReturn(null);
		when(hit.getId()).thenReturn("123");

		Method method = DataScriptServiceImpl.class.getDeclaredMethod("processDocument", SearchHit.class, String.class,
				String.class);
		method.setAccessible(true);

		Object result = method.invoke(dataScriptServiceImpl, hit, "script", "painless");

		assertNull(result);
	}

	@Test
	void processDocument_scriptSuccess_setsScriptedAndConfig() throws Exception {
		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> sourceDoc = new HashMap<>();
		sourceDoc.put("name", "test");

		when(hit.getSourceAsMap()).thenReturn(sourceDoc);

		ScriptResponse scriptResponse = new ScriptResponse(true, "output-data", null, null);

		try (MockedStatic<ScriptUtil> mocked = mockStatic(ScriptUtil.class)) {
			mocked.when(() -> ScriptUtil.executeScript("script", sourceDoc, ScriptLanguage.PYTHON))
					.thenReturn(scriptResponse);

			Method method = DataScriptServiceImpl.class.getDeclaredMethod("processDocument", SearchHit.class,
					String.class, String.class);
			method.setAccessible(true);

			Map<String, Object> result = (Map<String, Object>) method.invoke(dataScriptServiceImpl, hit, "script",
					"python");

			assertNotNull(result);
			assertEquals("output-data", result.get("scripted"));

			Map<String, Object> config = (Map<String, Object>) result.get("config");
			assertNotNull(config);
			assertEquals(true, config.get("isParse"));
		}
	}

	@Test
	void processDocument_scriptReturnsNull_setsIsParseFalse() throws Exception {
		SearchHit hit = mock(SearchHit.class);

		Map<String, Object> sourceDoc = new HashMap<>();
		sourceDoc.put("name", "test");

		when(hit.getSourceAsMap()).thenReturn(sourceDoc);

		ScriptResponse scriptResponse = new ScriptResponse(true, null, null, null);

		try (MockedStatic<ScriptUtil> mocked = mockStatic(ScriptUtil.class)) {
			mocked.when(() -> ScriptUtil.executeScript("script", sourceDoc, ScriptLanguage.PYTHON))
					.thenReturn(scriptResponse);

			Method method = DataScriptServiceImpl.class.getDeclaredMethod("processDocument", SearchHit.class,
					String.class, String.class);
			method.setAccessible(true);

			Map<String, Object> result = (Map<String, Object>) method.invoke(dataScriptServiceImpl, hit, "script",
					"python");

			assertNotNull(result);
			assertFalse(result.containsKey("scripted"));

			Map<String, Object> config = (Map<String, Object>) result.get("config");
			assertEquals(false, config.get("isParse"));
		}
	}

	@Test
	void processDocument_scriptThrowsException() throws Exception {
		SearchHit hit = mock(SearchHit.class);

		Map<String, Object> sourceDoc = new HashMap<>();
		sourceDoc.put("name", "test");

		when(hit.getSourceAsMap()).thenReturn(sourceDoc);
		when(hit.getId()).thenReturn("3");

		try (MockedStatic<ScriptUtil> mocked = mockStatic(ScriptUtil.class)) {
			mocked.when(() -> ScriptUtil.executeScript(anyString(), anyMap(), any()))
					.thenThrow(new RuntimeException("Boom"));

			Method method = DataScriptServiceImpl.class.getDeclaredMethod("processDocument", SearchHit.class,
					String.class, String.class);
			method.setAccessible(true);
			Map<String, Object> result = (Map<String, Object>) method.invoke(dataScriptServiceImpl, hit, "script",
					"painless");
			assertNotNull(result);
			assertEquals("test", result.get("name"));
		}
	}

	@Test
	void handleBulkResponse_logs_failures() throws Exception {
		BulkResponse br = mock(BulkResponse.class);
		when(br.hasFailures()).thenReturn(true);
		when(br.getItems()).thenReturn(new org.elasticsearch.action.bulk.BulkItemResponse[0]);

		Method method = DataScriptServiceImpl.class.getDeclaredMethod("handleBulkResponse", BulkResponse.class);
		method.setAccessible(true);
		method.invoke(dataScriptServiceImpl, br);
	}

	@Test
	void validateScript_successfulExecution_returnsTrue() throws Exception {
		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setNodeId("node1");
		nodeConfig.setSampleIndexName("sample_index");
		ValidateScriptRequestDTO request = new ValidateScriptRequestDTO();
		request.setNodeId("node1");
		request.setScript("return doc;");
		request.setLanguage("Python");

		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		SearchHit hit = mock(SearchHit.class);
		Map<String, Object> docMap = new HashMap<>();
		docMap.put("field", "value");
		when(hit.getSourceAsMap()).thenReturn(docMap);
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });
		when(searchResponse.getHits()).thenReturn(hits);
		when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

		try (MockedStatic<com.in2it.cats.adapter.util.ScriptUtil> scriptUtilMock = mockStatic(
				com.in2it.cats.adapter.util.ScriptUtil.class)) {
			scriptUtilMock
					.when(() -> com.in2it.cats.adapter.util.ScriptUtil.executeScript(anyString(), anyMap(), any()))
					.thenReturn(new ScriptResponse(true, Map.of("key", "value"), null, null));

			ResponseDTO response = dataScriptServiceImpl.validateScript(request);

			assertTrue(response.isSuccess());
		}
	}

	@Test
	void validateScript_scriptFails_throwsCatsCustomException() throws Exception {
		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setNodeId("node1");
		nodeConfig.setSampleIndexName("sample_index");
		ValidateScriptRequestDTO request = new ValidateScriptRequestDTO();
		request.setNodeId("SampleNode");
		request.setScript("SampleScript");
		request.setLanguage("Python");

		when(nodeConfigurationRepository.findByNodeId("SampleNode")).thenReturn(Optional.of(nodeConfig));

		SearchResponse searchResponse = mock(SearchResponse.class);
		SearchHits hits = mock(SearchHits.class);
		SearchHit hit = mock(SearchHit.class);
		when(hit.getSourceAsMap()).thenReturn(new HashMap<>());
		when(hits.getHits()).thenReturn(new SearchHit[] { hit });
		when(searchResponse.getHits()).thenReturn(hits);
		when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenReturn(searchResponse);

		try (MockedStatic<com.in2it.cats.adapter.util.ScriptUtil> scriptUtilMock = mockStatic(
				com.in2it.cats.adapter.util.ScriptUtil.class)) {
			scriptUtilMock
					.when(() -> com.in2it.cats.adapter.util.ScriptUtil.executeScript(anyString(), anyMap(), any()))
					.thenReturn(new ScriptResponse(false, null, "error", null));

			CatsCustomException ex = assertThrows(CatsCustomException.class,
					() -> dataScriptServiceImpl.validateScript(request));
			assertEquals("invalid.script", ex.getErrorMsg());
		}
	}

	@Test
	void validateScript_elasticsearchFails_throwsElasticCustomException() throws Exception {
		NodeConfigurationDataEntity nodeConfig = new NodeConfigurationDataEntity();
		nodeConfig.setNodeId("node1");
		nodeConfig.setSampleIndexName("sample_index");
		ValidateScriptRequestDTO request = new ValidateScriptRequestDTO();
		request.setNodeId("node1");
		request.setScript("return doc;");
		request.setLanguage("groovy");

		when(nodeConfigurationRepository.findByNodeId("node1")).thenReturn(Optional.of(nodeConfig));
		when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT))).thenThrow(new IOException("ES error"));

		ElasticCustomException ex = assertThrows(ElasticCustomException.class,
				() -> dataScriptServiceImpl.validateScript(request));
		assertEquals("unable.to.fetch.data", ex.getErrorMsg());
	}

	@Test
	void saveScriptDetails_existingNodeAndScript_updatesEntities() {
		DataScriptDTO dto = new DataScriptDTO();
		dto.setNodeId("node1");
		dto.setPipelineId("p1");

		NodeConfigurationDataEntity nodeEntity = new NodeConfigurationDataEntity();
		DataScriptEntity existingScript = new DataScriptEntity();
		existingScript.setId("script1");
		nodeEntity.setDataScriptEntity(existingScript);

		when(nodeConfigurationRepository.findByNodeIdAndPipelineId("node1", "p1")).thenReturn(Optional.of(nodeEntity));
		when(dataScriptRepository.findById("script1")).thenReturn(Optional.of(existingScript));
		DataScriptEntity convertedEntity = new DataScriptEntity();
		convertedEntity.setId("script1");
		when(objectMapper.convertValue(dto, DataScriptEntity.class)).thenReturn(convertedEntity);

		ResponseDTO response = dataScriptServiceImpl.saveScriptDetails(dto);

		assertTrue(response.isSuccess());
		assertEquals("Node save successfully!", response.getData());

	}

}
