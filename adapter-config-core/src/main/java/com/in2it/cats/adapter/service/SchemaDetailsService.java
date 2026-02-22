package com.in2it.cats.adapter.service;

import org.springframework.web.multipart.MultipartFile;

public interface SchemaDetailsService {
	
	void saveShemaDetailsFromExcel(MultipartFile file1, MultipartFile file2);
}
