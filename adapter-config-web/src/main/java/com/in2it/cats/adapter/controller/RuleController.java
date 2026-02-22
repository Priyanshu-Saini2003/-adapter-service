package com.in2it.cats.adapter.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.HeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.RuleAlarmDTO;
import com.in2it.cats.adapter.dto.RuleConditionDTO;
import com.in2it.cats.adapter.dto.RuleQueryDTO;
import com.in2it.cats.adapter.service.RulePostService;
import com.in2it.cats.adapter.service.RuleService;
import com.in2it.cats.adapter.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RequestMapping("/rules")
@RestController
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;

    private final TaskService taskService;

    private final RulePostService rulePostService;

    @Operation(summary = "${data.lake.dropdown}")
    @GetMapping("/data-lake-dropdown")
    public ResponseEntity<ResponseDTO> dataLakeDropdown() {
        return ResponseEntity.status(HttpStatus.OK).body(ruleService.getAllDataLakeDropdown());
    }


    @Operation(summary = "${pipeline.ids.dropdown}")
    @PostMapping("/get-all-pipelineId")
    public ResponseEntity<ResponseDTO> pipelineIdsWithDataLak(@RequestBody List<String> dataLakeId) {
        return ResponseEntity.status(HttpStatus.OK).body(ruleService.pipelineIdsWithDataLak(dataLakeId));
    }

    @Operation(summary = "${builder.mode.dropdown}")
    @GetMapping("/builder-mode-dropdown")
    public ResponseEntity<ResponseDTO> getAllbuilderModeDropdown() {
        return ResponseEntity.status(HttpStatus.OK).body(ruleService.getAllBuilderMode());
    }

    @Operation(summary = "${rule-type.dropdown}")
    @GetMapping("/all-rule-types")
    public ResponseEntity<ResponseDTO> getAllRuleTypes() {
        ResponseDTO allRuleTypes = ruleService.getAllRuleTypes();
        return ResponseEntity.ok(allRuleTypes);
    }

    @PostMapping(value = "/save-alarm")
    @Operation(summary = "${save.alarm}")
    public ResponseEntity<ResponseDTO> saveAlarm(@Valid @RequestBody RuleAlarmDTO ruleTemplateDTO, @RequestParam(value = "is_template") boolean isTemplate, @RequestParam(value = "template_id", required = false) String templateId) {
        return ResponseEntity.ok(rulePostService.saveAlarm(ruleTemplateDTO, isTemplate, templateId));
    }

    @GetMapping(value = "/resolution-modes")
    @Operation(summary = "${resolution.modes}")
    public ResponseEntity<ResponseDTO> getResolutionModes() {
        return ResponseEntity.ok(ruleService.getResolutionModes());
    }

    @PostMapping(value = "/get-rule-conditions")
    @Operation(summary = "${get.rule.conditions}")
    public ResponseEntity<ResponseDTO> getAllConditions(@Valid @RequestBody RuleConditionDTO ruleConditionDTO) {
        return ResponseEntity.ok(ruleService.getRuleConditions(ruleConditionDTO));
    }

    @Operation(summary = "${all-metrices.dropdown}")
    @PostMapping("/all-metrices")
    public ResponseEntity<ResponseDTO> getAllMetrices(@RequestBody List<String> pipelineids) {
        return ResponseEntity.status(HttpStatus.OK).body(ruleService.getAllMetrices(pipelineids));
    }

    @Operation(summary = "${unique.rule.name}")
    @GetMapping("/check-unique-rule-name")
    public ResponseEntity<ResponseDTO> isUniqueRuleName(@RequestParam String ruleName) {
        return ResponseEntity.ok(ruleService.isUniqueRuleName(ruleName));
    }

    @Operation(summary = "${alarm.rules}")
    @GetMapping("/alarm-rules")
    public ResponseEntity<ResponseDTO> getAlarmRules(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String ruleName) {
        return ResponseEntity.ok(ruleService.getAlarmRules(pageNumber, pageSize, ruleName));
    }

    @Operation(summary = "${alarm.templates}")
    @GetMapping("/alarm-templates")
    public ResponseEntity<ResponseDTO> getAlarmTemplates(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required = false) String ruleName) {
        return ResponseEntity.ok(ruleService.getAlarmTemplates(pageNumber, pageSize, ruleName));
    }

    @Operation(summary = "${header.suggestion.dropdown}")
    @PostMapping("/get-header-suggestion")
    public ResponseEntity<ResponseDTO> getHeaderSuggestion(@Valid @RequestBody HeaderSuggestionDTO headerSuggestionDTO, @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.status(HttpStatus.OK).body(ruleService.getHeaderSuggestion(headerSuggestionDTO, size));
    }

    @Operation(summary = "${classification.headers}")
    @PostMapping("/classification-headers")
    public ResponseEntity<ResponseDTO> getClassificationHeaders(@RequestBody List<String> pipelineId) {
        ResponseDTO allRuleTypes = ruleService.getClassificationHeaders(pipelineId);
        return ResponseEntity.ok(allRuleTypes);
    }

    @Operation(summary = "${alarm.threshold.condition.dropdown}")
    @GetMapping("/get-alarm-threshold-condition-dropdown")
    public ResponseEntity<ResponseDTO> getAlarmThresholdCondition() {
        return ResponseEntity.status(HttpStatus.OK).body(ruleService.getAlarmThresholdCondition());
    }

    @Operation(summary = "${get.template.data}")
    @GetMapping("/get-template-data")
    public ResponseEntity<ResponseDTO> getRuleTemplateData(@RequestParam String templateID) {
        return ResponseEntity.ok(ruleService.getRuleTemplateData(templateID));
    }

    @Operation(summary = "${query.preview}")
    @PostMapping("/query-preview")
    public ResponseDTO getQueryPreviewData(@Valid @RequestBody RuleQueryDTO queryDTO) {
        return ruleService.getQueryPreviewData(queryDTO);
    }

    // for testing purpose will not be used by UI
    @Operation(summary = "${create.rule}")
    @Hidden
    @GetMapping("/create-rule")
    public ResponseEntity<ResponseDTO> createRule(@RequestParam String ruleId) {
        return ResponseEntity.ok(taskService.createTask(ruleId, null));
    }

    // for testing purpose
    // will not be used by UI
    @Operation(summary = "${schedule-rule}")
    @Hidden
    @GetMapping("/schedule-rule")
    public ResponseEntity<ResponseDTO> scheduleRule(@RequestParam String ruleId, @RequestParam String name) {
        taskService.createTask(ruleId, name);
        taskService.launchTask(ruleId, name);
        taskService.scheduleTask(ruleId, name);
        return ResponseEntity.ok(null);
    }

}