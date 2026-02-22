package com.in2it.cats.adapter.serviceImpl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import javax.jms.Connection;
import javax.jms.JMSException;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import com.in2it.cats.adapter.dto.FtpConnectionConfig;
import lombok.RequiredArgsConstructor;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.config.SslConfigs;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.snmp4j.CommunityTarget;
import org.snmp4j.PDU;
import org.snmp4j.ScopedPDU;
import org.snmp4j.Snmp;
import org.snmp4j.Target;
import org.snmp4j.TransportMapping;
import org.snmp4j.UserTarget;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.mp.MPv1;
import org.snmp4j.mp.MPv2c;
import org.snmp4j.mp.MPv3;
import org.snmp4j.mp.SnmpConstants;
import org.snmp4j.security.AuthHMAC128SHA224;
import org.snmp4j.security.AuthHMAC192SHA256;
import org.snmp4j.security.AuthHMAC384SHA512;
import org.snmp4j.security.AuthMD5;
import org.snmp4j.security.AuthSHA;
import org.snmp4j.security.PrivAES128;
import org.snmp4j.security.PrivDES;
import org.snmp4j.security.SecurityLevel;
import org.snmp4j.security.SecurityProtocols;
import org.snmp4j.security.USM;
import org.snmp4j.security.UsmUser;
import org.snmp4j.smi.Address;
import org.snmp4j.smi.OID;
import org.snmp4j.smi.OctetString;
import org.snmp4j.smi.UdpAddress;
import org.snmp4j.smi.VariableBinding;
import org.snmp4j.transport.DefaultUdpTransportMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.AwsCloudWatchConfig;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.dto.SnmpConfigDTO;
import com.in2it.cats.adapter.entity.TenantAdapterEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.repo.AdapterRepository;
import com.in2it.cats.adapter.service.SnmpConnectionService;
import com.in2it.cats.adapter.v2.dto.ApiConnectionConfig;
import com.in2it.cats.adapter.v2.dto.AuthCredentials;

import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogGroupsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.DescribeLogGroupsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.LogGroup;

@Service
@RequiredArgsConstructor
public class SnmpConnectionServiceImpl implements SnmpConnectionService {

	private static final Logger logger = LoggerFactory.getLogger(SnmpConnectionServiceImpl.class);

	@Value("${source.file.url}")
	private String sourceURL;

	private final AdapterRepository adapterRepository;

	private static final Set<String> TARGET_BROKERS = Set.of(
			"gpn-Kafka1.cats4u.ai:9093",
			"gpn-Kafka2.cats4u.ai:9093",
			"gpn-Kafka3.cats4u.ai:9093"
	);

	private static final String REPLACEMENT_BROKER = "172.31.252.185:9092";

