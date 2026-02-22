package com.in2it.cats.adapter.constant;

public final class Constants {

    private Constants() {

    }

    public static final String TENANT_ID_IS_NULL = "TenantId Doesn't Exist ";
    public static final String ADAPTER_NAME_IS_NULL = "Adapter-Name Doesn't Exist";
    public static final String TENANT_NAME_IS_NULL = "Onboarded Tenant Doesn't Exist";
    public static final String DATA_KEY = "data";
    public static final String PRODUCT_ID_KEY ="product_id";
    public static final String PRODUCT_NAME_KEY= "product_name";
    public static final String DECRYPT_CIPHER = "AES/CBC/PKCS5PADDING";
    public static final String TOKEN_IS_INVALID="Invalid Token";
    public static final String PAYLOAD="payload";
    public static final String TENANT_ID="tenantId";
    public static final String PERMISSIONS="permissions";
    public static final String USER_ROLE= "role";
    public static final String PERMISSION_DENIED="Access denied";
    public static final String TENANT_ALREADY_EXIST="Tenant Already onboarded";

    //This constants is used in adapter filter.
    public static final String ADAPTER_NAME="adapter_name";
    public static final String STATUS="status";
    public static final String CATEGORY_ID="category.$id";
    public static final String ID="_id";
    public static final String CATEGORY_DETAILS="categoryDetails";
    public static final String PROCESSING_TYPES_ID ="processingTypes.$id";
    public static final String PROCESSING_TYPES_DETAILS="processingTypesDetails";
    public static final String PROTOCOL_ID="protocols.$id";
    public static final String PROTOCOL_DETAILS="protocolsDetails";
    public static final String TYPE="type";
    public static final String SUBDOMAIN_ID="subDomains.$id";

    public static final String SUBDOMAIN_DETAILS="subDomainDetails";
    public static final String COUNT="count";
    public static final String FILTER_DATA="filterData";
    public static final String DOMAIN_ID="domain.$id";
    public static final String DOMAIN_DETAILS="domainDetails";
    public static final String CREATED_DATE="created_date";


    public static final String DOMAINS="Domains";
    public static final String SUBDOMAINS="Sub-Domains";
    public static final String CATEGORY="Category";
    public static final String ADAPTER_TYPE="Adapter Type";
    public static final String STATUS_CAPITALIZE ="Status";
    public static final String PROCESSING_TYPE="Processing Type";
    public static final String PROTOCOL="Protocol";

    public static final String MODULE_IS_EMPTY = "Module doesn't exist";
    public static final String ADAPTER_IS_NULL = "Adapter doesn't exist";

    // snmp constant
    public static final String SNMP_V1 = "v1";
    public static final String SNMP_V2 = "v2";
    public static final String SNMP_V3 = "v3";
    public static final String SNMP_GET = "get";
    public static final String SNMP_GETNEXT = "getnext";
    public static final String SNMP_DEFAULT_MSG = "Invalid operation: ";
    public static final String SNMP_RESPONSE_MSG = "No response from SNMP agent.";
    public static final String SNMP_AUTH_PROTOCOL_MD5 = "MD5";
    public static final String SNMP_AUTH_PROTOCOL_SHA = "SHA";
    public static final String SNMP_INVALID_AUTH_PROTOCOL = "Invalid authentication protocol: ";
    public static final String SNMP_DES = "DES";
    public static final String SNMP_AES = "AES";
    public static final String SNMP_INVALID_PRIVACY_PROTOCOL = "Invalid privacy protocol: ";
    public static final String SNMP_SECURITY_LEVEL_NOAUTH_NO_PRIV = "noauthnopriv";
    public static final String SNMP_SECURITY_LEVEL_AUTH_NO_PRIV = "authnopriv";
    public static final String SNMP_SECURITY_LEVEL_AUTH_PRIV = "authpriv";
    public static final String SNMP_INVALID_SECURITY_LEVEL = "Invalid security level: ";
    public static final String SNMP_CONNECTION_FAILED = "Connection Test failed";
    public static final String SNMP_CONNECTION_SUCCESSFULL = "Connection Successfully Tested";
    public static final String SNMP_TRAP = "trap";
    public static final String SNMP_AUTH_PROTOCOL_SHA_256 = "SHA-256";
    public static final String SNMP_AUTH_PROTOCOL_SHA_224 = "SHA-224";
    public static final String SNMP_AUTH_PROTOCOL_SHA_512 = "SHA-512";

