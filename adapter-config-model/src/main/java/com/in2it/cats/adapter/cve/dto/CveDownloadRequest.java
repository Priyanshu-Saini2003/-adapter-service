package com.in2it.cats.adapter.cve.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CveDownloadRequest {
	@Schema(example ="[]")
    private List<String> cveIds;
}
