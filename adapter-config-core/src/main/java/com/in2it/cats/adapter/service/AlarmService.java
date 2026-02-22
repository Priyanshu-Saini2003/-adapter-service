package com.in2it.cats.adapter.service;


import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.in2it.cats.adapter.dto.AlarmIncidentDTO;
import com.in2it.cats.adapter.dto.CreateAndAssignIncidentDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.UpdateAlarmDTO;

public interface AlarmService {

    public ResponseDTO getAlarmDetails(int pageNumber, int pageSize, String alarmId);

    Map<String, Object> getAllAlarm(long startDate, long endDate) throws IOException;
    ResponseDTO updateAlarmAsResolved(UpdateAlarmDTO updateAlarmDTO) throws IOException;
    ResponseDTO getTimelineDetailsOfAlarmById(String alarmId) throws IOException;

    ResponseDTO getResolvedAlarmCount(long startTime, long endTime);

    Map<String, Object> getNewAlarms(long startDate, long endDate) throws IOException;

    ResponseDTO getOverdueAlarmCount();

    Map<String, Object> getMeanTimeToResolveAlarms(long startDate, long endDate) throws IOException;
    
    ResponseDTO getAlarmIncidents(String alarmId,int pageNumber,int pageSize);
    
    ResponseDTO getAlarmEvents(String alramId,int pageNumber,int pageSize);
    
    ResponseDTO getMeanTimeToAcknowledge(long startTime, long endTime);


    public Map<String, Object> createAndAssignIncident(CreateAndAssignIncidentDTO createAndAssignIncidentDTO) throws IOException;
    
    ResponseDTO getAlarmStatus();

    Map<String, Object> getMeanTimeBetweenFailure(long startDate, long endDate) throws IOException;
    
    List<HashMap<String, Object>> getKPIGrap(long startTime, long endTime);
    
    ResponseDTO mapAlarmIncident(AlarmIncidentDTO alarmIncidentDTO);

    ResponseDTO getIncidentAlarmInfo(List<String> incidentIds,  int pageNumber,  int pageSize ) throws IOException;
    ResponseDTO getParserTypes();
    ResponseDTO getChunktypeOemIndexnameByPreviousNodeId(String previousNodeId, String pipelineId);
    ResponseDTO getDataParserMasters(String chunkType, String oem);

}
