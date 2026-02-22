package com.in2it.cats.adapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.service.SchemaDetailsService;

@ExtendWith(MockitoExtension.class)
public class SchemaDetailsControllerTest {
	@InjectMocks
	private SchemaDetailsController schemaDetailsController;
	
	@Mock
	private SchemaDetailsService schemaDetailsService;
	
	@Test
    public void testUploadTwoExcel() {
        MultipartFile file1 = new MockMultipartFile("file1", "data1.xlsx", "sheet1","dummy1".getBytes());

        MultipartFile file2 = new MockMultipartFile("file2", "data2.xlsx","sheet2","dummy2".getBytes());

        doNothing().when(schemaDetailsService).saveShemaDetailsFromExcel(file1, file2);

        ResponseEntity<String> response = schemaDetailsController.uploadTwoExcel(file1, file2);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Data successfully uploaded to MongoDB", response.getBody());

        verify(schemaDetailsService).saveShemaDetailsFromExcel(file1, file2);
    }

}
