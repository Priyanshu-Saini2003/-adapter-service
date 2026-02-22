package com.in2it.cats.adapter.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "SCDFCommunicator", url = "${scdf.server.ip.port}")
public interface SCDFCommunicator {

    @PostMapping(value = "streams/definitions", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String, Object>> createStream(@RequestParam("name") String name, @RequestParam("definition") String defintion,
                                                     @RequestParam("description") String description);


}
