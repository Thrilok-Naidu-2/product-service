package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.DeletedProduct;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.DeletedProductsExtractQueries;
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
public class DeletedProductsExtractConfig {

	private static final String TEMP_FILE_PREFIX = "deleted_products_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "deletedproducts";

	@Bean("deletedProductsExtractBlobContext")
	public DataExtractBlobContext deletedProductsExtractBlobContext(@Value("${storage.blob.resourceContext.deletedProductsExtract.blobName}") String blobName,
														  @Value("${storage.blob.resourceContext.deletedProductsExtract.storageAccessPolicyName}") String storageAccessPolicyName,
														  @Value("${storage.blob.resourceContext.deletedProductsExtract.containerName}") String containerName,
														  DeletedProductsExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("deletedProductsExtractZippedBlobContext")
	public DataExtractBlobContext deletedProductsExtractZippedBlobContext(@Value("${storage.blob.resourceContext.deletedProductsExtract.blobNameZipped}") String blobName,
																@Value("${storage.blob.resourceContext.deletedProductsExtract.storageAccessPolicyName}") String storageAccessPolicyName,
																@Value("${storage.blob.resourceContext.deletedProductsExtract.containerName}") String containerName,
																DeletedProductsExtractProcessingConfig processingConfig) {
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
	public DataExtractTimeUtils deletedProductsExtractDataExtractTimeUtils(DeletedProductsExtractProcessingConfig processingConfig) {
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
	public FailSafeProcessor deletedProductsExtractFailSafeProcessor(DeletedProductsExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper deletedProductsExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
			FailSafeProcessor deletedProductsExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(deletedProductsExtractDataExtractStatusHelper, deletedProductsExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<DeletedProduct> deletedProductsExtractChunker(DeletedProductsExtractQueries deletedProductsExtractQueries, DeletedProductsExtractProcessingConfig processingConfig) {
		return new Chunker<>(deletedProductsExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<DeletedProduct> deletedProductsExtractChunkExtractor(DeletedProductsExtractQueries dataExtractQueries, DataExtractUtils deletedProductsExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, deletedProductsExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<DeletedProduct> deletedProductsExtractFailSafeChunkExtractor(ChunkExtractor<DeletedProduct> deletedProductsExtractChunkExtractor, FailSafeProcessor deletedProductsExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(deletedProductsExtractChunkExtractor, deletedProductsExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<DeletedProduct> deletedProductsExtractChunkedAsyncExtractor(
			@Qualifier("deletedProductsExtractBlobManager") BlobManager deletedProductsExtractBlobManager,
			@Qualifier("deletedProductsExtractZippedBlobManager") BlobManager deletedProductsExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper deletedProductsExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils deletedProductsExtractDataExtractUtils,
			Chunker<DeletedProduct> deletedProductsExtractChunker,
			FailSafeChunkExtractor<DeletedProduct> deletedProductsExtractFailSafeChunkExtractor,
			DeletedProductsExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(deletedProductsExtractBlobManager, deletedProductsExtractZippedBlobManager, deletedProductsExtractFailSafeDataExtractStatusHelper, deletedProductsExtractDataExtractUtils, deletedProductsExtractChunker, deletedProductsExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean("deletedProductsDataExtractService")
	public DataExtractService deletedProductsDataExtractService(
			DataExtractStatusHelper deletedProductsExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<DeletedProduct> deletedProductsExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(deletedProductsExtractDataExtractStatusHelper, deletedProductsExtractChunkedAsyncExtractor);
	}
}
