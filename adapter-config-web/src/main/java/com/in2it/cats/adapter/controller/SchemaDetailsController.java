package com.in2it.cats.adapter.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.service.SchemaDetailsService;

import io.swagger.v3.oas.annotations.Hidden;


@RestController
@CrossOrigin("*")
@RequiredArgsConstructor
public class SchemaDetailsController {

	private final SchemaDetailsService schemaDetailsService;
	
	@Hidden
	@PostMapping(path =  "/upload-excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadTwoExcel(@RequestParam("file1") MultipartFile file1, @RequestParam("file2") MultipartFile file2) {
		schemaDetailsService.saveShemaDetailsFromExcel(file1,file2);
        return ResponseEntity.ok("Data successfully uploaded to MongoDB");
    }


}
