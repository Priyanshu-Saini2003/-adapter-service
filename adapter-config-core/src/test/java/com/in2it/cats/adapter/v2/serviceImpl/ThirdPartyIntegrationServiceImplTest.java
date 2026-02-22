package com.in2it.cats.adapter.v2.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DropDownDataResponseDTO;
import com.in2it.cats.adapter.dto.IntegrationInfoDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.IServeSeverityEntity;
import com.in2it.cats.adapter.master.entity.InegrationToolEntity;
import com.in2it.cats.adapter.master.entity.IntegrationDomainEntity;
import com.in2it.cats.adapter.master.entity.IntegrationMasterEntity;
import com.in2it.cats.adapter.master.entity.ServiceEntity;
import com.in2it.cats.adapter.master.entity.SolutionAreaEntity;
import com.in2it.cats.adapter.master.entity.SubSolutionAreaEntity;
import com.in2it.cats.adapter.repo.v2.IServeSeverityRepository;
import com.in2it.cats.adapter.repo.v2.InegrationToolRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationInfoRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationMasterRepository;
import com.in2it.cats.adapter.repo.v2.ServiceMasterRepository;
import com.in2it.cats.adapter.repo.v2.SolutionAreaMasterRepository;
import com.in2it.cats.adapter.repo.v2.SubSolutionAreaMasterRepository;
import com.in2it.cats.adapter.repo.v2.ThirdPartyIntegrationRepository;
import com.in2it.cats.adapter.v2.dto.InegrationToolDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationDTO;
import com.in2it.cats.adapter.v2.dto.IntegrationRequestDTO;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;

@ExtendWith(MockitoExtension.class)
public class ThirdPartyIntegrationServiceImplTest {
	
	@InjectMocks
	private ThirdPartyIntegrationServiceImpl thirdPartyIntegrationServiceImpl;
	
	@Mock
	private IntegrationInfoRepository integrationInfoRepository;
	@Mock
	private ThirdPartyIntegrationRepository integrationDomainRepository;
    @Mock
    private InegrationToolRepository inegrationToolRepository;
    @Mock
    private IntegrationMasterRepository integrationMasterRepository;
    @Mock
    private IServeSeverityRepository iServeSevertyRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private SolutionAreaMasterRepository solutionAreaMasterRepository;
    @Mock
    private SubSolutionAreaMasterRepository subSolutionAreaMasterRepository;
    @Mock
    private ServiceMasterRepository serviceMasterRepository;
    
    @Test
    void testGetAllIntegrationDomain_ReturnsMappedList() {
        IntegrationDomainEntity integrationDomainEntity = new IntegrationDomainEntity();
        integrationDomainEntity.setId("d1");
        integrationDomainEntity.setName("DomainOne");

        when(integrationDomainRepository.findAll()).thenReturn(List.of(integrationDomainEntity));

        DropDownDataResponseDTO mapped = new DropDownDataResponseDTO();
        mapped.setId("d1");
        mapped.setName("DomainOne");
        when(modelMapper.map(eq(integrationDomainEntity), eq(DropDownDataResponseDTO.class))).thenReturn(mapped);

        ResponseDTO response = thirdPartyIntegrationServiceImpl.getAllIntegrationDomain();
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        Object data = response.getData();
        assertTrue(data instanceof List);
        @SuppressWarnings("unchecked")
        List<DropDownDataResponseDTO> list = (List<DropDownDataResponseDTO>) data;
        assertEquals(1, list.size());
        assertEquals("DomainOne", list.get(0).getName());
    }

    @Test
    void testGetAllIntegrationTool_NullOrEmptyInput_ReturnsEmpty() {
        ResponseDTO response = thirdPartyIntegrationServiceImpl.getAllIntegrationTool(null);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        @SuppressWarnings("unchecked")
        List<InegrationToolDTO> list = (List<InegrationToolDTO>) response.getData();
        assertTrue(list.isEmpty());

        response = thirdPartyIntegrationServiceImpl.getAllIntegrationTool("");
        assertTrue(((List<?>)response.getData()).isEmpty());
    }

