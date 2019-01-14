package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;

import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;

import com.marksandspencer.dataextract.helper.ProductRequestBuilder;

import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.ProductQueryHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.utils.serverless.domain.KubernetesParameters;
import com.marksandspencer.utils.serverless.helper.KubernetesHelper;
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CandhExtractConfig {

	private static final String TEMP_FILE_PREFIX = "candh_products_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "candhproduct";

	@Bean("candhExtractBlobContext")
	public DataExtractBlobContext candhExtractBlobContext(@Value("${storage.blob.resourceContext.candhExtract.blobName}") String blobName,
											  			@Value("${storage.blob.resourceContext.candhExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.candhExtract.containerName}") String containerName,
											  			CandhExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("candhExtractZippedBlobContext")
	public DataExtractBlobContext candhExtractZippedBlobContext(@Value("${storage.blob.resourceContext.candhExtract.blobNameZipped}") String blobName,
	                                                      @Value("${storage.blob.resourceContext.candhExtract.storageAccessPolicyName}") String storageAccessPolicyName,
	                                                      @Value("${storage.blob.resourceContext.candhExtract.containerName}") String containerName,
	                                                      CandhExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("candhExtractBlobManager")
	public BlobManager candhExtractBlobManager(CloudBlobService cloudBlobService, @Qualifier("candhExtractBlobContext") BlobContext candhExtractBlobContext) {
		return new BlobManager(cloudBlobService, candhExtractBlobContext);
	}

	@Bean("candhExtractZippedBlobManager")
	public BlobManager candhExtractZippedBlobManager(CloudBlobService cloudBlobService, @Qualifier("candhExtractZippedBlobContext") BlobContext candhExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, candhExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils candhExtractDataExtractTimeUtils(CandhExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils candhExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder candhExtractResponseBuilder(DataExtractTimeUtils candhExtractDataExtractTimeUtils,
	                                                   @Qualifier("candhExtractBlobManager") BlobManager candhExtractBlobManager,
	                                                   @Qualifier("candhExtractZippedBlobManager") BlobManager candhExtractZippedBlobManager) {
		return new ResponseBuilder(candhExtractDataExtractTimeUtils, candhExtractBlobManager, candhExtractZippedBlobManager);
	}

	@Bean
	public ProductQueryHelper productQueryHelper() {
		return new ProductQueryHelper();
	}

	@Bean
	public ProductRequestBuilder productRequestBuilder(ProductQueryHelper productQueryHelper) {
		return new ProductRequestBuilder(productQueryHelper);
	}

	@Bean
	public DataExtractStatusHelper candhExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils candhExtractDataExtractTimeUtils,
			final BomExtractProcessingConfig bomExtractProcessingConfig) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, candhExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME, bomExtractProcessingConfig);
	}

	@Bean
	public DataExtractService candhExtractDataExtractService(

			@Qualifier("candhDataExtractStatusHelper") final DataExtractStatusHelper candhDataExtractStatusHelper,
			final KubernetesPodService kubernetesPodService,
			final DataExtractHelper candhExtractDataExtractHelper, final KubernetesParameters kubernetesParameters) {
		return new DataExtractServiceImpl(candhDataExtractStatusHelper, kubernetesPodService, candhExtractDataExtractHelper,
				kubernetesParameters);
	}


	@Bean
	public KubernetesParameters kubernetesParameters(@Value("${dataextract.kubernetes.configFileName}") final String configFileName, @Value("${dataextract.kubernetes.podName}") final String podName,
													 @Value("${dataextract.kubernetes.namespace}") final String namespace, @Value("${dataextract.kubernetes.service}") final String service,
													 @Value("${dataextract.kubernetes.image}") final String image, @Value("${dataextract.kubernetes.configFileLocation}") final String configFileLocation) {
		return new KubernetesParameters(configFileName, podName, namespace, service, image, configFileLocation);
	}

	@Bean
	public KubernetesPodService kubernetesPodService(final KubernetesHelper kubernetesHelper) {
		return new KubernetesPodService(kubernetesHelper);
	}

	@Bean
	public KubernetesHelper kubernetesHelper() {
		return new KubernetesHelper();
	}

	@Bean
	public BlobManagerHelper candhBlobManagerHelper(final CommonProcessingConfig processingConfig) {
		return new BlobManagerHelper(processingConfig);
	}


	@Bean
	public DataExtractHelper candhExtractDataExtractHelper(final DataExtractStatusHelper candhExtractDataExtractStatusHelper,
										   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
										   final EventHubConfig eventHubConfig,
											   final BlobManagerHelper candhBlobManagerHelper) {
		return new DataExtractHelper(candhExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, candhBlobManagerHelper);
	}

}
