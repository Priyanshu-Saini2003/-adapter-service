package com.in2it.cats.adapter.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.adapter.dto.AlarmIncidentDTO;
import com.in2it.cats.adapter.dto.CreateAndAssignIncidentDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.UpdateAlarmDTO;
import com.in2it.cats.adapter.service.AlarmService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RequestMapping("/alarm")
@RestController
@SecurityRequirement(name = "Cats Adapter-Service")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AlarmController {

	private final AlarmService alarmService;

	/**
     * These Controller is used to fetch all the alarm details from the elastic search.
     * @param pageNumber
     * @param pageSize
     *
     * @return ResponseEntity
     */
	@Operation(summary = "${all.alarm.details}")
	@GetMapping("alarm-details")
	public ResponseEntity<ResponseDTO> getAlarmDetails(@RequestParam(name = "pageNumber", defaultValue = "0") int pageNumber,
			@RequestParam(name = "pageSize", defaultValue = "10") int pageSize,
			@RequestParam(name = "alarmId", required = false) String alarmId) {
		ResponseDTO alarmDetails = alarmService.getAlarmDetails(pageNumber, pageSize, alarmId);
		return ResponseEntity.ok(new ResponseDTO(true, alarmDetails.getData(), alarmDetails.getErrorInfo()));
	}


    /**
     * Controller method to retrieve total alarms along with relevant metrics
     * within the specified date range.
     *
     * @param startDate the start timestamp of the period (required)
     * @param endDate   the end timestamp of the period (required)
     * @return ResponseEntity containing the alarm data and metrics
     * @throws IOException if an error occurs while fetching data from the service
     */
    @Operation(summary = "${total.alarms}")
    @GetMapping("/total-alarm")
    public ResponseEntity<ResponseDTO> getAllAlarm(
            @RequestParam(required = true) long startDate,
            @RequestParam(required = true) long endDate
    ) throws IOException {
        Map<String, Object> allAlarm = alarmService.getAllAlarm(startDate, endDate);
        return ResponseEntity.ok(new ResponseDTO(true, allAlarm, null));
    }
    /**
     * This controller is made to update alarm as resolved on elastic search
     *
     * @return ResponseEntity
     * @throws IOException
     */
    @Operation(summary = "${update.alarms}")
    @PostMapping("/update-alarm")
    public ResponseEntity<ResponseDTO> updateAlarmAsResolved(@Valid @RequestBody UpdateAlarmDTO updateAlarmDTO) throws IOException{
    	return ResponseEntity.ok(alarmService.updateAlarmAsResolved(updateAlarmDTO));
    }
    /**
     * This controller is made to get time line details of alarm by alarmId.
     *
     * @param alarmId
     * @return ResponseEntity
     * @throws IOException
     */
    @Operation(summary = "${timeline.details.of.alarm}")
    @GetMapping("/timeline-details-of-alarm/{alarm_id}")
    public ResponseEntity<ResponseDTO> getTimelineDetailsOfAlarmById(@PathVariable("alarm_id") String alarmId) throws IOException {
    	return ResponseEntity.ok(alarmService.getTimelineDetailsOfAlarmById(alarmId));
    }


    /**
     * This controller method takes start time and end time in parameter and return total resolved alarm between time interval and difference from previous time interval.
     * @param startTime
     * @param endTime
     * @return total count with difference
     */
    @Operation(summary = "${resolved.alarm.count}")
    @GetMapping("/resolved-alarm-count")
	public ResponseEntity<ResponseDTO> getResolvedAlarmCount(@RequestParam("start_time") long startTime, @RequestParam("end_time") long endTime) {
		ResponseDTO resolvedAlarmCount = alarmService.getResolvedAlarmCount(startTime, endTime);
		return ResponseEntity.ok(new ResponseDTO(true, resolvedAlarmCount.getData(), resolvedAlarmCount.getErrorInfo()));
	}

	/**
	 * Controller method to retrieve new alarms along with relevant metrics
	 * within the specified date range.
	 *
	 * @param startDate the start timestamp of the period (required)
	 * @param endDate   the end timestamp of the period (required)
	 * @return ResponseEntity containing the alarm data and metrics
	 * @throws IOException if an error occurs while fetching data from the service
	 */
	@Operation(summary = "${new.alarms}")
	@GetMapping("/new-alarm")
	public ResponseEntity<ResponseDTO> getNewAlarms(
			@RequestParam(required = true) long startDate,
			@RequestParam(required = true) long endDate
	) throws IOException {
		Map<String, Object> allAlarm = alarmService.getNewAlarms(startDate, endDate);
		return ResponseEntity.ok(new ResponseDTO(true, allAlarm, null));
	}
	
	
	/**
	 * This controller method returns overdue alarms count difference from previous 24 hours.
	 * @return overdue alarms count and difference
	 */
	@Operation(summary = "${overdue.alarm.count}")
	@GetMapping("/overdue-alarm-count")
	public ResponseEntity<ResponseDTO> getOverdueAlarmCount() {
		ResponseDTO overdueAlarmCount = alarmService.getOverdueAlarmCount();
		return ResponseEntity.ok(new ResponseDTO(true, overdueAlarmCount.getData(), overdueAlarmCount.getErrorInfo()));	
	}

	/**
	 * Controller method to retrieve the mean time to resolve alarms along with relevant metrics
	 * within the specified date range.
	 *
	 * @param startDate the start timestamp of the period (required)
	 * @param endDate   the end timestamp of the period (required)
	 * @return ResponseEntity containing the alarm data and metrics
	 * @throws IOException if an error occurs while fetching data from the service
	 */
	@Operation(summary = "${mean.time.to.resolve.alarms}")
	@GetMapping("/resolve-alarm")
	public ResponseEntity<ResponseDTO> getMeanTimeToResolveAlarms(
			@RequestParam(required = true) long startDate,
			@RequestParam(required = true) long endDate
	) throws IOException {
		Map<String, Object> allAlarm = alarmService.getMeanTimeToResolveAlarms(startDate, endDate);
		return ResponseEntity.ok(new ResponseDTO(true, allAlarm, null));
	}
	
	
	/**
     * These Controller is used to fetch all incident corresponding to alarm.
     * @param alarmId
     * @param pageNumber
     * @param pageSize
     *
     * @return ResponseEntity
     */
	@Operation(summary = "${all.incidents.details}")
	@GetMapping("/incident-details")
	public ResponseEntity<ResponseDTO> getAlarmIncidents(@RequestParam String alarmId, @RequestParam(name = "pageNumber", defaultValue = "0") int pageNumber,
			@RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {

		return ResponseEntity.ok(alarmService.getAlarmIncidents(alarmId, pageNumber, pageSize));
	}

	
	/**
     * These Controller is used to fetch all event corresponding to alarm.
     * @param alarmId
     * @param pageNumber
     * @param pageSize
     *
     * @return ResponseEntity
     */
	@Operation(summary = "${all.events.details}")
	@GetMapping("/event-details")
	public ResponseEntity<ResponseDTO> getAlarmEvents(@RequestParam String alarmId, @RequestParam(name = "pageNumber", defaultValue = "0") int pageNumber,
			@RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
		return ResponseEntity.ok(alarmService.getAlarmEvents(alarmId, pageNumber, pageSize));
	}

	/**
	 * This controller method takes start time and end time in milliseconds and return mean time to acknowledge and difference with previous time period.
	 * @param startTime
	 * @param endTime
	 * @return MTTA
	 */
	@Operation(summary = "${mean.time.to.acknowledge}")
	@GetMapping("/mtta")
	public ResponseEntity<ResponseDTO> getMeanTimeToAcknowledge(@RequestParam("start_time") long startTime, @RequestParam("end_time") long endTime) {
		ResponseDTO overdueAlarmCount = alarmService.getMeanTimeToAcknowledge(startTime, endTime);
		return ResponseEntity.ok(overdueAlarmCount);	
	}


	/**
	 * This api accept the Incident info along with assignedGroup and assignee as a request body to create incident and also assign to assignee.
	 */
	@Operation(summary = "${create.and.assign.incident}")
	@PostMapping("/create_and_assign_incident")
	public ResponseEntity<ResponseDTO> createAndAssignIncident(@Valid @RequestBody CreateAndAssignIncidentDTO createAndAssignIncidentDTO) throws IOException{
		Map<String, Object> res = alarmService.createAndAssignIncident(createAndAssignIncidentDTO);
		return ResponseEntity.ok(new ResponseDTO(true, res, null));
	}
	
	@Operation(summary = "${alarm.status}")
	@GetMapping("/alarm-status")
	public ResponseEntity<ResponseDTO> getAlarmStatus() {
		ResponseDTO alarmStatus = alarmService.getAlarmStatus();
		return ResponseEntity.ok(alarmStatus);
	}

	/**
	 * Controller method to retrieve the mean time between failure along with relevant metrics
	 * within the specified date range.
	 *
	 * @param startDate the start timestamp of the period (required)
	 * @param endDate   the end timestamp of the period (required)
	 * @return ResponseEntity containing the alarm data and metrics
	 * @throws IOException if an error occurs while fetching data from the service
	 */
	@Operation(summary = "${mean.time.to.resolve.alarms}")
	@GetMapping("/failure-alarm")
	public ResponseEntity<ResponseDTO> getMeanTimeBetweenFailure(
			@RequestParam(required = true) long startDate,
			@RequestParam(required = true) long endDate
	) throws IOException {
		Map<String, Object> allAlarm = alarmService.getMeanTimeBetweenFailure(startDate, endDate);
		return ResponseEntity.ok(new ResponseDTO(true, allAlarm, null));
	}
	
	
	
	/**
	 * This controller method takes start time and end time in milliseconds and return KPI trends graphs.
	 * @param startTime
	 * @param endTime
	 * @return ResponseEntity
	 */
	@Operation(summary = "${kpi.trends.graphs}")
	@GetMapping("/kpi")
	public  ResponseEntity<?> getKPIGrap(@RequestParam("start_time") long startTime, @RequestParam("end_time") long endTime) {
		return   ResponseEntity.ok(alarmService.getKPIGrap(endTime, startTime));	
	}


	/**
	 * 
	 * @param incidentIds 
	 * @return all alarm info 
	 * @throws IOException
	 */
	@Operation(summary = "${incident.alarms}")
	@PostMapping("/incident-alarms")
	public ResponseEntity<ResponseDTO> getIncidentAlarmInfo(@RequestBody List<String> incidentIds,@RequestParam(name = "pageNumber", defaultValue = "0") int pageNumber,
															@RequestParam(name = "pageSize", defaultValue = "10") int pageSize  ) throws IOException{
		return ResponseEntity.ok(alarmService.getIncidentAlarmInfo(incidentIds,pageNumber,pageSize));
	}
	
	@Operation(summary = "${alarm.incident.mapping}")
	@PostMapping("/map-alarm-incident")
	public ResponseEntity<ResponseDTO> mapAlarmIncident(@RequestBody AlarmIncidentDTO alarmIncident){
		ResponseDTO mapAlarmIncident = alarmService.mapAlarmIncident(alarmIncident);
		return ResponseEntity.ok(mapAlarmIncident);
	}
	
	/**
	 * This controller made to give drop-down for the parser_type master data.
	 * @return ResponseEntity
	 */
	@Operation(summary = "${drop.down.for.parser.type}")
	@GetMapping("/parser-type")
	public  ResponseEntity<?> getParserTypes() {
		return   ResponseEntity.ok(alarmService.getParserTypes());	
	}
	/**
	 * This controller made to get chunk type, oem and index name by previous_node_id.
	 * @param previousNodeId
	 * @return ResponseEntity
	 */
	@Operation(summary = "${chunk.type.oem.index.name.by.previous.node.id}")
	@GetMapping("/details-by-previous-node-id")
	public  ResponseEntity<?> getChunktypeOemIndexnameByPreviousNodeId(@RequestParam(name = "previous_node_id") String previousNodeId, @RequestParam(name = "pipeline_id") String pipelineId) {
		return   ResponseEntity.ok(alarmService.getChunktypeOemIndexnameByPreviousNodeId(previousNodeId, pipelineId));	
	}
	
	/**
	 * This controller made to get data_parser_master_data.
	 * @param chunkType
	 * @param oem
	 * @return ResponseEntity
	 */
	@Operation(summary = "${data.parsers}")
	@GetMapping("/data-parsers/{chunk_type}/{oem}")
	public  ResponseEntity<?> getDataParserMasters(@PathVariable("chunk_type") String chunkType, @PathVariable("oem") String oem) {
		return   ResponseEntity.ok(alarmService.getDataParserMasters(chunkType, oem));	
	}
	
	


	

}