	@Override
	public ResponseDTO performSnmpOperation(SnmpConfigDTO config, String operation) throws IOException {
		logger.info("Starting SNMP operation: {}, with config: {}", operation, config);

		Address targetAddress = new UdpAddress(config.getNodeOrInstance() + "/" + config.getPort());
		logger.info("Resolved target address: {}", targetAddress);

		TransportMapping<UdpAddress> transport = new DefaultUdpTransportMapping();
		Snmp snmp = new Snmp(transport);

		Target target;
		switch (config.getSnmpVersion().toLowerCase()) {
		case Constants.SNMP_V1:
			logger.info("Setting up SNMP V1 target.");
			snmp.getMessageDispatcher().addMessageProcessingModel(new MPv1());
			target = createV1OrV2Target(config, SnmpConstants.version1);
			logger.info("SNMP V1 Target created: {}", target);
			break;
		case Constants.SNMP_V2:
			logger.info("Setting up SNMP V2 target.");
			snmp.getMessageDispatcher().addMessageProcessingModel(new MPv2c());
			target = createV1OrV2Target(config, SnmpConstants.version2c);
			logger.info("SNMP V2 Target created: {}", target);
			break;
		case Constants.SNMP_V3:
			logger.info("Setting up SNMP V3 target.");
			snmp.getMessageDispatcher().addMessageProcessingModel(new MPv3());
			addUserToSnmp(snmp, config);
			target = createV3Target(config);
			logger.info("SNMP V3 Target created: {}", target);
			break;
		default:
			logger.error("Unsupported SNMP version: {}", config.getSnmpVersion());
            throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_DEFAULT_MSG + config.getSnmpVersion()),
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(), "snmp.error.msg");
		}
		transport.listen();
		logger.debug("Transport is now listening for SNMP responses.");

		PDU pdu;
		switch (operation.toLowerCase()) {
		case Constants.SNMP_GET:
			logger.info("Creating SNMP GET PDU.");
			pdu = new ScopedPDU();
			pdu.add(new VariableBinding(SnmpConstants.sysDescr));
			pdu.setType(PDU.GET);
			break;
		case Constants.SNMP_GETNEXT:
			logger.info("Creating SNMP GETNEXT PDU.");
			pdu = new ScopedPDU();
			pdu.add(new VariableBinding(SnmpConstants.sysDescr));
			pdu.setType(PDU.GETNEXT);
			break;
		case Constants.SNMP_TRAP:
			logger.info("Creating SNMP TRAP PDU.");
			pdu = createTrapPDU(config);
			break;
		default:
			logger.error("Unsupported SNMP operation: {}", operation);
            throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_DEFAULT_MSG + operation),
                    HttpStatus.INTERNAL_SERVER_ERROR.toString(), "snmp.error.msg");
		}

		try {
			logger.info("Sending SNMP PDU: {}", pdu);
			ResponseEvent response = snmp.send(pdu, target);
			if (response.getResponse() == null) {
				throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_RESPONSE_MSG),
						HttpStatus.INTERNAL_SERVER_ERROR.toString(), "snmp.error.msg");
			} else {
				return new ResponseDTO(true, response.getResponse().toString(), null);
			}
		} catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_CONNECTION_FAILED), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");
        } finally {
			snmp.close();
		}
	}

	private CommunityTarget createV1OrV2Target(SnmpConfigDTO config, int version) {
		logger.info("Creating CommunityTarget for SNMP version: {}", version);
		CommunityTarget target = new CommunityTarget();
		target.setCommunity(new OctetString(config.getReadCommunityString()));
		target.setAddress(new UdpAddress(config.getNodeOrInstance() + "/" + config.getPort()));
		target.setRetries(config.getRetries());
		target.setTimeout(config.getTimeout());
		target.setVersion(version);
		logger.info("CommunityTarget created: {}", target);
		return target;
	}

	private void addUserToSnmp(Snmp snmp, SnmpConfigDTO config) {
		logger.info("Adding user to SNMP session for SNMP V3.");

		USM usm = new USM(SecurityProtocols.getInstance(), new OctetString(MPv3.createLocalEngineID()), 0);
		snmp.getMessageDispatcher().addMessageProcessingModel(new MPv3(usm));

		OctetString authPassword = new OctetString(config.getAuthPassphrase());
		OctetString privPassword = new OctetString(config.getPrivacyPassphrase());
		UsmUser user = new UsmUser(new OctetString(config.getSecurityName()), getAuthProtocol(config.getAuthProtocol()),
				authPassword, getPrivacyProtocol(config.getPrivacyProtocol()), privPassword);
		usm.addUser(new OctetString(config.getSecurityName()), user);
		logger.info("User added to SNMP session: {}", config.getSecurityName());
	}

	private UserTarget createV3Target(SnmpConfigDTO config) {
		logger.info("Creating UserTarget for SNMP V3.");
		UserTarget target = new UserTarget();
		target.setSecurityName(new OctetString(config.getSecurityName()));
		target.setAddress(new UdpAddress(config.getNodeOrInstance() + "/" + config.getPort()));
		target.setRetries(config.getRetries());
		target.setTimeout(config.getTimeout());
		target.setSecurityLevel(getSecurityLevel(config.getSecurityLevel()));
		target.setVersion(SnmpConstants.version3);
		logger.info("UserTarget created: {}", target);
		return target;
	}

	private OID getAuthProtocol(String protocol) {
		switch (protocol.toUpperCase()) {
		case Constants.SNMP_AUTH_PROTOCOL_MD5:
			return AuthMD5.ID;
		case Constants.SNMP_AUTH_PROTOCOL_SHA:
			return AuthSHA.ID;
		case Constants.SNMP_AUTH_PROTOCOL_SHA_256:
			return AuthHMAC192SHA256.ID;
		case Constants.SNMP_AUTH_PROTOCOL_SHA_224:
			return AuthHMAC128SHA224.ID;
		case Constants.SNMP_AUTH_PROTOCOL_SHA_512:
			return AuthHMAC384SHA512.ID;
		default:
            throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_INVALID_AUTH_PROTOCOL + protocol), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");

		}
	}

	private OID getPrivacyProtocol(String protocol) {
		switch (protocol.toUpperCase()) {
		case Constants.SNMP_DES:
			return PrivDES.ID;
		case Constants.SNMP_AES:
			return PrivAES128.ID;
		default:
            throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_INVALID_PRIVACY_PROTOCOL + protocol), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");

        }
	}

	private int getSecurityLevel(String level) {
		switch (level.toLowerCase()) {
		case Constants.SNMP_SECURITY_LEVEL_NOAUTH_NO_PRIV:
			return SecurityLevel.NOAUTH_NOPRIV;
		case Constants.SNMP_SECURITY_LEVEL_AUTH_NO_PRIV:
			return SecurityLevel.AUTH_NOPRIV;
		case Constants.SNMP_SECURITY_LEVEL_AUTH_PRIV:
			return SecurityLevel.AUTH_PRIV;
		default:
            throw new CatsCustomException(new IllegalArgumentException(Constants.SNMP_INVALID_SECURITY_LEVEL + level), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");

        }
	}

	private PDU createTrapPDU(SnmpConfigDTO config) {
		PDU pdu = new PDU();
		pdu.setType(PDU.TRAP);
		Map<String, String> bindings = getDynamicCustomTrapBindings(config);
		bindings.forEach((oid, value) -> pdu.add(new VariableBinding(new OID(oid), new OctetString(value))));
		return pdu;
	}

	private Map<String, String> getDynamicCustomTrapBindings(SnmpConfigDTO config) {
		Map<String, String> bindings = new HashMap<>();
		bindings.put("1.3.6.1.2.1.1.5.0", config.getNodeOrInstance());
		bindings.put("1.3.6.1.6.3.1.1.4.1.0", "DefaultNotificationOID");
		return bindings;
	}

	@Override
	public ResponseDTO httpsConnection(MultipartFile multipartFiles, String sourceDeatils)
			throws UnsupportedEncodingException {

		ResponseDTO responseDTO = new ResponseDTO();
		LinkedHashMap<String, Object> protcolDetails = convertStringToLinkedHashMap(sourceDeatils);
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) protcolDetails
				.get(Constants.FORM_FIELDS);
		String fullUrl = "";
		for (Map<String, Object> formField : listFormFields) {
			if (formField.containsKey(Constants.RESOURCE_URL)) {
				fullUrl = (String) formField.get(Constants.RESOURCE_URL);
			}
		}
		try {
			KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
			keyStore.load(null, null);
			loadCertificate(keyStore, multipartFiles);
			SSLContext sslContext = SSLContextBuilder.create().loadTrustMaterial(keyStore, null).build();

			HttpClient httpClient = HttpClients.custom()
					.setSSLSocketFactory(new SSLConnectionSocketFactory(sslContext, NoopHostnameVerifier.INSTANCE))
					.build();
			HttpResponse response = httpClient.execute(new HttpGet(fullUrl));
			if (response.getStatusLine().getStatusCode() == 200) {
				responseDTO.setData("Connection Test Sucessfully");
				responseDTO.setErrorInfo(null);
				responseDTO.setSuccess(true);
				return responseDTO;
			}
		} catch (Throwable e) {
			logger.error("Error configuring Feign SSL: {}", e.getMessage(), e);
			responseDTO.setData("Connection test failed. Please check the certificate file.");
			responseDTO.setErrorInfo(null);
			responseDTO.setSuccess(false);
		}
		return responseDTO;
	}

	private void loadCertificate(KeyStore keyStore, MultipartFile resource) {
		try (InputStream is = resource.getInputStream()) {
			CertificateFactory cf = CertificateFactory.getInstance("X.509");
			Certificate cert = cf.generateCertificate(is);
			keyStore.setCertificateEntry("cert", cert);
			logger.info("Loaded certificate: {}", resource.getName());
		} catch (Exception e) {
			logger.error("Error loading certificate file: {}", resource.getName(), e);
		}
	}

	@Override
	public ResponseDTO udpConnection(String formData) {
		String serverAddress = "";
		int port = 0;
		ResponseDTO responseDTO = new ResponseDTO();

		LinkedHashMap<String, Object> protcolDetails = convertStringToLinkedHashMap(formData);
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) protcolDetails
				.get(Constants.FORM_FIELDS);

		for (Map<String, Object> formField : listFormFields) {
			if (formField.containsKey(Constants.UDP_BIND_ADDRESS)) {
				serverAddress = (String) formField.get(Constants.UDP_BIND_ADDRESS);
				logger.info(serverAddress);

			}
			if (formField.containsKey(Constants.UDP_PORT)) {
				Double ports=(Double)formField.get(Constants.UDP_PORT);
				port=ports.intValue();
				logger.info(String.valueOf(port));
			}
		}
		boolean connected = checkUdpServerAvailability(serverAddress, port);
		if (connected) {
			responseDTO.setData("Connection Test Sucessfully");
			responseDTO.setErrorInfo(null);
			responseDTO.setSuccess(true);
		} else {
			responseDTO.setData("Connection test failed. Please check the Bind address and port.");
			responseDTO.setErrorInfo(null);
			responseDTO.setSuccess(false);
		}

		return responseDTO;
	}

	private boolean checkUdpServerAvailability(String serverAddress, int port) {
		try (DatagramSocket serverSocket = new DatagramSocket(port)) {
			logger.info("UDP Server is running on port : {}", port);
			String responseMessage = "Hello from UDP Server!";// Only for testing purpose
			byte[] sendData = responseMessage.getBytes();
			InetAddress clientAddress = InetAddress.getByName(serverAddress);
			int clientPort = port;
			DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, clientAddress, clientPort);
			serverSocket.send(sendPacket);

			byte[] receiveData = new byte[1024];
			DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
			serverSocket.receive(receivePacket);
			String message = new String(receivePacket.getData(), 0, receivePacket.getLength());

			logger.info("Received message: {}", message);

			return true;
		} catch (Exception e) {
			logger.error("Failed to connect with udp: {}", serverAddress + ":" + port, e);
			return false;
		}
	}

	@Override
	public ResponseDTO tcpConnection(String serverAddress, int port) {
		boolean connected = checkTcpConnection(serverAddress, port);
		return new ResponseDTO(connected, null, null);
	}

	public boolean checkTcpConnection(String serverAddress, int serverPort) {
        try (Socket socket = new Socket(serverAddress, serverPort)) {
            socket.setSoTimeout(2000);
            return true;
        } catch (IOException e) {
            logger.error("Failed to connect with tcp: {}", serverAddress + ":" + serverPort, e);
            return false;
        }
    }

	@Override
	public ResponseDTO testKafkaConnection(MultipartFile keyStore, MultipartFile truststore, String formData)
			throws JsonMappingException, JsonProcessingException {

		LinkedHashMap<String, Object> protcolDetails = convertStringToLinkedHashMap(formData);
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) protcolDetails
				.get(Constants.FORM_FIELDS);
		String adapterId = (String) protcolDetails.get(Constants.ADAPTERID);

		Properties consumerProps = new Properties();

		if (listFormFields.get(0).containsKey("SSL")) { // next sprint work when ssl dropdown is add.
			listFormFields.forEach(e -> {
				if (e.containsKey(Constants.BOOTSTRAP_SERVERS)) {
					logger.info((String)e.get(Constants.BOOTSTRAP_SERVERS));
					String bootstrapServers = (String) e.get(Constants.BOOTSTRAP_SERVERS);

					consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
				}
				if (e.containsKey(Constants.TRUSTSTORE_PASSWORD)) {
					logger.info((String) e.get(Constants.TRUSTSTORE_PASSWORD));
					String trustStorePassword = (String) e.get(Constants.TRUSTSTORE_PASSWORD);
					consumerProps.put(SslConfigs.SSL_TRUSTSTORE_PASSWORD_CONFIG, trustStorePassword);
				}
				if (e.containsKey(Constants.KEYSTORE_PASSWORD)) {
					String keystorePassword = (String) e.get(Constants.KEYSTORE_PASSWORD);
					logger.info((String) e.get(Constants.KEYSTORE_PASSWORD));
					consumerProps.put(SslConfigs.SSL_KEYSTORE_PASSWORD_CONFIG, keystorePassword);
				}
				if (e.containsKey(Constants.KEYPASSWORD)) {
					logger.info((String) e.get(Constants.KEYPASSWORD));
					String keyPassword = (String) e.get(Constants.KEYPASSWORD);
					consumerProps.put(SslConfigs.SSL_KEY_PASSWORD_CONFIG, keyPassword);
				}
			});

			if (truststore != null && keyStore != null) {
				TenantAdapterEntity tennOptional = adapterRepository.findById(adapterId).get();
				String adapterName = tennOptional.getAdapterName();
				String filePathTrustore = saveFileToDisk(truststore, adapterName);
				String filePathKeyStore = saveFileToDisk(keyStore, adapterName);
				consumerProps.put(Constants.SECURITY_PROTOCOL, Constants.SSL);
				consumerProps.put(SslConfigs.SSL_TRUSTSTORE_LOCATION_CONFIG, filePathTrustore);
				consumerProps.put(SslConfigs.SSL_KEYSTORE_LOCATION_CONFIG, filePathKeyStore);
				consumerProps.put(SslConfigs.SSL_ENABLED_PROTOCOLS_CONFIG, Constants.TLSV);
			}
		}

		listFormFields.forEach(e -> {
			if (e.containsKey(Constants.BOOTSTRAP_SERVERS)) {
				logger.info((String) e.get(Constants.BOOTSTRAP_SERVERS));
				String bootstrapServersForTest = (String) e.get(Constants.BOOTSTRAP_SERVERS);

				for (String broker : TARGET_BROKERS) {
					if(bootstrapServersForTest.contains(broker)){
						bootstrapServersForTest = REPLACEMENT_BROKER;
						break;
					}
				}
				consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServersForTest);
			}
		});
		consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, UUID.randomUUID().toString());
		consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, Constants.EARLIEST);

		consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		consumerProps.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG,Constants.SESSION_TIMEOUT_KAFKA);


		boolean checkConnection = validateKafka(consumerProps);
		if (checkConnection) {
			ResponseDTO response = new ResponseDTO();
			response.setData("Connection Test Sucessfully");
			response.setErrorInfo(null);
			response.setSuccess(true);
			return response;
		} else {
			ResponseDTO response = new ResponseDTO();
			response.setData("Connection test failed. Please check the Kafka Bootstrap Server url.");
			response.setErrorInfo(null);
			response.setSuccess(false);
			return response;
		}

	}



	public boolean validateKafka(Properties consumerProps) {
	    ExecutorService executor = Executors.newSingleThreadExecutor();

	    Callable<Boolean> task = () -> {
	        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps)) {
	            consumer.listTopics(Duration.ofSeconds(30));
				logger.info(consumer.listTopics().toString());
	            return true;
	        } catch (Exception e) {
				logger.error("Kafka connection failed: {}", e.getMessage());
	            e.printStackTrace();
	            return false;
	        }
	    };

	    Future<Boolean> future = executor.submit(task);
	    try {
	        return future.get(30, TimeUnit.SECONDS);
	    } catch (TimeoutException e) {
			logger.error("Kafka connection timed out after 30 seconds.");
	        future.cancel(true);
	        return false;
	    } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            logger.error("Kafka connection failed: {}", e.getMessage());
            return false;
	    } finally {
	        executor.shutdownNow();
	    }
	}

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
				throw new RuntimeException("Folder is not found");
			}
			logger.info("Subdirectory created : " + sourceFolder);
		}
		String filePath = connectionPath.resolve(file.getOriginalFilename()).toString();
		File dest = new File(filePath);
		try {
			file.transferTo(dest);
		} catch (IOException e) {
            throw new CatsCustomException(new IllegalArgumentException("Folder is not found"), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");

        }
		return filePath;
	}

	private LinkedHashMap<String, Object> convertStringToLinkedHashMap(String jsonString) {
		Gson gson = new Gson();
		return gson.fromJson(jsonString, new TypeToken<LinkedHashMap<String, Object>>() {
		}.getType());
	}

	@Override
	public ResponseDTO testActiveMQConnection(String formData) {

		LinkedHashMap<String, Object> protcolDetails = convertStringToLinkedHashMap(formData);
		List<Map<String, Object>> listFormFields = (List<Map<String, Object>>) protcolDetails
				.get(Constants.FORM_FIELDS);
		String brokerURL = "";
		String username = "";
		String password = "";
		for (Map<String, Object> formField : listFormFields) {
			if (formField.containsKey(Constants.ACTIVEMQ_URL)) {
				brokerURL = (String) formField.get(Constants.ACTIVEMQ_URL);
			}
			if (formField.containsKey(Constants.ACTIVEMQ_USER)) {
				username = (String) formField.get(Constants.ACTIVEMQ_USER);
			}
			if (formField.containsKey(Constants.ACTIVEMQ_PASSWORD)) {
				password = (String) formField.get(Constants.ACTIVEMQ_PASSWORD);
			}
		}

		ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory(username, password, brokerURL);
		Connection connection;
		try {
			connection = connectionFactory.createConnection();
			connection.start();

			return new ResponseDTO(true, "Connection Sucessfully Tested", null);

		} catch (JMSException e) {
			e.printStackTrace();
			return new ResponseDTO(false,
					"Connection test falied.Please check ActiveMQ broker url and ensure the password is correct", null);
		}
	}

	@Override
	public ResponseDTO testAllConnection(MultipartFile keyStore, MultipartFile trustStore, MultipartFile tlsCertFile,
			MultipartFile certificateFile, String sourceDetails, String protocolName)
            throws Exception {

		ResponseDTO response = new ResponseDTO();
		switch (protocolName) {
		case Constants.ACTIVE_MQ:
			logger.info("Creating SNMP GET PDU.");
			response = testActiveMQConnection(sourceDetails);
			break;
		case Constants.KAFKA:
			response = testKafkaConnection(keyStore, trustStore, sourceDetails);
			break;

		case Constants.UDP:
			response = udpConnection(sourceDetails);
			break;

		case Constants.AWS_CLOUDWATCH:
			logger.info("Testing AWS CloudWatch connection");
			response = testAwsCloudWatchConnection(sourceDetails);
			break;

		case Constants.HTTPS:
			response = httpsConnection(certificateFile, sourceDetails);
			break;

    	case Constants.REST_API:
			response=testConnection(sourceDetails,trustStore,tlsCertFile,certificateFile);
			break;
    	case Constants.FTP:
			logger.info("Testing FTP connection");
			response = testFtpConnection(sourceDetails);
			break;

		default:
			logger.error("Test Connection is Failed : {}");
            throw new CatsCustomException(new IllegalArgumentException("Test Connection is Failed"), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");

        }
		return response;
	}


        @Override
        public ResponseDTO testConnection(String configs, MultipartFile trustStoreFile, MultipartFile keyStoreFile, MultipartFile customCertificate) throws Exception {

            Map<String, Object> configMap = parseStringToMap(configs);
            ApiConnectionConfig config = buildApiConnectionConfig(configMap);
            OkHttpClient client = buildHttpClient(config, trustStoreFile, keyStoreFile, customCertificate);
            HttpUrl url = buildUrlWithParams(config);
            Request.Builder requestBuilder = new Request.Builder().url(url);
            addAuthHeaders(config, requestBuilder);
            if ("GET".equalsIgnoreCase(config.getMethod())) {
                requestBuilder.get();
            } else {
                RequestBody body = buildRequestBody(config);
                switch (config.getMethod().toUpperCase(Locale.ROOT)) {
                    case "POST" -> requestBuilder.post(body);
                    case "PUT" -> requestBuilder.put(body);
                    case "PATCH" -> requestBuilder.patch(body);
                    case "DELETE" -> requestBuilder.delete(body);
                    default -> requestBuilder.get();
                }
            }

            if (config.getHeaders() != null) config.getHeaders().forEach(requestBuilder::addHeader);
            Request request = requestBuilder.build();
            try (Response response = client.newCall(request).execute()) {
                ResponseDTO response1 = new ResponseDTO();
                response1.setData("Connection Test Sucessfully");
                response1.setErrorInfo(null);
                response1.setSuccess(true);
                return response1;
            } catch (Exception e) {
                return new ResponseDTO(false, "Connection Failed", null);
            }
        }

        @SuppressWarnings("unchecked")
        private ApiConnectionConfig buildApiConnectionConfig(Map<String, Object> input) {
            ApiConnectionConfig config = new ApiConnectionConfig();
            processMap(input, config);
            if (config.getMethod() == null) config.setMethod("GET");
            if (config.getContentType() == null) config.setContentType("application/json");
            if (config.getProtocol() == null) config.setProtocol("TLSv1.2");
            return config;
        }

        @SuppressWarnings("unchecked")
        private void processMap(Map<String, Object> map, ApiConnectionConfig config) {
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                switch (key) {
                    case "url" -> config.setUrl((String) value);
                    case "method" -> config.setMethod(value != null ? value.toString() : "GET");
                    case "content_type" -> config.setContentType(value != null ? value.toString() : "application/json");
                    case "timeout" -> config.setTimeout(parseInt(value));
                    case "retry_count" -> config.setRetryCount(parseInt(value));
                    case "ssl_verify" -> config.setSslVerify(parseBoolean(value, true));
                    case "hostname_verification" -> config.setHostnameVerification(parseBoolean(value, true));
                    case "truststore_password" -> config.setTrustStorePassword((String) value);
                    case "keystore_password" -> config.setKeyStorePassword((String) value);
                    case "key_password" -> config.setKeyPassword((String) value);
                    case "ssl_tsl_protocol" -> config.setProtocol(value != null ? value.toString() : "TLSv1.2");
                    case "body" -> config.setBody(value);
                    case "auth_type" -> processAuth(value, map, config);
                    case "header", "headers" -> processHeaders(value, config);
                    case "query_parameters", "parameters" -> processQueryParameters(value, config);
                    default -> {
                        if (value instanceof Map<?, ?> nestedMap) {
                            processMap((Map<String, Object>) nestedMap, config);
                        } else if (value instanceof List<?> list) {
                            for (Object item : list) {
                                if (item instanceof Map<?, ?> nestedItem) {
                                    processMap((Map<String, Object>) nestedItem, config);
                                }
                            }
                        }
                    }
                }
            }
        }

        private void processHeaders(Object value, ApiConnectionConfig config) {
            if (!(value instanceof List<?> headersList)) return;
            Map<String, String> headerMap = config.getHeaders() != null ? config.getHeaders() : new LinkedHashMap<>();
            for (Object hObj : headersList) {
                if (hObj instanceof Map<?, ?> hMap) {
                    String hKey = hMap.keySet().stream()
                            .filter(k -> k.toString().toLowerCase().startsWith("key"))
                            .map(k -> Objects.toString(hMap.get(k), null))
                            .findFirst().orElse(null);
                    String hValue = hMap.keySet().stream()
                            .filter(k -> k.toString().toLowerCase().startsWith("value"))
                            .map(k -> Objects.toString(hMap.get(k), null))
                            .findFirst().orElse(null);
                    if (hKey != null && hValue != null) headerMap.put(hKey, hValue);
                }
            }
            config.setHeaders(headerMap);
        }

    private void processQueryParameters(Object value, ApiConnectionConfig config) {
        if (!(value instanceof List<?> paramList)) return;

        Map<String, String> paramMap = config.getParameters() != null ? config.getParameters() : new LinkedHashMap<>();
        Map<String, Map<String, Object>> rowMap = new LinkedHashMap<>();
        for (Object pObj : paramList) {
            if (pObj instanceof Map<?, ?> pMap) {
                Map<String, Object> row = (Map<String, Object>) pMap;
                String rowId = (String) row.getOrDefault("rowId", UUID.randomUUID().toString());
                rowMap.putIfAbsent(rowId, new LinkedHashMap<>());
                rowMap.get(rowId).putAll(row);
            }
        }
        for (Map<String, Object> row : rowMap.values()) {
            String pKey = row.entrySet().stream().filter(e -> e.getKey().toString().matches("key_\\d+") && e.getValue() != null && !e.getValue().toString().isEmpty()).map(Map.Entry::getValue).findFirst().map(Object::toString).orElse(null);
            String pValue = row.entrySet().stream().filter(e -> e.getKey().toString().matches("value") && e.getValue() != null).map(Map.Entry::getValue).findFirst().map(Object::toString).orElse(null);
            if (pKey != null && pValue != null) {
                paramMap.put(pKey, pValue);
            }
        }
        config.setParameters(paramMap);
    }

    private void processAuth(Object value, Map<String, Object> map, ApiConnectionConfig config) {
            if (value == null) return;
            String authTypeStr = value.toString();
            config.setAuthType(parseAuthType(authTypeStr));

            AuthCredentials creds = new AuthCredentials();
            Object childInputsObj = map.get("childInputs");
            if (childInputsObj instanceof List<?> childInputs) {
                for (Object childObj : childInputs) {
                    if (childObj instanceof Map<?, ?> child) {
                        String dependsOn = (String) child.get("dependsOn");
                        if (dependsOn != null && dependsOn.equalsIgnoreCase(authTypeStr)) {
                            switch (authTypeStr.toUpperCase()) {
                                case "BASIC" -> {
                                    if (child.containsKey("username")) creds.setUsername((String) child.get("username"));
                                    if (child.containsKey("password")) creds.setPassword((String) child.get("password"));
                                }
                                case "BEARER" -> {
                                    if (child.containsKey("token")) creds.setToken((String) child.get("token"));
                                    if (child.containsKey("token_url")) creds.setToken((String) child.get("token_url"));
                                }
                                case "API_KEY" -> {
                                    if (child.containsKey("key1")) creds.setKey((String) child.get("key1"));
                                    if (child.containsKey("header_name")) creds.setHeaderName((String) child.get("header_name"));
                                }
                            }
                        }
                    }
                }
            }
            config.setAuthCredentials(creds);
        }

        private Map<String, Object> parseStringToMap(String json) {
            try {
                return JsonMapper.builder().build().readValue(json, Map.class);
            } catch (Exception e) {
                throw new CatsCustomException(new IllegalArgumentException("Invalid config JSON: " + e.getMessage()), HttpStatus.NOT_FOUND.toString(), "conversion.error.msg");

            }
        }

        private void addAuthHeaders(ApiConnectionConfig config, Request.Builder builder) {
            AuthCredentials creds = config.getAuthCredentials();
            if (config.getAuthType() == null || config.getAuthType() == ApiConnectionConfig.AuthType.NONE || creds == null)
                return;

            switch (config.getAuthType()) {
                case BASIC -> {
                    if (creds.getUsername() != null && creds.getPassword() != null) {
                        String credentials = creds.getUsername() + ":" + creds.getPassword();
                        builder.addHeader("Authorization", "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes()));
                    }
                }
                case BEARER -> {
                    if (creds.getToken() != null) builder.addHeader("Authorization", "Bearer " + creds.getToken());
                }
                case API_KEY -> {
                    if (creds.getKey() != null && creds.getHeaderName() != null)
                        builder.addHeader(creds.getHeaderName(), creds.getKey());
                }
            }
        }

    private OkHttpClient buildHttpClient(ApiConnectionConfig config, MultipartFile trustStoreFile, MultipartFile keyStoreFile, MultipartFile customCertificate) throws Exception {

        OkHttpClient.Builder builder = new OkHttpClient.Builder().connectTimeout(config.getTimeout() != null ? config.getTimeout() : 10000, TimeUnit.MILLISECONDS).readTimeout(config.getTimeout() != null ? config.getTimeout() : 15000, TimeUnit.MILLISECONDS).writeTimeout(config.getTimeout() != null ? config.getTimeout() : 15000, TimeUnit.MILLISECONDS);

        boolean sslRequired = config.isSslVerify() && ( trustStoreFile != null || keyStoreFile != null || customCertificate != null);
        if (sslRequired) {
            KeyStore trustStore = null;
            KeyStore keyStore = null;

            if (trustStoreFile != null) {
                trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
                try (InputStream is = trustStoreFile.getInputStream()) {
                    trustStore.load(is, config.getTrustStorePassword() != null ? config.getTrustStorePassword().toCharArray() : null);
                }
            }

            if (keyStoreFile != null) {
                keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
                try (InputStream is = keyStoreFile.getInputStream()) {
                    keyStore.load(is, config.getKeyStorePassword() != null ? config.getKeyStorePassword().toCharArray() : null);
                }
            }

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
            tmf.init(trustStore);

            KeyManagerFactory kmf = null;
            if (keyStore != null) {
                kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
                kmf.init(keyStore, config.getKeyStorePassword() != null ? config.getKeyStorePassword().toCharArray() : null);
            }

            SSLContext sslContext = SSLContext.getInstance(config.getProtocol() != null ? config.getProtocol() : "TLSv1.3");
            sslContext.init(kmf != null ? kmf.getKeyManagers() : null, tmf.getTrustManagers(), new SecureRandom());
            // builder.sslSocketFactory(sslContext.getSocketFactory(), (X509TrustManager) tmf.getTrustManagers()[0]);

            TrustManager[] trustManagers = tmf.getTrustManagers();
            X509TrustManager trustManager = null;
            for (TrustManager tm : trustManagers) {
                if (tm instanceof X509TrustManager) {
                    trustManager = (X509TrustManager) tm;
                    break;
                }
            }
            if (trustManager == null) throw new IllegalStateException("No X509TrustManager found");

            builder.sslSocketFactory(sslContext.getSocketFactory(), trustManager);

            if (!config.isHostnameVerification()) {
                builder.hostnameVerifier((hostname, session) -> true);
            }
        }

        return builder.build();
    }

        private HttpUrl buildUrlWithParams(ApiConnectionConfig config) {
            HttpUrl.Builder builder = HttpUrl.parse(config.getUrl()).newBuilder();
            if (config.getParameters() != null) config.getParameters().forEach(builder::addQueryParameter);
            return builder.build();
        }

        private RequestBody buildRequestBody(ApiConnectionConfig config) {
            if (config.getBody() == null) return RequestBody.create(new byte[0]);
            MediaType mediaType = MediaType.parse(config.getContentType() != null ? config.getContentType() : "application/json");
            if (config.getBody() instanceof String strBody) {
                return RequestBody.create(strBody, mediaType);
            } else {
                String jsonBody = JsonMapper.builder().build().valueToTree(config.getBody()).toString();
                return RequestBody.create(jsonBody, mediaType);
            }
        }

        private static Integer parseInt(Object value) {
            if (value == null) return null;
            try {
                return Integer.parseInt(value.toString());
            } catch (Exception e) {
                return null;
            }
        }

        private static boolean parseBoolean(Object value, boolean defaultVal) {
            if (value == null) return defaultVal;
            return Boolean.parseBoolean(value.toString());
        }

        private static ApiConnectionConfig.AuthType parseAuthType(String type) {
            if (type == null) return ApiConnectionConfig.AuthType.NONE;
            return switch (type.toUpperCase(Locale.ROOT)) {
                case "BASIC" -> ApiConnectionConfig.AuthType.BASIC;
                case "BEARER" -> ApiConnectionConfig.AuthType.BEARER;
                case "API_KEY" -> ApiConnectionConfig.AuthType.API_KEY;
                default -> ApiConnectionConfig.AuthType.NONE;
            };
        }

	@Override
	public ResponseDTO testAwsCloudWatchConnection(String formData) {
		try {
			AwsCloudWatchConfig config = parseAwsCloudWatchConfig(formData);
			Map<Boolean, List<String>> result = testCloudWatchConnection(config);

			boolean isConnected = result.containsKey(true);

			if (isConnected) {
				logger.info("AWS CloudWatch connection test successful");
				return new ResponseDTO(true, "AWS CloudWatch connection test successful", null);
			} else {
				logger.warn("AWS CloudWatch connection test failed");
				return new ResponseDTO(false, "AWS CloudWatch connection test failed. Please check credentials and configuration.", null);
			}

		} catch (Exception e) {
			logger.error("Error testing AWS CloudWatch connection: {}", e.getMessage(), e);
			return new ResponseDTO(false, "Error testing AWS CloudWatch connection: " + e.getMessage(), null);
		}
	}


	private AwsCloudWatchConfig parseAwsCloudWatchConfig(String formData) {
	    try {
	        ObjectMapper objectMapper = new ObjectMapper();
	        Map<String, Object> requestData = objectMapper.readValue(formData, Map.class);
	        
	        @SuppressWarnings("unchecked")
	        List<Map<String, Object>> formFields = (List<Map<String, Object>>) requestData.get("formFields");
	        
			if (formFields == null || formFields.isEmpty()) {
				throw new CatsCustomException(new IllegalArgumentException("No form fields found"),
						HttpStatus.BAD_REQUEST.toString(), "aws.cloudwatch.config.error");
			}

	        Map<String, String> configMap = formFields.stream()
	            .filter(field -> field.get("key") != null && field.get((String) field.get("key")) != null)
	            .collect(Collectors.toMap(
	                field -> (String) field.get("key"),
	                field -> field.get((String) field.get("key")).toString()
	            ));
	        
	        AwsCloudWatchConfig config = new AwsCloudWatchConfig();
	        config.setAccessKey(configMap.get(Constants.AWS_ACCESS_KEY));
	        config.setSecretKey(configMap.get(Constants.AWS_SECRET_KEY));
	        config.setCloudWatchEndpoint(configMap.get(Constants.AWS_CLOUDWATCH_ENDPOINT));
	        config.setRoleArn(configMap.get(Constants.AWS_ROLE_ARN));
	        config.setRegion(configMap.get(Constants.AWS_REGION));

	        return config;
	        
	    } catch (Exception e) {
	        logger.error("Failed to parse AWS CloudWatch configuration: {}", e.getMessage());
	        throw new CatsCustomException(
	            new IllegalArgumentException("Invalid AWS CloudWatch configuration: " + e.getMessage()),
	            HttpStatus.BAD_REQUEST.toString(), 
	            "aws.cloudwatch.config.error"
	        );
	    }
	}


	@Override
	public Map<Boolean, List<String>> testCloudWatchConnection(AwsCloudWatchConfig config) {

		CloudWatchLogsClient cloudWatchClient = getAwsCloudWatchClient(config);
		
		Map<Boolean, List<String>> response = new HashMap<>();
		
		try {
			DescribeLogGroupsResponse logGroupsResponse = cloudWatchClient.describeLogGroups(DescribeLogGroupsRequest.builder().build());
			List<String> logGroupNames = logGroupsResponse.logGroups().stream().map(LogGroup::logGroupName).collect(Collectors.toList());
			 response.put(true, logGroupNames);
			 return response;
		} catch (Exception e) {
			response.put(false, new ArrayList<>());	
		}finally {
	        cloudWatchClient.close();
		}
		return response;
	}

	
	@Override
	public CloudWatchLogsClient getAwsCloudWatchClient(AwsCloudWatchConfig config) {
		String accessKey = config.getAccessKey();
        String secretKey = config.getSecretKey();
        String regionName = config.getRegion();

        AwsBasicCredentials awsCreds = AwsBasicCredentials.create(accessKey, secretKey);

        return CloudWatchLogsClient.builder()
                .region(Region.of(regionName))
                .credentialsProvider(StaticCredentialsProvider.create(awsCreds))
                .build();
	};

	public ResponseDTO testFtpConnection(String formData) {


		FtpConnectionConfig ftpConfig = parseFtpConfig(formData);
		FTPClient ftpClient = new FTPClient();

		try {
			ftpClient.setConnectTimeout(10_000);
			ftpClient.setDefaultTimeout(10_000);

			ftpClient.connect(ftpConfig.getIp(),ftpConfig.getPort());

			boolean isLoggedIn = ftpClient.login(
					ftpConfig.getUserName(),
					ftpConfig.getPassword()
			);

			if (!isLoggedIn) {
				logger.warn("FTP connection login test failed");
				return new ResponseDTO(false, "FTP connection test failed. Please check credentials and configuration.", null);
			}

			ftpClient.enterLocalPassiveMode();
			boolean isConnected = ftpClient.sendNoOp();
			if (isConnected) {
				logger.info("FTP connection test successful");
				return new ResponseDTO(true, "FTP connection test successful", null);
			} else {
				logger.error("FTP connection failed for host: {}", ftpConfig.getIp());
				return new ResponseDTO(false, "FTP connection test failed. Please check credentials and configuration.", null);
			}

		} catch (Exception e) {
			logger.error("FTP connection failed for host: {}", ftpConfig.getIp(), e);
			throw new CatsCustomException(
					new IllegalArgumentException("Invalid FTP configuration: " + e.getMessage()),
					HttpStatus.BAD_REQUEST.toString(),
					"ftp.config.error"
			);
		} finally {
			try {
				if (ftpClient.isConnected()) {
					ftpClient.logout();
					ftpClient.disconnect();
				}
			} catch (Exception ignored) {}
		}


	}


	public FtpConnectionConfig parseFtpConfig(String formData) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			Map<String, Object> requestData = objectMapper.readValue(formData, Map.class);

			@SuppressWarnings("unchecked")
			List<Map<String, Object>> formFields = (List<Map<String, Object>>) requestData.get("formFields");

			if (formFields == null || formFields.isEmpty()) {
				throw new CatsCustomException(new IllegalArgumentException("No form fields found"),
						HttpStatus.BAD_REQUEST.toString(), "ftp.config.error");
			}

			Map<String, String> configMap = formFields.stream()
					.filter(field -> field.get(Constants.KEY) != null && field.get((String) field.get(Constants.KEY)) != null)
					.collect(Collectors.toMap(
							field -> (String) field.get(Constants.KEY),
							field -> field.get((String) field.get(Constants.KEY)).toString()
					));

			FtpConnectionConfig config = new FtpConnectionConfig();
			config.setIp(configMap.get(Constants.IP));
			config.setPort((int) Double.parseDouble(configMap.get(Constants.PORT)));
			config.setUserName(configMap.get(Constants.USER_NAME));
			config.setPassword(configMap.get(Constants.PASSWORD));

			return config;

		} catch (Exception e) {
			logger.error("Failed to parse FTP configuration: {}", e.getMessage());
			throw new CatsCustomException(
					new IllegalArgumentException("Invalid FTP configuration: " + e.getMessage()),
					HttpStatus.BAD_REQUEST.toString(),
					"ftp.config.error"
			);
		}
	}



}
