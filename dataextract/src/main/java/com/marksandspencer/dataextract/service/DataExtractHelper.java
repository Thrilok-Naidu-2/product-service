package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.utils.serverless.domain.DataExtractVariables;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class DataExtractHelper {

	private  DataExtractStatusHelper statusHelper;

	private BlobAccountConfig blobAccountConfig;

	private DatabaseConfig databaseConfig;

	private BlobManagerHelper blobManagerHelper;

	private EventHubConfig eventHubConfig;

	public DataExtractHelper(final DataExtractStatusHelper statusHelper, final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig, final EventHubConfig eventHubConfig,
							 final BlobManagerHelper blobManagerHelper) {
		this.statusHelper = statusHelper ;
		this.blobAccountConfig = blobAccountConfig;
		this.databaseConfig = databaseConfig;
		this.blobManagerHelper = blobManagerHelper;
		this.eventHubConfig = eventHubConfig;
	}

	/** Creates AciVariables and populates environment variable to be passed to aci.
	 * @param assemblyRequest Input assemblyRequest.
	 * @param statusId MongoId of product assembly dataextractstatus.
	 * @return AciVariables
	 */
	public DataExtractVariables populateDataExtractVariables(final ProductRequest assemblyRequest, final String statusId) {
		final DataExtractVariables dxVariables = new DataExtractVariables();
		dxVariables.setEnvironmentVariables(populateDataExtractEnvironmentVariables(assemblyRequest, statusId));
		return dxVariables;
	}

	/** Populates a map of Azure Container Instance environment variable.
	 * @param assemblyRequest Input assemblyRequest.
	 * @param statusId MongoId of product assembly dataextractstatus.
	 * @return Map of Aci Enviroment variable.
	 */
	public Map<String, String> populateDataExtractEnvironmentVariables(final ProductRequest assemblyRequest , final String statusId) {
		final Map<String, String> environmentVariable = new HashMap<>();
		final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(assemblyRequest.getExtractName(), assemblyRequest.getUrl());
		environmentVariable.put("username", databaseConfig.getUsername());
		environmentVariable.put("password", databaseConfig.getPassword());
		environmentVariable.put("database", databaseConfig.getDatabase());
		environmentVariable.put("host", databaseConfig.getClusterUrl());
		environmentVariable.put("collection", databaseConfig.getCollectionName());

		environmentVariable.put("accountName", blobAccountConfig.getAccountName());
		environmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
		environmentVariable.put("blobName", dataExtractStatus.getBlobName() );
		environmentVariable.put("containerName", blobAccountConfig.getContainerName(assemblyRequest.getExtractName()));
		environmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName(assemblyRequest.getExtractName()));
		environmentVariable.put("accessExpiryInHours", String.valueOf(blobAccountConfig.getAccessExpiryInHours(assemblyRequest.getExtractName())));
		environmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
		environmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
		environmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
		environmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());

        environmentVariable.put("blobUrl", blobManagerHelper.getSharedAccessBlobUrl(dataExtractStatus));
        environmentVariable.put("zippedBlobUrl", blobManagerHelper.getZippedSharedAccessBlobUrl(dataExtractStatus));
        environmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
        environmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
        environmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
        environmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
        environmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

		environmentVariable.put("statusId", statusId);
		environmentVariable.put("transactionId", UUID.randomUUID().toString());
		environmentVariable.put("query", assemblyRequest.getDbQuery());
		environmentVariable.put("allowDiskUse", assemblyRequest.getAllowDiskUse());

		return environmentVariable;
	}

}