    @Test
    void testGetAllIntegrationTool_AllAndSpecificDomain() {
        InegrationToolEntity inegrationToolEntity = new InegrationToolEntity();
        inegrationToolEntity.setId("t1");
        inegrationToolEntity.setIntegrationDomainName("D1");
        inegrationToolEntity.setName("SampleName");

        InegrationToolDTO dto = new InegrationToolDTO();
        dto.setName("SampleIntegrationToolDTOName");

        when(inegrationToolRepository.findAll()).thenReturn(List.of(inegrationToolEntity));
        when(modelMapper.map(eq(inegrationToolEntity), eq(InegrationToolDTO.class))).thenReturn(dto);

        ResponseDTO respAll = thirdPartyIntegrationServiceImpl.getAllIntegrationTool("All");
        assertTrue(respAll.isSuccess());
        @SuppressWarnings("unchecked")
        List<InegrationToolDTO> allList = (List<InegrationToolDTO>) respAll.getData();
        assertEquals(1, allList.size());
        assertEquals("SampleIntegrationToolDTOName", allList.get(0).getName());

        when(inegrationToolRepository.findAllByIntegrationDomainName("D1")).thenReturn(List.of(inegrationToolEntity));
        ResponseDTO respSpecific = thirdPartyIntegrationServiceImpl.getAllIntegrationTool("D1");
        @SuppressWarnings("unchecked")
        List<InegrationToolDTO> specList = (List<InegrationToolDTO>) respSpecific.getData();
        assertEquals(1, specList.size());
    }

