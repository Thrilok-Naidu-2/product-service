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
public class ProductDeletedExtractConfig {

	private static final String TEMP_FILE_PREFIX = "deleted_products_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "deletedproducts";

	@Bean("deletedProductsExtractBlobContext")
	public DataExtractBlobContext deletedProductsExtractBlobContext(@Value("${storage.blob.resourceContext.productDeletedExtract.blobName}") String blobName,
														  @Value("${storage.blob.resourceContext.productDeletedExtract.storageAccessPolicyName}") String storageAccessPolicyName,
														  @Value("${storage.blob.resourceContext.productDeletedExtract.containerName}") String containerName,
														  ProductDeletedExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("deletedProductsExtractZippedBlobContext")
	public DataExtractBlobContext deletedProductsExtractZippedBlobContext(@Value("${storage.blob.resourceContext.productDeletedExtract.blobNameZipped}") String blobName,
																@Value("${storage.blob.resourceContext.productDeletedExtract.storageAccessPolicyName}") String storageAccessPolicyName,
																@Value("${storage.blob.resourceContext.productDeletedExtract.containerName}") String containerName,
																ProductDeletedExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("deletedProductsExtractBlobManager")
	public BlobManager deletedProductsExtractBlobManager(CloudBlobService cloudBlobService,
											   @Qualifier("deletedProductsExtractBlobContext") BlobContext deletedProductsExtractBlobContext) {
		return new BlobManager(cloudBlobService, deletedProductsExtractBlobContext);
	}

	@Bean("deletedProductsExtractZippedBlobManager")
	public BlobManager deletedProductsExtractZippedBlobManager(CloudBlobService cloudBlobService,
													 @Qualifier("deletedProductsExtractZippedBlobContext") BlobContext deletedProductsExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, deletedProductsExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils deletedProductsExtractDataExtractTimeUtils(ProductDeletedExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils deletedProductsExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder deletedProductsResponseBuilder(DataExtractTimeUtils deletedProductsExtractDataExtractTimeUtils,
													   @Qualifier("deletedProductsExtractBlobManager") BlobManager deletedProductsExtractBlobManager,
													   @Qualifier("deletedProductsExtractZippedBlobManager") BlobManager deletedProductsExtractZippedBlobManager) {
		return new ResponseBuilder(deletedProductsExtractDataExtractTimeUtils, deletedProductsExtractBlobManager, deletedProductsExtractZippedBlobManager);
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
	public DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils deletedProductsExtractDataExtractTimeUtils,
			final BomExtractProcessingConfig bomExtractProcessingConfig
	) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, deletedProductsExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME, bomExtractProcessingConfig);
	}

	@Bean
	public DataExtractService deletedProductsDataExtractService(

			@Qualifier("dataExtractStatusHelper") final DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
			final KubernetesPodService kubernetesPodService,
			final DataExtractHelper productDeletedExtractDataExtractHelper, final KubernetesParameters kubernetesParameters) {
		return new DataExtractServiceImpl(deletedProductsExtractDataExtractStatusHelper, kubernetesPodService, productDeletedExtractDataExtractHelper,
				kubernetesParameters);
	}

	@Bean
	public BlobManagerHelper productDeletedBlobManagerHelper(final CommonProcessingConfig processingConfig) {
		return new BlobManagerHelper(processingConfig);
	}

//	@Bean
//	public FailSafeProcessor deletedProductsExtractFailSafeProcessor(ProductDeletedExtractProcessingConfig processingConfig) {
//		return new FailSafeProcessor(processingConfig);
//	}
//
//	@Bean
//	public FailSafeDataExtractStatusHelper deletedProductsExtractFailSafeDataExtractStatusHelper(
//			DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
//			FailSafeProcessor deletedProductsExtractFailSafeProcessor) {
//
//		return new FailSafeDataExtractStatusHelper(deletedProductsExtractDataExtractStatusHelper, deletedProductsExtractFailSafeProcessor);
//	}
//
//	@Bean
//	public Chunker<ProductDeleted> deletedProductsExtractChunker(ProductDeletedExtractQueries productDeletedExtractQueries, ProductDeletedExtractProcessingConfig processingConfig) {
//		return new Chunker<>(productDeletedExtractQueries, processingConfig);
//	}
//
//	@Bean
//	public ChunkExtractor<ProductDeleted> deletedProductsExtractChunkExtractor(ProductDeletedExtractQueries dataExtractQueries, DataExtractUtils deletedProductsExtractDataExtractUtils) {
//		return new ChunkExtractor<>(dataExtractQueries, deletedProductsExtractDataExtractUtils);
//	}
//
//	@Bean
//	public FailSafeChunkExtractor<ProductDeleted> deletedProductsExtractFailSafeChunkExtractor(ChunkExtractor<ProductDeleted> deletedProductsExtractChunkExtractor, FailSafeProcessor deletedProductsExtractFailSafeProcessor) {
//		return new FailSafeChunkExtractor<>(deletedProductsExtractChunkExtractor, deletedProductsExtractFailSafeProcessor);
//	}
//
//	@Bean
//	public ChunkedAsyncExtractor<ProductDeleted> deletedProductsExtractChunkedAsyncExtractor(
//			@Qualifier("deletedProductsExtractBlobManager") BlobManager deletedProductsExtractBlobManager,
//			@Qualifier("deletedProductsExtractZippedBlobManager") BlobManager deletedProductsExtractZippedBlobManager,
//			@Qualifier("deletedProductsExtractFailSafeDataExtractStatusHelper") FailSafeDataExtractStatusHelper failSafeDataExtractStatusHelper,
//			DataExtractUtils deletedProductsExtractDataExtractUtils,
//			Chunker<ProductDeleted> deletedProductsExtractChunker,
//			FailSafeChunkExtractor<ProductDeleted> deletedProductsExtractFailSafeChunkExtractor,
//			ProductDeletedExtractProcessingConfig processingConfig) {
//		return new ChunkedAsyncExtractor<>(deletedProductsExtractBlobManager, deletedProductsExtractZippedBlobManager, failSafeDataExtractStatusHelper, deletedProductsExtractDataExtractUtils, deletedProductsExtractChunker, deletedProductsExtractFailSafeChunkExtractor, processingConfig);
//	}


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

/*	@Bean("deletedProductsDataExtractService")
	public DataExtractService deletedProductsDataExtractService(
			DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<ProductDeleted> deletedProductsExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(deletedProductsExtractDataExtractStatusHelper, deletedProductsExtractChunkedAsyncExtractor);
	}*/


	@Bean
	public DataExtractHelper productDeletedExtractDataExtractHelper(final DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
											   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
											   final EventHubConfig eventHubConfig,
											   final BlobManagerHelper blobManagerHelper) {
		return new DataExtractHelper(deletedProductsExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, blobManagerHelper);
	}


}
