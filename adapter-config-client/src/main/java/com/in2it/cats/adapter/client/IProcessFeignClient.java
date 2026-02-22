package com.in2it.cats.adapter.client;

import com.in2it.cats.adapter.dto.WorkflowRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(value = "iProcessClient", url = "${iprocess.url}")
public interface IProcessFeignClient {

    @PostMapping(value = "/iprocess/workflow", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> triggerWorkflow(@RequestBody WorkflowRequestDTO request, @RequestHeader("workflow-origin") String workflowOrigin, @RequestHeader("ticket_id") String ticketId);
}
