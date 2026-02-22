package com.in2it.cats.adapter.v2.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataScriptDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.v2.dto.ValidateScriptRequestDTO;
import com.in2it.cats.adapter.v2.service.DataScriptService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/script/v2")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DataScriptController {

	private final DataScriptService dataScriptService;
   
   @Operation(summary = "${source.data.with.timestamp}")
   @PostMapping("/source_data_with_timestamp")
   public ResponseEntity<ResponseDTO> getSourceDataWithTimestamp(@Valid @RequestBody CustomIndexDataRequestDTO requestDTO) {
       return ResponseEntity.status(HttpStatus.OK).body(dataScriptService.getSourceDataWithTimestamp(requestDTO));
   }
   
   @Operation(summary = "${test.preview.script}")
   @GetMapping("/test-perview-script")
   public ResponseEntity<ResponseDTO> getScriptedData(@RequestParam String nodeId , @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
	   return ResponseEntity.status(HttpStatus.OK).body(dataScriptService.getScriptedData(nodeId,page, size));
   }

   @Operation(summary = "${script.language.dropdown}")
   @GetMapping("/get-script-language-dropdown")
   public ResponseEntity<ResponseDTO> getAllScriptLanguages() {
      return ResponseEntity.status(HttpStatus.OK).body(dataScriptService.getAllScriptLanguages());
   }

   @Operation(summary = "${validate.script}")
   @PostMapping("/validate-script")
   public ResponseEntity<ResponseDTO> validateScript(@Valid @RequestBody ValidateScriptRequestDTO validateScriptRequestDTO) {
      return ResponseEntity.status(HttpStatus.OK).body(dataScriptService.validateScript(validateScriptRequestDTO));
   }
   
   @Operation(summary = "${apply.script}")
   @PostMapping("/test-and-apply-script")
   public ResponseEntity<ResponseDTO> testAndRunScript(@Valid @RequestBody ValidateScriptRequestDTO validateScriptRequestDTO){
	   return ResponseEntity.status(HttpStatus.OK).body(dataScriptService.testAndRunScript(validateScriptRequestDTO));
   }
   
   
   @Operation(summary = "${save.script}")
   @PostMapping("/save-script")
   public ResponseEntity<ResponseDTO> saveScriptDetails(@Valid @RequestBody DataScriptDTO dataScriptDTO){
	   return ResponseEntity.status(HttpStatus.OK).body(dataScriptService.saveScriptDetails(dataScriptDTO));
   }
   
}
