package com.in2it.cats.adapter.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class ConnectionListDTO {
	private String id;
	private String connectionId;
	private String connectionName;
	private String domain;
	private String subDomains;
	private String adapterName;
	private String protocols;
	private DataLakeType dataLakeType;
	private Status status;
	private List<String> indexId;
	private Object protocolType;

	@Data
	public static class DataLakeType{
		private String dataLakeName;
		private String dataLakeIcon;
	}

	@Data
	public static class Status{
		private String statusName;
		private String statusIcon;
	}



}