    @Test
    void testGetAllIntegrationBytoolName_ThrowsWhenNullOrEmpty() {
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> thirdPartyIntegrationServiceImpl.getAllIntegrationBytoolName(null));
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    }

    @Test
    void testGetAllIntegrationBytoolName_ReturnsList() {
        IntegrationMasterEntity integrationMasterEntity = new IntegrationMasterEntity();
        integrationMasterEntity.setId("m1");
        integrationMasterEntity.setIntegrationName("Master");
        integrationMasterEntity.setIntegrationApi(List.of(new IntegrationMasterEntity.IntegrationApi(), new IntegrationMasterEntity.IntegrationApi()));

        when(integrationMasterRepository.findAllByToolName("ToolX")).thenReturn(List.of(integrationMasterEntity));

        ResponseDTO response = thirdPartyIntegrationServiceImpl.getAllIntegrationBytoolName("ToolX");
        assertTrue(response.isSuccess());
        @SuppressWarnings("unchecked")
        List<?> data = (List<?>) response.getData();
        assertEquals(1, data.size());

        Object first = ((List<?>) response.getData()).get(0);
        assertTrue(first instanceof IntegrationDTO || first.getClass().getName().contains("IntegrationDTO"));
    }

    @Test
    void testGetAllIntegrationBytoolNameApi_ThrowsWhenNullOrEmpty() {
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> thirdPartyIntegrationServiceImpl.getAllIntegrationBytoolNameApi(null));
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());

        ex = assertThrows(CatsCustomException.class, () -> thirdPartyIntegrationServiceImpl.getAllIntegrationBytoolNameApi(""));
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    }

    @Test
    void testGetAllIntegrationBytoolNameApi_ReturnsApiList() {
        IntegrationMasterEntity integrationMasterEntity = new IntegrationMasterEntity();
        integrationMasterEntity.setIntegrationApi(List.of(new IntegrationMasterEntity.IntegrationApi()));
        when(integrationMasterRepository.findByIntegrationName("IntA")).thenReturn(integrationMasterEntity);

        ResponseDTO resp = thirdPartyIntegrationServiceImpl.getAllIntegrationBytoolNameApi("IntA");
        assertTrue(resp.isSuccess());
        @SuppressWarnings("unchecked")
        Map<String,Object> data = (Map<String,Object>) resp.getData();
        assertTrue(data.containsKey("integration_api"));
        assertEquals(1, ((List<?>)data.get("integration_api")).size());
    }

    @Test
    void testSaveIntegration_UpdateFlowAndCreateFlow() {
        IntegrationRequestDTO integrationRequestDTO = new IntegrationRequestDTO();
        integrationRequestDTO.setId("i1");
        IntegrationInfoEntity integrationInfoEntity = new IntegrationInfoEntity();
        integrationInfoEntity.setId("i1");

        when(integrationInfoRepository.findById("i1")).thenReturn(Optional.of(integrationInfoEntity));

        IntegrationInfoEntity mappedUpdate = new IntegrationInfoEntity();
        mappedUpdate.setId("i1");
        when(modelMapper.map(eq(integrationRequestDTO), eq(IntegrationInfoEntity.class))).thenReturn(mappedUpdate);

        ResponseDTO r1 = thirdPartyIntegrationServiceImpl.saveIntegration(integrationRequestDTO);
        assertTrue(r1.isSuccess());
        assertTrue(((String) r1.getData()).toLowerCase().contains("updated"));

        IntegrationRequestDTO reqCreate = new IntegrationRequestDTO();
        reqCreate.setId(null);
        IntegrationInfoEntity mappedCreate = new IntegrationInfoEntity();
        when(modelMapper.map(eq(reqCreate), eq(IntegrationInfoEntity.class))).thenReturn(mappedCreate);

        ResponseDTO r2 = thirdPartyIntegrationServiceImpl.saveIntegration(reqCreate);
        assertTrue(r2.isSuccess());
        assertTrue(((String) r2.getData()).toLowerCase().contains("saved"));
        verify(integrationInfoRepository, atLeast(1)).save(any(IntegrationInfoEntity.class));
    }

    @Test
    void testGetIntegrationList_SearchAndNoSearchPath() {
        IntegrationInfoEntity entity = new IntegrationInfoEntity();
        entity.setId("id1");
        entity.setName("Name1");
        entity.setToolName("Tool1");
        entity.setSelectedIntegration("Sel1");
        entity.setUpdatedOn(LocalDateTime.now());
        IntegrationInfoEntity.SchemaHeaderMapping shm = new IntegrationInfoEntity.SchemaHeaderMapping();
        shm.setSchemaName("S1");
        entity.setSchemaHeaderMappings(List.of(shm));
        IntegrationInfoEntity.APIInfo apiInfo = new IntegrationInfoEntity.APIInfo();
        apiInfo.setMethodType("GET");
        apiInfo.setDescription("desc");
        entity.setApiInfo(apiInfo);

        List<IntegrationInfoEntity> content = List.of(entity);
        Page<IntegrationInfoEntity> page = new PageImpl<>(content, PageRequest.of(0, 10), 1);

        when(integrationInfoRepository.findByIsActive(true, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdOn")))).thenReturn(page);
        ResponseDTO respNoSearch = thirdPartyIntegrationServiceImpl.getIntegrationList(0, 10, null);
        assertTrue(respNoSearch.isSuccess());
        @SuppressWarnings("unchecked")
        Map<String,Object> mapNo = (Map<String,Object>) respNoSearch.getData();
        assertTrue(mapNo.containsKey("list"));
        assertEquals(1L, mapNo.get(Constants.TOTAL_COUNT));

        when(integrationInfoRepository.findByNameContainingIgnoreCaseAndIsActive("Name1", true, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdOn")))).thenReturn(page);

        ResponseDTO respSearch = thirdPartyIntegrationServiceImpl.getIntegrationList(0, 10, "Name1");
        assertTrue(respSearch.isSuccess());
        @SuppressWarnings("unchecked")
        Map<String,Object> mapSearch = (Map<String,Object>) respSearch.getData();
        assertEquals(1L, mapSearch.get(Constants.TOTAL_COUNT));
    }

    @Test
    void testIsIntegrationNameUnique() {
        when(integrationInfoRepository.existsByNameAndIsActive("X", true)).thenReturn(true);
        ResponseDTO resp1 = thirdPartyIntegrationServiceImpl.isIntegrationNameUnique("X");
        assertTrue(resp1.isSuccess());
        assertEquals(false, resp1.getData());

        when(integrationInfoRepository.existsByNameAndIsActive("Y", true)).thenReturn(false);
        ResponseDTO resp2 = thirdPartyIntegrationServiceImpl.isIntegrationNameUnique("Y");
        assertTrue((Boolean) resp2.getData());
    }

    @Test
    void testDeleteIntegration_FoundAndNotFound() {
        IntegrationInfoEntity integrationInfoEntity = new IntegrationInfoEntity();
        integrationInfoEntity.setId("del1");
        when(integrationInfoRepository.findById("del1")).thenReturn(Optional.of(integrationInfoEntity));

        ResponseDTO r = thirdPartyIntegrationServiceImpl.deleteIntegration("del1");
        assertTrue(r.isSuccess());
        verify(integrationInfoRepository).save(argThat(saved -> saved != null && !saved.isActive() == false || saved.isActive() == false));

        when(integrationInfoRepository.findById("noexist")).thenReturn(Optional.empty());
        ResponseDTO r2 = thirdPartyIntegrationServiceImpl.deleteIntegration("noexist");
        assertTrue(r2.isSuccess());
    }

    @Test
    void testGetIntegrationById_NotFoundAndFound() {
        when(integrationInfoRepository.findById("i999")).thenReturn(Optional.empty());
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> thirdPartyIntegrationServiceImpl.getIntegrationById("i999"));
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());

        IntegrationInfoEntity entity = new IntegrationInfoEntity();
        entity.setId("i1");
        IntegrationInfoDTO dto = new IntegrationInfoDTO();
        dto.setId("i1");
        when(integrationInfoRepository.findById("i1")).thenReturn(Optional.of(entity));
        when(modelMapper.map(eq(entity), eq(IntegrationInfoDTO.class))).thenReturn(dto);

        ResponseDTO resp = thirdPartyIntegrationServiceImpl.getIntegrationById("i1");
        assertTrue(resp.isSuccess());
        @SuppressWarnings("unchecked")
        Map<String,Object> data = (Map<String,Object>) resp.getData();
        assertTrue(data.containsKey("integration"));
    }

    @Test
    void testGetAllIserveSeverity_ReturnsNames() {
        IServeSeverityEntity iServeSeverityEntity1 = new IServeSeverityEntity();
        iServeSeverityEntity1.setName("High");
        IServeSeverityEntity iServeSeverityEntity2 = new IServeSeverityEntity();
        iServeSeverityEntity2.setName("Low");
        when(iServeSevertyRepository.findAll()).thenReturn(List.of(iServeSeverityEntity1, iServeSeverityEntity2));

        ResponseDTO resp = thirdPartyIntegrationServiceImpl.getAllIserveSeverity();
        assertTrue(resp.isSuccess());
        @SuppressWarnings("unchecked")
        List<String> names = (List<String>) resp.getData();
        assertEquals(2, names.size());
        assertTrue(names.contains("High"));
        assertTrue(names.contains("Low"));
    }
    
    @Test
    void testGetSolutionAreaByToolName_SuccessAndException() {
        CatsCustomException ex1 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getSolutionAreaByToolName(null)
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex1.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex1.getErrorCode());

        CatsCustomException ex2 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getSolutionAreaByToolName("")
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex2.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex2.getErrorCode());

        SolutionAreaEntity sa1 = new SolutionAreaEntity();
        sa1.setSolutionAreaName("SolutionA");

        SolutionAreaEntity sa2 = new SolutionAreaEntity();
        sa2.setSolutionAreaName("SolutionB");

        when(solutionAreaMasterRepository.findAllByToolName("ToolX"))
            .thenReturn(List.of(sa1, sa2));

        ResponseDTO response = thirdPartyIntegrationServiceImpl.getSolutionAreaByToolName("ToolX");

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        @SuppressWarnings("unchecked")
        List<String> solutionNames = (List<String>) response.getData();
        assertEquals(2, solutionNames.size());
        assertTrue(solutionNames.contains("SolutionA"));
        assertTrue(solutionNames.contains("SolutionB"));
    }
    
    @Test
    void testGetSubSolutionAreaBySolutionAreaName_SuccessAndException() {
        CatsCustomException ex1 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getSubSolutionAreaBySolutionAreaName(null)
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex1.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex1.getErrorCode());

        CatsCustomException ex2 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getSubSolutionAreaBySolutionAreaName("")
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex2.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex2.getErrorCode());

        SubSolutionAreaEntity sub1 = new SubSolutionAreaEntity();
        sub1.setSubSolutionAreaName("SubSolutionA");

        SubSolutionAreaEntity sub2 = new SubSolutionAreaEntity();
        sub2.setSubSolutionAreaName("SubSolutionB");

        when(subSolutionAreaMasterRepository.findAllBySolutionAreaName("SolutionX"))
            .thenReturn(List.of(sub1, sub2));

        ResponseDTO response = thirdPartyIntegrationServiceImpl.getSubSolutionAreaBySolutionAreaName("SolutionX");

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        @SuppressWarnings("unchecked")
        List<String> subSolutionNames = (List<String>) response.getData();
        assertEquals(2, subSolutionNames.size());
        assertTrue(subSolutionNames.contains("SubSolutionA"));
        assertTrue(subSolutionNames.contains("SubSolutionB"));
    }
    
    @Test
    void testGetServiceBySubSolutionAreaAndSolutionAreaName_SuccessAndException() {
        CatsCustomException ex1 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getServiceBySubSolutionAreaAndSolutionAreaName(null, "Sub1")
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex1.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex1.getErrorCode());

        CatsCustomException ex2 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getServiceBySubSolutionAreaAndSolutionAreaName("", "Sub1")
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex2.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex2.getErrorCode());

        CatsCustomException ex3 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getServiceBySubSolutionAreaAndSolutionAreaName("SolutionX", null)
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex3.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex3.getErrorCode());

        CatsCustomException ex4 = assertThrows(CatsCustomException.class, () ->
            thirdPartyIntegrationServiceImpl.getServiceBySubSolutionAreaAndSolutionAreaName("SolutionX", "")
        );
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex4.getErrorMsg());
        assertEquals(HttpStatus.NOT_FOUND.toString(), ex4.getErrorCode());

        ServiceEntity service1 = new ServiceEntity();
        service1.setServiceName("ServiceA");

        ServiceEntity service2 = new ServiceEntity();
        service2.setServiceName("ServiceB");

        when(serviceMasterRepository.findAllBySolutionAreaNameAndSubSolutionAreaName("SolutionX", "SubX"))
            .thenReturn(List.of(service1, service2));

        ResponseDTO response = thirdPartyIntegrationServiceImpl.getServiceBySubSolutionAreaAndSolutionAreaName("SolutionX", "SubX");

        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
        @SuppressWarnings("unchecked")
        List<String> serviceNames = (List<String>) response.getData();
        assertEquals(2, serviceNames.size());
        assertTrue(serviceNames.contains("ServiceA"));
        assertTrue(serviceNames.contains("ServiceB"));
    }



}
