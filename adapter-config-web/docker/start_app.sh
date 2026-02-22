#!/bin/sh

# startup.sh - startup script for the server docker image

echo "Starting adapter server"

/app/adapter-service/host_entry.sh $HOSTS


export config_file=/app/adapter-service/application.properties
#fi
echo "SCDF_SERVER: $SCDF_SERVER"
echo "MONGO_DB_NAME: $MONGO_DB_NAME"
echo "MONGO_DB_IP:           $MONGO_DB_IP"
echo "MONGO_DB_USERNAME:           $MONGO_DB_USERNAME"
echo "MONGO_DB_PASSWORD:           $MONGO_DB_PASSWORD"
echo "EUREKA_URL_IP_PORT_INCLUDE_HTTP:           $EUREKA_URL_IP_PORT_INCLUDE_HTTP"
echo "MONGO_DB_NAME: $MONGO_DB_NAME"
echo "MONGO_DB_IP: $MONGO_DB_IP"
echo "MONGO_DB_USERNAME: $MONGO_DB_USERNAME"
echo "MONGO_DB_PASSWORD: $MONGO_DB_PASSWORD"
echo "EUREKA_URL_IP_PORT_INCLUDE_HTTP: $EUREKA_URL_IP_PORT_INCLUDE_HTTP"
echo "ELASTIC_CLUSTER_NAME: $ELASTIC_CLUSTER_NAME"
echo "ELASTIC_NODES: $ELASTIC_NODES"
echo "ELASTIC_USERNAME: $ELASTIC_USERNAME"
echo "ELASTIC_PASSWORD: $ELASTIC_PASSWORD"
echo "API_GATEWAY: $API_GATEWAY"
echo "SOURCE_FILE_LOC: $SOURCE_FILE_LOC"
echo "SCDF_KAFKA: $SCDF_KAFKA"
echo "SCDF_KAFKA_HOST: $SCDF_KAFKA_HOST"
echo "REDIS_HOST:           $REDIS_HOST"
echo "REDIS_PORT:           $REDIS_PORT"
echo "SCDF_INTERNAL_KAFKA_BROKERS: $SCDF_INTERNAL_KAFKA_BROKERS"
echo "SCDF_INTERNAL_FAILURE_GROUP_ID:           $SCDF_INTERNAL_FAILURE_GROUP_ID"
echo "SCDF_INTERNAL_FAILURE_KAFKA_TOPIC:           $SCDF_INTERNAL_FAILURE_KAFKA_TOPIC"
echo "PRIMARY_SHARD_COUNT:           $PRIMARY_SHARD_COUNT"
echo "SECONDARY_SHARD_COUNT:           $SECONDARY_SHARD_COUNT"
echo "INDEX_SEGMENTS_SIZE_WITH_UNIT:           $INDEX_SEGMENTS_SIZE_WITH_UNIT"
echo "INDEX_MAX_SIZE_WITH_UNIT:           $INDEX_MAX_SIZE_WITH_UNIT"
echo "SENTINEL_MASTER:           $SENTINEL_MASTER"
echo "SENTINEL_NODES:           $SENTINEL_NODES"
echo "SENTINEL_PASSWORD:           $SENTINEL_PASSWORD"
echo "EVENT_TRACKER_TOPIC:           $EVENT_TRACKER_TOPIC"
echo  "ITSM_URL:    $ITSM_URL"
echo  "CVE_BASE_URL:    $CVE_BASE_URL"
echo  "CVE_API_KEY:    $CVE_API_KEY"
echo  "IPROCESS_URL:    $IPROCESS_URL"
echo  "AUTH_ENABLED:    $AUTH_ENABLED"
echo  "ENCRYPTION_KEY:    $ENCRYPTION_KEY"

