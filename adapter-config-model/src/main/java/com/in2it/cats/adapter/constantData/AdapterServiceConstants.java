package com.in2it.cats.adapter.constantData;

public final class AdapterServiceConstants {
	private AdapterServiceConstants() {
	}

    public static final String SOURCE_FILE_URL = "${source.file.url}";
    public static final String SCDF_SERVER_IP_PORT = "${scdf.server.ip.port}";
    public static final String SCDF_KAFKA_IP = "${scdf.kafka.ip}";
    public static final String ES_CLUSTER_NODES = "${spring.data.elasticsearch.cluster-nodes}";
    public static final String ES_CLUSTER_NAME = "${spring.data.elasticsearch.cluster-name}";
    public static final String ES_USERNAME = "${spring.elasticsearch.username}";
    public static final String ES_PASSWORD = "${spring.elasticsearch.password}";
    public static final String SCDF_INTERNAL_KAFKA_TOPIC = "${scdf.internal.kafka.topic}";
    public static final String KAFKA_MAX_REQUEST_SIZE = "${kafka.max.request.size}";
    
    public static final String TENANT_DOES_NOT_EXIST = "tenant.does.not.exist";
    public static final String TENANT_NAME_IS_NULL = "Onboarded Tenant Doesn't Exist";
    public static final String ADAPTER_NAME_IS_NULL = "Adapter-Name Doesn't Exist";
    
    public static final String TENANT_ID = "tenantId";
    public static final String DEFAULT_ERROR_MSG = "default.error.msg";
    public static final String TEST = "test";
    public static final String PRODUCT_ID_KEY = "product_id";
    public static final String PRODUCT_ID = "productId";
    public static final String PRODUCT_NAME_KEY = "product_name";
    public static final String TENANT_ALREADY_EXIST = "tenant.already.exist";
    public static final String TENANT_ID_IS_NULL = "TenantId Doesn't Exist ";
    public static final String DATA_KEY = "data";
    public static final String TENANT_ALREADY_ONBOARDED="Tenant Already onboarded";
    
    public static final String IS_MANADATORY= "isManadatory";   
    public static final String ALL= "All";
    
    public static final String DATA_DOES_NOT_EXIST = "data.does.not.exist";
    
    public static final String ACTIVE = "Active";
    public static final String IN_ACTIVE = "InActive";
    
    public static final String ADAPTER_DOES_NOT_EXIST = "Adapter doesn't exist";
    public static final String MESSAGE = "message";
    public static final String DESCRIPTION = "description";
    public static final String ADAPTER_DELETE_SUCCESS_MESSAGE = "Adapter Deleted Successfully";
    public static final String ADAPTER_DELETE_SUCCESS_DESCRIPTION ="The Adapter has been permanently removed. Any workflows or processes linked to it may no longer function as expected";
    
    public static final String UNABLE_TO_FIND_ADAPTER_DETAILS = "Unable to find adapter details";
    public static final String CONNECTION_ID="connectionId";
    public static final String CONNECTION_NAME="connectionName";
    public static final String CONNECTION_UPDATED_SUCCESS = "Connection Updated Successfully!";
    public static final String CONNECTION_CREATED_SUCCESS = "Connection Created Successfully";
    public static final String CONNECTION_UPDATED_DESCRIPTION = "Your connection is updated. You can start ingesting data now.";
    
    public static final String RES_API = "RES_API_";
    public static final String REST_API_SEQUENCE = "RestAPISequence";
    
    public static final String ERROR_FOLDER_NOT_FOUND = "Folder is not found";
    public static final String LOG_SUBDIRECTORY_CREATED = "Subdirectory created : ";
    public static final String ERROR_FAILED_TO_ENCODE_FILE = "Failed to encode file: ";
    
    public static final String MASTER_CONNECTION_STATUS = "MASTER_CONNECTION_STATUS";
    public static final String CONNECTION_MASTER_STATUS = "connectionMasterStatus";
    public static final String IS_DELETED = "isDeleted";
    public static final String CONNECTION_MASTER_STATUS_DETAILS = "connectionMasterStatusDetails";
    public static final String NAME = "name";
    public static final String COUNT = "count";
    public static final String TENANT_SOURCE = "tenant_source";
    public static final String CONNECTION_MASTER_STATUS_DETAILS_NAME = CONNECTION_MASTER_STATUS_DETAILS + "." + NAME;
    
    public static final String ID_DOES_NOT_EXIST="id does not exits";
    public static final String TITLE = "title";
    public static final String CONNECTION_DELETE_TITLE = "Connection Deleted";
    public static final String CONNECTION_DELETE_DESCRIPTION = "The source has been successfully deleted and all associated data removed.";
    
