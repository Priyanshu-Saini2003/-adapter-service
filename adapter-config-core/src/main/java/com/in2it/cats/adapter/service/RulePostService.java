package com.in2it.cats.adapter.service;

import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleAlarmDTO;

public interface RulePostService {
    ResponseDTO saveAlarm(RuleAlarmDTO ruleAlarmDTO, boolean isTemplate, String templateId);
}
