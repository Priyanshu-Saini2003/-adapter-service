package com.in2it.cats.adapter.serviceImpl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.in2it.cats.adapter.config.SequenceGeneratorConfig;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.constantData.AdapterServiceConstants;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.SourceConnector;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.master.entity.ConnectorEntity;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.repo.ConnectorRepository;
import com.in2it.cats.adapter.repo.SourceConnectorRepo;
import com.in2it.cats.adapter.service.ConnectorService;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;
import com.in2it.cats.adapter.v2.dto.AuthCredentials;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Service
@RequiredArgsConstructor
public class ConnectorServiceImpl implements ConnectorService {
	public static final org.apache.logging.log4j.Logger LOGGER = LogManager.getLogger(ConnectorServiceImpl.class);

    private final SourceConnectorRepo sourceConnectorRepo;

	private final ConnectorRepository connectorRepository;

	private final AdapterRepository adapterRepository;

    private final SequenceGeneratorConfig sequenceGenerator;
	
	private static final Map<String, String> PROTOCOL_ABBREVIATIONS = Map.of("Kafka Streams", "KAF", "Active MQ", "AMQ",
			"TCP", "TCP", "UDP", "UDP", "HTTP(S)", "HTTPS", "SNMP-V1&V2", "SNMP", "SNMP-V3", "SNMPV3", "AWS CloudWatch", "AWS","FTP","FTP");
	
	@Value(AdapterServiceConstants.SOURCE_FILE_URL)
    private String sourceURL;

    private static final Set<String> TARGET_BROKERS = Set.of(
            "gpn-Kafka1.cats4u.ai:9093",
            "gpn-Kafka2.cats4u.ai:9093",
            "gpn-Kafka3.cats4u.ai:9093"
    );

    private static final String REPLACEMENT_BROKER = "172.31.252.185:9092";

    @Override
    public ResponseDTO testConnection(ApiConnectionConfig config, MultipartFile trustStoreFile, MultipartFile keyStoreFile, MultipartFile customCertificate) throws Exception {

        OkHttpClient client = buildHttpClient(config, trustStoreFile, keyStoreFile, customCertificate);
        HttpUrl url = buildUrlWithParams(config);
        Request.Builder requestBuilder = new Request.Builder().url(url);

        addAuthHeaders(config, requestBuilder);

        if ("GET".equalsIgnoreCase(config.getMethod())) {
            requestBuilder.get();
        } else {
            RequestBody requestBody = buildRequestBody(config);
            switch (config.getMethod().toUpperCase(Locale.ROOT)) {
                case "POST" -> requestBuilder.post(requestBody);
                case "PUT" -> requestBuilder.put(requestBody);
                case "PATCH" -> requestBuilder.patch(requestBody);
                case "DELETE" -> requestBuilder.delete(requestBody);
                default -> requestBuilder.get();
            }
        }

        if (config.getHeaders() != null) {
            config.getHeaders().forEach(requestBuilder::addHeader);
        }

        Request request = requestBuilder.build();

        try (Response response = client.newCall(request).execute()) {
            Map<String, Object> result = new HashMap<>();
            result.put("isSuccess", response.isSuccessful());
            result.put("code", response.code());
            result.put("msg", response.message());
            return new ResponseDTO(true, result, null);
        } catch (Exception e) {
            return new ResponseDTO(false, "Connection Failed: " + e.getMessage(), null);
        }
    }

    private void addAuthHeaders(ApiConnectionConfig config, Request.Builder builder) {
        AuthCredentials creds = config.getAuthCredentials();
        if (config.getAuthType() == null || config.getAuthType() == ApiConnectionConfig.AuthType.NONE || creds == null) {
            return;
        }

        switch (config.getAuthType()) {
            case BASIC -> {
                if (creds.getUsername() != null && creds.getPassword() != null) {
                    String credentials = creds.getUsername() + ":" + creds.getPassword();
                    String basicAuth = "Basic " + java.util.Base64.getEncoder().encodeToString(credentials.getBytes());
                    builder.addHeader("Authorization", basicAuth);
                }
            }
            case BEARER -> {
                if (creds.getToken() != null) {
                    builder.addHeader("Authorization", "Bearer " + creds.getToken());
                }
            }
            case API_KEY -> {
                if (creds.getKey() != null && creds.getHeaderName() != null) {
                    builder.addHeader(creds.getHeaderName(), creds.getKey());
                }
            }
        }
    }

