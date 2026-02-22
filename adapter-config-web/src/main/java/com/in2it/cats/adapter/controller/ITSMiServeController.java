package com.in2it.cats.adapter.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.ITSMiServeService;


import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.ITSMiServeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/iserve")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
@Tag(name = "ITSMiServeController", description = "APIs related to ITSM iServe")
public class ITSMiServeController {

	private final ITSMiServeService itsmIServeService;

	@Operation(summary = "${iserve.subservice.dropdown}")
	@GetMapping("/iserve-subservice-dropdown")
	public ResponseEntity<ResponseDTO> getIserveSubServiceDropDown(@RequestParam String iserveId) {
		return ResponseEntity.ok(itsmIServeService.getIserveSubServiceDropDown(iserveId));
	}

    @Operation(summary = "${get.iserve.services}")
    @GetMapping("/iserve-services-dropdown")
    public ResponseEntity<ResponseDTO> getIServeServicesName() {
        return ResponseEntity.status(HttpStatus.OK).body(itsmIServeService.getIServeServicesName());
    }

}
