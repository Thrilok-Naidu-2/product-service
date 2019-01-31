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
public class ProductExtractConfig {

	private static final String TEMP_FILE_PREFIX = "bom_products_";

	@Bean("productExtractBlobContext")
	public DataExtractBlobContext productExtractBlobContext(@Value("${storage.blob.resourceContext.productExtract.blobName}") String blobName,
														  @Value("${storage.blob.resourceContext.productExtract.storageAccessPolicyName}") String storageAccessPolicyName,
														  @Value("${storage.blob.resourceContext.productExtract.containerName}") String containerName,
														  CommonProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("productExtractZippedBlobContext")
	public DataExtractBlobContext productExtractZippedBlobContext(@Value("${storage.blob.resourceContext.productExtract.blobNameZipped}") String blobName,
																@Value("${storage.blob.resourceContext.productExtract.storageAccessPolicyName}") String storageAccessPolicyName,
																@Value("${storage.blob.resourceContext.productExtract.containerName}") String containerName,
																CommonProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("productExtractBlobManager")
	public BlobManager productExtractBlobManager(CloudBlobService cloudBlobService, @Qualifier("productExtractBlobContext") BlobContext productExtractBlobContext) {
		return new BlobManager(cloudBlobService, productExtractBlobContext);
	}

	@Bean("productExtractZippedBlobManager")
	public BlobManager productExtractZippedBlobManager(CloudBlobService cloudBlobService, @Qualifier("productExtractZippedBlobContext") BlobContext productExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, productExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils productExtractDataExtractTimeUtils(CommonProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils productExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder productExtractResponseBuilder(DataExtractTimeUtils productExtractDataExtractTimeUtils,
													   @Qualifier("productExtractBlobManager") BlobManager productExtractBlobManager,
													   @Qualifier("productExtractZippedBlobManager") BlobManager productExtractZippedBlobManager,
													  BlobManagerHelper blobManagerHelper) {
		return new ResponseBuilder(productExtractDataExtractTimeUtils, productExtractBlobManager, productExtractZippedBlobManager, blobManagerHelper);
	}

	@Bean
	public DataExtractStatusHelper productExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils productExtractDataExtractTimeUtils,
			final CommonProcessingConfig processingConfig) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, productExtractDataExtractTimeUtils, processingConfig);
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
	public DataExtractService productDataExtractService(

			@Qualifier("productExtractDataExtractStatusHelper") final DataExtractStatusHelper productExtractDataExtractStatusHelper,
			final KubernetesPodService kubernetesPodService,
			final DataExtractHelper productdataExtractHelper, final KubernetesParameters kubernetesParameters) {
		return new DataExtractServiceImpl(productExtractDataExtractStatusHelper, kubernetesPodService, productdataExtractHelper,
				kubernetesParameters);
	}

	@Bean
	public DataExtractHelper productdataExtractHelper(final DataExtractStatusHelper productExtractDataExtractStatusHelper,
											   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
											   final EventHubConfig eventHubConfig,
											   final BlobManagerHelper productBlobManagerHelper) {
		return new DataExtractHelper(productExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, productBlobManagerHelper);
	}




}
