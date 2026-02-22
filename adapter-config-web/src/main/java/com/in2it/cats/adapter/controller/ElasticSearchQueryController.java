package com.in2it.cats.adapter.controller;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.ElasticDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.ElasticSearchIndexService;

import io.swagger.v3.oas.annotations.Operation;

@RestController
@CrossOrigin("*")
@RequiredArgsConstructor
public class ElasticSearchQueryController {

    private final ElasticSearchIndexService elasticSearchIndexService;

    @PostMapping("/log-info")
    @Operation(summary = "${elastic.getLogIdInfo}")
    public ResponseEntity<ResponseDTO> getLogIdInfo(@RequestParam(required = true) String logId) {
        Map<String, List<Map<String, Object>>> response = elasticSearchIndexService.getLogIdInfo(logId);
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true, response, null));
    }

    @PostMapping("/search/index-log")
    @Operation(summary = "${elastic.search}")
    public ResponseEntity<ResponseDTO> search(@RequestBody ElasticDTO elasticDTO){

        // added sample json for future reference

     /*   {
            "filters": [
            {
                "logical": "AND",
                    "groups": [
                {
                    "logical": "AND",
                        "filters": [
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    }
                    ]
                },
                {
                    "logical": "OR",
                        "filters": [
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    }
                    ]
                }
            ]
            },
            {
                "logical": "AND",
                    "groups": [
                {
                    "logical": "AND",
                        "filters": [
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    },
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    }
                    ]
                }
            ]
            }
    ],
            "page": 0,
                "size": 10,
                "startTime": "2023-08-23 17:34:14.491",
                "endTime": "2027-08-23 17:34:14.491"
        }*/
        Map<String,Object> response = elasticSearchIndexService.search(elasticDTO);
        return new ResponseEntity<>(new ResponseDTO(true,response,null), HttpStatus.OK);

    }

    @GetMapping("/string-to-query-convertor")
    public ResponseEntity<ResponseDTO> stringToQueryConvertor(@RequestParam String queryInString) {

     String sample1 = "categorisation = 'DistributedTraces' AND schemaName = 'security_events' AND protocol = 'udp' AND source_ip = '41.160.68.245' AND source_port = '514' AND source_address CONTAINS '41.160.68.245' AND firstLayer.payload MATCHES '.*Teardown.*UDP.*' AND EventData CONTAINS '305012' AND config.isParse = true";
     String sample2 = "categorisation = 'DistributedTraces' AND schemaName = 'security_events' AND protocol = 'udp' AND NOT source_name IS NOT NULL AND NOT reciever_name IS NOT NULL AND source_ip = '41.160.68.245' AND NOT payload CONTAINS 'error'";
     String sample3 = "categorisation = 'DistributedTraces' AND schemaName = 'security_events' AND protocol = 'udp' AND NOT source_name IS NOT NULL AND NOT reciever_name IS NOT NULL AND source_ip = '41.160.68.245' AND NOT payload CONTAINS 'error' AND timestamp >= '2025-07-08T00:00:00' AND timestamp < '2025-07-09T00:00:00'";

        SearchSourceBuilder searchSourceBuilder = elasticSearchIndexService.stringToQueryConvertor(queryInString);
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true, null, null));
    }

}
