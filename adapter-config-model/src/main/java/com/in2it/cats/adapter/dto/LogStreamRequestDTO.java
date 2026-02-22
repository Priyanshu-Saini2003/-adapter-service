package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class LogStreamRequestDTO {
	private String connectionId;
	private String logGroup;

}
