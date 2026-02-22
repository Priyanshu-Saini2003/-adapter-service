package com.in2it.cats.adapter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AwsCloudWatchConfig {

    private String accessKey;

    private String secretKey;

    private String cloudWatchEndpoint;

    private String roleArn;

    private String region;
}