sed -i "s;##ITSM_URL##;$ITSM_URL;" $config_file
sed -i "s;##EVENT_TRACKER_TOPIC##;$EVENT_TRACKER_TOPIC;" $config_file
sed -i "s;##SCDF_SERVER##;$SCDF_SERVER;" $config_file
sed -i "s;##MONGO_DB_NAME##;$MONGO_DB_NAME;" $config_file
sed -i "s;##MONGO_DB_IP##;$MONGO_DB_IP;" $config_file
sed -i "s;##MONGO_DB_USERNAME##;$MONGO_DB_USERNAME;" $config_file
sed -i "s;##MONGO_DB_PASSWORD##;$MONGO_DB_PASSWORD;" $config_file
sed -i "s;##EUREKA_URL_IP_PORT_INCLUDE_HTTP##;$EUREKA_URL_IP_PORT_INCLUDE_HTTP;" $config_file
sed -i "s;##ELASTIC_CLUSTER_NAME##;$ELASTIC_CLUSTER_NAME;" $config_file
sed -i "s;##ELASTIC_NODES##;$ELASTIC_NODES;" $config_file
sed -i "s;##ELASTIC_USERNAME##;$ELASTIC_USERNAME;" $config_file
sed -i "s;##ELASTIC_PASSWORD##;$ELASTIC_PASSWORD;" $config_file
sed -i "s;##API_GATEWAY##;$API_GATEWAY;" $config_file
sed -i "s;##SOURCE_FILE_LOC##;$SOURCE_FILE_LOC;" $config_file
sed -i "s;##SCDF_KAFKA##;$SCDF_KAFKA;" $config_file
sed -i "s;##SCDF_KAFKA_HOST##;$SCDF_KAFKA_HOST;" $config_file
sed -i "s;##REDIS_HOST##;$REDIS_HOST;" $config_file
sed -i "s;##REDIS_PORT##;$REDIS_PORT;" $config_file
sed -i "s;##SCDF_INTERNAL_KAFKA_BROKERS##;$SCDF_INTERNAL_KAFKA_BROKERS;" $config_file
sed -i "s;##SCDF_INTERNAL_FAILURE_GROUP_ID##;$SCDF_INTERNAL_FAILURE_GROUP_ID;" $config_file
sed -i "s;##SCDF_INTERNAL_FAILURE_KAFKA_TOPIC##;$SCDF_INTERNAL_FAILURE_KAFKA_TOPIC;" $config_file
sed -i "s;##PRIMARY_SHARD_COUNT##;$PRIMARY_SHARD_COUNT;" $config_file
sed -i "s;##SECONDARY_SHARD_COUNT##;$SECONDARY_SHARD_COUNT;" $config_file
sed -i "s;##INDEX_SEGMENTS_SIZE_WITH_UNIT##;$INDEX_SEGMENTS_SIZE_WITH_UNIT;" $config_file
sed -i "s;##INDEX_MAX_SIZE_WITH_UNIT##;$INDEX_MAX_SIZE_WITH_UNIT;" $config_file
sed -i "s;##SENTINEL_MASTER##;$SENTINEL_MASTER;" $config_file
sed -i "s;##SENTINEL_NODES##;$SENTINEL_NODES;" $config_file
sed -i "s;##SENTINEL_PASSWORD##;$SENTINEL_PASSWORD;" $config_file
sed -i "s;##CVE_BASE_URL##;$CVE_BASE_URL;" $config_file
sed -i "s;##CVE_API_KEY##;$CVE_API_KEY;" $config_file
sed -i "s;##IPROCESS_URL##;$IPROCESS_URL;" $config_file
sed -i "s;##AUTH_ENABLED##;$AUTH_ENABLED;" $config_file
sed -i "s;##ENCRYPTION_KEY##;$ENCRYPTION_KEY;" $config_file

#/app/kafka-New/bin/kafka-server-start.sh /app/kafka-New/config/server.properties

echo "Using java options config: $JAVA_OPTS"

java ${JAVA_OPTS} -jar  -Dspring.config.location=/app/adapter-service/application.properties  /app/adapter-service/adapter-config-web-*-SNAPSHOT.jar 2>&1 | tee -a /app/adapter-service/server.log

