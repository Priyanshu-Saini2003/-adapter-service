package com.in2it.cats.adapter.serviceImpl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.master.entity.ConnectorEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConnectorRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;
import com.in2it.cats.adapter.v2.dto.AuthCredentials;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ConnectorServiceImplTest {
	@InjectMocks
	private ConnectorServiceImpl connectorServiceImpl;
	@Mock
	private SourceConnectorRepo sourceConnectorRepo;
	@Mock
	private ConnectorRepository connectorRepository;
	@Mock
	private AdapterRepository adapterRepository;
	@Mock
	private SequenceGeneratorConfig sequenceGenerator;
	@Mock
	private Call mockCall;
	@Mock
	private OkHttpClient mockClient;
	@Mock
	private Response mockResponse;

	private byte[] keyStoreBytes;
	private MockMultipartFile trustStore;
	private MockMultipartFile keyStorefile;
	private MockMultipartFile customCertificate;

	@BeforeEach
	void setup() throws Exception {
		KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
		keyStore.load(null, null);
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		keyStore.store(bos, "password".toCharArray());
		keyStoreBytes = bos.toByteArray();
		trustStore = new MockMultipartFile("trustStoreFile", "trust.jks", "application/octet-stream", keyStoreBytes);
		keyStorefile = new MockMultipartFile("keyStoreFile", "key.jks", "application/octet-stream", keyStoreBytes);
		customCertificate = new MockMultipartFile("customCertificate", "certificate.pem", "application/x-pem-file",
				keyStoreBytes);
	}

	@Test
	void testtestConnection() throws Exception {
		ApiConnectionConfig config = new ApiConnectionConfig();
		config.setMethod("GET");
		config.setUrl("https://example.com/api");
		config.setHeaders(Map.of("key", "value"));
		ResponseDTO response = connectorServiceImpl.testConnection(config, trustStore, keyStorefile, null);

	}

	@Test
	void testtestConnection_POST() throws Exception {

		ApiConnectionConfig config = new ApiConnectionConfig();
		config.setMethod("POST");
		config.setUrl("https://example.com/api");

		OkHttpClient mockClient = mock(OkHttpClient.class);
		Call mockCall = mock(Call.class);
		Response mockResponse = mock(Response.class);

		lenient().when(mockClient.newCall(any(Request.class))).thenReturn(mockCall);
		lenient().when(mockCall.execute()).thenReturn(mockResponse);
		lenient().when(mockResponse.isSuccessful()).thenReturn(true);
		lenient().when(mockResponse.code()).thenReturn(200);
		lenient().when(mockResponse.message()).thenReturn("OK");

		ConnectorServiceImpl spyService = spy(connectorServiceImpl);

		ResponseDTO response = spyService.testConnection(config, null, null, null);

		assertTrue(response.isSuccess());

		config.setMethod("PUT");
		response = spyService.testConnection(config, null, null, null);

		config.setMethod("PATCH");
		response = spyService.testConnection(config, null, null, null);

		config.setMethod("DELETE");
		response = spyService.testConnection(config, null, null, null);
		
		config.setMethod("OPTIONS");
		response = spyService.testConnection(config, null, null, null);

	}

	@Test
	void testgetConnector() {
		ConnectorEntity connectorEntity = new ConnectorEntity();
		connectorEntity.setFormFields(anyList());
		when(connectorRepository.findAllByProtocolId(List.of("protocol_Id"))).thenReturn(List.of(connectorEntity));
		ResponseDTO response = connectorServiceImpl.getConnector(List.of("protocol_Id"));
		assertTrue(response.isSuccess());
	}

	@Test
	void testsaveFileToDisk2() throws Exception {

		KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
		keyStore.load(null, null);
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		keyStore.store(bos, "password".toCharArray());
		byte[] keyStoreBytes = bos.toByteArray();

		MockMultipartFile trustStoreFile = new MockMultipartFile("trustStoreFile", "trust.jks",
				"application/octet-stream", keyStoreBytes);

		Field sourceURLField = ConnectorServiceImpl.class.getDeclaredField("sourceURL");
		sourceURLField.setAccessible(true);
		sourceURLField.set(connectorServiceImpl, System.getProperty("java.io.tmpdir"));

		String savedFilePath = connectorServiceImpl.saveFileToDisk(trustStoreFile, "adapter1");

		File savedFile = new File(savedFilePath);
		assertTrue(savedFile.exists(), "File should be saved to disk");
	}

	@Test
	void testsaveSourceConnector() throws Exception {
		MockMultipartFile tlsCertFile = new MockMultipartFile("tlsCertFile", "certificate.pem",
				"application/x-pem-file", keyStoreBytes);
		TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
		tenantAdapterEntity.setId("adapterId");
		tenantAdapterEntity.setAdapterName("adapter");
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setConnectionID("conn_id");
		when(adapterRepository.findById("691dd4bea649683d2a8f0eca")).thenReturn(Optional.of(tenantAdapterEntity));
		lenient().when(sourceConnectorRepo.findByConnectionID("conn_id")).thenReturn(sourceConnector);
		when(sourceConnectorRepo.save(sourceConnector)).thenReturn(sourceConnector);
		lenient().when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true)))
				.thenReturn("new-conn-id");

		String adapterJson = "{\"formFields\":[{\"key\":\"connection_label\",\"label\":\"Connection Label\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Connection Label\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Title or name associated with the resource.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"connection_label\":\"test_new_AWS\",\"rowId\":\"1763562293613_0\"},{\"key\":\"credential_access_key\",\"label\":\"Credential Access Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Access Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"AWS key ID for authentication.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_access_key\":\"AKIA3TD2SVCCWQWA5NAX\",\"rowId\":\"1763562293613_1\"},{\"key\":\"credential_secret_key\",\"label\":\"Credential Secret Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Secret Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Secret key paired with access key.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_secret_key\":\"mWO/nSxOtHqdp264kxoEFaQxB2Ez3mrMFRfm8rP+\",\"rowId\":\"1763562293613_2\"},{\"key\":\"cloudwatch_endpoint\",\"label\":\"CloudWatch Endpoint\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter CloudWatch Endpoint\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"URL to connect to CloudWatch API.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"cloudwatch_endpoint\":\"https://logs.us-east-1.amazonaws.com\",\"rowId\":\"1763562293613_3\"},{\"key\":\"role_arn\",\"label\":\"Role ARN\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Role ARN\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"IAM role with CloudWatch permissions.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"role_arn\":\"arn:aws:iam::796973508741:role/ISenseS3USer\",\"rowId\":\"1763562293613_4\"},{\"key\":\"aws_region\",\"label\":\"AWS Region\",\"type\":\"select\",\"defaultValue\":\"\",\"isShow\":true,\"isManadatory\":true,\"placeholder\":\"Select Region\",\"isModifiable\":true,\"description\":\"Region where CloudWatch runs.\",\"dropdownSettings\":{\"idField\":\"id\",\"textField\":\"name\",\"disabledField\":\"isEnabled\"},\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"}],\"options\":[{\"id\":\"us-east-1\",\"name\":\"US East (N. Virginia)\"},{\"id\":\"us-east-2\",\"name\":\"US East (Ohio)\"},{\"id\":\"us-west-1\",\"name\":\"US West (N. California)\"},{\"id\":\"us-west-2\",\"name\":\"US West (Oregon)\"},{\"id\":\"ca-central-1\",\"name\":\"Canada (Central)\"},{\"id\":\"ca-west-1\",\"name\":\"Canada West (Calgary)\"},{\"id\":\"mx-central-1\",\"name\":\"Mexico (Central) \"},{\"id\":\"sa-east-1\",\"name\":\"South America (São Paulo)\"},{\"id\":\"eu-west-1\",\"name\":\"Europe (Ireland) \"},{\"id\":\"eu-west-2\",\"name\":\"Europe (London) \"},{\"id\":\"eu-west-3\",\"name\":\"Europe (Paris) \"},{\"id\":\"eu-central-1\",\"name\":\"Europe (Frankfurt) \"},{\"id\":\"eu-north-1\",\"name\":\"Europe (Stockholm) \"},{\"id\":\"eu-south-1\",\"name\":\"Europe (Milan) \"},{\"id\":\"eu-south-2\",\"name\":\"Europe (Spain) \"},{\"id\":\"eu-central-2\",\"name\":\"Europe (Zurich) \"},{\"id\":\"il-central-1\",\"name\":\"Israel (Tel Aviv) \"},{\"id\":\"af-south-1\",\"name\":\"Africa (Cape Town) \"},{\"id\":\"me-south-1\",\"name\":\"Middle East (Bahrain)\"},{\"id\":\"me-central-1\",\"name\":\"Middle East (UAE) \"},{\"id\":\"ap-south-1\",\"name\":\"Asia Pacific (Mumbai)\"},{\"id\":\"ap-south-2\",\"name\":\"Asia Pacific (Hyderabad)\"},{\"id\":\"ap-east-1\",\"name\":\"Asia Pacific (Hong Kong)\"},{\"id\":\"ap-east-2\",\"name\":\"Asia Pacific (Taipei)\"},{\"id\":\"ap-northeast-1\",\"name\":\"Asia Pacific (Tokyo)\"},{\"id\":\"ap-northeast-2\",\"name\":\"Asia Pacific (Seoul)\"},{\"id\":\"ap-northeast-3\",\"name\":\"Asia Pacific (Osaka)\"},{\"id\":\"ap-southeast-1\",\"name\":\"Asia Pacific (Singapore)\"},{\"id\":\"ap-southeast-2\",\"name\":\"Asia Pacific (Sydney)\"},{\"id\":\"ap-southeast-3\",\"name\":\"Asia Pacific (Jakarta)\"},{\"id\":\"ap-southeast-5\",\"name\":\"Asia Pacific (Malaysia)\"},{\"id\":\"ap-southeast-7\",\"name\":\"Asia Pacific (Thailand)\"},{\"id\":\"us-gov-west-1\",\"name\":\"AWS GovCloud (US-West)\"},{\"id\":\"us-gov-east-1\",\"name\":\"AWS GovCloud (US-East)\"}],\"rowId\":\"1763562293613_5\",\"aws_region\":\"us-east-1\"}],\"domainId\":\"674021f7836fd91183b42d90\",\"subDomainId\":\"67403624836fd91183cb615f\",\"adapterId\":\"691dd4bea649683d2a8f0eca\",\"protocolId\":\"691c1d82753c398acd4af641\"}";

		String connectionJson = "{\"anotherKey\":\"value\"}";

		ResponseDTO response = connectorServiceImpl.saveSourceConnector(keyStorefile, trustStore, tlsCertFile,
				customCertificate, adapterJson, connectionJson, "conn_id", "adapterId");

	}

	@Test
	void testsaveSourceConnector_protocolName_RestAPI() throws Exception {
		MockMultipartFile tlsCertFile = new MockMultipartFile("tlsCertFile", "certificate.pem",
				"application/x-pem-file", keyStoreBytes);
		TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
		tenantAdapterEntity.setId("adapterId");
		tenantAdapterEntity.setAdapterName("adapter");
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setConnectionID("conn_id");
		when(adapterRepository.findById("691dd4bea649683d2a8f0eca")).thenReturn(Optional.of(tenantAdapterEntity));
		lenient().when(sourceConnectorRepo.findByConnectionID("conn_id")).thenReturn(sourceConnector);
		when(sourceConnectorRepo.save(sourceConnector)).thenReturn(sourceConnector);
		lenient().when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true)))
				.thenReturn("new-conn-id");

		String adapterJson = "{\"formFields\":[{\"key\":\"connection_label\",\"label\":\"Connection Label\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Connection Label\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Title or name associated with the resource.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"connection_label\":\"test_new_AWS\",\"rowId\":\"1763562293613_0\"},{\"key\":\"credential_access_key\",\"label\":\"Credential Access Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Access Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"AWS key ID for authentication.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_access_key\":\"AKIA3TD2SVCCWQWA5NAX\",\"rowId\":\"1763562293613_1\"},{\"key\":\"credential_secret_key\",\"label\":\"Credential Secret Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Secret Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Secret key paired with access key.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_secret_key\":\"mWO/nSxOtHqdp264kxoEFaQxB2Ez3mrMFRfm8rP+\",\"rowId\":\"1763562293613_2\"},{\"key\":\"cloudwatch_endpoint\",\"label\":\"CloudWatch Endpoint\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter CloudWatch Endpoint\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"URL to connect to CloudWatch API.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"cloudwatch_endpoint\":\"https://logs.us-east-1.amazonaws.com\",\"rowId\":\"1763562293613_3\"},{\"key\":\"role_arn\",\"label\":\"Role ARN\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Role ARN\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"IAM role with CloudWatch permissions.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"role_arn\":\"arn:aws:iam::796973508741:role/ISenseS3USer\",\"rowId\":\"1763562293613_4\"},{\"key\":\"aws_region\",\"label\":\"AWS Region\",\"type\":\"select\",\"defaultValue\":\"\",\"isShow\":true,\"isManadatory\":true,\"placeholder\":\"Select Region\",\"isModifiable\":true,\"description\":\"Region where CloudWatch runs.\",\"dropdownSettings\":{\"idField\":\"id\",\"textField\":\"name\",\"disabledField\":\"isEnabled\"},\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"}],\"options\":[{\"id\":\"us-east-1\",\"name\":\"US East (N. Virginia)\"},{\"id\":\"us-east-2\",\"name\":\"US East (Ohio)\"},{\"id\":\"us-west-1\",\"name\":\"US West (N. California)\"},{\"id\":\"us-west-2\",\"name\":\"US West (Oregon)\"},{\"id\":\"ca-central-1\",\"name\":\"Canada (Central)\"},{\"id\":\"ca-west-1\",\"name\":\"Canada West (Calgary)\"},{\"id\":\"mx-central-1\",\"name\":\"Mexico (Central) \"},{\"id\":\"sa-east-1\",\"name\":\"South America (São Paulo)\"},{\"id\":\"eu-west-1\",\"name\":\"Europe (Ireland) \"},{\"id\":\"eu-west-2\",\"name\":\"Europe (London) \"},{\"id\":\"eu-west-3\",\"name\":\"Europe (Paris) \"},{\"id\":\"eu-central-1\",\"name\":\"Europe (Frankfurt) \"},{\"id\":\"eu-north-1\",\"name\":\"Europe (Stockholm) \"},{\"id\":\"eu-south-1\",\"name\":\"Europe (Milan) \"},{\"id\":\"eu-south-2\",\"name\":\"Europe (Spain) \"},{\"id\":\"eu-central-2\",\"name\":\"Europe (Zurich) \"},{\"id\":\"il-central-1\",\"name\":\"Israel (Tel Aviv) \"},{\"id\":\"af-south-1\",\"name\":\"Africa (Cape Town) \"},{\"id\":\"me-south-1\",\"name\":\"Middle East (Bahrain)\"},{\"id\":\"me-central-1\",\"name\":\"Middle East (UAE) \"},{\"id\":\"ap-south-1\",\"name\":\"Asia Pacific (Mumbai)\"},{\"id\":\"ap-south-2\",\"name\":\"Asia Pacific (Hyderabad)\"},{\"id\":\"ap-east-1\",\"name\":\"Asia Pacific (Hong Kong)\"},{\"id\":\"ap-east-2\",\"name\":\"Asia Pacific (Taipei)\"},{\"id\":\"ap-northeast-1\",\"name\":\"Asia Pacific (Tokyo)\"},{\"id\":\"ap-northeast-2\",\"name\":\"Asia Pacific (Seoul)\"},{\"id\":\"ap-northeast-3\",\"name\":\"Asia Pacific (Osaka)\"},{\"id\":\"ap-southeast-1\",\"name\":\"Asia Pacific (Singapore)\"},{\"id\":\"ap-southeast-2\",\"name\":\"Asia Pacific (Sydney)\"},{\"id\":\"ap-southeast-3\",\"name\":\"Asia Pacific (Jakarta)\"},{\"id\":\"ap-southeast-5\",\"name\":\"Asia Pacific (Malaysia)\"},{\"id\":\"ap-southeast-7\",\"name\":\"Asia Pacific (Thailand)\"},{\"id\":\"us-gov-west-1\",\"name\":\"AWS GovCloud (US-West)\"},{\"id\":\"us-gov-east-1\",\"name\":\"AWS GovCloud (US-East)\"}],\"rowId\":\"1763562293613_5\",\"aws_region\":\"us-east-1\"}],\"domainId\":\"674021f7836fd91183b42d90\",\"subDomainId\":\"67403624836fd91183cb615f\",\"adapterId\":\"691dd4bea649683d2a8f0eca\",\"protocolId\":\"691c1d82753c398acd4af641\"}";

		ResponseDTO response = connectorServiceImpl.saveSourceConnector(keyStorefile, trustStore, tlsCertFile,
				customCertificate, adapterJson, Constants.REST_API, "conn_id", "adapterId");

	}

	@Test
	void testsaveSourceConnector_ConnectionId_NULL() throws Exception {
		MockMultipartFile tlsCertFile = new MockMultipartFile("tlsCertFile", "certificate.pem",
				"application/x-pem-file", keyStoreBytes);
		TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
		tenantAdapterEntity.setId("adapterId");
		tenantAdapterEntity.setAdapterName("adapter");
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setConnectionID("conn_id");
		when(adapterRepository.findById("691dd4bea649683d2a8f0eca")).thenReturn(Optional.of(tenantAdapterEntity));
		lenient().when(sourceConnectorRepo.save(sourceConnector)).thenReturn(sourceConnector);
		lenient().when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true)))
				.thenReturn("new-conn-id");

		String adapterJson = "{\"formFields\":[{\"key\":\"connection_label\",\"label\":\"Connection Label\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Connection Label\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Title or name associated with the resource.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"connection_label\":\"test_new_AWS\",\"rowId\":\"1763562293613_0\"},{\"key\":\"credential_access_key\",\"label\":\"Credential Access Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Access Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"AWS key ID for authentication.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_access_key\":\"AKIA3TD2SVCCWQWA5NAX\",\"rowId\":\"1763562293613_1\"},{\"key\":\"credential_secret_key\",\"label\":\"Credential Secret Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Secret Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Secret key paired with access key.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_secret_key\":\"mWO/nSxOtHqdp264kxoEFaQxB2Ez3mrMFRfm8rP+\",\"rowId\":\"1763562293613_2\"},{\"key\":\"cloudwatch_endpoint\",\"label\":\"CloudWatch Endpoint\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter CloudWatch Endpoint\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"URL to connect to CloudWatch API.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"cloudwatch_endpoint\":\"https://logs.us-east-1.amazonaws.com\",\"rowId\":\"1763562293613_3\"},{\"key\":\"role_arn\",\"label\":\"Role ARN\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Role ARN\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"IAM role with CloudWatch permissions.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"role_arn\":\"arn:aws:iam::796973508741:role/ISenseS3USer\",\"rowId\":\"1763562293613_4\"},{\"key\":\"aws_region\",\"label\":\"AWS Region\",\"type\":\"select\",\"defaultValue\":\"\",\"isShow\":true,\"isManadatory\":true,\"placeholder\":\"Select Region\",\"isModifiable\":true,\"description\":\"Region where CloudWatch runs.\",\"dropdownSettings\":{\"idField\":\"id\",\"textField\":\"name\",\"disabledField\":\"isEnabled\"},\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"}],\"options\":[{\"id\":\"us-east-1\",\"name\":\"US East (N. Virginia)\"},{\"id\":\"us-east-2\",\"name\":\"US East (Ohio)\"},{\"id\":\"us-west-1\",\"name\":\"US West (N. California)\"},{\"id\":\"us-west-2\",\"name\":\"US West (Oregon)\"},{\"id\":\"ca-central-1\",\"name\":\"Canada (Central)\"},{\"id\":\"ca-west-1\",\"name\":\"Canada West (Calgary)\"},{\"id\":\"mx-central-1\",\"name\":\"Mexico (Central) \"},{\"id\":\"sa-east-1\",\"name\":\"South America (São Paulo)\"},{\"id\":\"eu-west-1\",\"name\":\"Europe (Ireland) \"},{\"id\":\"eu-west-2\",\"name\":\"Europe (London) \"},{\"id\":\"eu-west-3\",\"name\":\"Europe (Paris) \"},{\"id\":\"eu-central-1\",\"name\":\"Europe (Frankfurt) \"},{\"id\":\"eu-north-1\",\"name\":\"Europe (Stockholm) \"},{\"id\":\"eu-south-1\",\"name\":\"Europe (Milan) \"},{\"id\":\"eu-south-2\",\"name\":\"Europe (Spain) \"},{\"id\":\"eu-central-2\",\"name\":\"Europe (Zurich) \"},{\"id\":\"il-central-1\",\"name\":\"Israel (Tel Aviv) \"},{\"id\":\"af-south-1\",\"name\":\"Africa (Cape Town) \"},{\"id\":\"me-south-1\",\"name\":\"Middle East (Bahrain)\"},{\"id\":\"me-central-1\",\"name\":\"Middle East (UAE) \"},{\"id\":\"ap-south-1\",\"name\":\"Asia Pacific (Mumbai)\"},{\"id\":\"ap-south-2\",\"name\":\"Asia Pacific (Hyderabad)\"},{\"id\":\"ap-east-1\",\"name\":\"Asia Pacific (Hong Kong)\"},{\"id\":\"ap-east-2\",\"name\":\"Asia Pacific (Taipei)\"},{\"id\":\"ap-northeast-1\",\"name\":\"Asia Pacific (Tokyo)\"},{\"id\":\"ap-northeast-2\",\"name\":\"Asia Pacific (Seoul)\"},{\"id\":\"ap-northeast-3\",\"name\":\"Asia Pacific (Osaka)\"},{\"id\":\"ap-southeast-1\",\"name\":\"Asia Pacific (Singapore)\"},{\"id\":\"ap-southeast-2\",\"name\":\"Asia Pacific (Sydney)\"},{\"id\":\"ap-southeast-3\",\"name\":\"Asia Pacific (Jakarta)\"},{\"id\":\"ap-southeast-5\",\"name\":\"Asia Pacific (Malaysia)\"},{\"id\":\"ap-southeast-7\",\"name\":\"Asia Pacific (Thailand)\"},{\"id\":\"us-gov-west-1\",\"name\":\"AWS GovCloud (US-West)\"},{\"id\":\"us-gov-east-1\",\"name\":\"AWS GovCloud (US-East)\"}],\"rowId\":\"1763562293613_5\",\"aws_region\":\"us-east-1\"}],\"domainId\":\"674021f7836fd91183b42d90\",\"subDomainId\":\"67403624836fd91183cb615f\",\"adapterId\":\"691dd4bea649683d2a8f0eca\",\"protocolId\":\"691c1d82753c398acd4af641\"}";

		ResponseDTO response = connectorServiceImpl.saveSourceConnector(keyStorefile, trustStore, tlsCertFile,
				customCertificate, adapterJson, "AWS CloudWatch", null, "adapterId");

	}

	@Test
	void testsaveSourceConnector_protocol_RestAPI() throws Exception {
		MockMultipartFile tlsCertFile = new MockMultipartFile("tlsCertFile", "certificate.pem",
				"application/x-pem-file", keyStoreBytes);
		TenantAdapterEntity tenantAdapterEntity = new TenantAdapterEntity();
		tenantAdapterEntity.setId("adapterId");
		tenantAdapterEntity.setAdapterName("adapter");
		SourceConnector sourceConnector = new SourceConnector();
		sourceConnector.setConnectionID("conn_id");
		when(adapterRepository.findById("691dd4bea649683d2a8f0eca")).thenReturn(Optional.of(tenantAdapterEntity));
		lenient().when(sourceConnectorRepo.save(sourceConnector)).thenReturn(sourceConnector);
		lenient().when(sequenceGenerator.generateId(anyString(), anyString(), anyString(), eq(true)))
				.thenReturn("new-conn-id");

		String adapterJson = "{\"formFields\":[{\"key\":\"connection_label\",\"label\":\"Connection Label\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Connection Label\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Title or name associated with the resource.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"connection_label\":\"test_new_AWS\",\"rowId\":\"1763562293613_0\"},{\"key\":\"credential_access_key\",\"label\":\"Credential Access Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Access Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"AWS key ID for authentication.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_access_key\":\"AKIA3TD2SVCCWQWA5NAX\",\"rowId\":\"1763562293613_1\"},{\"key\":\"credential_secret_key\",\"label\":\"Credential Secret Key\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Credential Secret Key\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"Secret key paired with access key.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"credential_secret_key\":\"mWO/nSxOtHqdp264kxoEFaQxB2Ez3mrMFRfm8rP+\",\"rowId\":\"1763562293613_2\"},{\"key\":\"cloudwatch_endpoint\",\"label\":\"CloudWatch Endpoint\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter CloudWatch Endpoint\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"URL to connect to CloudWatch API.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"cloudwatch_endpoint\":\"https://logs.us-east-1.amazonaws.com\",\"rowId\":\"1763562293613_3\"},{\"key\":\"role_arn\",\"label\":\"Role ARN\",\"type\":\"text\",\"isManadatory\":true,\"placeholder\":\"Enter Role ARN\",\"isShow\":true,\"defaultValue\":\"\",\"description\":\"IAM role with CloudWatch permissions.\",\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"},{\"valType\":\"maxLength\",\"valParam\":255,\"valMsg\":\"Title cannot exceed 255 characters.\"}],\"role_arn\":\"arn:aws:iam::796973508741:role/ISenseS3USer\",\"rowId\":\"1763562293613_4\"},{\"key\":\"aws_region\",\"label\":\"AWS Region\",\"type\":\"select\",\"defaultValue\":\"\",\"isShow\":true,\"isManadatory\":true,\"placeholder\":\"Select Region\",\"isModifiable\":true,\"description\":\"Region where CloudWatch runs.\",\"dropdownSettings\":{\"idField\":\"id\",\"textField\":\"name\",\"disabledField\":\"isEnabled\"},\"validations\":[{\"valType\":\"required\",\"valParam\":\"\",\"valMsg\":\"This field is mandatory.\"}],\"options\":[{\"id\":\"us-east-1\",\"name\":\"US East (N. Virginia)\"},{\"id\":\"us-east-2\",\"name\":\"US East (Ohio)\"},{\"id\":\"us-west-1\",\"name\":\"US West (N. California)\"},{\"id\":\"us-west-2\",\"name\":\"US West (Oregon)\"},{\"id\":\"ca-central-1\",\"name\":\"Canada (Central)\"},{\"id\":\"ca-west-1\",\"name\":\"Canada West (Calgary)\"},{\"id\":\"mx-central-1\",\"name\":\"Mexico (Central) \"},{\"id\":\"sa-east-1\",\"name\":\"South America (São Paulo)\"},{\"id\":\"eu-west-1\",\"name\":\"Europe (Ireland) \"},{\"id\":\"eu-west-2\",\"name\":\"Europe (London) \"},{\"id\":\"eu-west-3\",\"name\":\"Europe (Paris) \"},{\"id\":\"eu-central-1\",\"name\":\"Europe (Frankfurt) \"},{\"id\":\"eu-north-1\",\"name\":\"Europe (Stockholm) \"},{\"id\":\"eu-south-1\",\"name\":\"Europe (Milan) \"},{\"id\":\"eu-south-2\",\"name\":\"Europe (Spain) \"},{\"id\":\"eu-central-2\",\"name\":\"Europe (Zurich) \"},{\"id\":\"il-central-1\",\"name\":\"Israel (Tel Aviv) \"},{\"id\":\"af-south-1\",\"name\":\"Africa (Cape Town) \"},{\"id\":\"me-south-1\",\"name\":\"Middle East (Bahrain)\"},{\"id\":\"me-central-1\",\"name\":\"Middle East (UAE) \"},{\"id\":\"ap-south-1\",\"name\":\"Asia Pacific (Mumbai)\"},{\"id\":\"ap-south-2\",\"name\":\"Asia Pacific (Hyderabad)\"},{\"id\":\"ap-east-1\",\"name\":\"Asia Pacific (Hong Kong)\"},{\"id\":\"ap-east-2\",\"name\":\"Asia Pacific (Taipei)\"},{\"id\":\"ap-northeast-1\",\"name\":\"Asia Pacific (Tokyo)\"},{\"id\":\"ap-northeast-2\",\"name\":\"Asia Pacific (Seoul)\"},{\"id\":\"ap-northeast-3\",\"name\":\"Asia Pacific (Osaka)\"},{\"id\":\"ap-southeast-1\",\"name\":\"Asia Pacific (Singapore)\"},{\"id\":\"ap-southeast-2\",\"name\":\"Asia Pacific (Sydney)\"},{\"id\":\"ap-southeast-3\",\"name\":\"Asia Pacific (Jakarta)\"},{\"id\":\"ap-southeast-5\",\"name\":\"Asia Pacific (Malaysia)\"},{\"id\":\"ap-southeast-7\",\"name\":\"Asia Pacific (Thailand)\"},{\"id\":\"us-gov-west-1\",\"name\":\"AWS GovCloud (US-West)\"},{\"id\":\"us-gov-east-1\",\"name\":\"AWS GovCloud (US-East)\"}],\"rowId\":\"1763562293613_5\",\"aws_region\":\"us-east-1\"}],\"domainId\":\"674021f7836fd91183b42d90\",\"subDomainId\":\"67403624836fd91183cb615f\",\"adapterId\":\"691dd4bea649683d2a8f0eca\",\"protocolId\":\"691c1d82753c398acd4af641\"}";

		ResponseDTO response = connectorServiceImpl.saveSourceConnector(keyStorefile, trustStore, tlsCertFile,
				customCertificate, adapterJson, Constants.REST_API, null, "adapterId");

	}

	@Test
	void testbuildHttpClient() throws Exception {
		ApiConnectionConfig config = new ApiConnectionConfig();
		Method method = ConnectorServiceImpl.class.getDeclaredMethod("buildHttpClient", ApiConnectionConfig.class,
				MultipartFile.class, MultipartFile.class, MultipartFile.class);
		method.setAccessible(true);
		method.invoke(connectorServiceImpl, config, trustStore, keyStorefile, null);
	}

	@Test
	void testAssignKafkaConsumerGroupId() throws Exception {

		Map<String, Object> field1 = new HashMap<>();
		field1.put(Constants.CONSUMER_GROUP_ID, "oldValue");
		Map<String, Object> field2 = new HashMap<>();
		field2.put("otherKey", "someValue");

		List<Map<String, Object>> formFields = new ArrayList<>();
		formFields.add(field1);
		formFields.add(field2);

		Method method = ConnectorServiceImpl.class.getDeclaredMethod("assignKafkaConsumerGroupId", List.class);
		method.setAccessible(true);

		method.invoke(connectorServiceImpl, formFields);

		assertNotNull(field1.get(Constants.CONSUMER_GROUP_ID));
		assertNotEquals("oldValue", field1.get(Constants.CONSUMER_GROUP_ID));
		assertEquals("someValue", field2.get("otherKey"));
	}

	@Test
	void testEncodeFileToBase64() throws Exception {

		Method method = ConnectorServiceImpl.class.getDeclaredMethod("encodeFileToBase64", MultipartFile.class);
		method.setAccessible(true);

		String base64Encoded = (String) method.invoke(connectorServiceImpl, trustStore);

		assertNotNull(base64Encoded);
	}

	@Test
	void testAddAuthHeaders_Basic() throws Exception {

		ApiConnectionConfig config = new ApiConnectionConfig();
		config.setAuthType(ApiConnectionConfig.AuthType.BASIC);

		AuthCredentials creds = new AuthCredentials();
		creds.setUsername("user");
		creds.setPassword("pass");
		config.setAuthCredentials(creds);

		Request.Builder builder = new Request.Builder().url("https://example.com");

		Method method = ConnectorServiceImpl.class.getDeclaredMethod("addAuthHeaders", ApiConnectionConfig.class,
				Request.Builder.class);
		method.setAccessible(true);

		method.invoke(connectorServiceImpl, config, builder);

		Request request = builder.build();
		String authHeader = request.header("Authorization");
		assertNotNull(authHeader);
		assertTrue(authHeader.startsWith("Basic "));
		
		config.setAuthType(ApiConnectionConfig.AuthType.BEARER);
		creds.setToken("myBearerToken123"); 
		config.setAuthCredentials(creds);
		method.invoke(connectorServiceImpl, config, builder);
		
		config.setAuthType(ApiConnectionConfig.AuthType.API_KEY);
		creds.setKey("123456789");           
		creds.setHeaderName("X-API-KEY");    
		config.setAuthCredentials(creds);
		method.invoke(connectorServiceImpl, config, builder);

	}
	
	@Test
	void testBuildUrlWithParams() throws Exception {
		ApiConnectionConfig apiConnectionConfig = new ApiConnectionConfig();
		apiConnectionConfig.setUrl("https://example.com/api");
		Method method = ConnectorServiceImpl.class.getDeclaredMethod("buildUrlWithParams", ApiConnectionConfig.class);
	    method.setAccessible(true);
	    
	    HttpUrl urlWithoutParams = (HttpUrl) method.invoke(connectorServiceImpl, apiConnectionConfig);

	    assertNotNull(urlWithoutParams);
	    assertEquals("https://example.com/api", urlWithoutParams.toString());
	    
	    apiConnectionConfig.setParameters(Map.of(
	            "key1", "value1"
	    ));

	    HttpUrl urlWithParams = (HttpUrl) method.invoke(connectorServiceImpl, apiConnectionConfig);

	    assertNotNull(urlWithParams);
	    assertEquals("https://example.com/api?key1=value1", urlWithParams.toString());
	}
	
	@Test
	void testBuildRequestBody() throws Exception {
		ApiConnectionConfig apiConnectionConfig = new ApiConnectionConfig();
		apiConnectionConfig.setUrl("SampleUrl");
		apiConnectionConfig.setMethod("SampleMethod");
		
		Method method = ConnectorServiceImpl.class.getDeclaredMethod("buildRequestBody", ApiConnectionConfig.class);
		method.setAccessible(true);
		
		RequestBody requestBody = (RequestBody) method.invoke(connectorServiceImpl, apiConnectionConfig);
	    assertNotNull(requestBody);
	    assertEquals(0, requestBody.contentLength());
	    
	    apiConnectionConfig.setBody("test body");
	    apiConnectionConfig.setContentType("text/plain");
		RequestBody stringBody = (RequestBody) method.invoke(connectorServiceImpl, apiConnectionConfig);
		assertNotNull(stringBody);
		assertEquals("text/plain; charset=utf-8", stringBody.contentType().toString());
		
		apiConnectionConfig.setBody(Map.of("key", "value"));
	    apiConnectionConfig.setContentType("application/json");
	    RequestBody jsonBody = (RequestBody) method.invoke(connectorServiceImpl, apiConnectionConfig);
	    assertNotNull(jsonBody);
	    assertEquals("application/json; charset=utf-8", jsonBody.contentType().toString());
	    
	    apiConnectionConfig.setBody("default json");
	    apiConnectionConfig.setContentType(null);
	    RequestBody defaultJsonBody = (RequestBody) method.invoke(connectorServiceImpl, apiConnectionConfig);
	    assertNotNull(defaultJsonBody);
	    assertEquals("application/json; charset=utf-8", defaultJsonBody.contentType().toString());
	}
	    
	@Test
	void testsaveFileToDisk_createsDirectory() throws Exception {
	    Path tempDir = Files.createTempDirectory("testUpload");
	    ReflectionTestUtils.setField(connectorServiceImpl, "sourceURL", tempDir.toString());
	    String adapterName = "Adapter1";
	    Path expectedPath = tempDir.resolve(adapterName.replaceAll("\\s+", ""));
        Files.deleteIfExists(expectedPath);
	    connectorServiceImpl.saveFileToDisk(keyStorefile, adapterName);
	    assertTrue(Files.exists(expectedPath));
	}
	
	@Test
	void testCreateDirectoriesCatchWithMocking() throws Exception {
	    Path tempDir = Files.createTempDirectory("testUpload");
	    ReflectionTestUtils.setField(connectorServiceImpl, "sourceURL", tempDir.toString());
	    MultipartFile mockFile = new MockMultipartFile("file","sample.txt","text/plain","Hello".getBytes());

	    String adapterName = "adapterName";
	    Path expectedPath = tempDir.resolve(adapterName);
	    try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
	        mocked.when(() -> Files.exists(expectedPath)).thenReturn(false);
	        mocked.when(() -> Files.createDirectories(expectedPath)).thenThrow(new IOException("forced failure"));
	        assertThrows(RuntimeException.class, () -> connectorServiceImpl.saveFileToDisk(mockFile, adapterName)
	        );
	    }
	}

}
