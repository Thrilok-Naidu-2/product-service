package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.CandhExtractQueries;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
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
	public DataExtractStatusHelper candhExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils candhExtractDataExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, candhExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public FailSafeProcessor candhExtractFailSafeProcessor(CandhExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper candhExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper candhExtractDataExtractStatusHelper,
			FailSafeProcessor candhExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(candhExtractDataExtractStatusHelper, candhExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<Product> candhExtractChunker(CandhExtractQueries dataExtractQueries, CandhExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<Product> candhExtractChunkExtractor(CandhExtractQueries dataExtractQueries, DataExtractUtils candhExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, candhExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<Product> candhExtractFailSafeChunkExtractor(ChunkExtractor<Product> candhExtractChunkExtractor, FailSafeProcessor candhExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(candhExtractChunkExtractor, candhExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<Product> candhExtractChunkedAsyncExtractor(
			@Qualifier("candhExtractBlobManager")
					BlobManager candhExtractBlobManager,
			@Qualifier("candhExtractZippedBlobManager")
					BlobManager candhExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper candhExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils candhExtractDataExtractUtils,
			Chunker<Product> candhExtractChunker,
			FailSafeChunkExtractor<Product> candhExtractFailSafeChunkExtractor,
			CandhExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(candhExtractBlobManager, candhExtractZippedBlobManager, candhExtractFailSafeDataExtractStatusHelper, candhExtractDataExtractUtils, candhExtractChunker, candhExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean
	public DataExtractService candhExtractDataExtractService(
			DataExtractStatusHelper candhExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<Product> candhExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(candhExtractDataExtractStatusHelper, candhExtractChunkedAsyncExtractor);
	}

}
