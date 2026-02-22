package com.in2it.cats.adapter.v2.controller;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.service.IserveCiDetailsMappingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ci-details-mapping")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@RequiredArgsConstructor
@Tag(name = "CI Details ")
public class IserveCiDetailsMappingController {
    private final IserveCiDetailsMappingService iserveCiDetailsMappingService;

    /**
     * Get CI mapping details by Index Name
     * @param indexName
     * @return
     */
    @Operation(summary = "${get.ci.details}")
    @GetMapping("/{indexName}")
    public ResponseEntity<ResponseDTO> getIserveCiDetailsByIndexName(@PathVariable String indexName) {
        return ResponseEntity.status(HttpStatus.OK).body(iserveCiDetailsMappingService.getIserveCiDetailsByIndexName(indexName));
    }


    /**
     * Update CI Details Mapping
     * @param indexName
     * @param ciMappingDetails
     * @return
     */
    @Operation(summary = "${update.ci.details}")
    @PostMapping("/{indexName}")
    public ResponseEntity<ResponseDTO> updateCiMappingDetails(
            @PathVariable String indexName,
            @RequestBody Map<String, Map<String,String>> ciMappingDetails) {
        return ResponseEntity.ok(iserveCiDetailsMappingService.updateCiMappingDetails(indexName, ciMappingDetails));
    }
}
