package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.deletedupc.ProductDeleted;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductDeletedExtractQueries;
import com.marksandspencer.dataextract.service.ChunkExtractor;
import com.marksandspencer.dataextract.service.ChunkedAsyncExtractor;
import com.marksandspencer.dataextract.service.Chunker;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.FailSafeChunkExtractor;
import com.marksandspencer.dataextract.service.FailSafeDataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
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
	public DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils deletedProductsExtractDataExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, deletedProductsExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public FailSafeProcessor deletedProductsExtractFailSafeProcessor(ProductDeletedExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper deletedProductsExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
			FailSafeProcessor deletedProductsExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(deletedProductsExtractDataExtractStatusHelper, deletedProductsExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<ProductDeleted> deletedProductsExtractChunker(ProductDeletedExtractQueries productDeletedExtractQueries, ProductDeletedExtractProcessingConfig processingConfig) {
		return new Chunker<>(productDeletedExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<ProductDeleted> deletedProductsExtractChunkExtractor(ProductDeletedExtractQueries dataExtractQueries, DataExtractUtils deletedProductsExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, deletedProductsExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<ProductDeleted> deletedProductsExtractFailSafeChunkExtractor(ChunkExtractor<ProductDeleted> deletedProductsExtractChunkExtractor, FailSafeProcessor deletedProductsExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(deletedProductsExtractChunkExtractor, deletedProductsExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<ProductDeleted> deletedProductsExtractChunkedAsyncExtractor(
			@Qualifier("deletedProductsExtractBlobManager") BlobManager deletedProductsExtractBlobManager,
			@Qualifier("deletedProductsExtractZippedBlobManager") BlobManager deletedProductsExtractZippedBlobManager,
			@Qualifier("deletedProductsExtractFailSafeDataExtractStatusHelper") FailSafeDataExtractStatusHelper failSafeDataExtractStatusHelper,
			DataExtractUtils deletedProductsExtractDataExtractUtils,
			Chunker<ProductDeleted> deletedProductsExtractChunker,
			FailSafeChunkExtractor<ProductDeleted> deletedProductsExtractFailSafeChunkExtractor,
			ProductDeletedExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(deletedProductsExtractBlobManager, deletedProductsExtractZippedBlobManager, failSafeDataExtractStatusHelper, deletedProductsExtractDataExtractUtils, deletedProductsExtractChunker, deletedProductsExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean("deletedProductsDataExtractService")
	public DataExtractService deletedProductsDataExtractService(
			DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<ProductDeleted> deletedProductsExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(deletedProductsExtractDataExtractStatusHelper, deletedProductsExtractChunkedAsyncExtractor);
	}
}
