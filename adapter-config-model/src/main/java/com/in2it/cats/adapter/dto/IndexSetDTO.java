package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
class IndexSetDTO {

	private String index_name;

	private String indexPrefix;

	private int shards;

	private int replicas;

	private int maxSegments;

	private int refresh_interval;

	private String message;

}
