package com.in2it.cats.adapter.controller;

import java.io.IOException;
import java.util.Map;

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

import com.in2it.cats.adapter.dto.DataClassificationDTO;
import com.in2it.cats.adapter.dto.LogDataPreviewDTO;
import com.in2it.cats.adapter.dto.ParseUnparseRequestDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.service.DataClassificationService;
import com.in2it.cats.adapter.service.DataSourceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/classification-data")
@SecurityRequirement(name = "Cats Adapter-Service")
@CrossOrigin("*")
@Validated
@RequiredArgsConstructor
public class DataClassificationController {

    private final DataClassificationService dataClassificationService;

    private final DataSourceService dataSourceService;

    /**
     * These controller method use to get  all classification condition dropdown
     *
     * @return List of condition
     */
    @Operation(summary = "${all.classification.condition}")
    @GetMapping("/get-all-condition")
    public ResponseEntity<ResponseDTO> getAllClassificationCondition() {
        return ResponseEntity.status(HttpStatus.OK).body(dataClassificationService.getAllClassificationCondition());
    }

    /**
     * these controller is use to save the data classification headers
     *
     * @return
     */
    @Operation(summary = "${save.data.classification.headers}")
    @PostMapping("/classification-data")
    public ResponseEntity<ResponseDTO> saveDataClassificationData(@Valid
                                                                  @RequestBody DataClassificationDTO dataClassificationDTO
    ) {
        //Map<String,Object> saveClassificationData = dataClassificationService.saveDataClassificationData(dataClassificationDTO);
        return ResponseEntity.ok(new ResponseDTO(true, "This api has been updated", null));
    }

    /**
     * these controller is used to get all buckets  messages
     *
     * @param node_Id
     * @param previous_node_id
     * @param page
     * @param size
     * @return
     * @throws IOException
     */
    @Operation(summary = "${get.data.classification.bucket}")
    @GetMapping("/bucket")
    public ResponseEntity<ResponseDTO> getClassificationBucketData(
            @RequestParam String node_Id,
            @RequestParam(required = false) String previous_node_id,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) throws IOException {
        Map<String, Object> classificationBucketData = dataClassificationService.getClassificationBucketData(node_Id, previous_node_id, page, size);
        return ResponseEntity.ok(new ResponseDTO(true, classificationBucketData, null));
    }

    /**
     * these controller is used to get all metric category
     *
     * @return
     */
    @Operation(summary = "${metric.type}")
    @GetMapping("/metric-category-and-type")
    public ResponseEntity<ResponseDTO> metricTypeDropdown() {
        ResponseDTO responseDTO = dataClassificationService.metricCategoryAndTypeDropDown();
        return ResponseEntity.ok(responseDTO);
    }

    /**
     * these controller is used to get all metric category
     *
     * @return
     */
    @Operation(summary = "${group.by}")
    @GetMapping("/group-by")
    public ResponseEntity<ResponseDTO> groupByDropDown() {
        ResponseDTO responseDTO = dataClassificationService.groupByDropDown();
        return ResponseEntity.ok(responseDTO);
    }


    /**
     * This controller method returns preview message for log and data
     *
     * @param previewDTO
     * @return
     */
    @Operation(summary = "${preview.data}")
    @PostMapping("/preview-data")
    public ResponseEntity<ResponseDTO> getPreviewMessages(@Valid @RequestBody LogDataPreviewDTO previewDTO) {
        ResponseDTO previewMessages = dataClassificationService.getPreviewMessages(previewDTO);
        return ResponseEntity.ok(previewMessages);
    }

    /**
     * This controller method return parsed and unparsed logs on the basis of node id.
     *
     * @param requestDTO
     * @return
     */
    @Operation(summary = "${parse.unparse.log}")
    @PostMapping("/parsed-unparsed-log")
    public ResponseEntity<ResponseDTO> getPausedAndUnparsedLog(@Valid @RequestBody ParseUnparseRequestDTO requestDTO) {
        ResponseDTO pasedAndUnparsedLog = dataClassificationService.getPasedAndUnparsedLog(requestDTO);
        return ResponseEntity.ok(pasedAndUnparsedLog);
    }
}
