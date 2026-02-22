package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.HeaderDTO;

public interface HeaderService {
	HeaderDTO getHeaderByModuleNameAndTableName(String moduleName, String tableName);
}
