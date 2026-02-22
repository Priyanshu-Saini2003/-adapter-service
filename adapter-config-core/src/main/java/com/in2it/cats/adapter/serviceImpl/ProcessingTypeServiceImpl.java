package com.in2it.cats.adapter.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.dto.ProcessingTypeDTO;
import com.in2it.cats.adapter.master.entity.ProcessingTypeEntity;
import com.in2it.cats.adapter.repo.ProcessingTypeRepository;
import com.in2it.cats.adapter.service.ProcessingTypeService;

@Service
@RequiredArgsConstructor
public class ProcessingTypeServiceImpl implements ProcessingTypeService{

	private final ProcessingTypeRepository repository;

	private final ModelMapper mapper;
	
	/**
	 * This method returns list of all processing type.
	 */
	@Override
	public List<ProcessingTypeDTO> getAllProcessingTypes() {
		List<ProcessingTypeEntity> types = repository.findAll();
		return types.stream().map(type -> mapper.map(type, ProcessingTypeDTO.class)).toList();

	}
	
}
