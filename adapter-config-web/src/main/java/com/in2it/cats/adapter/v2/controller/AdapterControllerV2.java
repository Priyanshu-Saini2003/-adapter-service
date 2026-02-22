package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.v2.service.AdapterServiceV2;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/v2/adapter")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class AdapterControllerV2 {

    @Autowired
    private final AdapterServiceV2 adapterServiceV2;


    @Operation(summary = "${data.getConnectorDetail}")
    @GetMapping("/domain")
    ResponseEntity<?> getDomain() {
        return ResponseEntity.ok(adapterServiceV2.getDomains());
    }

    @Operation(summary = "${data.getConnectorDetail}")
    @GetMapping("/sub-domain")
    ResponseEntity<?> getSubdomain(@RequestParam String domain) {
        return ResponseEntity.ok(adapterServiceV2.getSubDomains(domain));
    }

    @Operation(summary = "${adapter.oem.master}")
    @GetMapping("/oem")
    ResponseEntity<?> getOEM(@RequestParam String domain, @RequestParam String subDomain) {
        return ResponseEntity.ok(adapterServiceV2.getOEM(domain,subDomain));
    }

    @Operation(summary = "${data.getConnectorDetail}")
    @GetMapping("/log-category")
    ResponseEntity<?> getLogCategory(@RequestParam String domain, @RequestParam String subDomain, @RequestParam String oem) {
        return ResponseEntity.ok(adapterServiceV2.getLogCategory(domain,subDomain,oem));
    }
}
