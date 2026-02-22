package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.lucene.search.TotalHits;
import org.apache.lucene.search.TotalHits.Relation;
import org.elasticsearch.ElasticsearchStatusException;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchResponseSections;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.IndicesClient;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.common.bytes.BytesArray;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AlarmIncidentDTO;
import com.in2it.cats.adapter.dto.AlarmIncidentMappingDTO;
import com.in2it.cats.adapter.dto.CreateAndAssignIncidentDTO;
import com.in2it.cats.adapter.dto.DataParserMasterResponseDTO;
import com.in2it.cats.adapter.dto.IncidentInfo;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.ParserTypeMasterDataDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.UpdateAlarmDTO;
import com.in2it.cats.adapter.entity.RuleBuilderEntity;
import com.in2it.cats.adapter.enums.AlarmStatusEnum;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.AlarmStatusEntity;
import com.in2it.cats.adapter.master.entity.DataParserMaster;
import com.in2it.cats.adapter.master.entity.ParserTypeMasterData;
import com.in2it.cats.adapter.master.entity.RuleSeverityMaster;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.AlarmStatusRepository;
import com.in2it.cats.adapter.repo.DataParserMasterRepository;
import com.in2it.cats.adapter.repo.MappingOfIndexRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.ParserTypeMasterDataRepository;
//import com.in2it.cats.adapter.repo.PipelineStreamInfoRepo;
import com.in2it.cats.adapter.repo.RuleBuilderRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;

@SpringBootTest
@ContextConfiguration(classes = AlarmServiceImplTest.class)
class AlarmServiceImplTest {

	@Mock
	private RestHighLevelClient restHighLevelClient;
	@Mock
	private RuleSeverityMasterRepository severityMasterRepository;
	@Mock
	private RuleBuilderRepository ruleBuilderRepository;
	@Mock
	private ObjectMapper objectMapper;
	@Mock
	private AlarmStatusRepository alarmStatusRepository;
	@Mock
	private ParserTypeMasterDataRepository parserTypeMasterDataRepository;
	@Mock
	private NodeConfigurationRepository nodeConfigurationRepository;
	@Mock
	private MappingOfIndexRepository mappingOfIndexRepository;
	@Mock
	private AdapterRepository adapterRepository;
	@Mock
	private DataParserMasterRepository dataParserMasterRepository;
	@Mock
    private CountResponse countResponse;
//	@Mock
//	private PipelineStreamInfoRepo pipelineStreamInfoRepo;
	@Mock
	private ModelMapper mapper;

	@InjectMocks
	private AlarmServiceImpl alarmService;

	@Mock
	private SearchResponse mockSearchResponse;

	@Mock
	private SearchHits mockSearchHits;

	@Mock
	private SearchHit mockHit;

//	@BeforeEach
//	void setup() {
//		MockitoAnnotations.openMocks(this);
//	}

