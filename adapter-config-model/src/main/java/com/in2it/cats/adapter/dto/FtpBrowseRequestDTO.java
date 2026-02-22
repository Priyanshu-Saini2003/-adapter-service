package com.in2it.cats.adapter.dto;

import lombok.Data;

@Data
public class FtpBrowseRequestDTO {
	private FtpConnectionConfig ftpConnectionConfig;

	private String remotePath;
}
