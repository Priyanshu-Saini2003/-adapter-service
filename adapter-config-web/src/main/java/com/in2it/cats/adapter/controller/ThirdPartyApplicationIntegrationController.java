package com.in2it.cats.adapter.controller;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.service.ITSMService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RequestMapping("/integration")
@RestController
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ThirdPartyApplicationIntegrationController {

    private final ITSMService iTSMService;

    @Operation(summary = "${save.third.party.srv.request}")
    @PostMapping("/save-info")
    public ResponseEntity<String> saveRequestInfo(@RequestBody Map<String,Object> map) {
        String resMessage = iTSMService.saveInfo(map);
        return ResponseEntity.status(HttpStatus.OK).body(resMessage);
    }
}
