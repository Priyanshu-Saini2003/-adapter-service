package com.in2it.cats.adapter.serviceImpl;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ITSMiServeServiceImplTest {

    @InjectMocks
    private ITSMiServeServiceImpl itsmIServeServiceImpl;

    @Mock
    private RestHighLevelClient restHighLevelClient;

    @Test
    void testGetIServeServicesName_success() throws Exception {
        SearchHit hit1 = mock(SearchHit.class);
        Map<String, Object> source1 = new HashMap<>();
        source1.put(Constants.PRIMARY_ID, "123");
        source1.put(Constants.PRIMARY_NAME, "TestService");
        when(hit1.getSourceAsMap()).thenReturn(source1);
        when(hit1.getSortValues()).thenReturn(new Object[]{"123"});

        SearchHits hitsWithData = mock(SearchHits.class);
        when(hitsWithData.getHits()).thenReturn(new SearchHit[]{hit1});

        SearchResponse responseWithData = mock(SearchResponse.class);
        when(responseWithData.getHits()).thenReturn(hitsWithData);

        SearchHits hitsEmpty = mock(SearchHits.class);
        when(hitsEmpty.getHits()).thenReturn(new SearchHit[]{});

        SearchResponse responseEmpty = mock(SearchResponse.class);
        when(responseEmpty.getHits()).thenReturn(hitsEmpty);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(responseWithData)
                .thenReturn(responseEmpty);

        ResponseDTO responseDTO = itsmIServeServiceImpl.getIServeServicesName();

        assertTrue(responseDTO.isSuccess());
        assertEquals(1, ((java.util.List<?>) responseDTO.getData()).size());

        DropDownDataResponseDTO dto = (DropDownDataResponseDTO) ((java.util.List<?>) responseDTO.getData()).get(0);
        assertEquals("123", dto.getId());
        assertEquals("TestService", dto.getName());
    }

    @Test
    void testGetIServeServicesName_noRecords() throws Exception {
        SearchHits hitsEmpty = mock(SearchHits.class);
        when(hitsEmpty.getHits()).thenReturn(new SearchHit[]{});
        SearchResponse responseEmpty = mock(SearchResponse.class);
        when(responseEmpty.getHits()).thenReturn(hitsEmpty);
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(responseEmpty);

        ResponseDTO responseDTO = itsmIServeServiceImpl.getIServeServicesName();

        assertTrue(responseDTO.isSuccess());
        assertTrue(((java.util.List<?>) responseDTO.getData()).isEmpty());
    }

    @Test
    void testGetIServeServicesName_elasticException() throws Exception {
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Connection failed"));

        ResponseDTO responseDTO = itsmIServeServiceImpl.getIServeServicesName();

        assertFalse(responseDTO.isSuccess());
        assertTrue(((java.util.List<?>) responseDTO.getData()).isEmpty());
    }

    @Test
    void testGetIserveSubServiceDropDown_success() throws Exception {
        SearchHit hit1 = mock(SearchHit.class);
        Map<String, Object> source1 = new HashMap<>();
        source1.put(Constants.PRIMARY_ID, "123");
        source1.put(Constants.PRIMARY_NAME, "TestService");
        when(hit1.getSourceAsMap()).thenReturn(source1);
        when(hit1.getSortValues()).thenReturn(new Object[]{"123"});

        SearchHits hitsWithData = mock(SearchHits.class);
        when(hitsWithData.getHits()).thenReturn(new SearchHit[]{hit1});

        SearchResponse responseWithData = mock(SearchResponse.class);
        when(responseWithData.getHits()).thenReturn(hitsWithData);

        SearchHits hitsEmpty = mock(SearchHits.class);
        when(hitsEmpty.getHits()).thenReturn(new SearchHit[]{});
        SearchResponse responseEmpty = mock(SearchResponse.class);
        when(responseEmpty.getHits()).thenReturn(hitsEmpty);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(responseWithData)
                .thenReturn(responseEmpty);

        ResponseDTO responseDTO = itsmIServeServiceImpl.getIserveSubServiceDropDown("service123");

        assertTrue(responseDTO.isSuccess());
        assertEquals(1, ((java.util.List<?>) responseDTO.getData()).size());

        DropDownDataResponseDTO dto = (DropDownDataResponseDTO) ((java.util.List<?>) responseDTO.getData()).get(0);
        assertEquals("123", dto.getId());
        assertEquals("TestService", dto.getName());
    }

    @Test
    void testGetIserveSubServiceDropDown_noRecords() throws Exception {
        SearchHits hitsEmpty = mock(SearchHits.class);
        when(hitsEmpty.getHits()).thenReturn(new SearchHit[]{});
        SearchResponse responseEmpty = mock(SearchResponse.class);
        when(responseEmpty.getHits()).thenReturn(hitsEmpty);

        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenReturn(responseEmpty);

        ResponseDTO responseDTO = itsmIServeServiceImpl.getIserveSubServiceDropDown("service123");

        assertTrue(responseDTO.isSuccess());
        assertTrue(((java.util.List<?>) responseDTO.getData()).isEmpty());
    }

    @Test
    void testGetIserveSubServiceDropDown_elasticException() throws Exception {
        when(restHighLevelClient.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT)))
                .thenThrow(new IOException("Connection failed"));

        assertThrows(ElasticCustomException.class, () ->
                itsmIServeServiceImpl.getIserveSubServiceDropDown("service123"));
    }
    

}