    public static final String HEADER_IS_NULL = "Header doesn't exist";

    // index creation
    public static final String INDEX_NOT_CREATED = "Index Creation failed";
    public static final String CONNECTION_FAILED_TO_CONNECT_ELASTIC = "something went wrong in database connection";
    public static final String STREAM_CREATE_FAILED = "something went wrong while creation of stream";

    public static final String NUMBER_OF_SHARDS = "number_of_shards";
    public static final String NUMBER_OF_REPLICAS = "number_of_replicas";
    public static final String INDEX_REFRESH_INTERVAL = "index.refresh_interval";
    public static final String INDEX_MAX_RESULT_WINDOW = "index.max_result_window";
    public static final String INDEX_TRANSLOG_DURABILITY = "index.translog.durability";
    public static final String INDEX_MERGE_POLICY = "index.merge.policy.max_merged_segment";

    // Data lakes constaants
    public static final String DATA_LAKE_GET_ALL_DATA = "data";
    public static final String DATA_LAKE_PAGINATION_TOTAL_PAGES = "total_pages";
    public static final String DATA_LAKE_PAGINATION_TOTAL_ELEMENTS = "count";
    public static final String DATA_LAKE_ELASTIC_URL_TYPE_GET = "GET";
    public static final String DATA_LAKE_ELASTIC_FETCH_ALLOCATION_URL = "/_cat/allocation?format=json";
    public static final String DATA_LAKE_ELASTIC_TOTAL_DISK_SPACE = "disk.total";
    public static final String DATA_LAKE_ELASTIC_DISK_USED = "disk.used";
    public static final String DATA_LAKE_ELASTIC_FETCH_INDICES_URL = "/_cat/aliases?format=json";
    public static final String DATA_LAKE_TOTAL_AVAILABLE_SPACE = "total_available_space";
    public static final String DATA_LAKE_TOTAL_USED_SPACE = "total_used_space";
    public static final String DATA_LAKE_TOTAL_USED_PERCENTAGE = "total_used_percentage";
    public static final String DATA_LAKE_DECIMAL_FORMAT = "0.00";
    public static final String DATA_LAKE_DATA_TYPE_TB = "tb";
    public static final String DATA_LAKE_DATA_TYPE_GB = "gb";
    public static final String DATA_LAKE_DATA_TYPE_MB = "mb";
    public static final String DATA_LAKE_DATA_TYPE_KB = "kb";
    public static final String DATA_LAKE_DATA_TYPE_B = "b";

    //source static data.
    public static final String TRUSTORE="truststore_file";
    public static final String KEYSTORE="keystore_file";
    public static final String TLS_CERT_FILE="tls_cert_file";
    public static final String CERTIFCATE_FILE="certificate_file";
    public static final String CONNECTION_ID="connectionId";
    public static final String CONNECTION_NAME="connectionName";
    public static final String SOURCE_ID_FORMAT="%04d";
    public static final String MESSAGE="message";
    public static final String CONNECTION_SOURCE_ID="id does not exits";
    public static final String CONSUMER_GROUP_ID="consumer_group_id";

    public static final String INDEX_ID="Index ID";
    public static final String ADAPTER_CONNECTION_NAME="Adapter Name";
    public static final String ADAPTER_ID="adapterId";
    public static final String DATALAKE_TYPE="Data Lake Type";
    public static final String DOMAINID ="domainId";
    public static final String SUB_DOMAINID ="subDomainId";
    public static final String ADAPTERID ="adapterId";
    public static final String PROTOCOLID ="protocolId";
    public static final String CONNECTION_MASTER_STATUS="connectionMasterStatus";
    public static final String STATUS_DETAILS ="StatusDetails";

    //Mongo sequence
    public static final String SEQUENCE_ID="id";
    public static final String SEQUENCE_SEQ="seq";
    public static final String SEQUENCE_LIMIT="%04d";

    public static final String ELASTIC_SEQUENCE="Indices";


    public static final String ALLOCATE_SPACE="Allocation data is empty.";

    public static final String TITLE="connection_label";//title is connection label
    public static final String FORM_FIELDS="formFields";
    public static final String SUBDOMAINID="subDomainId";
    public static final String DEFAULT_CONNECTION_STATUS_ID="677cbab499e46aab32ed63a3";

