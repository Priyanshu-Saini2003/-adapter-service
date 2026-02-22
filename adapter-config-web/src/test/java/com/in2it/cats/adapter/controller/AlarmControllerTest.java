package com.in2it.cats.adapter.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.in2it.cats.adapter.dto.AlarmIncidentDTO;
import com.in2it.cats.adapter.dto.CreateAndAssignIncidentDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.UpdateAlarmDTO;
import com.in2it.cats.adapter.service.AlarmService;

public class AlarmControllerTest {

    @InjectMocks
    private AlarmController alarmController;

    @Mock
    private AlarmService alarmService;

    private ResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // initialize mocks
        responseDTO = new ResponseDTO(true, new HashMap<>(), null);
    }

    @Test
    void testGetAlarmDetails() {
        when(alarmService.getAlarmDetails(anyInt(), anyInt(), anyString())).thenReturn(responseDTO);
        ResponseEntity<?> alarmDetails = alarmController.getAlarmDetails(0, 10, "alarm_id");
        assertNotNull(alarmDetails);
        assertEquals(200, alarmDetails.getStatusCodeValue());
    }

    @Test
    void testGetAllAlarm() throws IOException {
        Map<String, Object> alarmData = Map.of("count", 5);
        when(alarmService.getAllAlarm(1000L, 2000L)).thenReturn(alarmData);

        ResponseEntity<ResponseDTO> response = alarmController.getAllAlarm(1000L, 2000L);
        assertNotNull(response);
        assertTrue(response.getBody().isSuccess());
//        assertEquals(5, response.getBody().getData().get("count"));
    }

    @Test
    void testGetOverdueAlarmCount() {
        when(alarmService.getOverdueAlarmCount()).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.getOverdueAlarmCount();
        assertNotNull(response);
        assertTrue(response.getBody().isSuccess());
    }
    @Test
    void testUpdateAlarmAsResolved() throws IOException {
        UpdateAlarmDTO dto = new UpdateAlarmDTO();
        when(alarmService.updateAlarmAsResolved(dto)).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.updateAlarmAsResolved(dto);
        assertEquals(true, response.getBody().isSuccess());
    }

    @Test
    void testGetTimelineDetailsOfAlarmById() throws IOException {
        when(alarmService.getTimelineDetailsOfAlarmById("alarm123")).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.getTimelineDetailsOfAlarmById("alarm123");
        assertNotNull(response.getBody());
    }

    @Test
    void testGetResolvedAlarmCount() {
        when(alarmService.getResolvedAlarmCount(1000L, 2000L)).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.getResolvedAlarmCount(1000L, 2000L);
        assertNotNull(response.getBody());
    }

    @Test
    void testGetNewAlarms() throws IOException {
        Map<String, Object> data = new HashMap<>();
        when(alarmService.getNewAlarms(1000L, 2000L)).thenReturn(data);
        ResponseEntity<ResponseDTO> response = alarmController.getNewAlarms(1000L, 2000L);
        assertEquals(true, response.getBody().isSuccess());
    }

    @Test
    void testGetMeanTimeToResolveAlarms() throws IOException {
        Map<String, Object> data = new HashMap<>();
        when(alarmService.getMeanTimeToResolveAlarms(1000L, 2000L)).thenReturn(data);
        ResponseEntity<ResponseDTO> response = alarmController.getMeanTimeToResolveAlarms(1000L, 2000L);
        assertNotNull(response.getBody());
    }

    @Test
    void testGetAlarmIncidents() {
        when(alarmService.getAlarmIncidents("alarm123", 0, 10)).thenReturn(responseDTO);
        ResponseEntity<?> response = alarmController.getAlarmIncidents("alarm123", 0, 10);
        assertNotNull(response.getBody());
    }

    @Test
    void testGetAlarmEvents() {
        when(alarmService.getAlarmEvents("alarm123", 0, 10)).thenReturn(responseDTO);
        ResponseEntity<?> response = alarmController.getAlarmEvents("alarm123", 0, 10);
        assertNotNull(response.getBody());
    }

    @Test
    void testGetMeanTimeToAcknowledge() {
        when(alarmService.getMeanTimeToAcknowledge(1000L, 2000L)).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.getMeanTimeToAcknowledge(1000L, 2000L);
        assertNotNull(response.getBody());
    }

    @Test
    void testCreateAndAssignIncident() throws IOException {
        CreateAndAssignIncidentDTO dto = new CreateAndAssignIncidentDTO();
        Map<String, Object> result = new HashMap<>();
        when(alarmService.createAndAssignIncident(dto)).thenReturn(result);
        ResponseEntity<ResponseDTO> response = alarmController.createAndAssignIncident(dto);
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    void testGetAlarmStatus() {
        when(alarmService.getAlarmStatus()).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.getAlarmStatus();
        assertNotNull(response.getBody());
    }

    @Test
    void testGetMeanTimeBetweenFailure() throws IOException {
        Map<String, Object> data = new HashMap<>();
        when(alarmService.getMeanTimeBetweenFailure(1000L, 2000L)).thenReturn(data);
        ResponseEntity<ResponseDTO> response = alarmController.getMeanTimeBetweenFailure(1000L, 2000L);
        assertTrue(response.getBody().isSuccess());
    }

    @Test
    void testGetKPIGrap() {
        Map<String, Object> data = new HashMap<>();
        when(alarmService.getKPIGrap(2000L, 1000L)).thenReturn(new ArrayList<>());
        ResponseEntity<?> response = alarmController.getKPIGrap(1000L, 2000L);
        assertNotNull(response.getBody());
    }

    @Test
    void testGetIncidentAlarmInfo() throws IOException {
        List<String> ids = Arrays.asList("id1", "id2");
        when(alarmService.getIncidentAlarmInfo(ids, 0, 10)).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.getIncidentAlarmInfo(ids, 0, 10);
        assertNotNull(response.getBody());
    }

    @Test
    void testMapAlarmIncident() {
        AlarmIncidentDTO dto = new AlarmIncidentDTO();
        when(alarmService.mapAlarmIncident(dto)).thenReturn(responseDTO);
        ResponseEntity<ResponseDTO> response = alarmController.mapAlarmIncident(dto);
        assertNotNull(response.getBody());
    }

    @Test
    void testGetParserTypes() {
        List<String> types = Arrays.asList("type1", "type2");
        when(alarmService.getParserTypes()).thenReturn(responseDTO);
        ResponseEntity<?> response = alarmController.getParserTypes();
        assertNotNull(response.getBody());
    }

    @Test
    void testGetChunktypeOemIndexnameByPreviousNodeId() {
        Map<String, Object> result = new HashMap<>();
        when(alarmService.getChunktypeOemIndexnameByPreviousNodeId("node1", "pipeline1")).thenReturn(responseDTO);
        ResponseEntity<?> response = alarmController.getChunktypeOemIndexnameByPreviousNodeId("node1", "pipeline1");
        assertNotNull(response.getBody());
    }

    @Test
    void testGetDataParserMasters() {
        List<String> data = Arrays.asList("parser1", "parser2");
        when(alarmService.getDataParserMasters("chunk1", "oem1")).thenReturn(responseDTO);
        ResponseEntity<?> response = alarmController.getDataParserMasters("chunk1", "oem1");
        assertNotNull(response.getBody());
    }
}
