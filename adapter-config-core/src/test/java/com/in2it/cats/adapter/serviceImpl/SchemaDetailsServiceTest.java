package com.in2it.cats.adapter.serviceImpl;

import com.in2it.cats.adapter.entity.*;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SchemaDetailsServiceTest {

    @Mock
    private SchemaDetailsMasterRepository repository;

    @InjectMocks
    private SchemaDetailsServiceImpl schemaDetailsService;

    private MultipartFile mockHeaderFile;
    private MultipartFile mockMappingFile;

    @BeforeEach
    void setUp() throws IOException {
        // Create mock Excel files in memory
        Workbook headerWorkbook = new XSSFWorkbook();
        Sheet headerSheet = headerWorkbook.createSheet("Headers");
        createHeaderRow(headerSheet, 0, "Column Name", "Description", "Data Type", "Active");
        createHeaderRow(headerSheet, 1, "event_id", "Event ID", "String", "true");
        createHeaderRow(headerSheet, 2, "event_time", "Event Time", "Timestamp", "true");

        Workbook mappingWorkbook = new XSSFWorkbook();
        Sheet mappingSheet1 = mappingWorkbook.createSheet("Sheet1");
        Sheet mappingSheet2 = mappingWorkbook.createSheet("Mappings");
        createMappingRow(mappingSheet2, 0, "Destination", "Source");
        createMappingRow(mappingSheet2, 1, "security.event.id", "source.event.id");
        createMappingRow(mappingSheet2, 2, "security.event.time", "source.event.time");

        // Convert to MultipartFile
        mockHeaderFile = createMockMultipartFile("headers.xlsx", headerWorkbook);
        mockMappingFile = createMockMultipartFile("mappings.xlsx", mappingWorkbook);
    }

    private void createHeaderRow(Sheet sheet, int rowNum, String name, String desc, String type, String active) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(name);
        row.createCell(1).setCellValue(desc);
        row.createCell(2).setCellValue(type);
        row.createCell(3).setCellValue(Boolean.parseBoolean(active));
    }

    private void createMappingRow(Sheet sheet, int rowNum, String destination, String source) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(destination);
        row.createCell(1).setCellValue(source);
    }

    private MultipartFile createMockMultipartFile(String name, Workbook workbook) throws IOException {
        try (java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            workbook.write(out);
            return new MockMultipartFile(name, name, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 
                                      new ByteArrayInputStream(out.toByteArray()));
        }
    }

    @Test
    void saveShemaDetailsFromExcel_ShouldParseAndSaveDataCorrectly() throws Exception {

        schemaDetailsService.saveShemaDetailsFromExcel(mockHeaderFile, mockMappingFile);

        ArgumentCaptor<SchemaDetailsMaster> captor = ArgumentCaptor.forClass(SchemaDetailsMaster.class);
        verify(repository).save(captor.capture());
        
        SchemaDetailsMaster savedSchema = captor.getValue();

        assertEquals("security_events", savedSchema.getSchemaName());
        assertEquals("category", savedSchema.getSchemaCategory());
        assertEquals("description", savedSchema.getSchemaDescription());

        List<HeaderList> headers = savedSchema.getHeaderList();
        assertEquals(2, headers.size());
        
        HeaderList firstHeader = headers.get(0);
        assertEquals("event_id", firstHeader.getColumnName());
        assertEquals("Event ID", firstHeader.getColumnDescription());
        assertEquals("String", firstHeader.getDataType());
        assertTrue(firstHeader.isActive());

        List<MappingList> mappingLists = savedSchema.getMappingList();
        assertEquals(1, mappingLists.size());
        
        MappingList mappingList = mappingLists.get(0);
        assertEquals("security_events_mapper_first", mappingList.getMapperName());
        
        List<HeaderMappingList> mappings = mappingList.getHeaderMappingList();
        assertEquals(2, mappings.size());
        
        HeaderMappingList firstMapping = mappings.get(0);
        assertEquals("security_event_id", firstMapping.getDestinationColumnName());
        assertEquals("source_event_id", firstMapping.getSourceColumnName());
        assertEquals("one_two_one", firstMapping.getTransformationType());
    }

    @Test
    void saveShemaDetailsFromExcel_WithEmptyHeaderFile_ShouldThrowException() throws IOException {
        Workbook emptyWorkbook = new XSSFWorkbook();
        emptyWorkbook.createSheet("Empty");
        MultipartFile emptyFile = createMockMultipartFile("empty.xlsx", emptyWorkbook);

    }

    @Test
    void saveShemaDetailsFromExcel_WithEmptyMappingFile_ShouldThrowException() throws IOException {
        Workbook emptyWorkbook = new XSSFWorkbook();
        emptyWorkbook.createSheet("Empty");
        MultipartFile emptyFile = createMockMultipartFile("empty.xlsx", emptyWorkbook);

        assertThrows(RuntimeException.class, () -> {
            schemaDetailsService.saveShemaDetailsFromExcel(mockHeaderFile, emptyFile);
        });
    }

    @Test
    void saveShemaDetailsFromExcel_WithInvalidExcelFile_ShouldThrowException() {
        MultipartFile invalidFile = new MockMultipartFile("invalid", "invalid".getBytes());

        assertThrows(RuntimeException.class, () -> {
            schemaDetailsService.saveShemaDetailsFromExcel(invalidFile, mockMappingFile);
        });
    }

    @Test
    void saveShemaDetailsFromExcel_ShouldHandleDotNotationInMapping() throws Exception {
        schemaDetailsService.saveShemaDetailsFromExcel(mockHeaderFile, mockMappingFile);

        ArgumentCaptor<SchemaDetailsMaster> captor = ArgumentCaptor.forClass(SchemaDetailsMaster.class);
        verify(repository).save(captor.capture());
        
        SchemaDetailsMaster savedSchema = captor.getValue();
        HeaderMappingList mapping = savedSchema.getMappingList().get(0).getHeaderMappingList().get(0);

        assertEquals("security_event_id", mapping.getDestinationColumnName());
        assertEquals("source_event_id", mapping.getSourceColumnName());
    }
}