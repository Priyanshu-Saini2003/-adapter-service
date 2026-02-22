package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.StreamInfoEntity;
import com.in2it.cats.adapter.enums.ApplicationNameEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.master.entity.ProtocolEntity;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.ProtocolRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.repo.StreamRepository;
import com.in2it.cats.adapter.service.ScdfIntegrationService;

@ExtendWith(MockitoExtension.class)
public class StreamCreationServiceImplTest {

	@Mock
	CustomApplicationInfoRepository customApplicationInfoRepository;

	@Mock
	StreamRepository streamRepository;

	@Mock
	ScdfIntegrationService scdfIntegrationService;

	@Mock
	SourceConnectorRepo sourceConnectorRepo;

	@Mock
	ProtocolRepository protocolRepository;

	@InjectMocks
	StreamCreationServiceImpl streamCreationServiceImpl;

	@Test
	void getRegisteredApplicationNameByApplicationTypeTest() {
		ApplicationNameEnum applicationName = ApplicationNameEnum.SOURCE_KAFKA_STREAM;
		CustomApplicationInfoEntity customApplicationInfoEntity = new CustomApplicationInfoEntity("id",
				"applicationName", "registeredApplicationName");

		when(customApplicationInfoRepository.findByApplicationName(anyString()))
				.thenReturn(customApplicationInfoEntity);
		String registeredApplicationName = customApplicationInfoEntity.getRegisteredApplicationName();
		String registerdName = streamCreationServiceImpl.getRegisteredApplicationNameByApplicationType(applicationName);
		assertEquals("registeredApplicationName", registerdName);

	}
	
	@Test
    void createStreams_whenSourceConnectorMissing_createsAndSavesStream() {
        String connectionId = "conn1";
        String indexName = "indexA";
        String chunk = "ignored";

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);

        CustomApplicationInfoEntity sinkApp = new CustomApplicationInfoEntity();
        sinkApp.setRegisteredApplicationName("sinkAppReg");
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(sinkApp);

        when(streamRepository.findByStreamName(indexName)).thenReturn(null);

        when(scdfIntegrationService.createStream(Mockito.eq(indexName), anyList(), anyString(), Mockito.eq(false))).thenReturn(true);

        ArgumentCaptor<StreamInfoEntity> captor = ArgumentCaptor.forClass(StreamInfoEntity.class);

        streamCreationServiceImpl.createStreams(connectionId, indexName, chunk);

        verify(scdfIntegrationService).createStream(Mockito.eq(indexName), anyList(), anyString(), Mockito.eq(false));
        verify(streamRepository).save(captor.capture());

        StreamInfoEntity saved = captor.getValue();
        assertEquals(connectionId, saved.getConnectionId());
        assertEquals(indexName, saved.getStreamName());
        assertTrue(saved.getApplicationNames().stream().anyMatch(s -> s.contains("sinkAppReg")));
        assertFalse(saved.isDeploy());
    }

    @Test
    void createStreams_whenExistingStream_present_destroysAndDoesNotSave_ifCreateReturnsFalse() {
        String connectionId = "conn2";
        String indexName = "indexB";
        String chunk = "ignored";

        SourceConnector sourceConnector = new SourceConnector();
        sourceConnector.setProtocolId("proto1");
        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(sourceConnector);

        ProtocolEntity protocol = new ProtocolEntity();
        protocol.setProtocolName(ApplicationNameEnum.SOURCE_ELASTIC.getValue());
        when(protocolRepository.findById("proto1")).thenReturn(Optional.of(protocol));

        CustomApplicationInfoEntity srcApp = new CustomApplicationInfoEntity();
        srcApp.setRegisteredApplicationName("srcRegApp");
        when(customApplicationInfoRepository.findByApplicationName(protocol.getProtocolName())).thenReturn(srcApp);

        CustomApplicationInfoEntity sinkApp = new CustomApplicationInfoEntity();
        sinkApp.setRegisteredApplicationName("sinkRegApp");
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SINK_ELASTIC.getValue())).thenReturn(sinkApp);

        StreamInfoEntity existing = new StreamInfoEntity();
        existing.setStreamName(indexName);
        when(streamRepository.findByStreamName(indexName)).thenReturn(existing);

        when(scdfIntegrationService.destroyStream(indexName)).thenReturn(null);
        when(scdfIntegrationService.createStream(Mockito.eq(indexName), anyList(), anyString(), Mockito.eq(false))).thenReturn(false);

        streamCreationServiceImpl.createStreams(connectionId, indexName, chunk);

        verify(scdfIntegrationService).destroyStream(indexName);
        verify(scdfIntegrationService).createStream(Mockito.eq(indexName), anyList(), anyString(), Mockito.eq(false));
        verify(streamRepository, never()).save(any(StreamInfoEntity.class));
    }

    @Test
    void createStreams_whenScdfThrows_exceptionWrappedInCatsCustomException() {
        String connectionId = "conn3";
        String indexName = "indexC";
        String chunk = "ignored";

        when(sourceConnectorRepo.findByConnectionID(connectionId)).thenReturn(null);

        CustomApplicationInfoEntity sinkApp = new CustomApplicationInfoEntity();
        sinkApp.setRegisteredApplicationName("sinkAppReg");
        when(customApplicationInfoRepository.findByApplicationName(ApplicationNameEnum.SINK_ELASTIC.getValue()))
                .thenReturn(sinkApp);

        when(streamRepository.findByStreamName(indexName)).thenReturn(null);

        when(scdfIntegrationService.createStream(Mockito.eq(indexName), anyList(), anyString(), Mockito.eq(false))).thenThrow(new RuntimeException("scdf fail"));

        CatsCustomException ex = assertThrows(CatsCustomException.class,() -> streamCreationServiceImpl.createStreams(connectionId, indexName, chunk));

        assertEquals("core.srv.issue", ex.getErrorMsg());
    }

}