	@Test
	void testGetAlarmDetails_Success() throws IOException {
	    IndicesClient indicesClient = mock(IndicesClient.class);
	    when(restHighLevelClient.indices()).thenReturn(indicesClient);
	    when(indicesClient.exists(any(GetIndexRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(true);

	    RuleSeverityMaster severityMaster = new RuleSeverityMaster();
	    severityMaster.setName("HIGH");
	    when(severityMasterRepository.findAll()).thenReturn(Collections.singletonList(severityMaster));

	    Map<String, Object> sourceMap1 = new HashMap<>();
	    sourceMap1.put(Constants.SEVERITY, "HIGH");
	    sourceMap1.put(Constants.RULE_ID, "RULE123");

	    SearchHit hit1 = mock(SearchHit.class);
	    when(hit1.getSourceAsMap()).thenReturn(sourceMap1);

	    Map<String, Object> sourceMap2 = new HashMap<>();
	    sourceMap2.put(Constants.SEVERITY, "HIGH");
	    sourceMap2.put(Constants.RULE_ID, "RULE456");

	    SearchHit hit2 = mock(SearchHit.class);
	    when(hit2.getSourceAsMap()).thenReturn(sourceMap2);

	    SearchHit[] hitsArray = new SearchHit[]{hit1, hit2};

	    SearchHits searchHits = mock(SearchHits.class);
	    when(searchHits.getHits()).thenReturn(hitsArray);
	    when(searchHits.getTotalHits()).thenReturn(
	            new org.apache.lucene.search.TotalHits(2L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));
	    when(searchHits.iterator()).thenReturn(List.of(hit1, hit2).iterator());

	    SearchResponse searchResponse = mock(SearchResponse.class);
	    when(searchResponse.getHits()).thenReturn(searchHits);

	    when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);

	    RuleBuilderEntity ruleBuilder1 = new RuleBuilderEntity();
	    ruleBuilder1.setConditions("IF condition1 THEN action1");

	    RuleBuilderEntity ruleBuilder2 = new RuleBuilderEntity();
	    ruleBuilder2.setConditions("IF condition2 THEN action2");

	    when(ruleBuilderRepository.findByRuleId("RULE123")).thenReturn(ruleBuilder1);
	    when(ruleBuilderRepository.findByRuleId("RULE456")).thenReturn(ruleBuilder2);

	    ResponseDTO response = alarmService.getAlarmDetails(0, 10, "ALARM_ID");

	    assertTrue(response.isSuccess());
	    assertNotNull(response.getData());

	    Map<String, Object> data = (Map<String, Object>) response.getData();
	    assertEquals(2L, data.get(Constants.TOTAL_COUNT));
	    assertEquals(2, ((List<?>) data.get(Constants.ALARMS)).size());
	    assertEquals("Alarm details fetched successfully.", data.get("message"));
	}


	@Test
	void testGetAllAlarm() throws IOException {
		long startDate = 1000L;
		long endDate = 2000L;

		try (MockedStatic<LocatDateAndTimeUtils> mockedUtils = mockStatic(LocatDateAndTimeUtils.class)) {
			mockedUtils.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate))
					.thenReturn("2024-01-01T00:00:00");
			mockedUtils.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endDate)).thenReturn("2024-01-01T01:00:00");
			mockedUtils.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(0L)).thenReturn("2023-12-31T23:00:00");

			CountResponse currentCountResponse = mock(CountResponse.class);
			CountResponse previousCountResponse = mock(CountResponse.class);
			when(currentCountResponse.getCount()).thenReturn(10L);
			when(previousCountResponse.getCount()).thenReturn(5L);

			when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
					.thenReturn(currentCountResponse).thenReturn(previousCountResponse);

			Map<String, Object> result = alarmService.getAllAlarm(startDate, endDate);

			assertNotNull(result);
			assertEquals(10L, result.get(Constants.TOTAL_ALARM_COUNT));
			assertEquals(5L, result.get(Constants.DIFFERENCE));
			assertEquals("100.00", result.get(Constants.PERCENTAGE));
		}
	}

	@Test
	void testUpdateAlarmAsResolved_IN_PROGRESS_Success() throws IOException {
	    UpdateAlarmDTO dto = new UpdateAlarmDTO();
	    dto.setStatus(AlarmStatusEnum.IN_PROGRESS.getValue());
	    dto.setResolvedBy("admin");
	    dto.setAlarmId(List.of("ALARM-123"));

	    String mockTime = "2024-05-01T12:00:00";

	    try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
	        mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(anyLong()))
	                    .thenReturn(mockTime);

	        SearchHit hit = mock(SearchHit.class);
	        when(hit.getId()).thenReturn("doc-123");
	        when(hit.getSourceAsMap()).thenReturn(new HashMap<>());

	        SearchHits hits = mock(SearchHits.class);
	        SearchHit[] hitsArray = new SearchHit[] { hit };
	        when(hits.getHits()).thenReturn(hitsArray);
	        when(hits.getTotalHits()).thenReturn(new TotalHits(2, TotalHits.Relation.EQUAL_TO));
	        Iterator<SearchHit> hitIterator = mock(Iterator.class);
	        when(hitIterator.hasNext()).thenReturn(true, false);
	        when(hitIterator.next()).thenReturn(hit);
	        when(hits.iterator()).thenReturn(hitIterator);

	        SearchResponse searchResponse = mock(SearchResponse.class);
	        when(searchResponse.getHits()).thenReturn(hits);

	        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(searchResponse);
	        when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
	            .thenReturn(mock(UpdateResponse.class));

	        ResponseDTO response = alarmService.updateAlarmAsResolved(dto);

	        assertTrue(response.isSuccess());
	        assertEquals(Constants.UPDATED, ((Map<?, ?>) response.getData()).get(Constants.MESSAGE));
	    }
	}




    @Test
    void testUpdateAlarmAsResolved_InvalidStatus() throws IOException {
        UpdateAlarmDTO dto = new UpdateAlarmDTO();
        dto.setStatus("UNKNOWN");
        dto.setAlarmId(List.of("ALARM-XYZ"));

        ResponseDTO response = alarmService.updateAlarmAsResolved(dto);

        assertFalse(response.isSuccess());
        assertEquals("Invalid status provided", ((Map<?, ?>) response.getData()).get(Constants.MESSAGE));
    }

    @Test
    void testUpdateAlarmAsResolved_DataNotPresent_ThrowsException() throws IOException {
        UpdateAlarmDTO dto = new UpdateAlarmDTO();
        dto.setStatus(AlarmStatusEnum.CLOSED.getValue());
        dto.setAlarmId(List.of("A1", "A2"));

        String mockTime = "2024-05-01T12:00:00";

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(anyLong())).thenReturn(mockTime);

            SearchHits hits = mock(SearchHits.class);
            when(hits.getTotalHits()).thenReturn(new TotalHits(1, Relation.EQUAL_TO));

            SearchResponse searchResponse = mock(SearchResponse.class);
            when(searchResponse.getHits()).thenReturn(hits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

            CatsCustomException exception = assertThrows(
                CatsCustomException.class,
                () -> alarmService.updateAlarmAsResolved(dto)
            );

            assertEquals("data.not.present", exception.getErrorMsg());
            assertEquals(Constants.DATA_NOT_PRESENT, exception.getCause().getMessage());
        }
    }
    @Test
    void testGetTimelineDetailsOfAlarmById_Success() throws IOException {
        String alarmId = "ALARM-123";

        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(Constants.CREATED_ON, "2024-05-01T12:00:00");
        sourceMap.put(Constants.ASSIGNED_ON, "2024-05-01T12:05:00");
        sourceMap.put(Constants.ASSIGNED_TO, "admin");
        sourceMap.put(Constants.RESOLVED_ON, "2024-05-01T12:10:00");
        sourceMap.put(Constants.RESOLVED_BY, "admin");
        sourceMap.put(Constants.FILTER_STATUS, AlarmStatusEnum.CLOSED.getValue());
        sourceMap.put(Constants.LAST_STATUS_CHANGE_TIME, "2024-05-01T12:15:00");

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_8(anyString()))
                    .thenReturn("2024-05-01 12:00");

            SearchHit hit = mock(SearchHit.class);
            when(hit.getSourceAsMap()).thenReturn(sourceMap);
            SearchHits hits = mock(SearchHits.class);
            when(hits.getTotalHits()).thenReturn(new TotalHits(1, TotalHits.Relation.EQUAL_TO));
            when(hits.getAt(0)).thenReturn(hit);
            SearchResponse response = mock(SearchResponse.class);
            when(response.getHits()).thenReturn(hits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(response);

            ResponseDTO result = alarmService.getTimelineDetailsOfAlarmById(alarmId);

            assertTrue(result.isSuccess());
            List<?> data = (List<?>) result.getData();
            assertEquals(4, data.size());
            Map<?, ?> createdEntry = (Map<?, ?>) data.get(0);
            assertEquals(Constants.CREATED_MESSAGE, createdEntry.get(Constants.MESSAGE));
        }
    }
    @Test
    void testGetResolvedAlarmCount_Success() throws IOException {
        long startTime = 1700000000000L;
        long endTime = 1700003600000L;

        String currentStartTime = "2024-05-01T10:00:00";
        String currentEndTime = "2024-05-01T11:00:00";
        String startTimePre = "2024-05-01T09:00:00";

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startTime))
                        .thenReturn(currentStartTime);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endTime))
                        .thenReturn(currentEndTime);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startTime - (endTime - startTime)))
                        .thenReturn(startTimePre);

            CountResponse currentCountResponse = mock(CountResponse.class);
            when(currentCountResponse.getCount()).thenReturn(10L);

            CountResponse previousCountResponse = mock(CountResponse.class);
            when(previousCountResponse.getCount()).thenReturn(5L);

            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(currentCountResponse)
                .thenReturn(previousCountResponse);

            ResponseDTO result = alarmService.getResolvedAlarmCount(startTime, endTime);

            assertTrue(result.isSuccess());

            Map<?, ?> data = (Map<?, ?>) result.getData();
            assertEquals(10L, data.get(Constants.RESOLVED_ALARM));
            assertEquals(5L, data.get(Constants.DIFFERENCE));
            assertEquals(100.0, (Double) data.get(Constants.PERCENTAGE), 0.001);
        }
    }
    @Test
    void testGetNewAlarms_Success() throws IOException {
        long startDate = 1700000000000L;
        long endDate = 1700003600000L;

        String currentStartDate = "2024-05-01T10:00:00";
        String currentEndDate = "2024-05-01T11:00:00";
        String previousStartDate = "2024-05-01T09:00:00";

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate))
                    .thenReturn(currentStartDate);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endDate))
                    .thenReturn(currentEndDate);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate)))
                    .thenReturn(previousStartDate);

            SearchResponse currentResponse = mock(SearchResponse.class);
            SearchHits currentHits = mock(SearchHits.class);
            when(currentHits.getTotalHits()).thenReturn(new TotalHits(10, TotalHits.Relation.EQUAL_TO));
            when(currentResponse.getHits()).thenReturn(currentHits);

            SearchResponse previousResponse = mock(SearchResponse.class);
            SearchHits previousHits = mock(SearchHits.class);
            when(previousHits.getTotalHits()).thenReturn(new TotalHits(5, TotalHits.Relation.EQUAL_TO));
            when(previousResponse.getHits()).thenReturn(previousHits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(currentResponse)
                    .thenReturn(previousResponse);

            Map<String, Object> result = alarmService.getNewAlarms(startDate, endDate);

            assertEquals(10L, result.get(Constants.NEW_ALARM_COUNT));
            assertEquals(5L, result.get(Constants.DIFFERENCE));
            assertEquals("100.00", result.get(Constants.PERCENTAGE));
        }
    }
    @Test
    void testGetNewAlarms_BothCountsZero() throws IOException {
        long startDate = 1700000000000L;
        long endDate = 1700003600000L;

        String currentStartDate = "2024-05-01T10:00:00";
        String currentEndDate = "2024-05-01T11:00:00";
        String previousStartDate = "2024-05-01T09:00:00";

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate))
                    .thenReturn(currentStartDate);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endDate))
                    .thenReturn(currentEndDate);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate)))
                    .thenReturn(previousStartDate);

            SearchResponse currentResponse = mock(SearchResponse.class);
            SearchHits currentHits = mock(SearchHits.class);
            when(currentHits.getTotalHits()).thenReturn(new TotalHits(0, TotalHits.Relation.EQUAL_TO));
            when(currentResponse.getHits()).thenReturn(currentHits);

            SearchResponse previousResponse = mock(SearchResponse.class);
            SearchHits previousHits = mock(SearchHits.class);
            when(previousHits.getTotalHits()).thenReturn(new TotalHits(0, TotalHits.Relation.EQUAL_TO));
            when(previousResponse.getHits()).thenReturn(previousHits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(currentResponse)
                    .thenReturn(previousResponse);

            Map<String, Object> result = alarmService.getNewAlarms(startDate, endDate);

            assertEquals(0L, result.get(Constants.NEW_ALARM_COUNT));
            assertEquals(0L, result.get(Constants.DIFFERENCE));
            assertEquals("0.00", result.get(Constants.PERCENTAGE)); // branch where both counts are 0
        }
    }
    @Test
    void testGetNewAlarms_PreviousZero_CurrentNonZero() throws IOException {
        long startDate = 1700000000000L;
        long endDate = 1700003600000L;

        String currentStartDate = "2024-05-01T10:00:00";
        String currentEndDate = "2024-05-01T11:00:00";
        String previousStartDate = "2024-05-01T09:00:00";

        try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate))
                    .thenReturn(currentStartDate);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endDate))
                    .thenReturn(currentEndDate);
            mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate)))
                    .thenReturn(previousStartDate);

            SearchResponse currentResponse = mock(SearchResponse.class);
            SearchHits currentHits = mock(SearchHits.class);
            when(currentHits.getTotalHits()).thenReturn(new TotalHits(7, TotalHits.Relation.EQUAL_TO));
            when(currentResponse.getHits()).thenReturn(currentHits);

            SearchResponse previousResponse = mock(SearchResponse.class);
            SearchHits previousHits = mock(SearchHits.class);
            when(previousHits.getTotalHits()).thenReturn(new TotalHits(0, TotalHits.Relation.EQUAL_TO));
            when(previousResponse.getHits()).thenReturn(previousHits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(currentResponse)
                    .thenReturn(previousResponse);

            Map<String, Object> result = alarmService.getNewAlarms(startDate, endDate);

            assertEquals(7L, result.get(Constants.NEW_ALARM_COUNT));
            assertEquals(7L, result.get(Constants.DIFFERENCE));
            assertEquals("100.00", result.get(Constants.PERCENTAGE));
        }
    }
    @Test
    void testGetNewAlarmCount_ThrowsIOException() throws Exception {
        String startDate = "2024-05-01T10:00:00";
        String endDate = "2024-05-01T11:00:00";

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Connection failed"));

        Method method = AlarmServiceImpl.class.getDeclaredMethod("getNewAlarmCount", String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException thrown = assertThrows(
                InvocationTargetException.class,
                () -> method.invoke(alarmService, startDate, endDate)
        );

        Throwable cause = thrown.getCause();
        assertTrue(cause instanceof ElasticCustomException);
    }

    @Test
    void testGetOverdueAlarmCount_Success() throws IOException {
        LocalDateTime now = LocalDateTime.of(2024, 5, 1, 12, 0);
        LocalDateTime expectedCurrentStart = now.minusHours(48);
        LocalDateTime expectedCurrentEnd = now.minusHours(24);
        LocalDateTime expectedPreviousStart = now.minusHours(72);

        CountResponse currentResponse = mock(CountResponse.class);
        when(currentResponse.getCount()).thenReturn(15L);

        CountResponse previousResponse = mock(CountResponse.class);
        when(previousResponse.getCount()).thenReturn(10L);

        when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(currentResponse)
                .thenReturn(previousResponse);

        try (MockedStatic<LocalDateTime> mockedStatic = mockStatic(LocalDateTime.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(LocalDateTime::now).thenReturn(now);

            ResponseDTO response = alarmService.getOverdueAlarmCount();

            assertTrue(response.isSuccess());
            Map<String, Object> data = (Map<String, Object>) response.getData();

            assertEquals(15L, data.get(Constants.OVERDUE_ALARMS));
            assertEquals(5L, data.get(Constants.DIFFERENCE));
            assertEquals(50.00, (Double) data.get(Constants.PERCENTAGE));
        }
    }
    @Test
    void testGetMeanTimeToResolveAlarms_Success() throws IOException {
        long startDate = 1700000000000L;
        long endDate = 1700003600000L;
        String currentStart = "2023-11-14T00:00:00Z";
        String currentEnd = "2023-11-14T01:00:00Z";
        String previousStart = "2023-11-13T23:00:00Z";

        try (MockedStatic<LocatDateAndTimeUtils> mockedUtils = mockStatic(LocatDateAndTimeUtils.class)) {
            mockedUtils.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate)).thenReturn(currentStart);
            mockedUtils.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endDate)).thenReturn(currentEnd);
            mockedUtils.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate))).thenReturn(previousStart);

            SearchResponse countResponse = mock(SearchResponse.class);
            SearchHits countHits = mock(SearchHits.class);
            when(countHits.getTotalHits()).thenReturn(new TotalHits(2L, TotalHits.Relation.EQUAL_TO));
            when(countResponse.getHits()).thenReturn(countHits);
            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(countResponse)  
                    .thenReturn(buildSearchResponseWithHits(List.of(
                            buildSearchHit("2023-11-14T00:00:00Z", "2023-11-14T00:45:00Z"),
                            buildSearchHit("2023-11-14T00:10:00Z", "2023-11-14T00:50:00Z")
                    )))
                    .thenReturn(countResponse) 
                    .thenReturn(buildSearchResponseWithHits(List.of(
                            buildSearchHit("2023-11-13T23:00:00Z", "2023-11-13T23:20:00Z"),
                            buildSearchHit("2023-11-13T23:15:00Z", "2023-11-13T23:30:00Z")
                    )));

            Map<String, Object> result = alarmService.getMeanTimeToResolveAlarms(startDate, endDate);

            assertNotNull(result);
            assertEquals("00:42:00", result.get(Constants.MTTR));
            assertEquals(25L, result.get(Constants.DIFFERENCE));  
            assertEquals("147.06", result.get(Constants.PERCENTAGE)); 
        }
    }
    private SearchResponse buildSearchResponseWithHits(List<SearchHit> hitsList) {
        SearchHits hits = new SearchHits(hitsList.toArray(new SearchHit[0]), new TotalHits(hitsList.size(), TotalHits.Relation.EQUAL_TO), 1.0f);
        SearchResponse response = mock(SearchResponse.class);
        when(response.getHits()).thenReturn(hits);
        return response;
    }

    private SearchHit buildSearchHit(String createdOn, String resolvedOn) {
        SearchHit hit = mock(SearchHit.class);
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put(Constants.CREATED_ON, createdOn);
        sourceMap.put("resolved_on", resolvedOn);
        when(hit.getSourceAsMap()).thenReturn(sourceMap);
        return hit;
    }
    @Test
    void testGetAlarmIncidents_Success() throws IOException {
        String alarmId = "alarm-123";
        int pageNumber = 0;
        int pageSize = 10;

        SearchHit alarmIncidentHit = mock(SearchHit.class);
        Map<String, Object> alarmIncidentSource = new HashMap<>();
        alarmIncidentSource.put(Constants.INCIDENT_ID, "incident-456");
        when(alarmIncidentHit.getSourceAsMap()).thenReturn(alarmIncidentSource);

        SearchHits alarmHits = new SearchHits(new SearchHit[]{alarmIncidentHit}, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);
        SearchResponse alarmIncidentSearchResponse = mock(SearchResponse.class);
        when(alarmIncidentSearchResponse.getHits()).thenReturn(alarmHits);

        SearchHit incidentHit = mock(SearchHit.class);
        Map<String, Object> incidentSource = new HashMap<>();
        incidentSource.put("title", "Test Incident");
        when(incidentHit.getSourceAsMap()).thenReturn(incidentSource);

        SearchHits incidentHits = new SearchHits(new SearchHit[]{incidentHit}, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);
        SearchResponse incidentInfoSearchResponse = mock(SearchResponse.class);
        when(incidentInfoSearchResponse.getHits()).thenReturn(incidentHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
            .thenReturn(alarmIncidentSearchResponse)  
            .thenReturn(incidentInfoSearchResponse); 

        ResponseDTO result = alarmService.getAlarmIncidents(alarmId, pageNumber, pageSize);

        assertTrue(result.isSuccess());
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertNotNull(data);
        assertEquals(1L, data.get(Constants.TOTAL_COUNT));
        List<Map<String, Object>> incidents = (List<Map<String, Object>>) data.get(Constants.DATA_KEY);
        assertEquals(1, incidents.size());
        assertEquals("Test Incident", incidents.get(0).get("title"));
    }
    @Test
    void testGetAlarmEvents_Success() throws IOException {
        String alarmId = "alarm-123";
        int pageNumber = 0;
        int pageSize = 10;

        Map<String, Object> eventInfo = new HashMap<>();
        eventInfo.put(Constants.INDEXES, Arrays.asList("event-index-1", "event-index-2"));
        eventInfo.put(Constants.LOGIDS, Arrays.asList("log-1", "log-2"));

        Map<String, Object> alarmSource = new HashMap<>();
        alarmSource.put(Constants.EVENT_INFO, eventInfo);

        SearchHit alarmEventHit = mock(SearchHit.class);
        when(alarmEventHit.getSourceAsMap()).thenReturn(alarmSource);
        SearchHits alarmHits = new SearchHits(new SearchHit[]{alarmEventHit}, new TotalHits(1, TotalHits.Relation.EQUAL_TO), 1.0f);
        SearchResponse alarmSearchResponse = mock(SearchResponse.class);
        when(alarmSearchResponse.getHits()).thenReturn(alarmHits);

        Map<String, Object> eventData = new HashMap<>();
        eventData.put("message", "Test log message");

        SearchHit eventHit = mock(SearchHit.class);
        when(eventHit.getSourceAsMap()).thenReturn(eventData);
        SearchHits eventHits = new SearchHits(new SearchHit[]{eventHit}, new TotalHits(2, TotalHits.Relation.EQUAL_TO), 1.0f);
        SearchResponse eventSearchResponse = mock(SearchResponse.class);
        when(eventSearchResponse.getHits()).thenReturn(eventHits);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
            .thenReturn(alarmSearchResponse)  
            .thenReturn(eventSearchResponse); 

        ResponseDTO result = alarmService.getAlarmEvents(alarmId, pageNumber, pageSize);

        assertTrue(result.isSuccess());
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertNotNull(data);
//        assertEquals(2.0, data.get(Constants.TOTAL_COUNT)); 
        List<Map<String, Object>> logs = (List<Map<String, Object>>) data.get(Constants.DATA_KEY);
        assertEquals(1, logs.size());
        assertEquals("Test log message", logs.get(0).get("message"));
    }
    @Test
    void testGetMeanTimeToAcknowledge() throws Exception {
        long startTime = 1609459200000L; 
        long endTime = 1609462800000L; 

        SearchResponse currentResponse = mockSearchResponse(30); 
        SearchResponse previousResponse = mockSearchResponse(60);
        
        doReturn(currentResponse).when(restHighLevelClient).search(any(), eq(RequestOptions.DEFAULT));
        doReturn(previousResponse).when(restHighLevelClient).search(any(), eq(RequestOptions.DEFAULT));

        ResponseDTO responseDTO = alarmService.getMeanTimeToAcknowledge(startTime, endTime);
        
        assertNotNull(responseDTO);
        assertTrue(responseDTO.isSuccess());
        
        Map<String, Object> resultData = (Map<String, Object>) responseDTO.getData();
        assertNotNull(resultData);

        String mtta = (String) resultData.get(Constants.MTTA);
        assertTrue(mtta.matches("\\d{2}:\\d{2}:00"));

        long difference = (Long) resultData.get(Constants.DIFFERENCE);
        double percentage = (Double) resultData.get(Constants.PERCENTAGE);

        assertEquals(0L, difference);
        assertEquals(0.0, percentage, 0.1);

        SearchResponse emptyResponse = mockEmptySearchResponse();
        doReturn(emptyResponse).when(restHighLevelClient).search(any(), eq(RequestOptions.DEFAULT));
        doReturn(emptyResponse).when(restHighLevelClient).search(any(), eq(RequestOptions.DEFAULT));

        ResponseDTO emptyResponseDTO = alarmService.getMeanTimeToAcknowledge(startTime, endTime);
        
        assertNotNull(emptyResponseDTO);
        assertTrue(emptyResponseDTO.isSuccess());
        
        Map<String, Object> emptyResultData = (Map<String, Object>) emptyResponseDTO.getData();
        assertNotNull(emptyResultData);

        assertEquals("00:00:00", emptyResultData.get(Constants.MTTA));
        assertEquals(0L, emptyResultData.get(Constants.DIFFERENCE));
        assertEquals(0.0, emptyResultData.get(Constants.PERCENTAGE));
    }

    private SearchResponse mockSearchResponse(long minutesDifference) {
        SearchHit hit = mock(SearchHit.class);
        Map<String, Object> sourceAsMap = new HashMap<>();
        
        String assignedTime = String.format("2021-01-01T00:00:%02dZ", minutesDifference % 60);
        sourceAsMap.put(Constants.CREATED_ON, Instant.parse("2021-01-01T00:00:00Z").toString());
        sourceAsMap.put(Constants.ASSIGNED_ON, Instant.parse(assignedTime).toString());
        
        when(hit.getSourceAsMap()).thenReturn(sourceAsMap);

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[] { hit });
        
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        return searchResponse;
    }


    private SearchResponse mockEmptySearchResponse() {
        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getHits()).thenReturn(new SearchHit[] {});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        return searchResponse;
    }

    @Test
    void testCreateAndAssignIncident() throws IOException {
        CreateAndAssignIncidentDTO dto = new CreateAndAssignIncidentDTO();
        dto.setIncidentTitle("Incident Title");
        dto.setSeverity("High");
        dto.setAssigneeId("123");
        dto.setAssigneeName("John Doe");
        dto.setAssignedGroup("Group A");
        dto.setStatus("Open");
        dto.setAlarmList(Arrays.asList("ALARM_1", "ALARM_2"));

        Map<String, Object> incidentInfoMap = new HashMap<>();
        incidentInfoMap.put("incidentId", "INC_#_12345");
        when(objectMapper.convertValue(any(IncidentInfo.class), eq(Map.class)))
                .thenReturn(incidentInfoMap);

        when(objectMapper.convertValue(any(AlarmIncidentMappingDTO.class), eq(Map.class)))
                .thenReturn(new HashMap<>());

        IndexResponse indexResponse = mock(IndexResponse.class);
        when(indexResponse.getId()).thenReturn(UUID.randomUUID().toString());
        when(restHighLevelClient.index(any(IndexRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(indexResponse);

        SearchHit mockSearchHit = mock(SearchHit.class);
        when(mockSearchHit.getId()).thenReturn("docId123");
        Map<String, Object> sourceMap = new HashMap<>();
        when(mockSearchHit.getSourceAsMap()).thenReturn(sourceMap);

        SearchHits searchHits = mock(SearchHits.class);
        when(searchHits.getTotalHits()).thenReturn(
				new org.apache.lucene.search.TotalHits(2L, org.apache.lucene.search.TotalHits.Relation.EQUAL_TO));
        when(searchHits.getAt(0)).thenReturn(mockSearchHit);
        when(searchHits.getHits()).thenReturn(new SearchHit[]{mockSearchHit});

        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchResponse.getHits()).thenReturn(searchHits);

        when(restHighLevelClient.search(any(), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse);

        UpdateResponse updateResponse = mock(UpdateResponse.class);
        when(updateResponse.getResult()).thenReturn(org.elasticsearch.action.DocWriteResponse.Result.UPDATED);
        when(restHighLevelClient.update(any(), eq(RequestOptions.DEFAULT)))
                .thenReturn(updateResponse);

        Map<String, Object> result = alarmService.createAndAssignIncident(dto);

        assertNotNull(result);
        assertEquals("INC_#_12345", result.get("incidentId"));
        verify(restHighLevelClient, atLeast(1)).index(any(IndexRequest.class), eq(RequestOptions.DEFAULT));
        verify(restHighLevelClient, times(2)).search(any(), eq(RequestOptions.DEFAULT));
        verify(restHighLevelClient, times(2)).update(any(), eq(RequestOptions.DEFAULT));
    }
    @Test
    void testGetAlarmStatus() {
        AlarmStatusEntity entity1 = new AlarmStatusEntity();
        entity1.setId("123");
        entity1.setName("name123");

        AlarmStatusEntity entity2 = new AlarmStatusEntity();
        entity2.setId("456");
        entity2.setName("name456");

        List<AlarmStatusEntity> entities = Arrays.asList(entity1, entity2);

        MasterDataDTO dto1 = new MasterDataDTO();
        dto1.setId("123");
        dto1.setName("name123");

        MasterDataDTO dto2 = new MasterDataDTO();
        dto2.setId("456");
        dto2.setName("name456");

        when(alarmStatusRepository.findAll()).thenReturn(entities);
        when(mapper.map(entity1, MasterDataDTO.class)).thenReturn(dto1);
        when(mapper.map(entity2, MasterDataDTO.class)).thenReturn(dto2);

        ResponseDTO response = alarmService.getAlarmStatus();

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertNull(response.getErrorInfo());

        List<MasterDataDTO> resultList = (List<MasterDataDTO>) response.getData();
        assertEquals(2, resultList.size());

        assertEquals("name123", resultList.get(0).getName());
        assertEquals("name456", resultList.get(1).getName());

        verify(alarmStatusRepository, times(1)).findAll();
        verify(mapper, times(1)).map(entity1, MasterDataDTO.class);
        verify(mapper, times(1)).map(entity2, MasterDataDTO.class);
    }

   
        @Test
        void testGetMeanTimeBetweenFailure_Success() throws IOException {
            long startDate = 1609459200000L;
            long endDate = 1609462800000L;

            List<String> currentTimestamps = List.of(
                "2021-01-01T00:00:00Z",
                "2021-01-01T00:15:00Z",
                "2021-01-01T00:45:00Z"
            );

            List<String> previousTimestamps = List.of(
                "2020-12-31T23:00:00Z",
                "2020-12-31T23:30:00Z"
            );

            SearchResponse currentResponse = mockSearchResponseWithTimestamps(currentTimestamps);
            SearchResponse currentEmptyPage = mockSearchResponseWithTimestamps(List.of());

            SearchResponse previousResponse = mockSearchResponseWithTimestamps(previousTimestamps);
            SearchResponse previousEmptyPage = mockSearchResponseWithTimestamps(List.of());

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(currentResponse)  
                .thenReturn(currentEmptyPage) 
                .thenReturn(previousResponse) 
                .thenReturn(previousEmptyPage);

            Map<String, Object> result = alarmService.getMeanTimeBetweenFailure(startDate, endDate);

            assertNotNull(result);
            assertTrue(result.containsKey(Constants.MTBF));
            assertTrue(result.containsKey(Constants.DIFFERENCE));
            assertTrue(result.containsKey(Constants.PERCENTAGE));

            String mtbf = (String) result.get(Constants.MTBF);
            assertTrue(mtbf.matches("\\d{2}:\\d{2}:\\d{2}"));

            String percentage = (String) result.get(Constants.PERCENTAGE);
            assertNotNull(percentage);
        }

        private SearchResponse mockSearchResponseWithTimestamps(List<String> timestamps) {
            SearchHit[] hits = new SearchHit[timestamps.size()];

            for (int i = 0; i < timestamps.size(); i++) {
                SearchHit hit = mock(SearchHit.class);
                Map<String, Object> sourceMap = new HashMap<>();
                sourceMap.put("triggered_rule_timestamp", timestamps.get(i));
                when(hit.getSourceAsMap()).thenReturn(sourceMap);
                when(hit.getSortValues()).thenReturn(new Object[]{timestamps.get(i)});
                hits[i] = hit;
            }

            SearchHits searchHits = new SearchHits(
                hits, new TotalHits(hits.length, TotalHits.Relation.EQUAL_TO), 1.0f
            );
            SearchResponseSections sections = new SearchResponseSections(
                searchHits, null, null, false, null, null, 1
            );

            return new SearchResponse(sections, null, 1, 1, 0, 100, null, null);
        }
        @Test
        void testGetKPIGrapValidDatesReturnsKPIList() throws IOException {
            long startTime = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
            long endTime = LocalDate.now().minusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

            Map<String, Object> hitSourceMap = new HashMap<>();
            hitSourceMap.put("created_on", Instant.now().minus(Duration.ofMinutes(10)).toString());
            hitSourceMap.put("assigned_on", Instant.now().minus(Duration.ofMinutes(5)).toString());
            hitSourceMap.put("resolved_on", Instant.now().toString());
            hitSourceMap.put("status", "Resolved");

            SearchHit mockHit = mock(SearchHit.class);
            when(mockHit.getSourceAsMap()).thenReturn(hitSourceMap);
            when(mockHit.getSortValues()).thenReturn(new Object[]{Instant.now().toEpochMilli()});
            SearchHit[] firstHits = new SearchHit[]{mockHit};

            SearchHit[] secondHits = new SearchHit[]{};

            SearchHits searchHits1 = new SearchHits(firstHits, new TotalHits(1L, TotalHits.Relation.EQUAL_TO), 1.0f);
            SearchResponse searchResponse1 = mock(SearchResponse.class);
            when(searchResponse1.getHits()).thenReturn(searchHits1);

            SearchHits searchHits2 = new SearchHits(secondHits, new TotalHits(0L, TotalHits.Relation.EQUAL_TO), 1.0f);
            SearchResponse searchResponse2 = mock(SearchResponse.class);
            when(searchResponse2.getHits()).thenReturn(searchHits2);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(searchResponse1)
                .thenReturn(searchResponse2);

            List<HashMap<String, Object>> result = alarmService.getKPIGrap(startTime, endTime);

            assertNotNull(result);
            assertFalse(result.isEmpty());

            HashMap<String, Object> firstEntry = result.get(0);
            assertTrue(firstEntry.values().iterator().next() instanceof Map);

            Map<String, Object> kpiValues = (Map<String, Object>) firstEntry.values().iterator().next();
            assertTrue(kpiValues.containsKey("MTBF"));
            assertTrue(kpiValues.containsKey("MTTA"));
            assertTrue(kpiValues.containsKey("MTTR"));
        }


        @Test
        void testGetKPIGrapInvalidDateThrowsRuntimeException() {
            long startTime = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
            long endTime = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

            CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
                alarmService.getKPIGrap(startTime, endTime);
            });

            assertTrue(exception.getMessage().contains("Start date must be before or equal to end date."));
        }
        @Test
        void testGetIncidentAlarmInfoValidIncidentIdsReturnsAlarmInfo() throws IOException {
            List<String> incidentIds = List.of("incident-123");
            List<String> alarmIds = List.of("alarm-456");
            int pageNumber = 0;
            int pageSize = 10;

            SearchHit incidentToAlarmHit = mock(SearchHit.class);
            when(incidentToAlarmHit.getSourceAsMap()).thenReturn(Map.of(Constants.ALARM_ID, "alarm-456"));

            SearchHits incidentSearchHits = new SearchHits(
                    new SearchHit[]{incidentToAlarmHit}, 
                    new TotalHits(1, TotalHits.Relation.EQUAL_TO), 
                    1.0f
            );

            SearchResponse incidentSearchResponse = mock(SearchResponse.class);
            when(incidentSearchResponse.getHits()).thenReturn(incidentSearchHits);

            SearchHit alarmInfoHit = mock(SearchHit.class);
            Map<String, Object> alarmInfoMap = Map.of("alarm_name", "Overheat Alarm", Constants.ALARM_ID, "alarm-456");
            when(alarmInfoHit.getSourceAsMap()).thenReturn(alarmInfoMap);

            SearchHits alarmSearchHits = new SearchHits(
                    new SearchHit[]{alarmInfoHit}, 
                    new TotalHits(1, TotalHits.Relation.EQUAL_TO), 
                    1.0f
            );

            SearchResponse alarmSearchResponse = mock(SearchResponse.class);
            when(alarmSearchResponse.getHits()).thenReturn(alarmSearchHits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(incidentSearchResponse)
                    .thenReturn(alarmSearchResponse);

            ResponseDTO response = alarmService.getIncidentAlarmInfo(incidentIds, pageNumber, pageSize);

            assertNotNull(response);
            assertTrue(response.isSuccess());

            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals(1L, data.get(Constants.TOTAL_COUNT));

            List<Map<String, Object>> alarmDetails = (List<Map<String, Object>>) data.get(IndicesEnum.INCIDENT_INFO.getValue());
            assertNotNull(alarmDetails);
            assertEquals(1, alarmDetails.size());
            assertEquals("alarm-456", alarmDetails.get(0).get(Constants.ALARM_ID));
            assertEquals("Overheat Alarm", alarmDetails.get(0).get("alarm_name"));
        }
        @Test
        void testGetIncidentAlarmInfoNullIncidentIds() {
            List<String> incidentIds = null;

            CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
                    alarmService.getIncidentAlarmInfo(incidentIds, 0, 10)
            );

            assertEquals("incident.id", exception.getErrorMsg());
        }
        @Test
        void testMapAlarmIncidentValidInput() throws IOException {
            AlarmIncidentDTO dto = new AlarmIncidentDTO();
            dto.setAlarmIds(List.of("alarm-1", "alarm-2"));
            dto.setIncidentIds(List.of("incident-A", "incident-B"));

            BulkResponse mockBulkResponse = mock(BulkResponse.class);

            when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(mockBulkResponse);

            ResponseDTO response = alarmService.mapAlarmIncident(dto);

            assertNotNull(response);
            assertTrue(response.isSuccess());

            Map<String, String> responseData = (Map<String, String>) response.getData();
            assertEquals("Incident has been created successfully.", responseData.get(Constants.MESSAGE));
        }
        @Test
        void testMapAlarmIncident() throws IOException {
            AlarmIncidentDTO dto = new AlarmIncidentDTO();
            dto.setAlarmIds(List.of("alarm-1"));
            dto.setIncidentIds(List.of("incident-X"));

            when(restHighLevelClient.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("Simulated failure"));

            CatsCustomException exception = assertThrows(CatsCustomException.class, () ->
                    alarmService.mapAlarmIncident(dto)
            );

            assertEquals("incident.id", exception.getErrorMsg());
        }
        @Test
        void testGetParserTypes() {
            ParserTypeMasterData entity1 = new ParserTypeMasterData();
            ParserTypeMasterData entity2 = new ParserTypeMasterData();

            ParserTypeMasterDataDTO dto1 = new ParserTypeMasterDataDTO();
            ParserTypeMasterDataDTO dto2 = new ParserTypeMasterDataDTO();

            when(parserTypeMasterDataRepository.findAll()).thenReturn(List.of(entity1, entity2));
            when(mapper.map(entity1, ParserTypeMasterDataDTO.class)).thenReturn(dto1);
            when(mapper.map(entity2, ParserTypeMasterDataDTO.class)).thenReturn(dto2);

            ResponseDTO response = alarmService.getParserTypes();

            assertNotNull(response);
            assertTrue(response.isSuccess());

            List<ParserTypeMasterDataDTO> resultList = (List<ParserTypeMasterDataDTO>) response.getData();
            assertEquals(2, resultList.size());
            assertTrue(resultList.contains(dto1));
            assertTrue(resultList.contains(dto2));
        }

        @Test
        void testGetDataParserMasters() {
            String chunkType = "json";
            String oem = "OEM123";

            DataParserMaster parser1 = new DataParserMaster();
            parser1.setId("id1");
            parser1.setName("Parser One");
            parser1.setChunkType(chunkType);
            parser1.setOem(oem);
            parser1.setPattern("pattern-2");

            DataParserMaster parser2 = new DataParserMaster();
            parser2.setId("id2");
            parser2.setName("Parser Two");
            parser2.setChunkType(chunkType);
            parser2.setOem(oem);
            parser2.setPattern("pattern-1");

            when(dataParserMasterRepository.findByChunkTypeAndOem(chunkType, oem))
                    .thenReturn(List.of(parser1, parser2));

            ResponseDTO response = alarmService.getDataParserMasters(chunkType, oem);

            assertNotNull(response);
            assertTrue(response.isSuccess());

            List<DataParserMasterResponseDTO> resultList = (List<DataParserMasterResponseDTO>) response.getData();
            assertEquals(2, resultList.size());
            assertEquals("Parser One", resultList.get(0).getName());
            assertEquals("Parser Two", resultList.get(1).getName());
        }
        
        @Test
        void testGetAlarmDetails_whenAlarmIdIsNull_shouldUseMatchAllQuery() throws Exception {

            SearchResponse searchResponse = mock(SearchResponse.class);
            SearchHits searchHits = new SearchHits(new SearchHit[0], new TotalHits(0, TotalHits.Relation.EQUAL_TO), 1.0f);

            when(searchResponse.getHits()).thenReturn(searchHits);
            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(searchResponse);

            when(severityMasterRepository.findAll()).thenReturn(Collections.emptyList());

            ResponseDTO response = alarmService.getAlarmDetails(0, 10, null);

            assertTrue(response.isSuccess());

            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals(0L, data.get(Constants.TOTAL_COUNT));
        }

        @Test
        void testGetAlarmDetails_whenIndexNotFound_shouldReturnEmptyResponse() throws Exception {

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new ElasticsearchStatusException(
                            "index not found",
                            RestStatus.NOT_FOUND
                    ));

            ResponseDTO response = alarmService.getAlarmDetails(0, 10, "ALARM123");

            assertTrue(response.isSuccess());

            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals(Collections.emptyList(), data.get(Constants.ALARMS));
            assertEquals(0, data.get(Constants.TOTAL_COUNT));
        }


        @Test
        void testGetAlarmDetails_whenIOExceptionOccurs_shouldReturnFailureMessage() throws Exception {

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("ES connection failed"));

            ResponseDTO response = alarmService.getAlarmDetails(0, 10, "ALARM123");

            assertTrue(response.isSuccess());

            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals(Collections.emptyList(), data.get(Constants.ALARMS));
            assertEquals(0, data.get(Constants.TOTAL_COUNT));
        }

        @Test
        void testGetAlarmDetails_whenUnexpectedExceptionOccurs_shouldHandleGracefully() throws Exception {

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new RuntimeException("Unexpected error"));

            ResponseDTO response = alarmService.getAlarmDetails(0, 10, "ALARM123");

            assertTrue(response.isSuccess());

            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals(Collections.emptyList(), data.get(Constants.ALARMS));
            assertEquals(0, data.get(Constants.TOTAL_COUNT));
        }

        @Test
        void testGetAlarmDetails_whenRuleNotFound_shouldThrowCatsCustomException() throws Exception {

            SearchHit hit = new SearchHit(1);
            Map<String, Object> sourceMap = new HashMap<>();
            sourceMap.put(Constants.RULE_ID, "RULE_123");
            hit.sourceRef(new BytesArray(new ObjectMapper().writeValueAsBytes(sourceMap)));

            SearchHits searchHits = new SearchHits(
                    new SearchHit[]{hit},
                    new TotalHits(1, TotalHits.Relation.EQUAL_TO),
                    1.0f
            );

            SearchResponse searchResponse = mock(SearchResponse.class);
            when(searchResponse.getHits()).thenReturn(searchHits);

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(searchResponse);

            when(severityMasterRepository.findAll()).thenReturn(Collections.emptyList());
            when(ruleBuilderRepository.findByRuleId("RULE_123")).thenReturn(null);

            CatsCustomException exception = assertThrows(
                    CatsCustomException.class,
                    () -> alarmService.getAlarmDetails(0, 10, "ALARM123")
            );

            assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
        }

        @Test
        void testGetAllAlarm_whenPreviousAndCurrentCountZero_shouldReturnZeroPercentage() throws Exception {

            try (MockedStatic<LocatDateAndTimeUtils> mocked = mockStatic(LocatDateAndTimeUtils.class)) {

                mocked.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(anyLong()))
                        .thenReturn("2025-01-01T00:00:00");

                when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                        .thenReturn(countResponse);

                when(countResponse.getCount()).thenReturn(0L);

                Map<String, Object> result = alarmService.getAllAlarm(1000L, 2000L);

                assertEquals(0L, result.get(Constants.TOTAL_ALARM_COUNT));
                assertEquals(0L, result.get(Constants.DIFFERENCE));
                assertEquals("0.00", result.get(Constants.PERCENTAGE));
            }
        }


        @Test
        void testGetAllAlarm_whenPreviousZeroAndCurrentNonZero_shouldReturnHundredPercentage() throws Exception {

            try (MockedStatic<LocatDateAndTimeUtils> mocked = mockStatic(LocatDateAndTimeUtils.class)) {

                mocked.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(anyLong()))
                        .thenReturn("2025-01-01T00:00:00");

                when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                        .thenReturn(countResponse);

                when(countResponse.getCount())
                        .thenReturn(10L)
                        .thenReturn(0L);

                Map<String, Object> result = alarmService.getAllAlarm(1000L, 2000L);

                assertEquals(10L, result.get(Constants.TOTAL_ALARM_COUNT));
                assertEquals(10L, result.get(Constants.DIFFERENCE));
                assertEquals("100.00", result.get(Constants.PERCENTAGE));
            }
        }

        @Test
        void testGetAllAlarm_whenElasticsearchCountFails_shouldThrowElasticCustomException() throws Exception {

            try (MockedStatic<LocatDateAndTimeUtils> mocked = mockStatic(LocatDateAndTimeUtils.class)) {

                mocked.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(anyLong()))
                        .thenReturn("2025-01-01T00:00:00");

                when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                        .thenThrow(new IOException("ES connection error"));

                ElasticCustomException exception = assertThrows(
                        ElasticCustomException.class,
                        () -> alarmService.getAllAlarm(1000L, 2000L)
                );

                assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
            }
        }
        
        @Test
        void testUpdateAlarmAsResolved_whenSearchThrowsIOException_shouldThrowElasticCustomException() throws Exception {

            UpdateAlarmDTO dto = new UpdateAlarmDTO();
            dto.setStatus(AlarmStatusEnum.CLOSED.getValue());
            dto.setAlarmId(List.of("ALARM_1"));

            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("ES search failed"));

            ElasticCustomException ex = assertThrows(
                    ElasticCustomException.class,
                    () -> alarmService.updateAlarmAsResolved(dto)
            );

            assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
        }

        @Test
        void testUpdateAlarmAsResolved_whenUpdateFails_shouldThrowElasticCustomException() throws Exception {
            UpdateAlarmDTO dto = new UpdateAlarmDTO();
            dto.setStatus(AlarmStatusEnum.CLOSED.getValue());
            dto.setAlarmId(List.of("ALARM_1"));
            SearchHit hit = new SearchHit(1);
            hit.sourceRef(new BytesArray("{\"key\":\"value\"}"));
            SearchHits hits = new SearchHits(
                    new SearchHit[]{hit},
                    new TotalHits(1, TotalHits.Relation.EQUAL_TO),
                    1.0f
            );
            when(mockSearchResponse.getHits()).thenReturn(hits);
            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(mockSearchResponse);
            when(restHighLevelClient.update(any(UpdateRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("ES update failed"));
            ElasticCustomException ex = assertThrows(
                    ElasticCustomException.class,
                    () -> alarmService.updateAlarmAsResolved(dto)
            );
            assertEquals(HttpStatus.BAD_REQUEST.toString(), ex.getErrorCode());
        }

        @Test
        void testUpdateAlarmAsResolved_whenNoAlarmExists_shouldReturnAlarmNotExistMessage() throws Exception {
            UpdateAlarmDTO dto = new UpdateAlarmDTO();
            dto.setStatus(AlarmStatusEnum.CLOSED.getValue());
            dto.setAlarmId(Collections.emptyList());

            SearchHits hits = new SearchHits(
                    new SearchHit[]{},
                    new TotalHits(0, TotalHits.Relation.EQUAL_TO),
                    1.0f
            );
            when(mockSearchResponse.getHits()).thenReturn(hits);
            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenReturn(mockSearchResponse);
            ResponseDTO response = alarmService.updateAlarmAsResolved(dto);
            assertTrue(response.isSuccess());
            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals(Constants.ALARM_NOT_EXIST, data.get(Constants.MESSAGE));
        }
        
        @Test
        void testGetTimelineDetailsOfAlarmById_whenIOExceptionThrown_shouldThrowElasticCustomException() throws IOException {
            String alarmId = "ALARM123";
            when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("Connection failed"));
            ElasticCustomException exception = assertThrows(ElasticCustomException.class, () -> {
                alarmService.getTimelineDetailsOfAlarmById(alarmId);
            });
            assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
            assertEquals("connection.error", exception.getErrorMsg());
            assertTrue(exception.getCause() instanceof IOException);
            assertEquals("Connection failed", exception.getCause().getMessage());
        }
        
        @Test
        void testGetResolvedAlarmCount_whenElasticsearchStatusException_shouldReturnNoIndexMessage() throws IOException {
            long startTime = System.currentTimeMillis() - 3600000;
            long endTime = System.currentTimeMillis();
            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new ElasticsearchStatusException("Index missing", RestStatus.NOT_FOUND));
            ResponseDTO responseDTO = alarmService.getResolvedAlarmCount(startTime, endTime);
            Map<String, Object> response = (Map<String, Object>) responseDTO.getData();
            assertEquals("No such index present in Elasticsearch.", response.get("message"));
            assertEquals(Collections.emptyList(), response.get(Constants.ALARMS));
            assertEquals(0, response.get(Constants.TOTAL_COUNT));
            assertTrue(responseDTO.isSuccess());
        }

        @Test
        void testGetResolvedAlarmCount_whenIOException_shouldReturnConnectionErrorMessage() throws IOException {
            long startTime = System.currentTimeMillis() - 3600000;
            long endTime = System.currentTimeMillis();
            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("Connection failed"));
            ResponseDTO responseDTO = alarmService.getResolvedAlarmCount(startTime, endTime);
            Map<String, Object> response = (Map<String, Object>) responseDTO.getData();
            assertEquals("Failed to connect to Elasticsearch or execute search.", response.get("message"));
            assertEquals(Collections.emptyList(), response.get(Constants.ALARMS));
            assertEquals(0, response.get(Constants.TOTAL_COUNT));
            assertTrue(responseDTO.isSuccess());
        }

        @Test
        void testGetResolvedAlarmCount_whenGenericException_shouldReturnUnexpectedErrorMessage() throws IOException {
            long startTime = System.currentTimeMillis() - 3600000;
            long endTime = System.currentTimeMillis();
            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new RuntimeException("Something went wrong"));
            ResponseDTO responseDTO = alarmService.getResolvedAlarmCount(startTime, endTime);
            Map<String, Object> response = (Map<String, Object>) responseDTO.getData();
            assertEquals("Unexpected error while fetching alarm details: Something went wrong", response.get("message"));
            assertEquals(Collections.emptyList(), response.get(Constants.ALARMS));
            assertEquals(0, response.get(Constants.TOTAL_COUNT));
            assertTrue(responseDTO.isSuccess());
        }
        
        @Test
        void testGetOverdueAlarmCount_ElasticsearchStatusException() throws IOException {
            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new ElasticsearchStatusException("Index missing", RestStatus.NOT_FOUND));
            ResponseDTO response = alarmService.getOverdueAlarmCount();
            assertTrue(response.isSuccess());
            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals("No such index present in Elasticsearch.", data.get("message"));
            assertEquals(0, data.get(Constants.TOTAL_COUNT));
            assertEquals(Collections.emptyList(), data.get(Constants.ALARMS));
        }

        @Test
        void testGetOverdueAlarmCount_IOException() throws IOException {
            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new IOException("Connection failed"));
            ResponseDTO response = alarmService.getOverdueAlarmCount();
            assertTrue(response.isSuccess());
            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertEquals("Failed to connect to Elasticsearch or execute search.", data.get("message"));
            assertEquals(0, data.get(Constants.TOTAL_COUNT));
            assertEquals(Collections.emptyList(), data.get(Constants.ALARMS));
        }

        @Test
        void testGetOverdueAlarmCount_GenericException() throws IOException {
            when(restHighLevelClient.count(any(CountRequest.class), eq(RequestOptions.DEFAULT)))
                    .thenThrow(new RuntimeException("Unexpected failure"));
            ResponseDTO response = alarmService.getOverdueAlarmCount();
            assertTrue(response.isSuccess());
            Map<String, Object> data = (Map<String, Object>) response.getData();
            assertTrue(((String) data.get("message")).contains("Unexpected error while fetching alarm details"));
            assertEquals(0, data.get(Constants.TOTAL_COUNT));
            assertEquals(Collections.emptyList(), data.get(Constants.ALARMS));
        }

        @Test
        void testGetMeanTimeToResolveAlarms_ThrowsIOException() throws Throwable {
            long startDate = 1700000000000L;
            long endDate = 1700003600000L;

            try (MockedStatic<LocatDateAndTimeUtils> mockedStatic = mockStatic(LocatDateAndTimeUtils.class)) {
                mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate))
                        .thenReturn("2024-05-01T10:00:00");
                mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(endDate))
                        .thenReturn("2024-05-01T11:00:00");
                mockedStatic.when(() -> LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate)))
                        .thenReturn("2024-05-01T09:00:00");

                when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Connection failed"));

        ElasticCustomException exception = assertThrows(
                ElasticCustomException.class,
                () -> alarmService.getMeanTimeToResolveAlarms(startDate, endDate)
        );

        assertEquals("connection.error", exception.getErrorMsg());
        assertEquals(HttpStatus.BAD_REQUEST.toString(), exception.getErrorCode());
            }
        }
        
        

}
