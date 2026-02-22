package com.in2it.cats.adapter.serviceImpl;

import java.io.IOException;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import org.apache.lucene.search.TotalHits;
import org.elasticsearch.ElasticsearchStatusException;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.index.query.RangeQueryBuilder;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AlarmIncidentDTO;
import com.in2it.cats.adapter.dto.AlarmIncidentMappingDTO;
import com.in2it.cats.adapter.dto.ChunktypeOemIndexnameResponseDTO;
import com.in2it.cats.adapter.dto.CreateAndAssignIncidentDTO;
import com.in2it.cats.adapter.dto.DataParserMasterResponseDTO;
import com.in2it.cats.adapter.dto.IncidentInfo;
import com.in2it.cats.adapter.dto.MasterDataDTO;
import com.in2it.cats.adapter.dto.ParserTypeMasterDataDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.UpdateAlarmDTO;
import com.in2it.cats.adapter.entity.MappingOfIndexEntity;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.RuleBuilderEntity;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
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
import com.in2it.cats.adapter.repo.RuleBuilderRepository;
import com.in2it.cats.adapter.repo.RuleSeverityMasterRepository;
import com.in2it.cats.adapter.service.AlarmService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AlarmServiceImpl implements AlarmService {

    private final RestHighLevelClient restHighLevelClient;

    private final RuleSeverityMasterRepository severityMasterRepository;

    private final RuleBuilderRepository ruleBuilderRepository;

    private final ObjectMapper objectMapper;

    private final AlarmStatusRepository alarmStatusRepository;

    private final ParserTypeMasterDataRepository parserTypeMasterDataRepository;

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final MappingOfIndexRepository mappingOfIndexRepository;

    private final AdapterRepository adapterRepository;

    private final DataParserMasterRepository dataParserMasterRepository;

    private final ModelMapper mapper;
    /**
     * These service is used to fetch all the alarm details from the elastic search
     *
     *
     * @param pageNumber
     * @param pageSize
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getAlarmDetails(int pageNumber, int pageSize, String alarmId) {
    	Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> responseHelper = new ArrayList<>();
        
        	SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            sourceBuilder.from(pageNumber * pageSize);
            sourceBuilder.size(pageSize);

            if (alarmId != null && !alarmId.isEmpty()) {
                sourceBuilder.query(QueryBuilders.wildcardQuery(Constants.ALARM_ID, "*" + alarmId + "*"));
            } else {
                sourceBuilder.query(QueryBuilders.matchAllQuery());
            }

            sourceBuilder.sort(Constants.LAST_STATUS_CHANGE_TIME, SortOrder.DESC);

            searchRequest.source(sourceBuilder);
            
            SearchResponse searchResponse= null;
            try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (ElasticsearchStatusException e) {
                response.put("message", "No such index present in Elasticsearch.");
                response.put(Constants.ALARMS, Collections.emptyList());
                response.put(Constants.TOTAL_COUNT, 0);
                return new ResponseDTO(true, response, null);

            } catch (IOException e) {
                response.put("message", "Failed to connect to Elasticsearch or execute search.");
                response.put(Constants.ALARMS, Collections.emptyList());
                response.put(Constants.TOTAL_COUNT, 0);
                return new ResponseDTO(true, response, null);

            } catch (Exception e) {
                response.put("message", "Unexpected error while fetching alarm details: " + e.getMessage());
                response.put(Constants.ALARMS, Collections.emptyList());
                response.put(Constants.TOTAL_COUNT, 0);
                return new ResponseDTO(true, response, null);
            }
            List<RuleSeverityMaster> ruleSeverityMasterList = severityMasterRepository.findAll();
            
            for (SearchHit hit : searchResponse.getHits()) {
                Map<String, Object> sourceAsMap = hit.getSourceAsMap();
                if (sourceAsMap.containsKey(Constants.SEVERITY)) {
                    String severity = (String) sourceAsMap.get(Constants.SEVERITY);
                    for (RuleSeverityMaster ruleSeverityMaster : ruleSeverityMasterList) {
                        if (ruleSeverityMaster.getName().equals(severity)) {
                            sourceAsMap.put(Constants.SEVERITY, ruleSeverityMaster);
                            break;
                        }
                    }
                }
                if (sourceAsMap.containsKey(Constants.RULE_ID)) {
                    String ruleId = (String) sourceAsMap.get(Constants.RULE_ID);
                    RuleBuilderEntity ruleBuilderEntity = ruleBuilderRepository.findByRuleId(ruleId);
                    if (ruleBuilderEntity == null) {
                        throw new CatsCustomException(
                                new IllegalArgumentException(Constants.RULE_NOT_FOUND),
                                HttpStatus.NOT_FOUND.toString(), "rule.not.found");
                    }
                    sourceAsMap.put(Constants.CONDITIONS, ruleBuilderEntity.getConditions());
                }
                responseHelper.add(sourceAsMap);
            }
            response.put(Constants.ALARMS, responseHelper);
        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hits=searchResponse.getHits().getTotalHits();
            if(hits!=null)
                totalHits=hits.value;
        }

            response.put(Constants.TOTAL_COUNT, totalHits);
            response.put("message", "Alarm details fetched successfully.");
            return new ResponseDTO(true, response, null);
		
    }




    /**
     * Retrieves alarm data within the specified date range and calculates the difference
     * and percentage change compared to the previous equivalent time period.
     *
     * @param startDate the start timestamp of the current period
     * @param endDate   the end timestamp of the current period
     * @return a map containing the total alarm count, the difference compared to the previous period,
     * and the percentage change
     * @throws IOException if an error occurs while fetching data from Elasticsearch
     */
    @Override
    public Map<String, Object> getAllAlarm(long startDate, long endDate) throws IOException {
        String currentStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate);
        String currentEndDate = LocatDateAndTimeUtils.localDateAndTime_9(endDate);
        String previousStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate));
        long currentCount = getAlarmCount(currentStartDate, currentEndDate);
        long previousCount = getAlarmCount(previousStartDate, currentStartDate);
        long difference = currentCount - previousCount;
        double percentage;
        if (previousCount == 0) {
            percentage = (currentCount == 0) ? 0.0 : 100.0;
        } else {
            percentage = ((double) difference / previousCount) * 100;
        }
        DecimalFormat df = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        Map<String, Object> results = new HashMap<>();
        results.put(Constants.TOTAL_ALARM_COUNT, currentCount);
        results.put(Constants.DIFFERENCE, difference);
        results.put(Constants.PERCENTAGE, df.format(percentage));
        return results;
    }

    private long getAlarmCount(String startDate, String endDate) throws IOException {
        CountRequest countRequest = new CountRequest(IndicesEnum.ALARM_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder().query(QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(startDate).lte(endDate));
        countRequest.source(sourceBuilder);
        CountResponse countResponse = null;

        try {
            countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
        return countResponse.getCount();
    }

    /**
     * This service is made to update alarm as resolved on elastic search
     *
     * @param updateAlarmDTO
     * @return ResponseDTO
     * @throws IOException
     */
    @Override
    public ResponseDTO updateAlarmAsResolved(UpdateAlarmDTO updateAlarmDTO) throws IOException {

        Map<String, Object> updateMap = new HashMap<>();
        Map<String, Object> response = new HashMap<>();

        if (updateAlarmDTO.getStatus().equals(AlarmStatusEnum.IN_PROGRESS.getValue())) {
            if (updateAlarmDTO.getResolvedBy() != null && !updateAlarmDTO.getResolvedBy().isEmpty()) {
                updateMap.put(Constants.RESOLVED_BY, updateAlarmDTO.getResolvedBy());
                updateMap.put(Constants.LAST_STATUS_CHANGE_TIME, LocatDateAndTimeUtils.localDateAndTime_9(System.currentTimeMillis()));
                updateMap.put(Constants.RESOLVED_ON, LocatDateAndTimeUtils.localDateAndTime_9(System.currentTimeMillis()));
                updateMap.put(Constants.FILTER_STATUS, AlarmStatusEnum.RESOLVED.getValue());
            }
        } else if (updateAlarmDTO.getStatus().equals(AlarmStatusEnum.CLOSED.getValue())) {
            updateMap.put(Constants.LAST_STATUS_CHANGE_TIME, LocatDateAndTimeUtils.localDateAndTime_9(System.currentTimeMillis()));
            updateMap.put(Constants.FILTER_STATUS, AlarmStatusEnum.CLOSED.getValue());
        } else {
            response.put(Constants.MESSAGE, "Invalid status provided");
            return new ResponseDTO(false, response, null);
        }

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(QueryBuilders.boolQuery()
                .must(QueryBuilders.termsQuery(Constants.ALARM_KEYWORD, updateAlarmDTO.getAlarmId()))
        );
        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }

        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hits=searchResponse.getHits().getTotalHits();
            if(hits!=null)
                totalHits=hits.value;
        }

        if(totalHits < updateAlarmDTO.getAlarmId().size())
        {
            throw new CatsCustomException(
                    new IllegalArgumentException(Constants.DATA_NOT_PRESENT),
                    HttpStatus.BAD_REQUEST.toString(), "data.not.present");
        }
        if (totalHits > 0) {
            for (SearchHit searchHit : searchResponse.getHits()) {
                String documentId = searchHit.getId();
                Map<String, Object> sourceMap = searchHit.getSourceAsMap();

                sourceMap.putAll(updateMap);

                UpdateRequest updateRequest = new UpdateRequest(IndicesEnum.ALARM_INFO.getValue(), documentId)
                        .doc(sourceMap, XContentType.JSON);

                try {
                     restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
                } catch (IOException e) {
                    throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
                }
            }

            response.put(Constants.MESSAGE, Constants.UPDATED);
        } else {
            response.put(Constants.MESSAGE, Constants.ALARM_NOT_EXIST);
        }

        return new ResponseDTO(true, response, null);
    }

    /**
     * This service is made to get time line details of alarm by alarmId.
     *
     *
     * @param alarmId
     * @return ResponseDTO
     * @throws IOException
     */
    @Override
    public ResponseDTO getTimelineDetailsOfAlarmById( String alarmId) throws IOException {


        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(QueryBuilders.matchQuery(Constants.ALARM_ID, alarmId));
        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
        List<Map<String, Object>> response = new ArrayList<>();
        if (searchResponse.getHits().getTotalHits().value > 0) {

            Map<String, Object> responseHelper = new HashMap<>();
            Map<String, Object> sourceAsMap = searchResponse.getHits().getAt(0).getSourceAsMap();
            if(sourceAsMap.containsKey(Constants.CREATED_ON))
            {
                responseHelper.put(Constants.DATE_TIME, LocatDateAndTimeUtils.localDateAndTime_8((String)sourceAsMap.get(Constants.CREATED_ON)));

            }
            responseHelper.put(Constants.BY, Constants.CREATED_BY_VALUE);
            responseHelper.put(Constants.HEADER_FIELD_NAME, Constants.CREATED_HEADER);
            responseHelper.put(Constants.MESSAGE, Constants.CREATED_MESSAGE);
            responseHelper.put(Constants.IS_CLOSE, false);
            response.add(responseHelper);

            responseHelper = new HashMap<>();
            if(sourceAsMap.containsKey(Constants.ASSIGNED_ON) && sourceAsMap.get(Constants.ASSIGNED_ON) != null )
            {
                responseHelper.put(Constants.DATE_TIME, LocatDateAndTimeUtils.localDateAndTime_8((String)sourceAsMap.get(Constants.ASSIGNED_ON)));
            }
            if(sourceAsMap.containsKey(Constants.ASSIGNED_TO) && sourceAsMap.get(Constants.ASSIGNED_TO) != null)
            {
                responseHelper.put(Constants.BY, sourceAsMap.get(Constants.ASSIGNED_TO));
                responseHelper.put(Constants.HEADER_FIELD_NAME, Constants.ASSIGNED_HEADER);
                responseHelper.put(Constants.MESSAGE, Constants.ASSIGNED_MESSAGE);
                responseHelper.put(Constants.IS_CLOSE, false);
                response.add(responseHelper);
            }

            responseHelper = new HashMap<>();
            if(sourceAsMap.containsKey(Constants.RESOLVED_BY) && sourceAsMap.get(Constants.RESOLVED_BY) != null)
            {
                responseHelper.put(Constants.BY, sourceAsMap.get(Constants.RESOLVED_BY));

            }
            if(sourceAsMap.containsKey(Constants.RESOLVED_ON) && sourceAsMap.get(Constants.RESOLVED_ON) != null)
            {
                responseHelper.put(Constants.DATE_TIME, LocatDateAndTimeUtils.localDateAndTime_8((String)sourceAsMap.get(Constants.RESOLVED_ON)));
                responseHelper.put(Constants.HEADER_FIELD_NAME, Constants.RESOLVED_HEADER);
                responseHelper.put(Constants.MESSAGE, Constants.RESOLVED_MESSAGE);
                responseHelper.put(Constants.IS_CLOSE, false);
                response.add(responseHelper);
            }

            responseHelper = new HashMap<>();

                if(sourceAsMap.containsKey(Constants.FILTER_STATUS) && ((String)sourceAsMap.get(Constants.FILTER_STATUS)).equalsIgnoreCase(AlarmStatusEnum.CLOSED.getValue()))
                {
                    responseHelper.put(Constants.DATE_TIME, LocatDateAndTimeUtils.localDateAndTime_8((String)sourceAsMap.get(Constants.LAST_STATUS_CHANGE_TIME)));
                    responseHelper.put(Constants.BY, Constants.CREATED_BY_VALUE);
                    responseHelper.put(Constants.HEADER_FIELD_NAME, Constants.CLOSED_HEADER);
                    responseHelper.put(Constants.MESSAGE, Constants.CLOSED_MESSAGE);
                    responseHelper.put(Constants.IS_CLOSE, true);
                    response.add(responseHelper);
                }

        }

        return new ResponseDTO(true, response, null);
    }
    /**
     * This method provides functionality to retrieve the count of resolved alarms
     * within a specified time range and compare it with the count from a previous time period.
     */
    @Override
    public ResponseDTO getResolvedAlarmCount(long startTime, long endTime) {
        Map<String, Object> response = new HashMap<>();
        String indexName = IndicesEnum.ALARM_INFO.getValue();
        long timePreod = endTime - startTime;
        long previousStartTime = startTime - timePreod;
        String currentStartTime = LocatDateAndTimeUtils.localDateAndTime_9(startTime);
        String currentEndTime = LocatDateAndTimeUtils.localDateAndTime_9(endTime);
        String startTimePre = LocatDateAndTimeUtils.localDateAndTime_9(previousStartTime);

        RangeQueryBuilder currentTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(currentStartTime).lte(currentEndTime);
        RangeQueryBuilder previousTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(startTimePre).lte(currentStartTime);

        BoolQueryBuilder currentStatusQuery = QueryBuilders.boolQuery().must(currentTimeRangeQuery).filter(QueryBuilders.termQuery(Constants.STATUS_KEYWORD, AlarmStatusEnum.RESOLVED.getValue()));
        BoolQueryBuilder previousStatusQuery = QueryBuilders.boolQuery().must(previousTimeRangeQuery).filter(QueryBuilders.termQuery(Constants.STATUS_KEYWORD, AlarmStatusEnum.RESOLVED.getValue()));

        CountRequest currentCountRequest = new CountRequest();
        currentCountRequest.indices(indexName);
        currentCountRequest.query(currentStatusQuery);

        CountRequest previousCountRequest = new CountRequest();
        previousCountRequest.indices(indexName);
        previousCountRequest.query(previousStatusQuery);

        CountResponse currentCountResponse = null;
        CountResponse previousCountResponse = null;
        try {
            currentCountResponse = restHighLevelClient.count(currentCountRequest, RequestOptions.DEFAULT);
            previousCountResponse = restHighLevelClient.count(previousCountRequest, RequestOptions.DEFAULT);
        }
        catch (ElasticsearchStatusException e) {
            response.put("message", "No such index present in Elasticsearch.");
            response.put(Constants.ALARMS, Collections.emptyList());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        } catch (IOException e) {
            response.put("message", "Failed to connect to Elasticsearch or execute search.");
            response.put(Constants.ALARMS, Collections.emptyList());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        } catch (Exception e) {
            response.put("message", "Unexpected error while fetching alarm details: " + e.getMessage());
            response.put(Constants.ALARMS, Collections.emptyList());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        }
        long currentCount = currentCountResponse.getCount();
        long previousCount = previousCountResponse.getCount();
        long difference = currentCount - previousCount;
        double percentageDifference = 100.0;
        if (previousCount != 0) {
            percentageDifference = ((double) difference / previousCount) * 100;
        }
        if(difference == 0) percentageDifference = 0.0;
        DecimalFormat decimalFormat = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        response.put(Constants.DIFFERENCE, difference);
        response.put(Constants.RESOLVED_ALARM, currentCount);
        response.put(Constants.PERCENTAGE, Double.valueOf(decimalFormat.format(percentageDifference)));
        return new ResponseDTO(true, response, null);

    }

    @Override
    public Map<String, Object> getNewAlarms(long startDate, long endDate) throws IOException {
        String currentStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate);
        String currentEndDate = LocatDateAndTimeUtils.localDateAndTime_9(endDate);
        String previousStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate));
        long currentCount = getNewAlarmCount(currentStartDate, currentEndDate);
        long previousCount = getNewAlarmCount(previousStartDate, currentStartDate);
        long difference = currentCount - previousCount;
        double percentage;
        if (previousCount == 0) {
            if (currentCount == 0) {
                percentage = 0.0;
            } else {
                percentage = 100.0;
            }
        } else {
            percentage = ((double) difference / previousCount) * 100;
        }
        DecimalFormat df = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        Map<String, Object> results = new HashMap<>();
        results.put(Constants.NEW_ALARM_COUNT, currentCount);
        results.put(Constants.DIFFERENCE, difference);
        results.put(Constants.PERCENTAGE, df.format(percentage));
        return results;
    }

    private long getNewAlarmCount(String startDate, String endDate) throws IOException {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(startDate).lte(endDate))
                .must(QueryBuilders.matchQuery("status", "New"));
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);
        SearchResponse response = null;
        try {
            response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }

        long totalHits=0;
        if(response.getHits()!=null){
            TotalHits hits=response.getHits().getTotalHits();
            if(hits!=null)
                totalHits=hits.value;
        }

        return totalHits;
    }


    /**
     * This method provides functionality to retrieve the count of overdue alarms
     * and compare it with the count from a previous 24 hour.
     */
    @Override
    public ResponseDTO getOverdueAlarmCount() {
        Map<String, Object> response = new HashMap<>();

        String indexName = IndicesEnum.ALARM_INFO.getValue();

        LocalDateTime currentStartTime = LocalDateTime.now().minus(48, ChronoUnit.HOURS);
        LocalDateTime currentEndTime = LocalDateTime.now().minus(24, ChronoUnit.HOURS);
        LocalDateTime startTimePre = LocalDateTime.now().minus(72, ChronoUnit.HOURS);


        RangeQueryBuilder currentTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(currentStartTime).lte(currentEndTime);
        RangeQueryBuilder previousTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(startTimePre).lte(currentStartTime);

        BoolQueryBuilder currentStatusQuery = QueryBuilders.boolQuery().must(currentTimeRangeQuery).filter(QueryBuilders.termsQuery(Constants.STATUS, AlarmStatusEnum.NEW.getValue(), AlarmStatusEnum.IN_PROGRESS.getValue()));
        BoolQueryBuilder previousStatusQuery = QueryBuilders.boolQuery().must(previousTimeRangeQuery).filter(QueryBuilders.termsQuery(Constants.STATUS, AlarmStatusEnum.NEW.getValue(), AlarmStatusEnum.IN_PROGRESS.getValue()));

        CountRequest currentCountRequest = new CountRequest();
        currentCountRequest.indices(indexName);
        currentCountRequest.query(currentStatusQuery);

        CountRequest previousCountRequest = new CountRequest();
        previousCountRequest.indices(indexName);
        previousCountRequest.query(previousStatusQuery);


        CountResponse currentCountResponse = null;
        CountResponse previousCountResponse = null;
        try {
            currentCountResponse = restHighLevelClient.count(currentCountRequest, RequestOptions.DEFAULT);
            previousCountResponse = restHighLevelClient.count(previousCountRequest, RequestOptions.DEFAULT);
        }
        catch (ElasticsearchStatusException e) {
            response.put("message", "No such index present in Elasticsearch.");
            response.put(Constants.ALARMS, Collections.emptyList());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        } catch (IOException e) {
            response.put("message", "Failed to connect to Elasticsearch or execute search.");
            response.put(Constants.ALARMS, Collections.emptyList());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        } catch (Exception e) {
            response.put("message", "Unexpected error while fetching alarm details: " + e.getMessage());
            response.put(Constants.ALARMS, Collections.emptyList());
            response.put(Constants.TOTAL_COUNT, 0);
            return new ResponseDTO(true, response, null);
        }
        long currentCount = currentCountResponse.getCount();
        long previousCount = previousCountResponse.getCount();
        long difference = currentCount - previousCount;
        double percentageDifference = 100.0;
        if (previousCount > 0) {
            percentageDifference = ((double) difference / previousCount) * 100;
        }
        if(difference == 0) percentageDifference = 0.0;
        DecimalFormat decimalFormat = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        response.put(Constants.DIFFERENCE, difference);
        response.put(Constants.OVERDUE_ALARMS, currentCount);
        response.put(Constants.PERCENTAGE, Double.valueOf(decimalFormat.format(percentageDifference)));
        return new ResponseDTO(true, response, null);
    }


    @Override
    public Map<String, Object> getMeanTimeToResolveAlarms(long startDate, long endDate) throws IOException {
        String currentStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate);
        String currentEndDate = LocatDateAndTimeUtils.localDateAndTime_9(endDate);
        String previousStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate));
        List<Long> currentResolutionTimes = getResolutionTimes(currentStartDate, currentEndDate);
        List<Long> previousResolutionTimes = getResolutionTimes(previousStartDate, currentStartDate);
        long currentAvgMinutes = currentResolutionTimes.isEmpty() ? 0 : currentResolutionTimes.stream().mapToLong(Long::longValue).sum() / currentResolutionTimes.size();
        long previousAvgMinutes = previousResolutionTimes.isEmpty() ? 0 : previousResolutionTimes.stream().mapToLong(Long::longValue).sum() / previousResolutionTimes.size();
        String avgFormattedTime = formatMinutesToHHMMSS(currentAvgMinutes);
        double percentage;
        if (previousAvgMinutes == 0) {
            if (currentAvgMinutes == 0) {
                percentage = 0.0;
            } else {
                percentage = 100.0;
            }
        } else {
            percentage = ((double) (currentAvgMinutes - previousAvgMinutes) / previousAvgMinutes) * 100;
        }
        DecimalFormat df = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        Map<String, Object> results = new HashMap<>();
        results.put(Constants.MTTR, avgFormattedTime);
        results.put(Constants.DIFFERENCE, currentAvgMinutes - previousAvgMinutes);
        results.put(Constants.PERCENTAGE, df.format(percentage));
        return results;
    }

    private List<Long> getResolutionTimes(String startDate, String endDate) throws IOException {
        SearchRequest countRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(startDate).lte(endDate))
                .must(QueryBuilders.matchQuery("status", "Resolved"));
        SearchSourceBuilder countSourceBuilder = new SearchSourceBuilder();
        countSourceBuilder.query(boolQuery);
        countSourceBuilder.trackTotalHits(true);
        countRequest.source(countSourceBuilder);
        SearchResponse countResponse = null;
        try {
            countResponse = restHighLevelClient.search(countRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
        long totalCount=0;
        if(countResponse.getHits()!=null){
            TotalHits hits=countResponse.getHits().getTotalHits();
            if(hits!=null)
                totalCount=hits.value;
        }

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQuery).size((int) totalCount);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        List<Long> resolutionTimes = new ArrayList<>();
        for (SearchHit hit : response.getHits().getHits()) {
            Map<String, Object> sourceAsMap = hit.getSourceAsMap();
            if (sourceAsMap.containsKey(Constants.CREATED_ON) && sourceAsMap.containsKey("resolved_on")) {
                String timestampStr = sourceAsMap.get(Constants.CREATED_ON).toString();
                if(sourceAsMap.containsKey("resolved_on")&&sourceAsMap.get("resolved_on")!=null) {
                    String resolvedAtStr = sourceAsMap.get("resolved_on").toString();
                    Instant resolvedAt = Instant.parse(resolvedAtStr);
                    Instant timestamp = Instant.parse(timestampStr);
                    long diffInMinutes = Duration.between(timestamp, resolvedAt).toMinutes();
                    if (diffInMinutes >= 0) {
                        resolutionTimes.add(diffInMinutes);
                    }

                }
            }
        }
        return resolutionTimes;
    }


    private String formatMinutesToHHMMSS(long minutes) {
        long hours = minutes / 60;
        long mins = minutes % 60;
        return String.format("%02d:%02d:00", hours, mins); // Seconds set to 00
    }



    @Override
    public ResponseDTO getAlarmIncidents(String alarmId, int pageNumber, int pageSize) {
        SearchResponse searchResponse = searchAlarmIncidents(alarmId, pageNumber, pageSize);

        List<Map<String, Object>> response = new ArrayList<>();
        Map<String,Object> finalResponse=new HashMap<>();
        long totalCount=0;
        if (searchResponse != null) {
            for (SearchHit hit : searchResponse.getHits()) {
                Map<String, Object> sourceAsMap = hit.getSourceAsMap();
                String incidentId = (String) sourceAsMap.get(Constants.INCIDENT_ID);

                if (incidentId != null && !incidentId.isEmpty()) {
                    SearchResponse searchResponseIncident = searchIncidentInfo(incidentId, pageNumber, pageSize);

                    if (searchResponseIncident != null) {
                        for (SearchHit hitsIncidents : searchResponseIncident.getHits()) {
                            Map<String, Object> incidents = hitsIncidents.getSourceAsMap();
                            response.add(incidents);
                        }
                    }
                } else {
                    throw new CatsCustomException(new IllegalArgumentException("Incident Id is not found."),
                            HttpStatus.BAD_REQUEST.toString(), "incident.id");
                }
            }

            if(searchResponse.getHits()!=null){
                TotalHits hits=searchResponse.getHits().getTotalHits();
                if(hits!=null)
                    totalCount=hits.value;
            }
        }
        finalResponse.put(Constants.DATA_KEY, response);
        finalResponse.put(Constants.TOTAL_COUNT, totalCount);


        return new ResponseDTO(true, finalResponse, null);
    }

    /**
     * Search for Alarm Incidents
     */
    private SearchResponse searchAlarmIncidents(String alarmId, int pageNumber, int pageSize) {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.INCIDENT_ALARM_MAP_INFO.getValue()); //changes the elastic index names with actual.
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.from(pageNumber * pageSize);
        sourceBuilder.size(pageSize);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (alarmId != null && !alarmId.isEmpty()) {
            boolQuery.must(QueryBuilders.termQuery(Constants.ALARM_KEYWORD, alarmId));
        } else {
            throw new CatsCustomException(new IllegalArgumentException("Alarm Id is not found."),
                    HttpStatus.BAD_REQUEST.toString(), "alarm.id");
        }

        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        try {
            return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    /**
     * Search for Incident Info based on incidentId
     */
    private SearchResponse searchIncidentInfo(String incidentId, int pageNumber, int pageSize) {
        SearchRequest searchRequestIncidentInfo = new SearchRequest(IndicesEnum.INCIDENT_INFO.getValue());//changes the elastic index name with actual.
        SearchSourceBuilder sourceBuilderIncident = new SearchSourceBuilder();
        sourceBuilderIncident.from(pageNumber * pageSize);
        sourceBuilderIncident.size(pageSize);

        BoolQueryBuilder boolIncidentQuery = QueryBuilders.boolQuery();
        if (incidentId != null && !incidentId.isEmpty()) {
            boolIncidentQuery.must(QueryBuilders.termQuery(Constants.INCIDENT_KEYWORD, incidentId));
        } else {
            throw new CatsCustomException(new IllegalArgumentException("Incident Id is not found."),
                    HttpStatus.BAD_REQUEST.toString(), "incident.id");
        }

        sourceBuilderIncident.query(boolIncidentQuery);
        searchRequestIncidentInfo.source(sourceBuilderIncident);

        try {
            return restHighLevelClient.search(searchRequestIncidentInfo, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }


    @Override
    public ResponseDTO getAlarmEvents(String alramId, int pageNumber, int pageSize) {

        SearchResponse searchResponse = searchAlarmEvent(alramId);
        Map<String,Object> finalResponse=new HashMap<>();
        List<Map<String, Object>> response = new ArrayList<>();
        SearchResponse searchResponseEvent=null;
        double value=0;
        if (searchResponse.getHits() != null) {
            for (SearchHit hit : searchResponse.getHits()) {

                Map<String, Object> sourceAsMap = hit.getSourceAsMap();
                Map<String,Object> eventInfo= (Map<String,Object>) sourceAsMap.get(Constants.EVENT_INFO);
                List<String> listOfIndexes=(List<String>)eventInfo.get(Constants.INDEXES);
                String[] indexesArray = listOfIndexes.toArray(new String[0]);
                List<String> listLogids=(List<String>)eventInfo.get(Constants.LOGIDS);
                if (listLogids != null && !listLogids.isEmpty()) {
                    searchResponseEvent = searchEventInfo(listLogids, pageNumber, pageSize, indexesArray);
                    if (searchResponseEvent.getHits() != null) {
                            TotalHits hits=searchResponse.getHits().getTotalHits();
                            if(hits!=null)
                                value=hits.value;

                            for (SearchHit hitsEvent : searchResponseEvent.getHits()) {
                            Map<String, Object> incidents = hitsEvent.getSourceAsMap();
                            response.add(incidents);
                        }
                    }
                } else {
                    throw new CatsCustomException(new IllegalArgumentException("Log Id is not found."),
                            HttpStatus.BAD_REQUEST.toString(), "log.id");
                }
            }
        }
        finalResponse.put(Constants.DATA_KEY, response);
        finalResponse.put(Constants.TOTAL_COUNT, value);

        return new ResponseDTO(true, finalResponse, null);
    }



    private SearchResponse searchEventInfo(List<String> logIds, int pageNumber, int pageSize,String[] indexName) {
        String[] listOfIndex = Stream.of(indexName).map(String::toLowerCase).toArray(String[]::new);
        SearchRequest searchRequestEventInfo = new SearchRequest(listOfIndex);
        SearchSourceBuilder sourceBuilderEvent = new SearchSourceBuilder();
        sourceBuilderEvent.from(pageNumber * pageSize);
        sourceBuilderEvent.size(pageSize);

        BoolQueryBuilder boolIncidentQuery = QueryBuilders.boolQuery();
        if (logIds != null && !logIds.isEmpty()) {

            boolIncidentQuery.must(QueryBuilders.termsQuery(Constants.LOGID_KEYWORD, logIds));
        }  else {
            throw new CatsCustomException(new IllegalArgumentException("Log Id is not found."),
                    HttpStatus.BAD_REQUEST.toString(), "log.id");
        }

        sourceBuilderEvent.query(boolIncidentQuery);
        searchRequestEventInfo.source(sourceBuilderEvent);

        try {
            return restHighLevelClient.search(searchRequestEventInfo, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }


    private SearchResponse searchAlarmEvent(String alarmId) {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue()); //changes the elastic index names with actual.
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (alarmId != null && !alarmId.isEmpty()) {
            boolQuery.must(QueryBuilders.termQuery(Constants.ALARM_KEYWORD, alarmId));
        } else {
            throw new CatsCustomException(new IllegalArgumentException("Alarm Id is not found."),
                    HttpStatus.BAD_REQUEST.toString(), "alarm.id");
        }

        sourceBuilder.query(boolQuery);
        searchRequest.source(sourceBuilder);

        try {
            return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    /**
     * This method take start time and end time and return average time to acknowledge and difference with previous time period.
     */
    @Override
    public ResponseDTO getMeanTimeToAcknowledge(long startTime, long endTime) {
        String indexName = IndicesEnum.ALARM_INFO.getValue();
        long timePeriod = endTime - startTime;
        long previousStartTime = startTime - timePeriod;

        String currentStartTime = LocatDateAndTimeUtils.localDateAndTime_9(startTime);
        String currentEndTime = LocatDateAndTimeUtils.localDateAndTime_9(endTime);
        String previousStartTimeFormatted = LocatDateAndTimeUtils.localDateAndTime_9(previousStartTime);

        RangeQueryBuilder currentTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(currentStartTime).lte(currentEndTime);
        RangeQueryBuilder previousTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte(previousStartTimeFormatted).lte(currentStartTime);

        BoolQueryBuilder currentStatusQuery = buildStatusQuery(currentTimeRangeQuery);
        BoolQueryBuilder previousStatusQuery = buildStatusQuery(previousTimeRangeQuery);

        SearchResponse currentSearchResponse = executeSearch(indexName, currentStatusQuery);
        SearchResponse previousSearchResponse = executeSearch(indexName, previousStatusQuery);

        List<Long> currentAcknowledgeTimes = extractAcknowledgeTimes(currentSearchResponse);
        List<Long> previousAcknowledgeTimes = extractAcknowledgeTimes(previousSearchResponse);

        long currentAvgMinutes = calculateAverage(currentAcknowledgeTimes);
        long previousAvgMinutes = calculateAverage(previousAcknowledgeTimes);

        long difference = currentAvgMinutes - previousAvgMinutes;
        String avgFormattedTime = formatMinutesToHHMMSS(currentAvgMinutes);
        double percentageDifference =(difference == 0) ? 0 : calculatePercentageDifference(currentAvgMinutes, previousAvgMinutes);

        Map<String, Object> results = new HashMap<>();
        results.put(Constants.MTTA, avgFormattedTime);
        results.put(Constants.DIFFERENCE, difference);
        results.put(Constants.PERCENTAGE, Double.valueOf(new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT).format(percentageDifference)));

        return new ResponseDTO(true, results, null);
    }


    private BoolQueryBuilder buildStatusQuery(RangeQueryBuilder timeRangeQuery) {
        return QueryBuilders.boolQuery()
                .must(timeRangeQuery)
                .filter(QueryBuilders.termsQuery(Constants.STATUS_KEYWORD,
                        AlarmStatusEnum.IN_PROGRESS.getValue(),
                        AlarmStatusEnum.RESOLVED.getValue(),
                        AlarmStatusEnum.CLOSED.getValue()));
    }

    private SearchResponse executeSearch(String indexName, QueryBuilder query) {
        SearchRequest searchRequest = new SearchRequest(indexName);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(query);
        searchRequest.source(searchSourceBuilder);

        try {
            return restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    private List<Long> extractAcknowledgeTimes(SearchResponse searchResponse) {
        return Arrays.stream(searchResponse.getHits().getHits())
                .filter(hit -> hit.getSourceAsMap().containsKey(Constants.CREATED_ON) && hit.getSourceAsMap().containsKey(Constants.ASSIGNED_ON) && hit.getSourceAsMap().get(Constants.CREATED_ON) != null && hit.getSourceAsMap().get(Constants.ASSIGNED_ON) != null)
                .map(hit -> {
                    Instant createdOn = Instant.parse(hit.getSourceAsMap().get(Constants.CREATED_ON).toString());
                    Instant assignedOn = Instant.parse(hit.getSourceAsMap().get(Constants.ASSIGNED_ON).toString());
                    return Duration.between(createdOn, assignedOn).toMinutes();
                })
                .filter(diffInMinutes -> diffInMinutes >= 0).toList();
    }

    private long calculateAverage(List<Long> times) {
        return times.isEmpty() ? 0 : (long) times.stream().mapToLong(Long::longValue).average().orElse(0);
    }

    private double calculatePercentageDifference(long currentAvg, long previousAvg) {
        if (previousAvg == 0) return 100.0;
        return ((double) (currentAvg - previousAvg) / previousAvg) * 100;
    }


    @Override
    public Map<String, Object> createAndAssignIncident(CreateAndAssignIncidentDTO createAndAssignIncidentDTO) throws IOException {

        IncidentInfo incidentInfo = new IncidentInfo();
        incidentInfo.setIncidentId("INC_#_" + System.currentTimeMillis());
        incidentInfo.setIncidentTitle(createAndAssignIncidentDTO.getIncidentTitle());
        incidentInfo.setSeverity(createAndAssignIncidentDTO.getSeverity());
        incidentInfo.setAssigneeId(createAndAssignIncidentDTO.getAssigneeId());
        incidentInfo.setAssigneeName(createAndAssignIncidentDTO.getAssigneeName());
        incidentInfo.setAssignedOn(LocalDateTime.now());
        incidentInfo.setAssignedGroup(createAndAssignIncidentDTO.getAssignedGroup());
        incidentInfo.setCreatedDate(LocalDateTime.now());
        incidentInfo.setStatus(createAndAssignIncidentDTO.getStatus());
        Map<String,Object> incidentInfoHashMap = objectMapper.convertValue(incidentInfo, Map.class);
        saveDocument(IndicesEnum.INCIDENT_INFO.getValue(),incidentInfoHashMap);

        for(String alarmId : createAndAssignIncidentDTO.getAlarmList())
        {
            AlarmIncidentMappingDTO alarmIncidentMapping = new AlarmIncidentMappingDTO();
            alarmIncidentMapping.setIncidentId(incidentInfo.getIncidentId());
            alarmIncidentMapping.setAlarmId(alarmId);
            Map<String,Object> alarmIncidentMappingHashMap = objectMapper.convertValue(alarmIncidentMapping, Map.class);
            saveDocument(IndicesEnum.INCIDENT_ALARM_MAP_INFO.getValue(),alarmIncidentMappingHashMap);
            updateAlarmAssignee(alarmId,createAndAssignIncidentDTO.getAssigneeName());
        }
        return incidentInfoHashMap;
    }
    public String saveDocument(String indexName, Map<String,Object> document) {
        try {
            IndexRequest indexRequest = new IndexRequest(indexName)
                    .id(UUID.randomUUID().toString()) // Optional: specify an ID
                    .source(document, XContentType.JSON);
            IndexResponse indexResponse = null;

                indexResponse = restHighLevelClient.index(indexRequest, RequestOptions.DEFAULT);

            return indexResponse.getId(); // Returns the ID of the saved document
        } catch (Exception e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
    }

    public ResponseDTO updateAlarmAssignee(String alarmId,String assigneeName) throws IOException {

        Map<String, Object> response = new HashMap<>();
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(QueryBuilders.matchQuery(Constants.ALARM_ID, alarmId));
        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }


        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hits=searchResponse.getHits().getTotalHits();
            if(hits!=null)
                totalHits=hits.value;
        }

        if (totalHits > 0) {
            SearchHit searchHit = searchResponse.getHits().getAt(0);
            String documentId = searchHit.getId();
            Map<String, Object> sourceMap = searchHit.getSourceAsMap();

            sourceMap.put(Constants.ASSIGNED_TO,assigneeName);

            UpdateRequest updateRequest = new UpdateRequest(IndicesEnum.ALARM_INFO.getValue(), documentId)
                    .doc(sourceMap, XContentType.JSON);

            UpdateResponse updateResponse = null;
            try {
                updateResponse = restHighLevelClient.update(updateRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }

            response.put(Constants.MESSAGE, updateResponse.getResult());
        } else {
            response.put(Constants.MESSAGE, Constants.ALARM_NOT_EXIST);
        }

        return new ResponseDTO(true, response, null);
    }


    @Override
    public ResponseDTO getAlarmStatus() {
        List<AlarmStatusEntity> alarmStatusEntities = alarmStatusRepository.findAll();
        List<MasterDataDTO> alarmStatusDTOs = alarmStatusEntities.stream().map(alarmStaus -> mapper.map(alarmStaus, MasterDataDTO.class)).toList();
        return new ResponseDTO(true, alarmStatusDTOs, null);
    }

    @Override
    public Map<String, Object> getMeanTimeBetweenFailure(long startDate, long endDate) throws IOException {
        String currentStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate);
        String currentEndDate = LocatDateAndTimeUtils.localDateAndTime_9(endDate);
        String previousStartDate = LocatDateAndTimeUtils.localDateAndTime_9(startDate - (endDate - startDate));
        long currentResolutionTimes = (getTotalTimeDifference(currentStartDate, currentEndDate));
        long previousResolutionTimes = (getTotalTimeDifference(previousStartDate, currentStartDate));
        String avgFormattedTime = formatMinutesToHHMMSS(currentResolutionTimes);
        double percentage;
        if (previousResolutionTimes == 0) {
            percentage = (currentResolutionTimes > 0) ? 100.0 : 0.0;
        } else {
            percentage = ((double) (currentResolutionTimes - previousResolutionTimes) / previousResolutionTimes) * 100;
        }
        DecimalFormat df = new DecimalFormat(Constants.DATA_LAKE_DECIMAL_FORMAT);
        Map<String, Object> results = new HashMap<>();
        results.put(Constants.MTBF, avgFormattedTime);
        results.put(Constants.DIFFERENCE, currentResolutionTimes - previousResolutionTimes);
        results.put(Constants.PERCENTAGE, df.format(percentage));
        return results;
    }


    private long getTotalTimeDifference(String startDate, String endDate) throws IOException {

        boolean hasMoreData = true;
        List<Long> totalTime=new ArrayList<>();
        Object[] lastSortValue = null;
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.rangeQuery("triggered_rule_timestamp").gte(startDate).lte(endDate));
        List<Object> resolutionTimes = new ArrayList<>();

        while (hasMoreData) {
            SearchRequest nextPageRequest = new SearchRequest(IndicesEnum.SCHEDULED_TASK_INFO.getValue());
            SearchSourceBuilder nextPageSourceBuilder = new SearchSourceBuilder();
            nextPageSourceBuilder.query(boolQuery)
                    .sort("triggered_rule_timestamp", SortOrder.ASC)
                    .size(10000);
            if (lastSortValue != null) {
                nextPageSourceBuilder.searchAfter(lastSortValue);
            }

            nextPageRequest.source(nextPageSourceBuilder);

            SearchResponse   response = null;
            try {
                response = restHighLevelClient.search(nextPageRequest, RequestOptions.DEFAULT);
            } catch (IOException e) {
                throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
            }


            if (response.getHits().getHits().length>0) {
                for (SearchHit hit : response.getHits().getHits()) {
                    Map<String, Object> sourceAsMap = hit.getSourceAsMap();
                    resolutionTimes.add(sourceAsMap.get("triggered_rule_timestamp"));
                }
                for (int i = 0; i < resolutionTimes.size() - 1; i++) {
                    Instant time1 = Instant.parse((CharSequence) resolutionTimes.get(i));
                    Instant time2 = Instant.parse((CharSequence) resolutionTimes.get(i + 1));
                    Duration duration = Duration.between(time1, time2);
                    long minutesDifference = duration.toMinutes();
                    totalTime.add(minutesDifference);
                }
                SearchHit lastHit = response.getHits().getHits()[resolutionTimes.size() - 1];
                lastSortValue = new Object[] { lastHit.getSortValues()[0] };
            }
            else {
                hasMoreData=false;
            }
            resolutionTimes.clear();
        }

        return calculateAverage(totalTime);
    }

    public List<HashMap<String, Object>> getDatesBetween(long startMillis, long endMillis) {
        LocalDate startDate = Instant.ofEpochMilli(startMillis).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate = Instant.ofEpochMilli(endMillis).atZone(ZoneId.systemDefault()).toLocalDate();
        if (startDate.isBefore(endDate)) {
            throw new CatsCustomException(new IllegalArgumentException("Start date must be before or equal to end date."),HttpStatus.NOT_FOUND.toString(),"conversion.error.msg");
        }
        String indexName = IndicesEnum.ALARM_INFO.getValue();
        LocalDate currentDate = startDate;
        LocalDate previous;
        List<HashMap<String,Object>> arrayList=new ArrayList<>();
        while (!currentDate.isBefore(endDate)) {
            HashMap<String, Object> response = new HashMap<>();
            previous = currentDate;
            currentDate = currentDate.minusDays(1);
            //MTTB
            RangeQueryBuilder currentTimeRangeQuery = QueryBuilders.rangeQuery(Constants.CREATED_ON).gte( convertLocalDateToMillis(currentDate)).lte(convertLocalDateToMillis(previous));
            BoolQueryBuilder currentStatusQuery = buildStatusQuery(currentTimeRangeQuery);
            SearchResponse currentSearchResponse = executeSearch(indexName, currentStatusQuery);
            List<Long> currentAcknowledgeTimes = extractAcknowledgeTimes(currentSearchResponse);
            long currentAvgMinutesMTTA = calculateAverage(currentAcknowledgeTimes);
            //MTTR
            List<Long> currentResolutionTimes=new ArrayList<>();
            try {
                currentResolutionTimes = getResolutionTimes(currentDate.toString(), previous.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
            //MTBF
            long currentResolutionTimesMTBF=0l;
            try {
                currentResolutionTimesMTBF = (getTotalTimeDifference(currentDate.toString(), previous.toString()));
            } catch (IOException e) {
                e.printStackTrace();
            }
            String avgFormattedTimeMTBF = formatMinutesToHHMMSS(currentResolutionTimesMTBF);
            long currentAvgMinutesMTTR = currentResolutionTimes.isEmpty() ? 0 : currentResolutionTimes.stream().mapToLong(Long::longValue).sum() / currentResolutionTimes.size();
            String avgFormattedTimeMTTR = formatMinutesToHHMMSS(currentAvgMinutesMTTR);
            String avgFormattedTimeMTTA = formatMinutesToHHMMSS(currentAvgMinutesMTTA);
            HashMap<String,Object> finalOuput=new HashMap<>();
            HashMap<String,Object> mTTAValue=new HashMap<>();
            HashMap<String,Object> mTTRValue=new HashMap<>();
            HashMap<String,Object> mTBFValue=new HashMap<>();
            mTBFValue.put(Constants.VALUE,convertToHours(avgFormattedTimeMTBF));
            mTTAValue.put(Constants.VALUE,convertToHours(avgFormattedTimeMTTA));
            mTTRValue.put(Constants.VALUE,convertToHours(avgFormattedTimeMTTR));

            finalOuput.put("MTBF",mTBFValue);
            finalOuput.put("MTTA",mTTAValue);
            finalOuput.put("MTTR",mTTRValue);
            response.put(previous.toString(),finalOuput);
            arrayList.add(response);
        }
        return arrayList;
    }

    @Override
    public List<HashMap<String, Object>> getKPIGrap(long startTime, long endTime) {
        try {
            return getDatesBetween(startTime, endTime);
        } catch (IllegalArgumentException e) {
            throw new CatsCustomException(new IllegalArgumentException("Start date must be before or equal to end date."),HttpStatus.NOT_FOUND.toString(),"conversion.error.msg");
        }
    }


    public static long convertLocalDateToMillis(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
    }

    public static double convertToHours(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        int seconds = Integer.parseInt(parts[2]);
        return hours + (minutes / 60.0) + (seconds / 3600.0);
    }


    /**
     * this method take list of alarm incidentId
     * return list of alarm info
     */
    @Override
    public ResponseDTO getIncidentAlarmInfo(List<String> incidentIds,int pageNumber,  int pageSize ) throws IOException {

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.INCIDENT_ALARM_MAP_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        if (incidentIds != null && !incidentIds.isEmpty()) {
            sourceBuilder.query(QueryBuilders.termsQuery(Constants.INCIDENT_KEYWORD, incidentIds));
        } else {
            throw new CatsCustomException(new IllegalArgumentException("Incident Id is not found."),
                    HttpStatus.BAD_REQUEST.toString(), "incident.id");
        }

        sourceBuilder.fetchSource(new String[]{Constants.ALARM_ID}, null);

        searchRequest.source(sourceBuilder);

        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }

        List<String> alarmIds = new ArrayList<>();
        SearchHits hits = searchResponse.getHits();
        for (SearchHit hit : hits) {
            String alarmId = (String) hit.getSourceAsMap().get(Constants.ALARM_ID);
            if (alarmId != null) {
                alarmIds.add(alarmId);
            }
        }
        if(alarmIds.isEmpty()) {
            throw new CatsCustomException(new IllegalArgumentException("Alarm Id is not found."),
                    HttpStatus.BAD_REQUEST.toString(), "alarm.id");
        }
        return new ResponseDTO(true, getAlarmInfoData(alarmIds,pageNumber,pageSize), null);
    }


    private Map<String,Object> getAlarmInfoData(List<String> alarmIds, int pageNumber,  int pageSize ) throws IOException {
        SearchRequest searchRequest = new SearchRequest(IndicesEnum.ALARM_INFO.getValue());
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(QueryBuilders.termsQuery(Constants.ALARM_KEYWORD, alarmIds));
        sourceBuilder.from(pageNumber * pageSize);
        sourceBuilder.size(pageSize);
        searchRequest.source(sourceBuilder);
        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }
        SearchHits hits = searchResponse.getHits();
        Map<String,Object> response=new HashMap<>();

        List<Map<String, Object>> alarmDetails=new ArrayList<>();
        for (SearchHit hit : hits) {
            Map<String, Object> sourceAsMap = hit.getSourceAsMap();
            if (sourceAsMap != null) {
                alarmDetails.add(sourceAsMap);
            }
        }

        long totalHits=0;
        if(searchResponse.getHits()!=null){
            TotalHits hit=searchResponse.getHits().getTotalHits();
            if(hit!=null)
                totalHits=hit.value;
        }

        response.put(Constants.TOTAL_COUNT,totalHits);
        response.put(IndicesEnum.INCIDENT_INFO.getValue(), alarmDetails);
        return response;
    }


    @Override
    public ResponseDTO mapAlarmIncident(AlarmIncidentDTO alarmIncidentDTO) {
        String indexName = IndicesEnum.INCIDENT_ALARM_MAP_INFO.getValue();
        List<String> alarmIds = alarmIncidentDTO.getAlarmIds();
        BulkRequest bulkRequest = new BulkRequest();
        for (String alarmId : alarmIds) {
            Map<String, String> alarmIncidentMaping = new HashMap<>();
            List<String> incidentIds = alarmIncidentDTO.getIncidentIds();
            for (String incidentId : incidentIds) {
                alarmIncidentMaping.put(Constants.ALARM_ID, alarmId);
                alarmIncidentMaping.put(Constants.INCIDENT_ID, incidentId);
                IndexRequest request = new IndexRequest(indexName)
                        .source(alarmIncidentMaping, XContentType.JSON);
                bulkRequest.add(request);

            }
        }

        try {
           restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
            Map<String, String> response = new HashMap<>();
            response.put(Constants.MESSAGE, "Incident has been created successfully.");
            return new ResponseDTO(true, response, null);
        } catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException("Unable to process mapping."),
                    HttpStatus.BAD_REQUEST.toString(), "incident.id");

		}
		
		
	}

    /**
     * This service made to give drop-down for the parser_type master data.
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getParserTypes() {
        List<ParserTypeMasterData> parserTypeMasterDataList = parserTypeMasterDataRepository.findAll();
        List<ParserTypeMasterDataDTO> parserTypeMasterDataDTOList = new ArrayList<>();
        for(ParserTypeMasterData parserTypeMasterData : parserTypeMasterDataList)
        {
            parserTypeMasterDataDTOList.add(mapper.map(parserTypeMasterData, ParserTypeMasterDataDTO.class));

        }
        return new ResponseDTO(true, parserTypeMasterDataDTOList, null);

    }
    /**
     * This service made to get chunk type, oem and index name by previous_node_id.
     * @param previousNodeId
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getChunktypeOemIndexnameByPreviousNodeId(String previousNodeId, String pipelineId) {
        ChunktypeOemIndexnameResponseDTO response = new ChunktypeOemIndexnameResponseDTO();
        if (previousNodeId == null && pipelineId == null) {
            throw new CatsCustomException(new IllegalArgumentException("Blank Request"), HttpStatus.BAD_REQUEST.toString(), "blank.request");
        }
        Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepository.findByNodeIdAndPipelineId(previousNodeId, pipelineId);
        if (nodeConfigurationData.isEmpty() || nodeConfigurationData.get() == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.NODE_NOT_FOUND), HttpStatus.NOT_FOUND.toString(), "data.not.present");
        }
        response.setIndexName(nodeConfigurationData.get().getSourceConnectionEntity().getIndexName());
        Optional<MappingOfIndexEntity> mappingOfIndex = mappingOfIndexRepository.findByConnectionId(nodeConfigurationData.get().getSourceConnectionEntity().getConnectionId());
        if (mappingOfIndex.isEmpty() || mappingOfIndex.get() == null) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.MAPPING_OF_INDEX_NOT_FOUND), HttpStatus.NOT_FOUND.toString(), "data.not.present");
        }
        List<MappingOfIndexEntity.MappingIndexWithConnectionInfo> mappingIndexWithTopicsList = mappingOfIndex.get().getMappingIndexWithConnectionInfo();
        if (mappingIndexWithTopicsList != null) {
            for (MappingOfIndexEntity.MappingIndexWithConnectionInfo mappingIndexWithTopics : mappingIndexWithTopicsList) {
                if (mappingIndexWithTopics.getFriendlyName().equalsIgnoreCase(response.getIndexName())) {
                        response.setChunkType(mappingIndexWithTopics.getChunkType());
                    }else{
                    break;
                }

                }
        }
        Optional<TenantAdapterEntity> tenantAdapter = adapterRepository.findById(mappingOfIndex.get().getAdapterId());
        if (tenantAdapter.isEmpty() || tenantAdapter.get() == null) {
            throw new CatsCustomException(
                    new IllegalArgumentException(Constants.ADAPTER_IS_NULL),
                    HttpStatus.NOT_FOUND.toString(), "data.not.present");
        }
        response.setOem(tenantAdapter.get().getOem());
        return new ResponseDTO(true, response, null);
    }

    /**
     * This service made to get data_parser_master_data
     * @param chunkType
     * @param oem
     * @return ResponseDTO
     */
    @Override
    public ResponseDTO getDataParserMasters(String chunkType, String oem) {
        List<DataParserMaster> dataParserMasters = dataParserMasterRepository.findByChunkTypeAndOem(chunkType, oem);
        List<DataParserMasterResponseDTO> reponse = new ArrayList<>();
        for(DataParserMaster dataParserMaster : dataParserMasters)
        {
            DataParserMasterResponseDTO dataParserMasterResponseDTO = new DataParserMasterResponseDTO();
            BeanUtils.copyProperties(dataParserMaster, dataParserMasterResponseDTO);
            reponse.add(dataParserMasterResponseDTO);
        }

        return new ResponseDTO(true, reponse, null);

    }



}