    private OkHttpClient buildHttpClient(ApiConnectionConfig config, MultipartFile trustStoreFile, MultipartFile keyStoreFile, MultipartFile customCertificate) throws Exception {

        OkHttpClient.Builder builder = new OkHttpClient.Builder().connectTimeout(config.getTimeout() != null ? config.getTimeout() : 10000, TimeUnit.MILLISECONDS).readTimeout(config.getTimeout() != null ? config.getTimeout() : 15000, TimeUnit.MILLISECONDS).writeTimeout(config.getTimeout() != null ? config.getTimeout() : 15000, TimeUnit.MILLISECONDS);

        boolean sslRequired = !config.isSslVerify() || trustStoreFile != null || keyStoreFile != null || customCertificate != null;

        if (sslRequired) {
            KeyStore trustStore = null;
            KeyStore keyStore = null;

            // TrustStore
            if (trustStoreFile != null) {
                trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
                try (InputStream is = trustStoreFile.getInputStream()) {
                    trustStore.load(is, config.getTrustStorePassword() != null ? config.getTrustStorePassword().toCharArray() : null);
                }
            }

            // KeyStore
            if (keyStoreFile != null) {
                keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
                try (InputStream is = keyStoreFile.getInputStream()) {
                    keyStore.load(is, config.getKeyStorePassword() != null ? config.getKeyStorePassword().toCharArray() : null);
                }
            }

            // Custom certificate
            if (customCertificate != null) {
                if (trustStore == null) {
                    trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
                    trustStore.load(null, null);
                }
                CertificateFactory cf = CertificateFactory.getInstance("X.509");
                try (InputStream is = customCertificate.getInputStream()) {
                    X509Certificate caCert = (X509Certificate) cf.generateCertificate(is);
                    trustStore.setCertificateEntry("custom-ca", caCert);
                }
            }

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            if (trustStore != null) {
                tmf.init(trustStore);
            } else {
                tmf.init((KeyStore) null);
            }

            KeyManagerFactory kmf = null;
            if (keyStore != null) {
                kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
                kmf.init(keyStore, config.getKeyStorePassword() != null ? config.getKeyStorePassword().toCharArray() : null);
            }

            SSLContext sslContext = SSLContext.getInstance(config.getProtocol() != null ? config.getProtocol() : "TLSv1.2");
            sslContext.init(kmf != null ? kmf.getKeyManagers() : null, tmf.getTrustManagers(), new SecureRandom());

            builder.sslSocketFactory(sslContext.getSocketFactory(), (X509TrustManager) tmf.getTrustManagers()[0]);

            if (!config.isHostnameVerification()) {
                builder.hostnameVerifier((hostname, session) -> true);
            }
        }

        return builder.build();
    }

    private HttpUrl buildUrlWithParams(ApiConnectionConfig config) {
        HttpUrl.Builder builder = HttpUrl.parse(config.getUrl()).newBuilder();
        if (config.getParameters() != null) {
            config.getParameters().forEach(builder::addQueryParameter);
        }
        return builder.build();
    }

    private RequestBody buildRequestBody(ApiConnectionConfig config) {
        if (config.getBody() == null) {
            return RequestBody.create(new byte[0]);
        }
        MediaType mediaType = MediaType.parse(config.getContentType() != null ? config.getContentType() : "application/json");
        if (config.getBody() instanceof String strBody) {
            return RequestBody.create(strBody, mediaType);
        } else {
            String jsonBody = JsonMapper.builder().build().valueToTree(config.getBody()).toString();
            return RequestBody.create(jsonBody, mediaType);
        }
    }

	/**
	 * These method is use to get connector detail
	 *
	 * @param protocolIds
	 * @return
	 */

