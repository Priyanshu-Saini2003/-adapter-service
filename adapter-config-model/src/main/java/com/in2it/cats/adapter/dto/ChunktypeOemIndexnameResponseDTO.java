package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChunktypeOemIndexnameResponseDTO {

	private String chunkType;
	private String oem;
	private String indexName;
}