    //test kafka coonection
    public static final String  BOOTSTRAP_SERVERS="bootstrap_servers";
    public static final String  TRUSTSTORE_PASSWORD="truststore_password";
    public static final String  KEYSTORE_PASSWORD="keystore_password";
    public static final String  KEYPASSWORD="key_password";
    public static final String  SECURITY_PROTOCOL="security.protocol";
    public static final String SSL="SSL";
    public static final String TLSV="TLSv1.2";
    public static final String EARLIEST= "earliest";

    //test activemq
    public static final String  ACTIVEMQ_URL="connection_url";
    public static final String  ACTIVEMQ_PASSWORD="password";
    public static final String  ACTIVEMQ_USER="username";

    //test udp
    public static final String UDP_BIND_ADDRESS="bind_address";
    public static final String  UDP_PORT="port";

    //adding for index creation result
    public static final String INDEX_ID_FOR_INDEX = "indexId";
    public static final String DATALAKE_INDEX_ID_FOR_INDEX = "dataLakeIndexId";
    public static final String MESSAGE_FOR_INDEX = "message";
    public static final String DESCRIPTION_FOR_INDEX = "description";
    public static final String ACTIVE_MQ="Active MQ";
    public static final String KAFKA="Kafka Streams";
    public static final String UDP="UDP";
    public static final String HTTPS="HTTP(S)";


    public static final String RESOURCE_URL="resource_url";



    // getAllConnctionStatus
    public static final String NOT_STARTED="Not Started";
    public static final String ERROR="Error";
    public static final String LIVE="Live";
    public static final String PAUSED="Paused";

    public static final String PIPELINE_ID="pipelineId";
    public static final String  PIPELINE_PREF="PIP-";
    public static final String PIPELINE_ID_CREATED="Pipeline_Id";
    public static final String MESSAGE_FOR_PIPELINE="msg";
    public static final String PIPELINE_CANNOT_BE_NULL="Pipeline cannot be null";

    // bucket
    public static final String FAILED_TO_CREATE_BUCKET="Bucket creation failed";
    public static final String NODE_IS_NULL="NodeId doesn't exist";
    public static final String LOGID="logid";
    public static final String BUCKETS_NOT_AVAILABLE="No buckets available";
    public static final String ERROR_FETCHING_LOGS="Error fetching logs";
    public static final String LOG_PREVIEW_MSG="log_preview_messages";
    public static final String DATA_PREVIEW_MSG="data_preview_messages";
    public static final String PREVIEW_DATA="preview_data";




    public static final String DATA_LAKE_COUNT_URL_PREFIX="/_cat/indices/";
    public static final String DATA_LAKE_COUNT_URL_POSTFIX="?h=index,docs.count&format=json";
    public static final String GROK="Grok";
    public static final String DATA_LAKE_COUNT_URL_JSON_FORMATER="?format=json";
    public static final String DATA_LAKE_STORE="store.size";

    // index
    public static final String INDEX_NOT_FOUND="Index not found";
    public static final String DATA_LAKE_ELASTIC_FETCH_INDEX_MAPPING="/_mapping";



    public static final String FAILED_TO_SAVE_NORMALIZED_HEADER="faild to save normalized header";


    //pipeline filter
    public static final String FILTER_PIPELINE_ID="pipeline_id";
    public static final String FILTER_STATUS="status";
    public static final String FILTER_CREATED_DATE="created_date";
    public static final String FILTER_UPDATE_DATE ="updated_date";
    public static final String FILTER_OWNERS= "owners";
    public static final String FILTER_COLLAB="collaborators";
    public static final String FILTER_PIPELINENAME="pipeline_name";
    public static final String FILTER_SKIP="SkipOperation";
    public static final String FILTER_LIMIT="LimitOperation";

    public static final String TOTAL_PAGES= "total_page";
    public static final String TOTAL_COUNT="count";

    public static final int SHARDS = 3;
    public static final int REPLICAS = 2;
    public static final int CUSTOM_SHARDS = 1;
    public static final int MAXSEGMENTS = 1;
    public static final long MAXSIZE = 32212254720L; // 30 gb
    public static final int REFRESH_INTERVAL = 1000; // 1 second

    public static final String TIME_STAMP = "timestamp";

    public static final String ERROR_FETCHING_NODE="Error fetching node details";