    public static final String CONNECTOR_NOT_EXIST_MESSAGE = "Connector does not exist";
    public static final String CONNECTOR_NOT_EXIST_CODE = "connector.not.exist";
    public static final String PROTOCOL_NOT_EXIST_MESSAGE = "Protocol does not exist";
    public static final String PROTOCOL_NOT_EXIST_CODE = "protocol.not.exist";
    public static final String STREAM_NOT_CREATED_MESSAGE = "Stream is not created";
    public static final String STREAM_NOT_CREATED_CODE = "stream.not.created";
    public static final String DEPLOYMENT_IN_PROGRESS_MESSAGE = "Deployment in Progress ...";

   // === Stream Binding Keys ===
	public static final String BINDING_INTERNAL_PRODUCER_OUT = "spring.cloud.stream.bindings.internalProducer-out-0.destination";
	public static final String BINDING_ADD_MESSAGE_TO_SOURCE_OUT = "spring.cloud.stream.bindings.addMessageToSource-out-0.destination";
	public static final String BINDING_TRANSFORM_IN = "spring.cloud.stream.bindings.transformMessage-in-0.destination";
	public static final String BINDING_TRANSFORM_OUT = "spring.cloud.stream.bindings.transformMessage-out-0.destination";
	public static final String BINDING_MESSAGE_SAVED_IN = "spring.cloud.stream.bindings.messageSaved-in-0.destination";

	// === K8s Actuator Properties ===
	public static final String MANAGEMENT_SERVER_PORT = "management.server.port";
	public static final String MANAGEMENT_BASE_PATH = "management.endpoints.web.base-path";
	public static final String MANAGEMENT_PORT_VALUE = "8080";
	public static final String ACTUATOR_PATH = "/actuator";
	
	public static final String APPLICATION = "application";
	public static final String DEPLOYMENT = "deployment";
	public static final String CHUNK_TYPE_SYSLOG = "SYSLOG";
	public static final String CHUNK_TYPE_JSON = "JSON";
	public static final String CHUNK_TYPE_XML = "XML";
	public static final String KAFKA_TOPIC_CATEGORY = "kafka.topic.category";
	
	public static final String EXTERNAL_KAFKA_BOOTSTRAP_SERVERS = "external.kafka.bootstrap.servers";
	public static final String EXTERNAL_KAFKA_GROUP_ID = "external.kafka.group.id";
	public static final String EXTERNAL_KAFKA_TOPIC_ID = "external.kafka.topic.id";
	public static final String KAFKA_BINDER_BROKERS = "spring.cloud.stream.kafka.binder.brokers";
	public static final String CONNECTION_DETAILS = "connection.details";
	public static final String CONNECTION_FAILURE_TOPIC = "connection.failure.topic";
	public static final String FAILED_TO_SERIALIZE_CONNECTION_INFO = "Failed to serialize connectionInfo";
	
	public static final String SPRING_ACTIVEMQ_BROKER_URL = "spring.activemq.broker-url";
	public static final String SPRING_ACTIVEMQ_USER = "spring.activemq.user";
	public static final String SPRING_ACTIVEMQ_PASSWORD = "spring.activemq.password";
	public static final String ACTIVE_MQ_TOPIC = "active-mq.topic";
	public static final String CONNECTION_DOSE_NOT_EXIST = "Connection dose not exist with given id";
	
	public static final String BATCH_START = "batch_start";
    public static final String BATCH_END_DATE = "batch_end_date";
    public static final String SCHEDULE = "schedule";
    public static final String REPEAT = "Repeat";
    public static final String SCHEDULE_EVERY = "schedule_every";
    public static final String SCHEDULE_OPTION = "schedule_option";
    public static final String URL = "url";
    public static final String METHOD = "method";
    public static final String HEADER = "header";
    public static final String QUERY_PARAMETERS = "query_parameters";
    public static final String BODY = "body";
    public static final String CONTENT_TYPE = "content_type";
    public static final String TIMEOUT = "timeout";
    public static final String TIMEOUT_OPTION = "timeoutOption";
    public static final String RETRY_COUNT = "retry_count";
    public static final String AUTH_TYPE = "auth_type";
    public static final String SSL_VERIFY = "ssl_verify";
    public static final String TRUSTSTORE_PASSWORD = "truststore_password";
    public static final String KEYSTORE_PASSWORD = "keystore_password";
    public static final String KEY_PASSWORD = "key_password";
    public static final String HOSTNAME_VERIFICATION = "hostname_verification";
    public static final String CERTIFICATE_FILE = "certificate_file";
    public static final String TRUSTSTORE_FILE = "trust_store_path";
    public static final String KEYSTORE_FILE = "key_store_path";
    public static final String SSL_TSL_PROTOCOL = "ssl_tsl_protocol";

    // Auth types
    public static final String NO_AUTH = "NO_AUTH";
    public static final String BASIC = "BASIC";
    public static final String BEARER = "BEARER";
    public static final String API_KEY = "API_KEY";

    // Auth API_KEY fields
    public static final String USERNAME = "username";
    public static final String PASSWORD = "password";
    public static final String TOKEN_URL = "token_url";
    public static final String KEY1 = "key1";
    public static final String HEADER_NAME = "header_Name";
    
