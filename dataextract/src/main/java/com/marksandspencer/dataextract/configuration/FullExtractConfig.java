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
import com.marksandspencer.dataextract.repository.FullExtractQueries;
import com.marksandspencer.dataextract.service.ChunkedAsyncExtractor;
import com.marksandspencer.dataextract.service.ChunkExtractor;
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
public class FullExtractConfig {

	private static final String TEMP_FILE_PREFIX = "products_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "product";

	@Bean("fullExtractBlobContext")
	public DataExtractBlobContext fullExtractBlobContext(@Value("${storage.blob.resourceContext.fullExtract.blobName}") String blobName,
											  			@Value("${storage.blob.resourceContext.fullExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.fullExtract.containerName}") String containerName,
											  			FullExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("fullExtractZippedBlobContext")
	public DataExtractBlobContext fullExtractZippedBlobContext(@Value("${storage.blob.resourceContext.fullExtract.blobNameZipped}") String blobName,
	                                                     @Value("${storage.blob.resourceContext.fullExtract.storageAccessPolicyName}") String storageAccessPolicyName,
	                                                     @Value("${storage.blob.resourceContext.fullExtract.containerName}") String containerName,
	                                                     FullExtractProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("fullExtractBlobManager")
	public BlobManager fullExtractBlobManager(CloudBlobService cloudBlobService, @Qualifier("fullExtractBlobContext")BlobContext fullExtractBlobContext) {
		return new BlobManager(cloudBlobService, fullExtractBlobContext);
	}

	// each blob has it's own manager so it can have a separate URI
	@Bean("fullExtractZippedBlobManager")
	public BlobManager fullExtractZippedBlobManager(CloudBlobService cloudBlobService,
	                                                @Qualifier("fullExtractZippedBlobContext") BlobContext fullExtractZippedBlobContext) {
		return new BlobManager(cloudBlobService, fullExtractZippedBlobContext);
	}

	@Bean
	public DataExtractTimeUtils fullExtractDataExtractTimeUtils(FullExtractProcessingConfig processingConfig) {
		return new DataExtractTimeUtils(processingConfig);
	}

	@Bean
	public DataExtractUtils fullExtractDataExtractUtils() {
		return new DataExtractUtils(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder fullExtractResponseBuilder(DataExtractTimeUtils fullExtractDataExtractTimeUtils,
	                                                  @Qualifier("fullExtractBlobManager") BlobManager fullExtractBlobManager,
	                                                  @Qualifier("fullExtractZippedBlobManager") BlobManager fullExtractZippedBlobManager) {
		return new ResponseBuilder(fullExtractDataExtractTimeUtils, fullExtractBlobManager, fullExtractZippedBlobManager);
	}

	@Bean
	public DataExtractStatusHelper fullExtractDataExtractStatusHelper(
			DataExtractStatusRepository dataExtractStatusRepository,
			DataExtractTimeUtils fullExtractDataExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, fullExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
	}

	@Bean
	public FailSafeProcessor fullExtractFailSafeProcessor(FullExtractProcessingConfig processingConfig) {
		return new FailSafeProcessor(processingConfig);
	}

	@Bean
	public FailSafeDataExtractStatusHelper fullExtractFailSafeDataExtractStatusHelper(
			DataExtractStatusHelper fullExtractDataExtractStatusHelper,
			FailSafeProcessor fullExtractFailSafeProcessor) {

		return new FailSafeDataExtractStatusHelper(fullExtractDataExtractStatusHelper, fullExtractFailSafeProcessor);
	}

	@Bean
	public Chunker<Product> fullExtractChunker(FullExtractQueries dataExtractQueries, FullExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<Product> fullExtractChunkExtractor(FullExtractQueries dataExtractQueries, DataExtractUtils fullExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, fullExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<Product> fullExtractFailSafeChunkExtractor(ChunkExtractor<Product> fullExtractChunkExtractor, FailSafeProcessor fullExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(fullExtractChunkExtractor, fullExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<Product> fullExtractChunkedAsyncExtractor(
			@Qualifier("fullExtractBlobManager") BlobManager fullExtractBlobManager,
			@Qualifier("fullExtractZippedBlobManager") BlobManager fullExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper fullExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils fullExtractDataExtractUtils,
			Chunker<Product> fullExtractChunker,
			FailSafeChunkExtractor<Product> fullExtractFailSafeChunkExtractor,
			FullExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(fullExtractBlobManager, fullExtractZippedBlobManager, fullExtractFailSafeDataExtractStatusHelper, fullExtractDataExtractUtils, fullExtractChunker, fullExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean
	public DataExtractService fullExtractDataExtractService(
			DataExtractStatusHelper fullExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<Product> fullExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(fullExtractDataExtractStatusHelper, fullExtractChunkedAsyncExtractor);
	}

}
