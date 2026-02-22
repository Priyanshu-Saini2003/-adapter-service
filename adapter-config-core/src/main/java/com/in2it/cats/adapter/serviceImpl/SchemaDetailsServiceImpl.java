package com.in2it.cats.adapter.serviceImpl;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.entity.HeaderList;
import com.in2it.cats.adapter.entity.HeaderMappingList;
import com.in2it.cats.adapter.entity.MappingList;
import com.in2it.cats.adapter.master.entity.SchemaDetailsMaster;
import com.in2it.cats.adapter.repo.SchemaDetailsMasterRepository;
import com.in2it.cats.adapter.service.SchemaDetailsService;


@Service
@RequiredArgsConstructor
public class SchemaDetailsServiceImpl implements SchemaDetailsService{


	private final SchemaDetailsMasterRepository repository;

	@Override
	public void saveShemaDetailsFromExcel(MultipartFile file1, MultipartFile file2) {

		SchemaDetailsMaster schemaDetails = new SchemaDetailsMaster();
		schemaDetails.setSchemaName("security_events");
		schemaDetails.setSchemaCategory("category");
		schemaDetails.setSchemaDescription("description");

		try (InputStream is = file1.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
			Sheet sheet = workbook.getSheetAt(0);
			List<HeaderList> headers = new ArrayList<>();

			MappingList mappingList = new MappingList();
			List<MappingList> mappingLists = new ArrayList<>();

			List<HeaderMappingList> mappings = new ArrayList<>();
			for (Row row : sheet) {
				if (row.getRowNum() == 0) continue; // skip header
				HeaderList headerList = new HeaderList();
				headerList.setColumnName(row.getCell(0).getStringCellValue());
				headerList.setColumnDescription(row.getCell(1).getStringCellValue());
				headerList.setDataType(row.getCell(2).getStringCellValue());
				headerList.setActive(row.getCell(3).getBooleanCellValue());

				headers.add(headerList);


			}
			
			InputStream is2 = file2.getInputStream();
			Workbook workbook2 = new XSSFWorkbook(is2);
			Sheet sheet2 = workbook2.getSheetAt(1);
			
			for (Row row : sheet2) {
				if (row.getRowNum() == 0) continue; // skip header

				HeaderMappingList headerMappingList = new HeaderMappingList();
				String destination = row.getCell(0).getStringCellValue();
				String destinationColumn = destination.replace(".", "_");
				String source = row.getCell(1).getStringCellValue();
				String sourceColumn = source.replace(".", "_");
				
				headerMappingList.setDestinationColumnName(destinationColumn);
				headerMappingList.setSourceColumnName(sourceColumn);
				headerMappingList.setTransformationType("one_two_one");

				mappings.add(headerMappingList);


			}
			
			mappingList.setHeaderMappingList(mappings);
			mappingList.setMapperName("security_events_mapper_first");
			mappingLists.add(mappingList);
			schemaDetails.setHeaderList(headers);
			schemaDetails.setMappingList(mappingLists);

			repository.save(schemaDetails);

		} catch (Exception e) {
			throw new RuntimeException("Failed to parse Excel file: " + e.getMessage());
		}
	}
}