	@Override
	public ResponseDTO getConnector(List<String> protocolIds) {
		List<ConnectorEntity> connectorList = new ArrayList<>();
		if (protocolIds != null && !protocolIds.isEmpty()) {
			connectorList = connectorRepository.findAllByProtocolId(protocolIds);
		}
		connectorList = connectorList.stream()
				.map(connector -> {
					List<Object> sortedFormFields = connector.getFormFields().stream()
							.sorted(Comparator.comparing(o -> {
								if (o instanceof Map) {
									return (Boolean) ((Map) o).get(AdapterServiceConstants.IS_MANADATORY);
								}
								return false;
							}).reversed())
							.toList();
					connector.setFormFields(sortedFormFields);
					return connector;
				})
				.toList();
		return new ResponseDTO(true, connectorList, null);
	}
	
	
	/**
	 * This method is create source deatils.
	 *
	 * @return
	 */
    @Override
    public ResponseDTO saveSourceConnector(MultipartFile keyStore, MultipartFile trustStore, MultipartFile tlsCertFile, MultipartFile certificateFile, String sourceDetails, String protocolName, String connectionId, String id) {
        LinkedHashMap<String, Object> protocolDetails = convertStringToLinkedHashMap(sourceDetails);
        SourceConnector sourceConnector = new SourceConnector();
        String adapterId = (String) protocolDetails.get(Constants.ADAPTERID);
        TenantAdapterEntity tenantAdapter = adapterRepository.findById(adapterId).orElseThrow(() -> new CatsCustomException(new IllegalArgumentException(AdapterServiceConstants.UNABLE_TO_FIND_ADAPTER_DETAILS), HttpStatus.NOT_FOUND.toString(), AdapterServiceConstants.DATA_DOES_NOT_EXIST));
        String adapterName = tenantAdapter.getAdapterName();
        List<Map<String, Object>> formFields = (List<Map<String, Object>>) protocolDetails.get(Constants.FORM_FIELDS);
        String connectionLabel = (String) formFields.get(0).get(Constants.TITLE);
        if (connectionId != null && !connectionId.isEmpty()) {
            sourceConnector = sourceConnectorRepo.findByConnectionID(connectionId);
            if (sourceConnector == null) {
                throw new CatsCustomException(new IllegalArgumentException(Constants.CONNECTION_DOSE_NOT_EXIST), HttpStatus.NOT_FOUND.toString(), "data.does.not.exist");
            }
            handleFileUploads(protocolName, formFields, trustStore, keyStore, tlsCertFile, certificateFile, adapterName);
            if (protocolName.equalsIgnoreCase(Constants.KAFKA)) {
                assignKafkaConsumerGroupId(formFields);
            }
            String connectionNameAb = adapterName.replaceAll("\\s", "") + "_" + connectionLabel;
            sourceConnector.setConnectionName(connectionNameAb);
            sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());
            sourceConnector.setFormFields(formFields);
            sourceConnector.setUpdatedDate(LocalDateTime.now());

            sourceConnectorRepo.save(sourceConnector);

            if (protocolName.equalsIgnoreCase(Constants.REST_API)) {
                Map<String, Object> finalResponse = new HashMap<>();
                finalResponse.put(AdapterServiceConstants.MESSAGE, AdapterServiceConstants.CONNECTION_UPDATED_SUCCESS);
                finalResponse.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.CONNECTION_UPDATED_DESCRIPTION);
                finalResponse.put(AdapterServiceConstants.CONNECTION_ID, sourceConnector.getConnectionID());
                finalResponse.put(AdapterServiceConstants.CONNECTION_NAME, sourceConnector.getConnectionName());
                return new ResponseDTO(true, finalResponse, null);
            }
            LinkedHashMap<String, Object> responseSource = new LinkedHashMap<>();
            responseSource.put(AdapterServiceConstants.CONNECTION_ID, connectionId);
            responseSource.put(AdapterServiceConstants.CONNECTION_NAME, connectionNameAb);
            responseSource.put(AdapterServiceConstants.MESSAGE, AdapterServiceConstants.CONNECTION_UPDATED_SUCCESS);
            return new ResponseDTO(true, responseSource, null);
        }
        String domainId = (String) protocolDetails.get(Constants.DOMAINID);
        String subDomainId = (String) protocolDetails.get(Constants.SUBDOMAINID);
        String protocolId = (String) protocolDetails.get(Constants.PROTOCOLID);

        sourceConnector.setDomainId(domainId);
        sourceConnector.setSubDomainId(subDomainId);
        sourceConnector.setProtocolId(protocolId);
        sourceConnector.setAdapterId(adapterId);

        handleFileUploads(protocolName, formFields, trustStore, keyStore, tlsCertFile, certificateFile, adapterName);

        if (protocolName.equalsIgnoreCase(Constants.KAFKA)) {
            assignKafkaConsumerGroupId(formFields);
        }
   outer : for( Map<String,Object> fields :formFields){
        if(fields.containsKey("key") && fields.get("key").toString().equalsIgnoreCase("bootstrap_servers")){
           String bootstrapserver = fields.get("bootstrap_servers").toString();
            for (String broker : TARGET_BROKERS) {
                if(bootstrapserver.contains(broker)){
                    bootstrapserver = REPLACEMENT_BROKER;
                    fields.put("bootstrap_servers",bootstrapserver);
                    break outer;
                }
            }
        }
    }
        sourceConnector.setFormFields(formFields);
        sourceConnector.setConnectionMasterStatus(ConnectionStatusEnum.NOT_STARTED.getValue());

        String coonectionLabelAbrev = connectionLabel.replaceAll("\\s+", "");
        if (coonectionLabelAbrev.length() > 3) {
            coonectionLabelAbrev = coonectionLabelAbrev.substring(0, 3).toUpperCase();
        }
        String connectionNameAbbrev = adapterName.replaceAll("\\s", "");
        if (connectionNameAbbrev.length() >= 3) {
            connectionNameAbbrev = connectionNameAbbrev.substring(0, 3).toUpperCase();
        }
        String connectionNameAb = connectionNameAbbrev + "_" + connectionLabel;

        if (protocolName.equalsIgnoreCase(Constants.REST_API)) {
            connectionId = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, AdapterServiceConstants.REST_API_SEQUENCE, AdapterServiceConstants.RES_API, true);
        } else {
            String protocolAbbreviation = PROTOCOL_ABBREVIATIONS.get(protocolName);
            if (protocolAbbreviation == null) {
                throw new IllegalArgumentException("Unknown protocol: " + protocolName);
            }
            connectionId = sequenceGenerator.generateId(Constants.ELASTIC_SEQUENCE, protocolAbbreviation, protocolAbbreviation + "_" + coonectionLabelAbrev + "_", true);
        }

        sourceConnector.setConnectionID(connectionId);
        sourceConnector.setConnectionName(connectionNameAb);
        sourceConnectorRepo.save(sourceConnector);

        if (protocolName.equalsIgnoreCase(Constants.REST_API)) {
            Map<String, Object> finalResponse = new HashMap<>();
            finalResponse.put(AdapterServiceConstants.MESSAGE, AdapterServiceConstants.CONNECTION_UPDATED_SUCCESS);
            finalResponse.put(AdapterServiceConstants.DESCRIPTION, AdapterServiceConstants.CONNECTION_UPDATED_DESCRIPTION);
            finalResponse.put(AdapterServiceConstants.CONNECTION_ID, sourceConnector.getConnectionID());
            finalResponse.put(AdapterServiceConstants.CONNECTION_NAME, connectionNameAb);
            return new ResponseDTO(true, finalResponse, null);
        } else {
            LinkedHashMap<String, Object> responseSource = new LinkedHashMap<>();
            responseSource.put(AdapterServiceConstants.CONNECTION_ID, connectionId);
            responseSource.put(AdapterServiceConstants.CONNECTION_NAME, connectionNameAb);
            responseSource.put(AdapterServiceConstants.MESSAGE, AdapterServiceConstants.CONNECTION_CREATED_SUCCESS);
            return new ResponseDTO(true, responseSource, null);
        }
    }

    private LinkedHashMap<String, Object> convertStringToLinkedHashMap(String jsonString) {
        Gson gson = new Gson();
        return gson.fromJson(jsonString, new TypeToken<LinkedHashMap<String, Object>>() {}.getType());
    }
    
    /**
     * Handle file uploads for Kafka or REST API protocols
     */
    private void handleFileUploads(String protocolName, List<Map<String, Object>> formFields, MultipartFile trustStore, MultipartFile keyStore, MultipartFile tlsCertFile, MultipartFile certificateFile, String adapterName) {
        if (protocolName.equalsIgnoreCase(Constants.REST_API)) {
            // For REST API save file content as Base64
            if (trustStore != null && !trustStore.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.TRUSTORE)) {
                        map.put(Constants.TRUSTORE, encodeFileToBase64(trustStore));
                    }
                });
            }
            if (keyStore != null && !keyStore.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.KEYSTORE)) {
                        map.put(Constants.KEYSTORE, encodeFileToBase64(keyStore));
                    }
                });
            }
            if (certificateFile != null && !certificateFile.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.CERTIFCATE_FILE)) {
                        map.put(Constants.CERTIFCATE_FILE, encodeFileToBase64(certificateFile));
                    }
                });
            }

        } else {
            if (trustStore != null && !trustStore.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.TRUSTORE)) {
                        map.put(Constants.TRUSTORE, saveFileToDisk(trustStore, adapterName));
                    }
                });
            }
            if (keyStore != null && !keyStore.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.KEYSTORE)) {
                        map.put(Constants.KEYSTORE, saveFileToDisk(keyStore, adapterName));
                    }
                });
            }
            if (tlsCertFile != null && !tlsCertFile.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.TLS_CERT_FILE)) {
                        map.put(Constants.TLS_CERT_FILE, saveFileToDisk(tlsCertFile, adapterName));
                    }
                });
            }
            if (certificateFile != null && !certificateFile.isEmpty()) {
                formFields.forEach(map -> {
                    if (map.containsKey(Constants.CERTIFCATE_FILE)) {
                        map.put(Constants.CERTIFCATE_FILE, saveFileToDisk(certificateFile, adapterName));
                    }
                });
            }
        }
    }

    private void assignKafkaConsumerGroupId(List<Map<String, Object>> formFields) {
        formFields.forEach(map -> {
            if (map.containsKey(Constants.CONSUMER_GROUP_ID)) {
                map.put(Constants.CONSUMER_GROUP_ID, UUID.randomUUID().toString());
            }
        });
    }

    /**
     * Convert MultipartFile to Base64 string encrypt the file as a whole
     */
    private String encodeFileToBase64(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] fileBytes = inputStream.readAllBytes();
            return Base64.getEncoder().encodeToString(fileBytes);
        } catch (IOException e) {
            throw new RuntimeException(AdapterServiceConstants.ERROR_FAILED_TO_ENCODE_FILE + file.getOriginalFilename(), e);
        }
    }

    /**
     * Save MultipartFile to disk (Kafka)
     */
    public String saveFileToDisk(MultipartFile file, String adapterName) {
        File uploadDir = new File(sourceURL);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        String sourceFolder = adapterName.replaceAll("\\s+", "");
        Path connectionPath = Paths.get(sourceURL, sourceFolder);
        if (!Files.exists(connectionPath)) {
            try {
                Files.createDirectories(connectionPath);
            } catch (IOException e) {
                throw new RuntimeException(AdapterServiceConstants.ERROR_FOLDER_NOT_FOUND);
            }
            LOGGER.info(AdapterServiceConstants.LOG_SUBDIRECTORY_CREATED + sourceFolder);
        }
        String filePath = connectionPath.resolve(file.getOriginalFilename()).toString();
        File dest = new File(filePath);
        try {
            file.transferTo(dest);
        } catch (IllegalStateException e) {
            e.printStackTrace();
        } catch (IOException e) {
            throw new RuntimeException(AdapterServiceConstants.ERROR_FOLDER_NOT_FOUND);
        }
        return filePath;
    }
}
