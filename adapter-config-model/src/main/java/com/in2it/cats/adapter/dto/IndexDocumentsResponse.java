package com.in2it.cats.adapter.dto;

import java.util.Collections;
import java.util.List;

import lombok.Data;

@Data
public class IndexDocumentsResponse extends TotalDocumentCountResponse {
	private List<String> documents = Collections.emptyList();

}