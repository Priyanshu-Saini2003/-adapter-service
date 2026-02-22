package com.in2it.cats.adapter.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;

@FeignClient(value = "itsmclient", url = "${itsm-dev-url-adapter}")
public interface AdaptorFeign {

    @PostMapping(value = "/webservices/rest.php",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Map<String,Object> createIncidentV2(@RequestHeader("Authorization") String authorization, @RequestHeader("Cookie") String cookie, @RequestPart("version") float version, @RequestPart("json_data") String jsonData);


    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> createIncident(@RequestParam(name = "version") float version, @RequestParam(name = "json_data") String jsonData, @RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> updateIncident(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData, @RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> updateIncidentStatusAssigned(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> updateIncidentStatusPendingToReassigned(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> reopenIncident(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> statusResolvedIncident(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> updateStatusClosedIncident(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);

    @PostMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> updateStatusPending(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);

    @GetMapping(value = "webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> getIncidentDetails(@RequestParam(name = "version") String version, @RequestParam(name = "json_data") String jsonData,@RequestHeader("Authorization") String authorization);
}