    public static final String STREAM_CANNOT_BE_NULL="Stream cannot be null";
    public static final String CONNECTION_ID_CANNOT_BE_NULL="Connection Id should not be null";
    public static final String STREAM_NAME_CANNOT_BE_NULL ="Stream name should not be null";

    public static final String PARSE ="parse";
    public static final String UNPARSE ="unparse";

    public static final String HEADER_FIELD_NAME="header";

    public static final String INDEX_LIST="indexList";
    public static final String DOCS_COUNT="docs.count";

    public static final String PIPELINE_NOT_FOUND="Pipeline not found";

    public static final String MATCHES="Matches";

    public static final String CONTAINS="Contains";

    public static final String DOES_NOT_MATCH="Does Not Match";

    public static final String DOES_NOT_CONTAIN="Does Not Contain";

    public static final String HTTP_HEADERS="headers";

    public static final Integer SESSION_TIMEOUT_KAFKA=30000;

    public static final String SOURCE_NOT_AVAILABLE="Source is not available.";

    public static final String NODE_ID_NOT_EXIST="Node Id doesn't exist";
    public static final String NORMALIZED_ID_NOT_EXIST="Normalized Id doesn't exist";
    public static final String NORMALIZED_LOGS="Normalized logs missing.";

    // Normalization data type value

    public static final String CURRENCY="currency";
    public static final String ACCOUNTING="accounting";
    public static final String DATE="date";
    public static final String TIME="time";
    public static final String FRACTION="fraction";
    public static final String SPECIAL="special";
    public static final String LOCAL_LOCALTION="local_localtion";
    public static final String DATA_VALUE_DROPDOWN="data_value_dropdown";

    public static final String ZIP_CREATION_ERROR="Error occurred while creating ZIP file";
    public static final String FILE_NOT_FOUND="File not found with the given path";

    //For download Sample File
    public static final String FOR_JSON = "data.json";
    public static final String FOR_CSV = "data.csv";
    public static final String FOR_TXT = "data.txt";
    public static final String ZIP_FILE_NAME = "sample.zip";



    //create pipeline stream
    public static final String PROCESSOR="Data Parsing";
    public static final String DATA_SCRIPT="Data Script";
    public static final String NORMALIZATION="Data Normalisation";
    public static final String CLASSICFICATION="Data Classification";
    public static final String DATA_MAPPER="Data Mapper";
    public static final String PRE_CONFIGURED="Pre-Configured";
    public static final String WAREHOUSE="Data Warehouse";
    public static final String NAME="name";
    public static final String NODE_IDS="id";

    public static final String WAREHOUSE_ACTION="warehouse";

    public static final String TOTAL="total";

    public static final String LOOKUP="lookup";
    public static final String CONVERTER_LOOKUP="converter_lookup";
    public static final String CONVERTER="converter";
    

    public static final String INDEX_STATS_URL = "/_stats/store";
    public static final String DOCUMENT="document";
    public static final String CLASSIFICATION = "classification";
    public static final String IS_CLASSIFIED = "isClassified";

    public static final String CLASSIFICATION_IS_NULL = "Classification doesn't exist";

    
    public static  final  String FROM="from";
    public static  final  String TO="to";

    public static final String WORKSTATION_IS_NULL = "Work Station doesn't exist";
    public static final String GROK_LIST_EMPTY = "No grok condition passed";
    public static final String WRONG_CONNECTION_ID="Wrong connection ID passed";
    public static final String GROK_NAME_ALREADY_EXIST="Grok name already exists";
    public static final String CONNECTION_MASTER_STATUS_LIVE="Live";
    
//    for rule
    public static final String TEMPLATE_AUTHOR="iSense Security Team";
    public static final String DATA_CANNOT_BE_NULL="Data cannot be null";
    public static final String PROVIDE_RESOLUTION_MODE="Provide resolution_mode data";

    public static final String UPDATED_AT = "updated_at";
    public static final String RULE_NAME = "rule_name";
    
    public static final String HEADERS_VALUES = "header_values";
    public static final String AFTER_KEY = "afterKey";
    public static final String UNIQUE = "unique_";

    // for task
    public static final String TASK_RULE_BUILDER_APPLICATION_NAME = "Rule Builder";
    public static final String CONFIG_DATA_APPLICATION_KEY = "application";

