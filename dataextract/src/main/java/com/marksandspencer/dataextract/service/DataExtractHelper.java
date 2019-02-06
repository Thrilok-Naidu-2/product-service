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
		final Map<String, String> aciEnvironmentVariable = new HashMap<>();
		final DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatusByRequestUrl(assemblyRequest.getExtractName(), assemblyRequest.getUrl());
		aciEnvironmentVariable.put("username", databaseConfig.getUsername());
		aciEnvironmentVariable.put("password", databaseConfig.getPassword());
		aciEnvironmentVariable.put("database", databaseConfig.getDatabase());
		aciEnvironmentVariable.put("host", databaseConfig.getClusterUrl());
		aciEnvironmentVariable.put("collection", databaseConfig.getCollectionName());

		aciEnvironmentVariable.put("accountName", blobAccountConfig.getAccountName());
		aciEnvironmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
		aciEnvironmentVariable.put("blobName", dataExtractStatus.getBlobName() );
		aciEnvironmentVariable.put("containerName", blobAccountConfig.getContainerName(assemblyRequest.getExtractName()));
		aciEnvironmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName(assemblyRequest.getExtractName()));
		aciEnvironmentVariable.put("accessExpiryInHours", String.valueOf(blobAccountConfig.getAccessExpiryInHours(assemblyRequest.getExtractName())));
		aciEnvironmentVariable.put("zipBlobName", dataExtractStatus.getZippedBlobName() );
		aciEnvironmentVariable.put("defaultEndPoint", blobAccountConfig.getDefaultEndPoint());
		aciEnvironmentVariable.put("endPointSuffix", blobAccountConfig.getEndPointSuffix());
		aciEnvironmentVariable.put("extractUrl", dataExtractStatus.getExtractUrl());

        aciEnvironmentVariable.put("blobUrl", blobManagerHelper.getSharedAccessBlobUrl(dataExtractStatus));
        aciEnvironmentVariable.put("zippedBlobUrl", blobManagerHelper.getZippedSharedAccessBlobUrl(dataExtractStatus));
        aciEnvironmentVariable.put("eventHubSasKeyName", eventHubConfig.getSasKeyName());
        aciEnvironmentVariable.put("eventHubSasKey", eventHubConfig.getSasKey());
        aciEnvironmentVariable.put("eventHubName", eventHubConfig.getEventHubName());
        aciEnvironmentVariable.put("eventHubNameSpaceName", eventHubConfig.getNameSpaceName());
        aciEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventHubConfig.getCompletionEventConsumerGroup());

		aciEnvironmentVariable.put("statusId", statusId);
		aciEnvironmentVariable.put("transactionId", UUID.randomUUID().toString());
		aciEnvironmentVariable.put("query", assemblyRequest.getDbQuery());
		aciEnvironmentVariable.put("allowDiskUse", assemblyRequest.getAllowDiskUse());

		return aciEnvironmentVariable;
	}

}