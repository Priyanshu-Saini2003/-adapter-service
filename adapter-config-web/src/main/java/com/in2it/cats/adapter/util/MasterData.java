package com.in2it.cats.adapter.util;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;
import com.google.gson.reflect.TypeToken;
import com.mongodb.DBRef;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class MasterData {
    private static final Logger logger = LoggerFactory.getLogger(MasterData.class);
    // MongoDB URI and Database details
//    private static final String MONGO_URI = "mongodb://adapter:adapter%40123@172.31.252.193:27017/?authSource=adapter-uat";
//    private static final String MONGO_URI = "mongodb://devuser:dev%40123@172.31.252.155:27017/?authSource=iSense";
    private static final String MONGO_URI = "mongodb://devuser:dev%40123@172.31.252.236:27017/admin?authSource=iSense";
 //   private static final String MONGO_URI = "mongodb://adapter:adapter%40123@172.31.252.193:27017/?authSource=adapter-uat";
    private static final String DATABASE_NAME = "adapter-dev";

    private static List<String> collectionsList = Arrays.asList("CONFIG_DATA","CUSTOM_REGISTERED_APPLICATION_INFO","MASTER_ADAPTER_ICONS",
            "MASTER_ADAPTER_OEM","MASTER_ALARM_STATUS","MASTER_ALARM_THRESHOLD_CONDITION",
            "MASTER_ALARM_TYPE","MASTER_BUILDER_MODE","MASTER_CATEGORY","MASTER_CHUNK_TYPE","MASTER_CLASSIFICATION_CONDITION", "MASTER_CLASSIFICATION_GROUP_BY",
            "MASTER_CLASSIFICATION_METRIC",
            "MASTER_CONNECTION_STATUS", "MASTER_CONNECTOR",  "MASTER_DATA_LAKE","MASTER_DATA_NORMALIZATION_DATATYPE","MASTER_DATA_PARSER",
            "MASTER_DATA_WAREHOUSE","MASTER_DESTINATION_OPERATORS","MASTER_DOMAIN","MASTER_DOMAIN_SUBDOMAIN_OEM_CATEGORY_MAPPING","MASTER_GROK_PATTERNS", "MASTER_HEADER","MASTER_NORMALIZATION_ACCOUNTING",
            "MASTER_NORMALIZATION_CURRENCY","MASTER_NORMALIZATION_DATE","MASTER_NORMALIZATION_FRACTION","MASTER_NORMALIZATION_LOCAL_LOCATION",
            "MASTER_NORMALIZATION_SPECIAL","MASTER_NORMALIZATION_TIME","MASTER_PARSER_TYPE","MASTER_PARSING_LOGIC_TYPE",
            "MASTER_PROCESSING_TYPE","MASTER_PROCESSOR_OPERATOR", "MASTER_PROTOCOL","MASTER_RESOLUTION_MODE_DATA","MASTER_RULE_SEVERITY","MASTER_RULE_TYPE","MASTER_SOURCE_CATEGORY",
            "MASTER_SOURCE_OPERATORS",
            "MASTER_SUBDOMAIN", "MASTER_TAG", "MASTER_TYPE","ONBOARD_TENANT","MASTER_SCHEMA_DETAILS","MASTER_FOR_DEFAULT_HEADERS_DATA_MAPPER","MASTER_LOG_CATEGORY","MASTER_DATA_ACTION_ALERT"
            ,"MASTER_DATA_INTEGRATION_TOOL","MASTER_DATA_INTEGRATION_DOMAIN","MASTER_DATA_INTEGRATION","MASTER_TIME_UNITS","MASTER_I_SERVE_SEVERITY",
            "MASTER_EVENT_CLASSIFICATION_TAGGING","MASTER_DATA_FRAMEWORK_MAPPING","MASTER_ISERVE_MAPPER","MASTER_RESOLUTION_CATEGORY","MASTER_ALERT_STATUS","MASTER_WIDGET","MASTER_API_METHOD","MASTER_AUTH_TYPE","MASTER_CONTENT_TYPE","MASTER_SCHEDULE","MASTER_SSL_PROTOCOL","MASTER_RETENTION_POLICY","MASTER_DEMO_SCRIPT","MASTER_AWS_REGIONS","MASTER_DATA_SOLUTION_AREA","MASTER_DATA_SUB_SOLUTION_AREA","MASTER_DATA_SERVICE","MASTER_ISERVE_CI_DETAILS_MAPPING");



    public static void main(String[] args) {
        // Create a connection to MongoDB
        try (com.mongodb.client.MongoClient mongoClient = MongoClients.create(MONGO_URI)) {

            // Access the database
            MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);

            for (String collectionName : database.listCollectionNames()) {
                logger.info("Dropping collection: {}", collectionName);
                database.getCollection(collectionName).drop();
            }

            collectionsList.forEach(collectionName -> {
                // Create or access the collection

                MongoCollection<Document> collection = database.getCollection(collectionName);

                // Read and parse the JSON file
                Gson gson = new Gson();
                String collectionPath = "./master-script/adapter-dev." + collectionName + ".json";
                try {
                    FileReader reader = new FileReader(collectionPath);


                    // Parse the JSON data into a list of Documents
                    Type listType = new TypeToken<ArrayList<Document>>() {
                    }.getType();
                    List<Document> documents = gson.fromJson(reader, listType);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX");

                    for (Document doc : documents) {
                        for (Map.Entry<String, Object> entry : doc.entrySet()) {
                            Object value = entry.getValue();

                            if (value instanceof List) {
                                List<?> list = (List<?>) value;
                                List<DBRef> dbRefs = new ArrayList<>();

                                // Check if each item in the list is a DBRef-like structure
                                for (Object item : list) {
                                    if (item instanceof LinkedTreeMap) {
                                        LinkedTreeMap subDoc = (LinkedTreeMap) item;

                                        // Check if it contains $ref and $id fields
                                        if (subDoc.containsKey("$ref") && subDoc.containsKey("$id")) {
                                            Object ref = subDoc.get("$ref");
                                            LinkedTreeMap idDoc = (LinkedTreeMap) subDoc.get("$id");

                                            if (idDoc != null && idDoc.containsKey("$oid")) {
                                                Object oid = idDoc.get("$oid");
                                                dbRefs.add(new DBRef(ref.toString(), new ObjectId(oid.toString())));  // Create DBRef
                                            }
                                        }
                                    }
                                }
                                // If we found DBRefs, replace the original list with DBRef list
                                if (!dbRefs.isEmpty()) {
                                    doc.put(entry.getKey(), dbRefs);  // Replace the list for the dynamic key
                                }
                            } else if (value instanceof LinkedTreeMap) {
                                LinkedTreeMap subDoc = (LinkedTreeMap) value;
                                if (subDoc.containsKey("$oid")) {
                                    Object idField = doc.get("_id");

                                    // Convert the $oid field to ObjectId
                                    if (idField instanceof LinkedTreeMap) {
                                        LinkedTreeMap idDoc = (LinkedTreeMap) idField;
                                        if (idDoc.containsKey("$oid")) {
                                            Object oid = idDoc.get("$oid");
                                            doc.put("_id", new ObjectId(oid.toString()));  // Replace with ObjectId
                                        }
                                    }
                                } else if (subDoc.containsKey("$date")) {
                                    String dateString = (String) ((Map) subDoc).get("$date");
                                    Date date = sdf.parse(dateString);
                                    doc.put(entry.getKey(), date);
                                }
                            }
                        }
                    }

                    // Insert documents into the collection
                    collection.insertMany(documents);
                    logger.info("Inserted Collection: {}", collectionName);
                } catch (Exception e) {
                    logger.error("Error while inserting collection: {}  {}",collectionName,e.getMessage());
                }
            });
        } catch (Exception e) {
            logger.info("Error while Creating mongo client: {}", e.getMessage());
        }
    }
}

