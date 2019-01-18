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
public class BomExtractConfig {

	private static final String TEMP_FILE_PREFIX = "bom_products_";

	//This is a global name that needs to be unique across all services.
	//public static final String EXTRACT_STATUS_RECORD_NAME = "bomproduct";

	@Bean("bomExtractBlobContext")
	public DataExtractBlobContext bomExtractBlobContext(@Value("${storage.blob.resourceContext.fullProductExtract.blobName}") String blobName,
														  @Value("${storage.blob.resourceContext.fullProductExtract.storageAccessPolicyName}") String storageAccessPolicyName,
														  @Value("${storage.blob.resourceContext.fullProductExtract.containerName}") String containerName,
														  CommonProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("bomExtractZippedBlobContext")
	public DataExtractBlobContext bomExtractZippedBlobContext(@Value("${storage.blob.resourceContext.fullProductExtract.blobNameZipped}") String blobName,
																@Value("${storage.blob.resourceContext.fullProductExtract.storageAccessPolicyName}") String storageAccessPolicyName,
																@Value("${storage.blob.resourceContext.fullProductExtract.containerName}") String containerName,
																CommonProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("bomExtractBlobManager")
	public BlobManager bomExtractBlobManager(CloudBlobService cloudBlobService, @Qualifier("bomExtractBlobContext") BlobContext bomExtractBlobContext) {
		return new BlobManager(cloudBlobService, bomExtractBlobContext);
	}

	@Bean("bomExtractZippedBlobManager")
	public BlobManager bomExtractZippedBlobManager(CloudBlobService cloudBlobService, @Qualifier("bomExtractZippedBlobContext") BlobContext bomExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, bomExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils bomExtractDataExtractTimeUtils(CommonProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils bomExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder fullExtractResponseBuilder(DataExtractTimeUtils bomExtractDataExtractTimeUtils,
													   @Qualifier("bomExtractBlobManager") BlobManager bomExtractBlobManager,
													   @Qualifier("bomExtractZippedBlobManager") BlobManager bomExtractZippedBlobManager,
													  BlobManagerHelper blobManagerHelper) {
		return new ResponseBuilder(bomExtractDataExtractTimeUtils, bomExtractBlobManager, bomExtractZippedBlobManager, blobManagerHelper);
	}

	@Bean
	public DataExtractStatusHelper bomExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils bomExtractDataExtractTimeUtils,
			final CommonProcessingConfig bomExtractProcessingConfig) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, bomExtractDataExtractTimeUtils, bomExtractProcessingConfig);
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
	public DataExtractService fullDataExtractService(

			@Qualifier("bomExtractDataExtractStatusHelper") final DataExtractStatusHelper bomExtractDataExtractStatusHelper,
			final KubernetesPodService kubernetesPodService,
			final DataExtractHelper bomdataExtractHelper, final KubernetesParameters kubernetesParameters) {
		return new DataExtractServiceImpl(bomExtractDataExtractStatusHelper, kubernetesPodService, bomdataExtractHelper,
				kubernetesParameters);
	}

	/*@Bean
	public BlobManagerHelper bomBlobManagerHelper(final CommonProcessingConfig processingConfig) {
		return new BlobManagerHelper(processingConfig);
	}
*/
	@Bean
	public DataExtractHelper bomdataExtractHelper(final DataExtractStatusHelper bomExtractDataExtractStatusHelper,
											   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
											   final EventHubConfig eventHubConfig,
											   final BlobManagerHelper bomBlobManagerHelper) {
		return new DataExtractHelper(bomExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, bomBlobManagerHelper);
	}




}