    public static final String PIPELINE_INFO = "pipeline_info";
    public static final String RULE_TYPE_CANNOT_BE_NULL = "rule type cannot be null";
    public static final String RULE_NAME_ALREADY_EXISTS="Rule name already exists";
    
    // for Alarms
    public static final String LAST_STATUS_CHANGE_TIME ="last_status_change_time";
    public static final String ALARM_ID ="alarm_id";
    public static final String RESOLVED_ON ="resolved_on";
    public static final String CREATED_ON ="created_on";
    public static final String CREATED_HEADER ="Alarm Created";
    public static final String CREATED_MESSAGE ="Alarm Automatically created based on rule conditions threshold violation";
    public static final String BY ="by";
    public static final String CREATED_BY_VALUE ="System";
    public static final String RESOLVED_BY ="resolved_by";
    public static final String RESOLVED_HEADER ="Alarm Resolved";
    public static final String RESOLVED_MESSAGE ="Alarm marked as resolved as the solution was applied";
    public static final String ASSIGNED_ON ="assigned_on";
    public static final String ASSIGNED_TO ="assigned_to";
    public static final String ASSIGNED_HEADER ="Alarm Owned & New Incident Opened";
    public static final String ASSIGNED_MESSAGE ="Alarm Owned & New Incident Opened buy user";
    public static final String CLOSED_HEADER ="Alarm Closed";
    public static final String CLOSED_MESSAGE ="Alarm Automatically closed by system due to inactivity after marked as resolved";
    public static final String ALARM_NOT_EXIST ="Alarm doesn't exists";
    public static final String SEVERITY="severity";
    public static final String ALARMS="alarms";
    public static final String RULE_ID="rule_id";
    public static final String RULE_NOT_FOUND="rule not found with the given rule_id";    
    public static final String CONDITIONS = "conditions";    
    public static final String IS_CLOSE = "is_close";    
    public static final String DATE_TIME ="date_time";


   
//    public static final String ALARM_INDEX_NAME="alarm_info";
    public static final String DIFFERENCE="difference";
    public static final String RESOLVED_ALARM="resolved_alarms";
    public static final String PERCENTAGE="percentage";
    public static final String OVERDUE_ALARMS="overdue_alarms";

    public static final String STATUS_KEYWORD="status";
    public static final String MTTA="mtta";

    public static final String INCIDENT_ID="incident_id";

    public static final String DESTINATION="Destination";
    public static final String ALARM_KEYWORD="alarm_id";
    public static final String INCIDENT_KEYWORD="incident_id";
    public static final String  EVENT_INFO="event_info";
    public static final String  INDEXES="indexes";
    public static final String  LOGIDS ="logids";
    public static final String  LOGID_KEYWORD="logid";
    public static final String TOTAL_ALARM_COUNT="total_alarm_count";
    public static final String NEW_ALARM_COUNT="new_alarm_count";
    public static final String MTTR="mttr";
    public static final String UPDATED="Updated";
    public static final String DATA_NOT_PRESENT="Data not presense";
    

    //AlarmIncidentMapping
    // For Incident
    public static final String MTBF="mtbf";
    public static final String VALUE="value";
    public static final String NODE_NOT_FOUND="Node with given node_id is not found";
    public static final String MAPPING_OF_INDEX_NOT_FOUND="Mapping of index not found";
    public static final String IS_PARSE="isParse";
    public static final String PARSER_VALUE="config.parserValue";
    public static final String BUCKET_NAME="config.bucketName";
    public static final String CONFIG="config";
    public static final String FIRST_LAYER="firstLayer";
    public static final String SECOND_LAYER="secondLayer";
    public static final String MESSAGES="messages";
    public static final String ISPARSE="config.isParse";
    public static final String PARSER_VALUE_WITHOUT_KEYWORD="config.parserValue";
    public static final String SYSTEM_PARSER ="System Parser";
    public static final String SEARCH_BASED_FILTER ="Search Based Filter";
    public static final String FIRST_LEVEL_PARSING_DOES_NOT_EXIST = "First Level Parsing doesn't exist";

    public static final String UNCLASSIFIED="Unclassified";
    
    public static final String NODEID_PREVIOUS_NODEID_DIFF = "re-verify nodeId or previous nodeId";
    
