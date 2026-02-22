package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CVERecordsHashCodedDataDTO {
	
	private CVERecordDTO cveRecordDTO;
	private String uuid;
	private String hashCodeValue;

}
