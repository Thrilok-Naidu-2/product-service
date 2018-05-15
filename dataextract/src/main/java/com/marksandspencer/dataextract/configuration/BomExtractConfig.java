package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.projections.ProductBomImpl;
import com.marksandspencer.dataextract.helper.DataExtractTimeUtils;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.repository.BomExtractQueries;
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
			DataExtractTimeUtils bomExtractDataExtractTimeUtils) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, bomExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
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
	public Chunker<ProductBomImpl> bomExtractChunker(BomExtractQueries dataExtractQueries, BomExtractProcessingConfig processingConfig) {
		return new Chunker<>(dataExtractQueries, processingConfig);
	}

	@Bean
	public ChunkExtractor<ProductBomImpl> bomExtractChunkExtractor(BomExtractQueries dataExtractQueries, DataExtractUtils bomExtractDataExtractUtils) {
		return new ChunkExtractor<>(dataExtractQueries, bomExtractDataExtractUtils);
	}

	@Bean
	public FailSafeChunkExtractor<ProductBomImpl> bomExtractFailSafeChunkExtractor(ChunkExtractor<ProductBomImpl> bomExtractChunkExtractor, FailSafeProcessor bomExtractFailSafeProcessor) {
		return new FailSafeChunkExtractor<>(bomExtractChunkExtractor, bomExtractFailSafeProcessor);
	}

	@Bean
	public ChunkedAsyncExtractor<ProductBomImpl> bomExtractChunkedAsyncExtractor(
			@Qualifier("bomExtractBlobManager")
					BlobManager bomExtractBlobManager,
			@Qualifier("bomExtractZippedBlobManager")
					BlobManager bomExtractZippedBlobManager,
			FailSafeDataExtractStatusHelper bomExtractFailSafeDataExtractStatusHelper,
			DataExtractUtils bomExtractDataExtractUtils,
			Chunker<ProductBomImpl> bomExtractChunker,
			FailSafeChunkExtractor<ProductBomImpl> bomExtractFailSafeChunkExtractor,
			BomExtractProcessingConfig processingConfig) {
		return new ChunkedAsyncExtractor<>(bomExtractBlobManager, bomExtractZippedBlobManager, bomExtractFailSafeDataExtractStatusHelper, bomExtractDataExtractUtils, bomExtractChunker, bomExtractFailSafeChunkExtractor, processingConfig);
	}

	@Bean
	public DataExtractService bomExtractDataExtractService(
			DataExtractStatusHelper bomExtractDataExtractStatusHelper,
			ChunkedAsyncExtractor<ProductBomImpl> bomExtractChunkedAsyncExtractor) {
		return new DataExtractServiceImpl(bomExtractDataExtractStatusHelper, bomExtractChunkedAsyncExtractor);
	}

}
