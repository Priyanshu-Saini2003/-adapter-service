package com.in2it.cats.adapter.serviceImpl;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.in2it.cats.adapter.repo.v2.IServeAlertServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConfigData;
import com.in2it.cats.adapter.master.entity.CustomApplicationInfoEntity;
import com.in2it.cats.adapter.master.entity.IServeMapperEntity;
import com.in2it.cats.adapter.master.entity.IServeServiceSubServiceMappingEntity;
import com.in2it.cats.adapter.repo.ConfigDataRepository;
import com.in2it.cats.adapter.repo.CustomApplicationInfoRepository;
import com.in2it.cats.adapter.repo.RuleBuilderRepository;
import com.in2it.cats.adapter.repo.v2.AlertDefinitionRepository;
import com.in2it.cats.adapter.repo.v2.IServeMapperRepository;
import com.in2it.cats.adapter.repo.v2.IntegrationInfoRepository;
import com.in2it.cats.adapter.service.ScdfIntegrationService;
import com.in2it.cats.adapter.v2.entity.AlertDefinitionEntity;
import com.in2it.cats.adapter.v2.entity.IntegrationInfoEntity;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class TaskServiceImplTest {

	@Mock
	private CustomApplicationInfoRepository customApplicationInfoRepo;

	@Mock
	private ScdfIntegrationService scdfIntegrationService;

	@Mock
	private ConfigDataRepository configDataRepo;

	@Mock
	private RuleBuilderRepository ruleBuilderRepo;

	@Mock
	private SequenceGeneratorConfig sequenceGeneratorConfig;
	
	@Mock
	private AlertDefinitionRepository alertDefinitionRepository;

    @Mock
    private IServeAlertServiceRepository iServeAlertServiceRepository;
    
	@Mock
	private IntegrationInfoRepository integrationInfoRepository;
    
	@Mock
	private IServeMapperRepository iServeMapperRepository;

	@Mock
	private ObjectMapper objectMapper;
	
	@InjectMocks
	private TaskServiceImpl taskServiceImpl;
	
	private final ObjectMapper realMapper = new ObjectMapper();
	
	@BeforeEach
    void setUp() throws Exception {
        setPrivateField("elasticClusterNodes", "localhost:9200");
        setPrivateField("sentinelMaster", "mymaster");
        setPrivateField("sentinelNodes", "127.0.0.1:26379");
        setPrivateField("sentinelPassword", "redisPass");
        setPrivateField("itsmUrl", "http://itsm");

        when(objectMapper.writeValueAsString(any())).thenAnswer(inv -> realMapper.writeValueAsString(inv.getArgument(0)));
        when(objectMapper.convertValue(any(), eq(Map.class))).thenReturn(Map.of("authorization", "authToken"));
    }

    private void setPrivateField(String name, Object value) throws Exception {
        var field = TaskServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(taskServiceImpl, value);
    }

    @Test
    void createTask_success_and_exception() {
        CustomApplicationInfoEntity app = new CustomApplicationInfoEntity();
        app.setRegisteredApplicationName("regApp");
        when(customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME))
                .thenReturn(app);

        ResponseDTO resp = new ResponseDTO(true, Map.of("ok", true), null);
        when(scdfIntegrationService.createTask(anyString(), anyString(), anyString())).thenReturn(resp);

        ResponseDTO r = taskServiceImpl.createTask("id", "name");
        assertEquals(resp, r);

        when(scdfIntegrationService.createTask(anyString(), anyString(), anyString())).thenThrow(new RuntimeException("boom"));
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> taskServiceImpl.createTask("id", "name"));
        assertEquals("core.srv.issue", ex.getErrorMsg());
    }

    @Test
    void destroy_and_unschedule_call_scdf() {
        doNothing().when(scdfIntegrationService).destroyTask("rule");
        taskServiceImpl.destroyTask("rule");
        verify(scdfIntegrationService).destroyTask("rule");

        doNothing().when(scdfIntegrationService).unschedule("rule");
        taskServiceImpl.unschedule("rule");
        verify(scdfIntegrationService).unschedule("rule");
    }

    @Test
    void launchTask_success_and_exception() {
        CustomApplicationInfoEntity app = new CustomApplicationInfoEntity();
        app.setRegisteredApplicationName("regApp");
        when(customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME)).thenReturn(app);

        ConfigData cd = new ConfigData();
        cd.setProperties(Map.of("deployment", Map.of("depA", "v1")));
        when(configDataRepo.findByType("Rule Builder")).thenReturn(cd);

        IServeMapperEntity m = mock(IServeMapperEntity.class);
        when(iServeMapperRepository.findAll()).thenReturn(List.of(m));
        when(objectMapper.convertValue(m, Map.class)).thenReturn(Map.of("authorization","authToken"));

        TaskServiceImpl spy = Mockito.spy(taskServiceImpl);
        Mockito.doReturn("{\"alert\":\"ok\"}").when(spy).alertObjectConverter(anyString());

        when(scdfIntegrationService.launchTask(anyString(), anyMap(), anyList())).thenReturn(new ResponseDTO(true, null, null));
        ResponseDTO r = spy.launchTask("id", "name");
        assertTrue(r.isSuccess());

        when(scdfIntegrationService.launchTask(anyString(), anyMap(), anyList())).thenThrow(new RuntimeException("boom"));
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> spy.launchTask("id","name"));
        assertEquals("core.srv.issue", ex.getErrorMsg());
    }

    @Test
    void scheduleTask_success_and_alertNotFound() throws Exception {
        AlertDefinitionEntity alert = new AlertDefinitionEntity();
        AlertDefinitionEntity.RuleLogic rl = new AlertDefinitionEntity.RuleLogic();
        rl.setRunConditionTime(1L);
        rl.setRunConditionTimeUnit("Minutes");
        rl.setSearchTime(5L);
        rl.setSearchTimeUnit("Minutes");
        rl.setEventEntityHeaders(List.of("h1"));
        rl.setRuleQuery("q");
        alert.setRuleLogic(rl);

        AlertDefinitionEntity.AlertConfiguration conf = new AlertDefinitionEntity.AlertConfiguration();
        conf.setEventType(List.of("eventType1"));
        conf.setAlertWaitTime(10L);
        conf.setTimeUnit("Seconds");
        conf.setSeverity("High");
        conf.setCategory(List.of("cat1"));
        conf.setAssociatedSubCategory(List.of("sub1"));
        conf.setLowLevelCategory(List.of("low1"));
        conf.setGroupBy("group");
        conf.setMitreAttack(List.of("mitre"));
        alert.setAlertConfiguration(conf);

        alert.setAlertName("sampleAlert");
        alert.setSource("exist");
        alert.setEventClassificationIds(List.of("ec1"));

        alert.setAlertActions(List.of());
        
        AlertDefinitionEntity.AlertClearLogic alertClearLogic = new AlertDefinitionEntity.AlertClearLogic();
        alertClearLogic.setQuery("SampleQuery");
        alert.setAlertClearLogic(alertClearLogic);

        when(alertDefinitionRepository.findById("A1")).thenReturn(Optional.of(alert));

        IServeServiceSubServiceMappingEntity serviceEntity = mock(IServeServiceSubServiceMappingEntity.class);
        when(iServeAlertServiceRepository.findByAlertName(alert.getAlertName())).thenReturn(serviceEntity);

        CustomApplicationInfoEntity app = new CustomApplicationInfoEntity();
        app.setRegisteredApplicationName("regApp");
        when(customApplicationInfoRepo.findByApplicationName(Constants.TASK_RULE_BUILDER_APPLICATION_NAME)).thenReturn(app);

        ConfigData cd = new ConfigData();
        cd.setProperties(Map.of("deployment", Map.of()));
        when(configDataRepo.findByType("Rule Builder")).thenReturn(cd);

        IServeMapperEntity m = mock(IServeMapperEntity.class);
        when(iServeMapperRepository.findAll()).thenReturn(List.of(m));
        when(objectMapper.convertValue(m, Map.class)).thenReturn(Map.of("authorization","authToken"));

        doNothing().when(scdfIntegrationService).schedule(anyString(), anyString(), anyMap(), anyList());

        assertDoesNotThrow(() -> taskServiceImpl.scheduleTask("A1", "ruleName"));

        when(alertDefinitionRepository.findById("NO")).thenReturn(Optional.empty());
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> taskServiceImpl.scheduleTask("NO", "r"));
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
    }

    @Test
    void alertObjectConverter_success_and_alertNotFound() throws Exception {
        String id = "AL1";

        AlertDefinitionEntity alert = new AlertDefinitionEntity();
        alert.setSchemaName("test_index");
        alert.setSource("exist");
        alert.setAlertName("myAlert");
        alert.setEventClassificationIds(List.of("ec1"));

        AlertDefinitionEntity.AlertConfiguration cfg = new AlertDefinitionEntity.AlertConfiguration();
        cfg.setEventType(List.of("etype"));
        cfg.setAlertWaitTime(5L);
        cfg.setTimeUnit("Seconds");
        cfg.setSeverity("High");
        cfg.setCategory(List.of("cat1"));
        cfg.setAssociatedSubCategory(List.of("sub1"));
        cfg.setLowLevelCategory(List.of("low1"));
        cfg.setGroupBy("g");
        cfg.setMitreAttack(List.of("m"));
        alert.setAlertConfiguration(cfg);

        AlertDefinitionEntity.RuleLogic rl = new AlertDefinitionEntity.RuleLogic();
        rl.setRuleQuery("rq");
        rl.setRunConditionTime(1L);
        rl.setRunConditionTimeUnit("Minutes");
        rl.setSearchTime(10L);
        rl.setSearchTimeUnit("Minutes");
        rl.setEventEntityHeaders(List.of("eh"));
        alert.setRuleLogic(rl);

        AlertDefinitionEntity.AlertClearLogic clear = new AlertDefinitionEntity.AlertClearLogic();
        clear.setQuery("clearQ");
        clear.setEventEntityHeaders(List.of("ch"));
        alert.setAlertClearLogic(clear);

        AlertDefinitionEntity.AlertAction action = new AlertDefinitionEntity.AlertAction();
        action.setAlertAction("EMAIL");
        action.setIntegrationDataId("INTG1");
        action.setIntegration("integrationName");
        action.setOrder(1L);
        action.setWaitTime(2L);
        action.setTimeUnit("Seconds");
        alert.setAlertActions(List.of(action));

        when(alertDefinitionRepository.findById(id)).thenReturn(Optional.of(alert));

        IServeServiceSubServiceMappingEntity serviceEntity = mock(IServeServiceSubServiceMappingEntity.class);
        when(iServeAlertServiceRepository.findByAlertName(alert.getAlertName())).thenReturn(serviceEntity);

        IntegrationInfoEntity integration = mock(IntegrationInfoEntity.class);
        var schemaHeaderMapping = mock(IntegrationInfoEntity.SchemaHeaderMapping.class);
        var headerIntegration = mock(IntegrationInfoEntity.HeaderIntegration.class);
        when(headerIntegration.getIntegratedHeader()).thenReturn("X-Int");
        when(headerIntegration.getSelectedHeader()).thenReturn("X-Selected");
        when(schemaHeaderMapping.getHeaderIntegrations()).thenReturn(List.of(headerIntegration));
        when(integration.getSchemaHeaderMappings()).thenReturn(List.of(schemaHeaderMapping));
        when(integrationInfoRepository.findById("INTG1")).thenReturn(Optional.of(integration));

        var iserve = new IServeMapperEntity();
        when(iServeMapperRepository.findAll()).thenReturn(List.of(iserve));
        when(objectMapper.convertValue(iserve, Map.class)).thenReturn(Map.of("authorization", "auth"));

        when(objectMapper.writeValueAsString(any())).thenAnswer(inv -> realMapper.writeValueAsString(inv.getArgument(0)));

        String json = taskServiceImpl.alertObjectConverter(id);
        assertNotNull(json);
        assertTrue(json.contains("\"alert\""));
        assertTrue(json.contains("\"action\""));

        when(alertDefinitionRepository.findById("MISSING")).thenReturn(Optional.empty());
        CatsCustomException ex = assertThrows(CatsCustomException.class, () -> taskServiceImpl.alertObjectConverter("MISSING"));
        assertEquals(Constants.DATA_DOES_NOT_EXIST, ex.getErrorMsg());
    }

    @Test
    void ruleEnginePropertySetup_reflection_and_masterIserve_and_encodData() throws Exception {
        TaskServiceImpl spy = Mockito.spy(taskServiceImpl);
        Mockito.doReturn("{\"alert\":\"ok\"}").when(spy).alertObjectConverter("ALID");

        IServeMapperEntity m = new IServeMapperEntity();
        when(iServeMapperRepository.findAll()).thenReturn(List.of(m));
        when(objectMapper.convertValue(m, Map.class)).thenReturn(Map.of("authorization", "auth-xyz"));

        Method mth = TaskServiceImpl.class.getDeclaredMethod("ruleEnginePropertySetup", String.class);
        mth.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String,Object> map = (Map<String,Object>) mth.invoke(spy, "ALID");

        assertNotNull(map);
        assertEquals("localhost:9200", map.get("elasticsearch.host-adapter"));
        assertEquals("{\"alert\":\"ok\"}", map.get("config.json-adapter"));
        assertEquals("http://itsm", map.get("itsm-dev-url-adapter"));
        assertEquals("auth-xyz", map.get("userNameAndPassword-adapter"));

        Method master = TaskServiceImpl.class.getDeclaredMethod("masterIserve");
        master.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String,Object> masterMap = (Map<String,Object>) master.invoke(taskServiceImpl);
        assertEquals("auth-xyz", masterMap.get("authorization"));

        when(objectMapper.writeValueAsString(any())).thenReturn("{\"k\":\"v\"}");
        Method enc = TaskServiceImpl.class.getDeclaredMethod("encodData", Object.class);
        enc.setAccessible(true);
        String b64 = (String) enc.invoke(taskServiceImpl, Map.of("k","v"));
        assertNotNull(b64);
        assertTrue(b64.length() > 0);
    }

    @Test
    void generateCron_and_cronExpressionGenerator_reflection() throws Exception {
        Method gen = TaskServiceImpl.class.getDeclaredMethod("generateCron", int.class, String.class);
        gen.setAccessible(true);

        assertEquals("*/5 * * * *", gen.invoke(taskServiceImpl, 5, "minutes"));
        assertEquals("0 */2 * * *", gen.invoke(taskServiceImpl, 2, "hours"));
        assertEquals("0 0 */3 * *", gen.invoke(taskServiceImpl, 3, "days"));
        assertEquals("0 0 * * 0", gen.invoke(taskServiceImpl, 1, "weeks"));

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> gen.invoke(taskServiceImpl, 5, "seconds"));
        assertTrue(ex.getCause() instanceof IllegalArgumentException);

        Method cronGen = TaskServiceImpl.class.getDeclaredMethod("cronExpressionGenerator", long.class, Long.class);
        cronGen.setAccessible(true);
        assertEquals("*/5 * * * * *", cronGen.invoke(taskServiceImpl, 5000L, 0L));
        assertEquals("0 */1 * * * *", cronGen.invoke(taskServiceImpl, 60000L, 0L));
        assertEquals("0 0 */2 * * *", cronGen.invoke(taskServiceImpl, 7200000L, 0L));
        assertEquals("0 0 0 */1 * *", cronGen.invoke(taskServiceImpl, 86400000L, 0L));
    }

}
