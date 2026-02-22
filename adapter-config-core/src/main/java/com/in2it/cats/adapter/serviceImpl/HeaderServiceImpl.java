package com.in2it.cats.adapter.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.HeaderDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.HeaderEntity;
import com.in2it.cats.adapter.repo.HeaderRepository;
import com.in2it.cats.adapter.service.HeaderService;

@Service
@RequiredArgsConstructor
public class HeaderServiceImpl implements HeaderService {

	private final HeaderRepository repository;

	private final ModelMapper mapper;

	/**
	 * This method gets module name and table and return headers list of that module
	 * and table.
	 */
	@Override
	public HeaderDTO getHeaderByModuleNameAndTableName(String moduleName, String tableName) {
		HeaderEntity header = repository.findByModuleNameAndTableNameAllIgnoreCase(moduleName, tableName).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(Constants.HEADER_IS_NULL),HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist"));
		return mapper.map(header, HeaderDTO.class);
	}
}
