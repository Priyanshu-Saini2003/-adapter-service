package com.in2it.cats.adapter.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.HeaderDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.HeaderEntity;
import com.in2it.cats.adapter.repo.HeaderRepository;

@ExtendWith(MockitoExtension.class)
public class HeaderServiceImplTest {
	
	@Mock
	private HeaderRepository repository;

	@Mock
	private ModelMapper mapper;

	@InjectMocks
	private HeaderServiceImpl headerServiceImpl;
	
	
    @Test
    public void getHeaderByModuleNameAndTableNameTest() {
        String moduleName = "module1";
        String tableName = "table1";

        HeaderEntity headerEntity = new HeaderEntity();
        headerEntity.setModuleName(moduleName);
        headerEntity.setTableName(tableName);

        when(repository.findByModuleNameAndTableNameAllIgnoreCase(moduleName, tableName))
                .thenReturn(Optional.of(headerEntity));

        HeaderDTO headerDTO = new HeaderDTO();
        headerDTO.setModuleName(moduleName);
        headerDTO.setTableName(tableName);

        when(mapper.map(headerEntity, HeaderDTO.class)).thenReturn(headerDTO);

        HeaderDTO result = headerServiceImpl.getHeaderByModuleNameAndTableName(moduleName, tableName);

        assertNotNull(result);
        assertEquals(moduleName, result.getModuleName());
        assertEquals(tableName, result.getTableName());
        
        when(repository.findByModuleNameAndTableNameAllIgnoreCase(moduleName, tableName))
        .thenReturn(Optional.empty());
        
        CatsCustomException exception = assertThrows(CatsCustomException.class, () -> {
            headerServiceImpl.getHeaderByModuleNameAndTableName(moduleName, tableName);
        });
        
        assertEquals("data.does.not.exist", exception.getErrorMsg());
        assertEquals("java.lang.IllegalArgumentException: "+Constants.HEADER_IS_NULL, exception.getMessage());

    }
	


}
