package com.in2it.cats.adapter.master.entity;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.in2it.cats.adapter.entity.HeaderInfo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "MASTER_HEADER")
public class HeaderEntity {

	@Id
	private String id;
	
	private String tableName;
	
	private String moduleName;
	
	private List<HeaderInfo> headerList;
	

}