    public static final String CUSTOM_NODE_PROPERTIES = "custom_node_properties";
    public static final String SOURCE_NODE = "Source";
    public static final String SELECTED_ITEM_INFO = "selected_item_info";
    public static final String PROPERTY = "property";
    

    public static final String VERSION_GROUPS="versionGroupId";
    public static final String MULTIPLE_PIPELINE_EXIST="Multiple pipeline exist";
    public static final String OLD_NODE_ID="old_node_id";
    public static final String TO_HANDLER_ID = "toHandlerId";
    public static final String DEFAULT_VERSION = "1.0.0";

    public static final String REINDEX_EXCEPTION ="No matching documents are persent on given timestamp.";
    public static final String SCDF_EXCEPTION ="SCDF Service Currently Unavailable";
    
    
    public static final String PIPELINE_CLONED_SUCCESSFULLY ="Pipeline Cloned Successfully!";
    public static final String PIPELINE_UPDATED_SUCCESSFULLY ="Pipeline Updated Successfully!";
    public static final String PIPELINE_CREATED_SUCCESSFULLY ="Pipeline Created Successfully!";
    public static final String PIPELINE_SUCCESS_DESCRIPTION ="Your data pipeline is now ready to process and transform data seamlessly.";
    public static final String DATA_NOT_FOUND ="Data not found.";
    public static final String PIPELINE_MARK_UNAFFECTED ="Pipeline successfully marked as unaffected.";


    public static final String USER_FRIENDLY_INDEX_NAME = "userFriendlyIndexName";
    public static final String USER_FRIENDLY_INDICES = "user_friendly_indices";
    public static final String INDEX_CREATION_SUCCESS_MSG = "Index(s) Created Successfully!";
    public static final String INDEX_CREATION_SUCCESS_DESCRIPTION = "Your data is now organized and ready for action. The index has been created successfully.";
    public static final String INDEX_CREATION_UPDATE_MSG = "Index(s) Updated Successfully!";
    public static final String INDEX_CREATION_UPDATE_DESCRIPTION = "Your data is now organized and ready for action. The index has been updated successfully.";
    public static final String FRIENDLY_NAME_ALREADY_EXISTS = "Entered friendly name already exists";
    
    public static final String UPDATED_DATE = "updatedDate";
    public static final String CONNECTION_DOSE_NOT_EXIST = "Connection dose not exist with given id";
    
    
    public static final String INVALID_PAGINGNATION_DETAILS = "Invalid pagination or schema name";
    public static final String SCHEMA_HEADERS_DETAIL = "schema_header_details";
    public static final String SCHEMA_DOSE_NOT_EXIST = "Schema dose not exist";
    public static final String MASTER_SCHEMA_PREFIX = "DW-";
    public static final String MASTER_SCHEMA_SUFFIX = "-000001";
    public static final String DASH = "-";
    public static final String MASTER_SCHEMA_SEQ = "master_schema_seq";
    public static final String FIELD_TYPE_CUSTOM = "Custom Fields";
    public static final String FIELD_TYPE_MAPPED = "Mapped Fields";
    public static final String FIELD_TYPE_TOTAL = "Total Fields";
    
    
    public static final String MASTER = "Master";
    public static final String CUSTOM = "Custom";
    public static final String INDICES = "indices";
    public static final String INVALID_SCHEMA_NAME="Invalid schema name";

    public static final String QUERY_NAME_ALREADY_EXIST="Query name already exists";

    public static final String SEARCH_AFTER_KEY="searchAfterKey";
    public static final String ROWS="rows";
    public static final String AGGREGATION_SUFFIX="_agg";
    public static final String HEADER_VALUE="headerValue";
    public static final String IS_DELETE="isDeleted";
    public static final String ALL="All";
    public static final String REMOVE_CHUNK_TYPE = "ignore_chunk_type";

    public static final String REST_API="RESTAPIV2";
    public static final int RETENTION_ROL_OVER_PERCENTAGE=20;
    public static final int RETENTION_COUNT=5;
    public static final String SCRIPTED="scripted";

    public static final String AWS_CLOUDWATCH = "AWS CloudWatch";
    public static final String AWS_ACCESS_KEY = "credential_access_key";
    public static final String AWS_SECRET_KEY = "credential_secret_key";
    public static final String AWS_REGION = "aws_region";
    public static final String AWS_CLOUDWATCH_ENDPOINT = "cloudwatch_endpoint";
    public static final String AWS_ROLE_ARN = "role_arn";

