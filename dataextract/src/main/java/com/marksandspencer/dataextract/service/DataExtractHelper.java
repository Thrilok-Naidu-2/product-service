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

	/** Creates EnvironmentVariables and populates environment variable to be passed to aci.
	 * @param productRequest Input productRequest.
	 * @param statusId MongoId of product dataextractstatus.
	 * @return EnvironmentVariables
	 */
	public DataExtractVariables populateDataExtractVariables(final ProductRequest productRequest, final String statusId) {
		final DataExtractVariables dxVariables = new DataExtractVariables();
		dxVariables.setEnvironmentVariables(populateDataExtractEnvironmentVariables(productRequest, statusId));
		return dxVariables;
	}

	/** Populates a map of Kube Container Instance environment variable.
	 * @param productRequest Input productRequest.
	 * @param statusId MongoId of product  dataextractstatus.
	 * @return Map of  Enviroment variable.
	 */
	public Map<String, String> populateDataExtractEnvironmentVariables(final ProductRequest productRequest , final String statusId) {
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
		environmentVariable.put("accountName", blobAccountConfig.getAccountName());
		environmentVariable.put("accountKey", blobAccountConfig.getAccountKey());
		environmentVariable.put("blobName", dataExtractStatus.getBlobName() );
		environmentVariable.put("containerName", blobAccountConfig.getContainerName(productRequest.getExtractName()));
		environmentVariable.put("storageAccessPolicyName", blobAccountConfig.getStorageAccessPolicyName(productRequest.getExtractName()));
		environmentVariable.put("accessExpiryInHours", String.valueOf(blobAccountConfig.getAccessExpiryInHours(productRequest.getExtractName())));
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
		environmentVariable.put("query", productRequest.getDbQuery());
		environmentVariable.put("allowDiskUse", productRequest.getAllowDiskUse());

		return environmentVariable;
	}

}