    public static final String KEY = "key";
    public static final String VALUE = "value";
    public static final String TYPE = "type";
    public static final String IS_SHOW = "isShow";
    public static final String KEY_NUM = "key_num";

    public static final String ELASTIC_INDEX_NAME = "elastic.destination.indexname";
    public static final String ELASTIC_LOG_ID = "elastic.destination.logid";
    public static final String SPRING_BINDING_DESTINATION = "spring.cloud.stream.bindings.messageSaved-in-0.destination";
    public static final String SPRING_BINDING_GROUP = "spring.cloud.stream.bindings.messageSaved-in-0.group";
    public static final String STREAM_ID = "stream.id";
    
    public static final String ELASTIC_IS_MULTI_WAREHOUSE = "elastic.destination.ismulti.warehouse";
    public static final String SPRING_ELASTICSEARCH_CLUSTER_NODES = "spring.data.elasticsearch.cluster-nodes";
    public static final String SPRING_ELASTICSEARCH_CLUSTER_NAME = "spring.data.elasticsearch.cluster-name";
    public static final String SPRING_ELASTICSEARCH_USERNAME = "spring.elasticsearch.username";
    public static final String SPRING_ELASTICSEARCH_PASSWORD = "spring.elasticsearch.password";
    public static final String SPRING_CLOUD_STREAM_KAFKA_BROKERS = "spring.cloud.stream.kafka.binder.brokers";

    public static final String INVALID_NODE_OR_PIPELINE_ID = "invalid.input.nodeId.or.pipelineId.cannot.be.null.or.empty";
    public static final String NO_NODE_CONFIG_FOR_PIPELINE = "no.node.configuration.found.for.given.pipelineId";
    public static final String NO_NODE_CONFIG_FOR_NODE = "No node configuration found for the given NodeId.";
    public static final String ID = "id";
    public static final String NODE_ID_NOT_FOUND_MESSAGE = "Node ID not found in pipeline nodes.";
    public static final String NODE_ID_NOT_FOUND_CODE = "node.id.not.found";

    public static final String SOURCE = "source";
    public static final String BUCKETS = "buckets";
    public static final String NORMALIZATION = "normalization";
    public static final String CLASSIFICATION = "classification";
    public static final String WAREHOUSE_INDEX_SET = "warehouseIndexSet";
    public static final String DATA_MAPPER = "dataMapper";
    public static final String NO_NODE_DETAILS_FOUND = "No node details found for the given nodeId and pipelineId.";

    public static final String ADAPTER_UPDATED_MSG = "Adapter updated successfully!";
    public static final String ADAPTER_UPDATED_DESCRIPTION = "Your Adapter is ready to use. Next,you can configure a new source to complete your step.";
    public static final String MSG = "msg";
    
    public static final String CONNECTION_ALREADY_DISABLE_MSG = "connection already in disable state.";
    public static final String CONNECTION_ALREADY_LIVE_MSG = "connection already in Live state.";

    public static final String CONNECTION_DISABLE_TITLE = "Connection Disable";
    public static final String CONNECTION_DISABLE_DESCRIPTION = "The source has been successfully disable and all associated data removed.";

    public static final String CONNECTION_ENABLE_TITLE = "Connection Enable";
    public static final String CONNECTION_ENABLE_DESCRIPTION = "The source has been successfully enable. ";
    public static final String CONNECTION_NOT_EXIST = "Connection doesn't Exist";
    public static final String CONNECTION_DISCARDED_SUCCESS = "Connection Discarded Successfully!";
    
    public static final String CLOUDWATCH_REGION = "cloudwatch.region";
    public static final String CLOUDWATCH_ACCESS_KEY = "cloudwatch.access-key";
    public static final String CLOUDWATCH_SECRET_KEY = "cloudwatch.secret-key";
    public static final String CLOUDWATCH_ENDPOINT = "cloudwatch.endpoint";
    public static final String AWS_STS_ROLE_ARN = "aws.sts.role.arn";
    public static final String CLOUDWATCH_CONNECTIONDETAILS ="cloudwatch.connectionDetails";


    public static final String KAFKA_PRODUCER_MAX_REQUEST_SIZE ="spring.kafka.producer.properties.max.request.size";
    public static final String LOGID ="logId";
    public static final String FAILURE_REASON ="failure_reason";

    public static final String REDIS_SENTINEL_MASTER ="${spring.redis.sentinel.master}";
    public static final String REDIS_SENTINEL_NODES ="${spring.redis.sentinel.nodes}";

    public static final String REDIS_MASTER ="spring.redis.sentinel.master";
    public static final String REDIS_NODES ="spring.redis.sentinel.nodes";

    public static final String FTP_IP = "ftp.ip";
    public static final String FTP_PORT = "ftp.port";
    public static final String FTP_USERNAME = "ftp.username";
    public static final String FTP_PASSWORD = "ftp.password";
    public static final String FTP_FILE_LOCATION = "ftp.file.location";
    public static final String FTP_CONNECTION_DETAILS ="ftp.connection.details";

}