    public static final String PROPERTIES="properties";
    public static final String FIELD_TYPE="fieldType";
    public static final String OBJECT_PREFIX="obj['";
    public static final String HEADER_NAME="headerName";
    public static final String DATA_TYPE="dataType";
    public static final String STRING="String";
    public static final String SAMPLE_VALUE="sampleValue";
    public static final String SCHEMA_NAME="schemaName";

    public static final String DATA_DOES_NOT_EXIST = "data.does.not.exist";
    public static final String RETRIEVE_ERROR_MSG = "retrieve.error.msg";
    public static final String MISSING_REQUEST_BODY_MSG = "missing.request.body.msg";
    public static final String MISSING_REQUEST_BODY_MSG_NOTEXIST = "missing.request.body.msg.notexist";

    public static final String CONNECTION_ERROR = "connection.error";

	public static final String LAST_DETECTED = "lastDetected";
    
    public static final String INDEX = "index";
    public static final String DOCSCOUNT = "docsCount";
    public static final String FIRST_SYNCLOG = "firstSyncLog";
    public static final String LAST_SYNCLOG ="lastSyncLog";

    public static final String CONNECTION = "connection";
    public static final String SOURCE = "source";
    public static final String SINK = "sink";
    public static final String TOTAL_PROCESSED_COUNT = "totalProcessedCount";
    public static final String PASS_COUNT = "passCount";
    public static final String DLQ_COUNT = "dlqCount";
    public static final String TOTAL_LOGS_COUNT = "total_logs_count";
    public static final String LOGS_INGESTED_COUNT = "logs_ingested_count";
    public static final String INGESTION_ISSUES_COUNT = "ingestion_issues_count";
    
    // CVE Constants
    public static final String CSV_STATUS_IN_PROGRESS = "In Progress";
    public static final String COMPLETED = "Completed";
    public static final String FAILED = "Failed";
    public static final String PROCESS_STARTS = "Process Starts";
    public static final String PROCESSING_FAILED = "Processing Failed";
    public static final String HEADERS_VERIFIED = "Headers Verified";
    public static final String INVALID_HEADERS = "Invalid CSV Headers";
    public static final String VALID = "Valid";
    public static final String STEP_DUPLICATE_IN_FILE = "Duplicate Checked in File/Entries";
    public static final String STEP_DUPLICATE_IN_DATABASE = "Duplicate Checked in Database";
    public static final String VENDOR_MISSING = "Vendor Entry Missing";
    public static final String MODEL_MISSING = "Model Entry Missing";
    public static final String CONTENT_DISPOSITION = "Content-Disposition";

    public static final String VENDOR = "vendor";
    public static final String MODEL = "model";
    public static final String VERSION = "version";
    public static final String IP = "ip";
    public static final String HOST = "host";
    public static final String ERROR_MESSAGE = "errorMessage";

    public static final String COL_VENDOR = "Vendor";
    public static final String COL_MODEL = "Model";
    public static final String COL_VERSION = "Version";
    public static final String COL_IP = "IP";
    public static final String COL_HOST = "Host";
    public static final String COL_STATUS = "Status";
    public static final String COL_ERROR_MESSAGE = "Error Message";

    public static final String CSV_HEADER_ERROR = String.join(",", COL_VENDOR, COL_MODEL, COL_VERSION, COL_IP, COL_HOST, COL_STATUS, COL_ERROR_MESSAGE);
    public static final String CSV_HEADER_SUCCESS = String.join(",", COL_VENDOR, COL_MODEL, COL_VERSION, COL_IP, COL_HOST);

    public static final String UUID ="uuid";

     public static final String TEXT_CSV = "text/csv";
     public static final String CSV_ENCODING = "UTF-8";

     public static final String CVE_ID = "cveId";
     public static final String CVE_COUNTS = "cve_counts";

    public static final String ROWS_VALIDATED = "rowsValidated";
    public static final String ROWS_WITH_ERROR = "rowsWithError";
    public static final String INVALID_ROWS = "invalidRows";

