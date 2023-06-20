package com.marksandspencer.dataextract.service;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import com.marksandspencer.dataextract.configuration.ApplicationConfig;
import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DynamicPodAppProperties;

import java.util.HashMap;
import java.util.Map;

import static com.marksandspencer.utils.logging.LoggingConstants.SELECTED_MDC_KEYS_FOR_THREADS;

public class DataExtractHelper {

    private final DataExtractStatusHelper statusHelper;

    private final DatabaseConfig databaseConfig;

    private final ApplicationConfig applicationConfig;

    private final BlobAccountConfig blobAccountConfig;

    private final KafkaConfig kafkaConfig;

    private final ParallelDataExtractUtils parallelDataExtractUtils;


    public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
                             final ApplicationConfig applicationConfig, final ParallelDataExtractUtils parallelDataExtractUtils, KafkaConfig kafkaConfig) {
        this.statusHelper = statusHelper;
        this.blobAccountConfig = blobAccountConfig;
        this.databaseConfig = databaseConfig;
        this.parallelDataExtractUtils = parallelDataExtractUtils;
        this.applicationConfig = applicationConfig;
        this.kafkaConfig = kafkaConfig;
    }

    /**
     * Creates DataExtractVariables.
     *
     * @param productRequest productRequest
     * @param statusId statusId
     * @return dxVariables
     */
    public DynamicPodAppProperties populateDataExtractVariables(final ProductRequest productRequest, final String statusId, final String transactionIdKey, final String transactionId) {
        final DynamicPodAppProperties dxVariables = new DynamicPodAppProperties();
        dxVariables.setEnvironmentVariables(populateDataExtractEnvironmentVariables(productRequest, statusId, transactionIdKey, transactionId));
        return dxVariables;
    }

    /**
     * Populates a map of kubernetes environment variable.
     *
     * @param productRequest productRequest
     * @param statusId statusId
     * @return kubeEnvironmentVariable
     */
    public Map<String, String> populateDataExtractEnvironmentVariables(final ProductRequest productRequest, final String statusId, final String transactionIdKey, final String transactionId) {
        final Map<String, String> kubeEnvironmentVariable = new HashMap<>();
        final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(productRequest.getUrl());
        kubeEnvironmentVariable.put("username", databaseConfig.getUsername());
        kubeEnvironmentVariable.put("password", databaseConfig.getPassword());
        kubeEnvironmentVariable.put("database", databaseConfig.getDatabase());
        kubeEnvironmentVariable.put("replicaSet", databaseConfig.getReplicaSet());
        kubeEnvironmentVariable.put("host", databaseConfig.getClusterUrl());
        kubeEnvironmentVariable.put("collection", applicationConfig.getCollectionName());
        kubeEnvironmentVariable.put("dataExtractStatusCollection", databaseConfig.getDataExtractStatusCollectionName());
        kubeEnvironmentVariable.put("maxConnectionIdleTimeInMs", String.valueOf(databaseConfig.getMaxConnectionIdleTimeInMs()));

        kubeEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
        kubeEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
        kubeEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName());
        kubeEnvironmentVariable.put("containerName", parallelDataExtractUtils.getContainerName(productRequest.getExtractType()));
        kubeEnvironmentVariable.put("storageAccessPolicyName", parallelDataExtractUtils.getStorageAccessPolicyName(productRequest.getExtractType()));
        kubeEnvironmentVariable.put("accessExpiryInHours", Integer.toString(parallelDataExtractUtils.getExtractInterval(productRequest.getExtractType())));
        kubeEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName());
        kubeEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
        kubeEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
        kubeEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());
        kubeEnvironmentVariable.put("blobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getBlobName(), productRequest.getExtractType()));
        kubeEnvironmentVariable.put("zippedBlobUrl", parallelDataExtractUtils.getSharedAccessUrl(dataExtractStatus.getZippedBlobName(), productRequest.getExtractType()));

        kubeEnvironmentVariable.put("kafkaeventhub.kafka.topic", kafkaConfig.getEventsTopic());
        kubeEnvironmentVariable.put("spring.kafka.bootstrapServers", kafkaConfig.getBootstrapServers());
        kubeEnvironmentVariable.put("spring.kafka.producer.maxrequest-size", kafkaConfig.getMaxRequestSize());
        kubeEnvironmentVariable.put("spring.kafka.producer.acks", kafkaConfig.getAcknowledgement());
        kubeEnvironmentVariable.put("spring.kafka.listener.concurrency", kafkaConfig.getConcurrency());
        kubeEnvironmentVariable.put("spring.kafka.properties.security.protocol", kafkaConfig.getSecurityProtocol());
        kubeEnvironmentVariable.put("spring.kafka.properties.sasl.mechanism", kafkaConfig.getSaslMechanism());
        kubeEnvironmentVariable.put("spring.kafka.properties.sasl.jaas.config", kafkaConfig.getJaasConfig());

        kubeEnvironmentVariable.put("loggingAppName", "product-dex-supplyChain-function");
        kubeEnvironmentVariable.put("statusId", statusId);

        kubeEnvironmentVariable.put(SELECTED_MDC_KEYS_FOR_THREADS, transactionIdKey);
        kubeEnvironmentVariable.put(transactionIdKey, transactionId);

        kubeEnvironmentVariable.put("query", productRequest.getDbQuery());
        kubeEnvironmentVariable.put("allowDiskUse", productRequest.getAllowDiskUse());

        kubeEnvironmentVariable.put("spring.kafka.producer.key-serializer", kafkaConfig.getKeySerializer());
        kubeEnvironmentVariable.put("spring.kafka.producer.value-serializer", kafkaConfig.getValueSerializer());
        return kubeEnvironmentVariable;
    }

}
