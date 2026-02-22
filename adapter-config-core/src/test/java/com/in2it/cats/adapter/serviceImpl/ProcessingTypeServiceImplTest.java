package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.repo.ProcessingTypeRepository;

@ExtendWith(MockitoExtension.class)
public class ProcessingTypeServiceImplTest {

	@Mock
	private ProcessingTypeRepository repository;

	@Mock
	private ModelMapper mapper;

	@InjectMocks
	private ProcessingTypeServiceImpl processingTypeServiceImpl;

	private ProcessingTypeEntity processingType;
	private ProcessingTypeDTO typeDTO;

	@BeforeEach
	public void setUp() {
		typeDTO = new ProcessingTypeDTO();
		typeDTO.setId("id");
		typeDTO.setImage("image");
		typeDTO.setProcessingName("name");
		processingType = new ProcessingTypeEntity();
		processingType.setId(typeDTO.getId());
		processingType.setImage(typeDTO.getImage());
		processingType.setProcessingName(typeDTO.getProcessingName());
		
	}
	
	@Test
	void getAllProcessingTypes() {
		ProcessingTypeDTO typeDTO1 = new ProcessingTypeDTO();
		typeDTO1.setId("id1");
		typeDTO1.setImage("image1");
		typeDTO1.setProcessingName("name1");
		ProcessingTypeEntity processingType1 = new ProcessingTypeEntity();
		processingType1.setId(typeDTO1.getId());
		processingType1.setImage(typeDTO1.getImage());
		processingType1.setProcessingName(typeDTO1.getProcessingName());
		
		List<ProcessingTypeEntity> types = new ArrayList<>();
		types.addAll(Arrays.asList(processingType, processingType1));
		
		List<ProcessingTypeDTO> tagDTOs = new ArrayList<>();
		tagDTOs.addAll(Arrays.asList(typeDTO, typeDTO1));
		
		when(repository.findAll()).thenReturn(types);
		
		List<ProcessingTypeDTO> retrivedTypes = processingTypeServiceImpl.getAllProcessingTypes();
		
		assertNotNull(retrivedTypes);
		assertEquals(2, retrivedTypes.size());
	}

}
