package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.FoodsExtractQueries;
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
public class FoodsExtractConfig {

	private static final String TEMP_FILE_PREFIX = "food_products_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "foodproduct";

	@Bean("foodsExtractBlobContext")
	public DataExtractBlobContext foodsExtractBlobContext(@Value("${storage.blob.resourceContext.foodsExtract.blobName}") String blobName,
											  			@Value("${storage.blob.resourceContext.foodsExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.foodsExtract.containerName}") String containerName,
											  			FoodsExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("foodsExtractZippedBlobContext")
	public DataExtractBlobContext foodsExtractZippedBlobContext(@Value("${storage.blob.resourceContext.foodsExtract.blobNameZipped}") String blobName,
											  			@Value("${storage.blob.resourceContext.foodsExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.foodsExtract.containerName}") String containerName,
											  			FoodsExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("foodsExtractBlobManager")
	public BlobManager foodsExtractBlobManager(CloudBlobService cloudBlobService,
	                                           @Qualifier("foodsExtractBlobContext") BlobContext foodsExtractBlobContext) {
		return new BlobManager(cloudBlobService, foodsExtractBlobContext);
	}

	@Bean("foodsExtractZippedBlobManager")
	public BlobManager foodsExtractZippedBlobManager(CloudBlobService cloudBlobService,
	                                                 @Qualifier("foodsExtractZippedBlobContext") BlobContext foodsExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, foodsExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils foodsExtractDataExtractTimeUtils(FoodsExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils foodsExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder foodsExtractResponseBuilder(DataExtractTimeUtils foodsExtractDataExtractTimeUtils,
	                                                   @Qualifier("foodsExtractBlobManager") BlobManager foodsExtractBlobManager,
	                                                   @Qualifier("foodsExtractZippedBlobManager") BlobManager foodsExtractZippedBlobManager) {
		return new ResponseBuilder(foodsExtractDataExtractTimeUtils, foodsExtractBlobManager, foodsExtractZippedBlobManager);
	}

	@Bean
	public DataExtractStatusHelper foodsExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils foodsExtractDataExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, foodsExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public FailSafeProcessor foodsExtractFailSafeProcessor(FoodsExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper foodsExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper foodsExtractDataExtractStatusHelper,
			FailSafeProcessor foodsExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(foodsExtractDataExtractStatusHelper, foodsExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<Product> foodsExtractChunker(FoodsExtractQueries dataExtractQueries, FoodsExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<Product> foodsExtractChunkExtractor(FoodsExtractQueries dataExtractQueries, DataExtractUtils foodsExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, foodsExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<Product> foodsExtractFailSafeChunkExtractor(ChunkExtractor<Product> foodsExtractChunkExtractor, FailSafeProcessor foodsExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(foodsExtractChunkExtractor, foodsExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<Product> foodsExtractChunkedAsyncExtractor(
			@Qualifier("foodsExtractBlobManager") BlobManager foodsExtractBlobManager,
			@Qualifier("foodsExtractZippedBlobManager") BlobManager foodsExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper foodsExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils foodsExtractDataExtractUtils,
			Chunker<Product> foodsExtractChunker,
			FailSafeChunkExtractor<Product> foodsExtractFailSafeChunkExtractor,
			FoodsExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(foodsExtractBlobManager, foodsExtractZippedBlobManager, foodsExtractFailSafeDataExtractStatusHelper, foodsExtractDataExtractUtils, foodsExtractChunker, foodsExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean
	public DataExtractService foodsExtractDataExtractService(
			DataExtractStatusHelper foodsExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<Product> foodsExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(foodsExtractDataExtractStatusHelper, foodsExtractChunkedAsyncExtractor);
	}

}
