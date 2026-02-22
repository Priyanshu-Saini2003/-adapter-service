package com.in2it.cats.adapter.v2.serviceImpl;

import com.in2it.cats.adapter.config.LocatDateAndTimeUtils;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.LogDataDTO;
import com.in2it.cats.adapter.enums.IndicesEnum;
import com.in2it.cats.adapter.v2.service.DLQService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class DLQServiceImpl implements DLQService {

    private final RestHighLevelClient restHighLevelClient;

    private static final DateTimeFormatter fileNameFormatter =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");


    @Override
    public void downloadDLQData(String connectionName, HttpServletResponse response) {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = now.minusMinutes(15);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(AdapterServiceConstants.CONNECTION_NAME, connectionName))
                .must(QueryBuilders.rangeQuery(Constants.TIME_STAMP)
                        .gte(startTime.toInstant(ZoneOffset.UTC).toEpochMilli())
                        .lte(now.toInstant(ZoneOffset.UTC).toEpochMilli()));

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                .query(boolQuery)
                .size(10_000);

        SearchRequest searchRequest = new SearchRequest(IndicesEnum.CONNECTION_DLQ.getValue())
                .source(sourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException("Failed to fetch DLQ data from Elasticsearch", e);
        }

        List<LogDataDTO> logDataList = new ArrayList<>();
        if (searchResponse.getHits() != null) {
            for (SearchHit hit : searchResponse.getHits().getHits()) {
                Map<String, Object> sourceAsMap = hit.getSourceAsMap();

                long epochMillis = Long.parseLong(
                        sourceAsMap.getOrDefault(Constants.TIME_STAMP, 0).toString()
                );

                String timestamp = LocatDateAndTimeUtils.localDateAndTime_9(epochMillis);

                LogDataDTO logData = new LogDataDTO(
                        (String) sourceAsMap.getOrDefault(Constants.MESSAGE, ""),
                        (String) sourceAsMap.getOrDefault(AdapterServiceConstants.LOGID, ""),
                        (String) sourceAsMap.getOrDefault(AdapterServiceConstants.CONNECTION_NAME, ""),
                        (String) sourceAsMap.getOrDefault(AdapterServiceConstants.FAILURE_REASON, ""),
                        timestamp
                );

                logDataList.add(logData);
            }
        }

        ByteArrayInputStream csvStream = convertToCSV(logDataList);

        String timestamp = LocalDateTime.now().format(fileNameFormatter);
        String filename = String.format("%s_logs_%s.csv", connectionName, timestamp);

        response.setContentType(Constants.OCTET_STREAM);
//        response.setContentType("text/csv");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + filename + "\""
        );

        try (OutputStream out = response.getOutputStream()) {
            csvStream.transferTo(out);
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException("Failed to write CSV to response", e);
        }
    }



    public ByteArrayInputStream convertToCSV(List<LogDataDTO> logDataList) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        // Write CSV header
        writer.println("message,logid,connectionName,failure_reason,timestamp");

        // Write data rows
        for (LogDataDTO logData : logDataList) {
            writer.println(String.format("%s,%s,%s,%s,%s",
                    escapeCsvField(logData.getMessage()),
                    escapeCsvField(logData.getLogId()),
                    escapeCsvField(logData.getConnectionName()),
                    escapeCsvField(logData.getFailureReason()),
                    escapeCsvField(logData.getTimestamp())
            ));
        }

        writer.flush();
        writer.close();

        return new ByteArrayInputStream(out.toByteArray());
    }

    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        // Escape quotes and wrap in quotes if contains comma or quotes
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}
