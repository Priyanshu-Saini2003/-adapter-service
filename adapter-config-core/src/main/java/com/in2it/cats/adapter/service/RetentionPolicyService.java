package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.RetentionPolicyRequestDTO;

public interface RetentionPolicyService {

    String createAndUpdateRetentionPolicy(RetentionPolicyRequestDTO retentionPolicyRequestDTO);

}
