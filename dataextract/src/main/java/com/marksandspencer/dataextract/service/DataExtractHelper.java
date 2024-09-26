package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.marksandspencer.utils.logging.LoggingConstants.SELECTED_MDC_KEYS_FOR_THREADS;


public class DataExtractHelper {

    private  DataExtractStatusHelper statusHelper;

    private BlobAccountConfig blobAccountConfig;

    private DatabaseConfig databaseConfig;

    private BlobManagerHelper blobManagerHelper;

    private KafkaConfig kafkaConfig;

    private String rootLogLevel;

    private String mnsLogLevel;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                             final BlobManagerHelper blobManagerHelper, KafkaConfig kafkaConfig, String rootLogLevel, String mnsLogLevel) {
        this.statusHelper = statusHelper;
        this.blobAccountConfig = blobAccountConfig;
        this.databaseConfig = databaseConfig;
        this.blobManagerHelper = blobManagerHelper;
        this.kafkaConfig = kafkaConfig;
        this.rootLogLevel = rootLogLevel;
        this.mnsLogLevel = mnsLogLevel;
    }

    /**
     * Creates EnvironmentVariables and populates environment variable to be passed to aci.
     *
     * @param productRequest Input productRequest.
     * @param statusId MongoId of product dataextractstatus.
     * @return EnvironmentVariables
     */
    public DynamicPodAppProperties populateDataExtractVariables(final ProductRequest productRequest, final String statusId, String transactionIdKey, String transactionId) {
        final DynamicPodAppProperties dynamicPodAppProperties = new DynamicPodAppProperties();
        dynamicPodAppProperties.setEnvironmentVariables(populateDataExtractEnvironmentVariables(productRequest, statusId, transactionIdKey, transactionId));
        return dynamicPodAppProperties;
    }

    /**
     * Populates a map of Kube Container Instance environment variable.
     *
     * @param productRequest Input productRequest.
     * @param statusId MongoId of product  dataextractstatus.
     * @return Map of  Enviroment variable.
     */
    public Map<String, String> populateDataExtractEnvironmentVariables(final ProductRequest productRequest, final String statusId, final String transactionIdKey, final String transactionId) {
        final Map<String, String> environmentVariable = new HashMap<>();
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productRequest.getExtractName(), productRequest.getUrl());
        environmentVariable.put("username", databaseConfig.getUsername());
        environmentVariable.put("password", databaseConfig.getPassword());
        environmentVariable.put("database", databaseConfig.getDatabase());
        environmentVariable.put("host", databaseConfig.getClusterUrl());
        if (dataExtractStatus.getExtractName().equals("deletedproducts")) {
            environmentVariable.put("collection", databaseConfig.getProductDeletedCollectionName());
        } else {
            environmentVariable.put("collection", databaseConfig.getCollectionName());
        }

        environmentVariable.put("logging.level.root", this.rootLogLevel);
        environmentVariable.put("logging.level.com.marksandspencer", this.mnsLogLevel);
        
        environmentVariable.put("dataExtractStatusCollection", databaseConfig.getDataExtractStatusCollectionName());
        environmentVariable.put("maxConnectionIdleTimeInMs", String.valueOf(databaseConfig.getMaxConnectionIdleTimeInMs()));
        environmentVariable.put("replicaSet", databaseConfig.getReplicaSet());
        environmentVariable.put("accountName", blobAccountConfig.getAccountName());
        environmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
        environmentVariable.put("blobName", dataExtractStatus.getBlobName());
        environmentVariable.put("containerName", blobAccountConfig.getContainerName(productRequest.getExtractName()));
        environmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName(productRequest.getExtractName()));
        environmentVariable.put("accessExpiryInHours", String.valueOf(blobAccountConfig.getAccessExpiryInHours(productRequest.getExtractName())));
        environmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName());
        environmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
        environmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
        environmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());

        environmentVariable.put("blobUrl", blobManagerHelper.getSharedAccessBlobUrl(dataExtractStatus));
        environmentVariable.put("zippedBlobUrl", blobManagerHelper.getZippedSharedAccessBlobUrl(dataExtractStatus));

        environmentVariable.put("loggingAppName", "product-dex-function");
        environmentVariable.put("statusId", statusId);

        environmentVariable.put(SELECTED_MDC_KEYS_FOR_THREADS, transactionIdKey);
        environmentVariable.put(transactionIdKey, transactionId);

        environmentVariable.put("query", productRequest.getDbQuery());
        environmentVariable.put("allowDiskUse", productRequest.getAllowDiskUse());

        environmentVariable.put("spring.kafka.bootstrap-servers", kafkaConfig.getBootstrapServers());
        environmentVariable.put("spring.kafka.producer.maxrequest-size", kafkaConfig.getMaxRequestSize());
        environmentVariable.put("spring.kafka.producer.acks", kafkaConfig.getAcknowledgement());
        environmentVariable.put("spring.kafka.listener.concurrency", kafkaConfig.getConcurrency());
        environmentVariable.put("kafkaeventhub.kafka.topic", kafkaConfig.getEventsTopic());
        environmentVariable.put("spring.kafka.properties.security.protocol", kafkaConfig.getSecurityProtocol());
        environmentVariable.put("spring.kafka.properties.sasl.mechanism", kafkaConfig.getSaslMechanism());
        environmentVariable.put("spring.kafka.properties.sasl.jaas.config", kafkaConfig.getJaasConfig());
        environmentVariable.put("spring.kafka.producer.key-serializer", kafkaConfig.getKeySerializer());
        environmentVariable.put("spring.kafka.producer.value-serializer", kafkaConfig.getValueSerializer());


        return environmentVariable;
    }

    private String populateTransactionId(DataExtractStatus dataExtractStatus) {
        var transactionId = Optional.ofNullable(dataExtractStatus)
                .map(DataExtractStatus::getTransactionId)
                .orElse(UUID.randomUUID().toString());
        logger.info("dex_transactionId : {}", transactionId);
        return transactionId;
    }
}
