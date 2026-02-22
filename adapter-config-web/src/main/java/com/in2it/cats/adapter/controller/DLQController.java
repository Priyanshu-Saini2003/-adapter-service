package com.in2it.cats.adapter.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.v2.service.DLQService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@RestController
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DLQController {
    private final DLQService dlqService;

    @GetMapping(value="/download/dlq",produces = "text/csv")
    @Operation(summary = "${download.dlq.details}")
    public void exportLogsToCsv(
            @RequestParam String connectionName, HttpServletResponse response) {

        dlqService.downloadDLQData(connectionName, response);
    }


}


