package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.Data;

@Data
public class AdapterDTOs {

	String adapterId;
	String adapterName;
	String category;
	String domain;
	List<String> subDomains;
	List<String> processingType;
	List<String> tags;
	String type;
	List<String> protocols;
	boolean status;
	String oem;
}
