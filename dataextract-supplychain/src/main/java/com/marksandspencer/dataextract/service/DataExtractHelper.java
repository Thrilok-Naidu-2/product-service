package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ApplicationConfig;
import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.KafkaConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.helper.ParallelDataExtractUtils;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DataExtractHelper {

    private DataExtractStatusHelper statusHelper;

    private DatabaseConfig databaseConfig;

    private ApplicationConfig applicationConfig;

    private BlobAccountConfig blobAccountConfig;

    private EventHubConfig eventHubConfig;

    private KafkaConfig kafkaConfig;

    private ParallelDataExtractUtils parallelDataExtractUtils;


    public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig, final EventHubConfig eventHubConfig,
                             final ApplicationConfig applicationConfig, final ParallelDataExtractUtils parallelDataExtractUtils, KafkaConfig kafkaConfig) {
        this.statusHelper = statusHelper;
        this.blobAccountConfig = blobAccountConfig;
        this.databaseConfig = databaseConfig;
        this.parallelDataExtractUtils = parallelDataExtractUtils;
        this.applicationConfig = applicationConfig;
        this.eventHubConfig = eventHubConfig;
        this.kafkaConfig = kafkaConfig;
    }

    /**
     * Creates DataExtractVariables.
     *
     * @param productRequest productRequest
     * @param statusId statusId
     * @return dxVariables
     */
    public DataExtractVariables populateDataExtractVariables(final ProductRequest productRequest, final String statusId) {
        final DataExtractVariables dxVariables = new DataExtractVariables();
        dxVariables.setEnvironmentVariables(populateDataExtractEnvironmentVariables(productRequest, statusId));
        return dxVariables;
    }

    /**
     * Populates a map of kubernetes environment variable.
     *
     * @param productRequest productRequest
     * @param statusId statusId
     * @return kubeEnvironmentVariable
     */
    public Map<String, String> populateDataExtractEnvironmentVariables(final ProductRequest productRequest, final String statusId) {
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

        kubeEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
        kubeEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
        kubeEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
        kubeEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
        kubeEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

        kubeEnvironmentVariable.put("bootstrapServers", kafkaConfig.getBootstrapServer());
        kubeEnvironmentVariable.put("maxRequestSize", kafkaConfig.getMaxRequestSize());
        kubeEnvironmentVariable.put("acknowledgement", kafkaConfig.getAcknowledgement());
        kubeEnvironmentVariable.put("concurrency", kafkaConfig.getConcurrency());
        kubeEnvironmentVariable.put("topic", kafkaConfig.getEventsTopic());

        kubeEnvironmentVariable.put("statusId", statusId);
        kubeEnvironmentVariable.put("transactionId", UUID.randomUUID().toString());
        kubeEnvironmentVariable.put("query", productRequest.getDbQuery());
        kubeEnvironmentVariable.put("allowDiskUse", productRequest.getAllowDiskUse());

        kubeEnvironmentVariable.put("securityProtocol", kafkaConfig.getSecurityProtocol());
        kubeEnvironmentVariable.put("saslMechanism", kafkaConfig.getSaslMechanism());
        kubeEnvironmentVariable.put("jaasConfig", kafkaConfig.getJaasConfig());

        return kubeEnvironmentVariable;
    }

}