    public static final String MISSING_VALUES = "missingValues";
    public static final String INCORRECT_FORMATS = "incorrectFormats";
    public static final String DUPLICATE_ENTRIES = "duplicateEntries";
	public static final String STEP = "step";
	public static final String SHA_KEY = "shaKey";
	public static final String ERROR_ROWS = "Invalid Row in Uploaded CSV File";

   
    public static final String AFTER_SEARCH_KEY = "aftersearchkey";
    public static final String CSV_HEADER_KEY_VALUE = "csv_headerkey_value";
    
    public static final String TOTAL_CSV_COUNT = "total_csv_count";
    public static final String LOW = "low";
    public static final String HIGH = "high";
    public static final String CRITICAL = "critical";
    public static final String MEDIUM = "medium";
    public static final String SEVERITY_CRITICAL_VALUE ="CRITICAL";
    public static final String SEVERITY_HIGH_VALUE ="HIGH";
    public static final String SEVERITY_LOW_VALUE="LOW";
    public static final String SEVERITY_MEDIUM_VALUE="MEDIUM";
    public static final String SEVERITY_COUNT="severity_count";
    public static final String LAST_MODIFIED_DATE = "lastModifiedDate";
    
    public static final String API_KEY = "apiKey";
    
    public static final String PRIMARY ="Primary";
    public static final String ES_ID ="esId";
    public static final String EN ="en";
    public static final String VALUE_LIST ="value_list";
    
    public static final String PUBLISHED_DATE ="publishedDate";
    public static final String VULN_STATUS ="vulnStatus";
    public static final String DESCRIPTION ="description";
    public static final String BASE_SCORE ="baseScore";
    public static final String BASE_SEVERITY ="baseSeverity";
    public static final String ATTACK_VECTOR ="attackVector";
    public static final String ATTACK_COMPLEXITY ="attackComplexity";
    public static final String PRIVILEGES_REQUIRED ="privilegesRequired";
    public static final String USER_INTERACTION ="userInteraction";
    public static final String SCOPE ="scope";
    public static final String CONFIDENTIALITY_IMPACT ="confidentialityImpact";
    public static final String INTEGRITY_IMPACT ="integrityImpact";
    public static final String AVAILABILITY_IMPACT ="availabilityImpact";
    public static final String CWE ="cwe";
    public static final String AFFECTED_VERSION ="affectedVersion";
    public static final String VENDORS ="vendors";
    public static final String MODELS ="models";
    public static final String CRITERIA ="criteria";
    public static final String VENDOR_MODEL ="vendorModel";
    public static final String CVE_HEADER_FILE = String.join(",",CVE_ID,HOST,
//    		PUBLISHED_DATE,LAST_MODIFIED_DATE,VULN_STATUS,DESCRIPTION,
    		BASE_SCORE,BASE_SEVERITY,
//    		ATTACK_VECTOR,ATTACK_COMPLEXITY,PRIVILEGES_REQUIRED,USER_INTERACTION,SCOPE,CONFIDENTIALITY_IMPACT,INTEGRITY_IMPACT,AVAILABILITY_IMPACT,TIME_STAMP,CWE,AFFECTED_VERSION,
    		VENDORS,MODELS
//    		,CRITERIA,VENDOR_MODEL
    		);

    
    public static final String CPE_NAME ="?cpeName=";
    public static final String START_INDEX ="&startIndex=";
    public static final String RESULTS_PER_PAGE ="&resultsPerPage=";

    public static final String LATEST_INGESTION_TIMESTAMP = "latestIngestion";
    public static final String OCTET_STREAM="application/octet-stream";
    public static final String VENDOR_MODEL_VERSIONS="vendor_model_versions";
    public static final String VENDOR_MODEL_VERSIONS_AGG="vendor_model_versions_agg";
    public static final String REAL_VERSIONS="real_versions";

    
    public static final String ISERVE_SUB_SERVICES ="iserve-subservices";
    public static final String SERVICE_ID ="Service Id";
    public static final String ID_KEYWORD ="id.keyword";


    public static final String INDEX_ISERVE_SERVICES="iserve-services";
    public static final String PRIMARY_ID="id";
    public static final String PRIMARY_NAME="Name";


    public static final String FTP="FTP";
    public static final String PORT="port";
    public static final String USER_NAME="username";
    public static final String PASSWORD="password";
    public static final String KEY="key";
    public static final String FILE_LOCATION="fileLocation";

    public static final String ISERVE_CI_DETAILS = "iserve-ci-details";
    public static final String CI_MAPPING_DETAILS = "ciMappingDetails";

}
