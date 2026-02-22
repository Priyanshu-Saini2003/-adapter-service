package com.in2it.cats.adapter.v2.controller;

import java.io.IOException;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.CustomIndexDataRequestDTO;
import com.in2it.cats.adapter.dto.DataAndHeaderSuggestionDTO;
import com.in2it.cats.adapter.dto.FirstLayerParsingDataRequestDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ParsingDataPreviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SaveQueryDTO;
import com.in2it.cats.adapter.v2.dto.BucketCreationDTO;
import com.in2it.cats.adapter.v2.dto.LogicDTO;
import com.in2it.cats.adapter.v2.dto.ParsingDTO;
import com.in2it.cats.adapter.v2.dto.RemoveLogicDTO;
import com.in2it.cats.adapter.v2.dto.SecondLayerParseDTO;
import com.in2it.cats.adapter.v2.service.DataParsingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/parsing/v2")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DataParsingController {

    private final DataParsingService parsingLogicService;

    @Operation(summary = "${save.query}")
    @PostMapping("save-and-update-parsing-query")
    public ResponseEntity<ResponseDTO> saveQuery(@Valid @RequestBody SaveQueryDTO dto) {
        return ResponseEntity.ok(parsingLogicService.saveOrUpdateParsingQuery(dto));
    }

    @Operation(summary = "${all.parsing.query}")
    @GetMapping("/all-parsing-query")
    public ResponseEntity<ResponseDTO> getAllQuery() {
        return ResponseEntity.ok(parsingLogicService.getAllParsingQuery());
    }

    @Operation(summary = "${check.unique.query.name}")
    @GetMapping("/check-unique-query-name")
    public ResponseEntity<Boolean> isNameUnique(@RequestParam String queryName) {
        return ResponseEntity.ok(parsingLogicService.isQueryNameUnique(queryName));
    }

    @Operation(summary = "${suggestion.on.query}")
    @GetMapping("/suggestion-on-query")
    public ResponseEntity<ResponseDTO> getAppliedQuerySuggestions(@RequestParam String queryPattern) {
        return ResponseEntity.ok(parsingLogicService.getAppliedQuerySuggestions(queryPattern));
    }

    @Operation(summary = "${check.unique.grok.name}")
    @GetMapping("/check-unique-grok-name")
    public ResponseEntity<Boolean> isGrokNameUnique(@RequestParam String grokName) {
        return ResponseEntity.ok(parsingLogicService.isGrokNameUnique(grokName));
    }

    @Operation(summary = "${suggestion.on.grok.pattern}")
    @GetMapping("/suggestion-on-grok-pattern")
    public ResponseEntity<ResponseDTO> getGrokPatternSuggestions(@RequestParam String grokPattern) {
        return ResponseEntity.ok(parsingLogicService.getGrokPatternSuggestions(grokPattern));
    }

    @PostMapping("/create-bucket")
    @Operation(summary = "${bucket.creation}")
    ResponseEntity<?> createBucket(@Valid @RequestBody BucketCreationDTO bucketCreationDTO) {
        return ResponseEntity.ok(parsingLogicService.createBucket(bucketCreationDTO));
    }

    @PostMapping("/save-logic")
    @Operation(summary = "${save.logic}")
    ResponseEntity<?> saveLogic(@Valid @RequestBody LogicDTO logicDTO) {
        return ResponseEntity.ok(parsingLogicService.saveLogic(logicDTO));
    }

    @GetMapping("/check-unique-logic-name")
    @Operation(summary = "${check.uniqueLogicName}")
    ResponseEntity<?> checkUniqueLogicName(@RequestParam String logicName, @RequestParam String nodeId, @RequestParam String pipelineId) {
        return ResponseEntity.ok(parsingLogicService.checkUniqueLogicName(logicName, nodeId, pipelineId));
    }

    @PostMapping("/second-layer-parse-log")
    @Operation(summary = "${bucket.second.parse.log}")
    ResponseEntity<?> secondLayerParsing(@Valid @RequestBody SecondLayerParseDTO parseDTO) {
        return ResponseEntity.ok(parsingLogicService.secondLayerParse(parseDTO));
    }



    @PostMapping("/save-parser-node")
    @Operation(summary = "${save.parsing-node}")
            ResponseEntity<?> saveParsingNode(@Valid @RequestBody ParsingDTO parsingDTO) {
        return ResponseEntity.ok(parsingLogicService.saveParsingNode(parsingDTO));
    }

    @DeleteMapping("/remove-logic")
    @Operation(summary = "${remove.logic}")
    ResponseEntity<?> removeLogic(@Valid @RequestBody RemoveLogicDTO logicDTO) {
        return ResponseEntity.ok(parsingLogicService.removeLogic(logicDTO));
    }

    @Operation(summary = "${custom_index.data.with.timestamp}")
    @PostMapping("/custom_index_data_with_timestamp")
    public ResponseEntity<ResponseDTO> getCustomIndexDataWithTimestamp(@Valid @RequestBody CustomIndexDataRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(parsingLogicService.getCustomIndexDataWithTimestamp(requestDTO));
    }

    @Operation(summary = "${first.layer.parsing.data}")
    @PostMapping("/first-layer-parsing-data")
    public ResponseEntity<?> getFirstLevelParsingData(@Valid @RequestBody FirstLayerParsingDataRequestDTO firstLayerParsingDataRequestDTO) {
        return ResponseEntity.ok(parsingLogicService.getFirstLayerParsingData(firstLayerParsingDataRequestDTO));
    }

    @GetMapping("/header-info")
    @Operation(summary = "${bucket.header.info}")
    ResponseEntity<?> headerInfo(@RequestParam String nodeId) {
        return ResponseEntity.ok(parsingLogicService.getHeaderInfo(nodeId));
    }

    @Operation(summary = "${preview.data}")
    @PostMapping("/preview-data")
    public ResponseEntity<ResponseDTO> getPreviewMessages(@Valid @RequestBody ParsingDataPreviewDTO previewDTO) {
        ResponseDTO previewMessages = parsingLogicService.getPreviewMessages(previewDTO);
        return ResponseEntity.ok(previewMessages);
    }
    

    @Operation(summary = "${header.and.data.suggestions}")
    @PostMapping("/header-and-data-suggestions")
    public ResponseEntity<ResponseDTO> headerAndDataSuggestion(@Valid @RequestBody DataAndHeaderSuggestionDTO dataAndHeaderSuggestion) throws IOException {
        ResponseDTO headerSuggestionAndDataSuggestion = parsingLogicService.HeaderSuggestionAndDataSuggestion(dataAndHeaderSuggestion);
        return ResponseEntity.ok(headerSuggestionAndDataSuggestion);
    }

    /**
     * This controller method return parsed and unparsed logs on the basis of node id.
     * @param requestDTO
     * @return
     */
    @Operation(summary = "${parse.unparse.log}")
    @PostMapping("/parsed-unparsed-log")
    public ResponseEntity<ResponseDTO> getPausedAndUnparsedLog(@Valid @RequestBody ParseUnparseRequestDTO requestDTO) {
        ResponseDTO pasedAndUnparsedLog = parsingLogicService.getPasedAndUnparsedLog(requestDTO);
        return ResponseEntity.ok(pasedAndUnparsedLog);
    }
    
    @Operation(summary = "${parse.unparse.count}")
    @GetMapping("/parsed-unparsed-count")
    public ResponseEntity<ResponseDTO> getTotalParseUnparseCount(@RequestParam String nodeId) {
    	ResponseDTO pasedAndUnparsedCount = parsingLogicService.getTotalParseUnparseCount(nodeId);
    	return ResponseEntity.ok(pasedAndUnparsedCount);
    }
    
    @Operation(summary = "${preview.data.count}")
    @PostMapping("/preview-data-count")
    public ResponseEntity<ResponseDTO> getPreviewMessagesCount(@Valid @RequestBody ParsingDataPreviewDTO previewDTO) {
        ResponseDTO previewMessages = parsingLogicService.getPreviewMessagesCount(previewDTO);
        return ResponseEntity.ok(previewMessages);
    }
}
