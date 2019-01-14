package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;

import com.marksandspencer.dataextract.helper.BlobManagerHelper;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.ProductRequestBuilder;

import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import com.marksandspencer.dataextract.service.DataExtractHelper;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;

import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;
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
	public static final String EXTRACT_STATUS_RECORD_NAME = "bomproduct";

	@Bean("bomExtractBlobContext")
	public DataExtractBlobContext bomExtractBlobContext(@Value("${storage.blob.resourceContext.bomExtract.blobName}") String blobName,
														  @Value("${storage.blob.resourceContext.bomExtract.storageAccessPolicyName}") String storageAccessPolicyName,
														  @Value("${storage.blob.resourceContext.bomExtract.containerName}") String containerName,
														  BomExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("bomExtractZippedBlobContext")
	public DataExtractBlobContext bomExtractZippedBlobContext(@Value("${storage.blob.resourceContext.bomExtract.blobNameZipped}") String blobName,
																@Value("${storage.blob.resourceContext.bomExtract.storageAccessPolicyName}") String storageAccessPolicyName,
																@Value("${storage.blob.resourceContext.bomExtract.containerName}") String containerName,
																BomExtractProcessingConfig processingConfig) {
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
	public DataExtractTimeUtils bomExtractDataExtractTimeUtils(BomExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils bomExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder bomExtractResponseBuilder(DataExtractTimeUtils bomExtractDataExtractTimeUtils,
													   @Qualifier("bomExtractBlobManager") BlobManager bomExtractBlobManager,
													   @Qualifier("bomExtractZippedBlobManager") BlobManager bomExtractZippedBlobManager) {
		return new ResponseBuilder(bomExtractDataExtractTimeUtils, bomExtractBlobManager, bomExtractZippedBlobManager);
	}

	@Bean
	public DataExtractStatusHelper bomExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils bomExtractDataExtractTimeUtils,
			final BomExtractProcessingConfig bomExtractProcessingConfig) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, bomExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME, bomExtractProcessingConfig);
	}

	@Bean
	public FailSafeProcessor bomExtractFailSafeProcessor(BomExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper bomExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper bomExtractDataExtractStatusHelper,
			FailSafeProcessor bomExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(bomExtractDataExtractStatusHelper, bomExtractFailSafeProcessor);
	}

	@Bean
	public ProductQueryHelper productQueryHelper() {
		return new ProductQueryHelper();
	}

	@Bean
	public ProductRequestBuilder productRequestBuilder(ProductQueryHelper productQueryHelper) {
		return new ProductRequestBuilder(productQueryHelper);
	}

	/*@Bean
	public Chunker<ProductWithBom> bomExtractChunker(BomExtractQueries dataExtractQueries, BomExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<ProductWithBom> bomExtractChunkExtractor(BomExtractQueries dataExtractQueries, DataExtractUtils bomExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, bomExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<ProductWithBom> bomExtractFailSafeChunkExtractor(ChunkExtractor<ProductWithBom> bomExtractChunkExtractor, FailSafeProcessor bomExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(bomExtractChunkExtractor, bomExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<ProductWithBom> bomExtractChunkedAsyncExtractor(
			@Qualifier("bomExtractBlobManager")
					BlobManager bomExtractBlobManager,
			@Qualifier("bomExtractZippedBlobManager")
					BlobManager bomExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper bomExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils bomExtractDataExtractUtils,
			Chunker<ProductWithBom> bomExtractChunker,
			FailSafeChunkExtractor<ProductWithBom> bomExtractFailSafeChunkExtractor,
			BomExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(bomExtractBlobManager, bomExtractZippedBlobManager, bomExtractFailSafeDataExtractStatusHelper, bomExtractDataExtractUtils, bomExtractChunker, bomExtractFailSafeChunkExtractor, processingConfig);
	}
*/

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

/*	@Bean
	public DataExtractService bomExtractDataExtractService(
			DataExtractStatusHelper bomExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<ProductWithBom> bomExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(bomExtractDataExtractStatusHelper, bomExtractChunkedAsyncExtractor);
	}*/

	@Bean
	public DataExtractService bomExtractDataExtractService(

			@Qualifier("bomExtractDataExtractStatusHelper") final DataExtractStatusHelper bomExtractDataExtractStatusHelper,
			final KubernetesPodService kubernetesPodService,
			final DataExtractHelper bomdataExtractHelper, final KubernetesParameters kubernetesParameters) {
		return new DataExtractServiceImpl(bomExtractDataExtractStatusHelper, kubernetesPodService, bomdataExtractHelper,
				kubernetesParameters);
	}

	@Bean
	public BlobManagerHelper bomBlobManagerHelper(final CommonProcessingConfig processingConfig) {
		return new BlobManagerHelper(processingConfig);
	}

	@Bean
	public DataExtractHelper bomdataExtractHelper(final DataExtractStatusHelper bomExtractDataExtractStatusHelper,
											   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
											   final EventHubConfig eventHubConfig,
											   final BlobManagerHelper bomBlobManagerHelper) {
		return new DataExtractHelper(bomExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, bomBlobManagerHelper);
	}




}
