package com.marksandspencer.dataextract.configuration;

/*import com.marksandspencer.blob.model.BlobContext;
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
import com.marksandspencer.utils.serverless.service.KubernetesPodService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;*/
import org.springframework.context.annotation.Configuration;

@Configuration
public class FoodsExtractConfig {

	/*private static final String TEMP_FILE_PREFIX = "food_products_";

	//This is a global name that needs to be unique across all services.
	public static final String EXTRACT_STATUS_RECORD_NAME = "foodproduct";

	@Bean("foodsExtractBlobContext")
	public DataExtractBlobContext foodsExtractBlobContext(@Value("${storage.blob.resourceContext.fullProductExtract.blobName}") String blobName,
											  			@Value("${storage.blob.resourceContext.fullProductExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.fullProductExtract.containerName}") String containerName,
											  			CommonProcessingConfig processingConfig) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, processingConfig);
	}

	@Bean("foodsExtractZippedBlobContext")
	public DataExtractBlobContext foodsExtractZippedBlobContext(@Value("${storage.blob.resourceContext.fullProductExtract.blobNameZipped}") String blobName,
											  			@Value("${storage.blob.resourceContext.fullProductExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  			@Value("${storage.blob.resourceContext.fullProductExtract.containerName}") String containerName,
																CommonProcessingConfig processingConfig) {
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
	public DataExtractTimeUtils foodsExtractDataExtractTimeUtils(CommonProcessingConfig processingConfig) {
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
			DataExtractTimeUtils foodsExtractDataExtractTimeUtils,
			final CommonProcessingConfig bomExtractProcessingConfig) {

		return new DataExtractStatusHelper(dataExtractStatusRepository, foodsExtractDataExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME, bomExtractProcessingConfig);
	}
*//*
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
	}*//*
	*//*@Bean
	public BlobManagerHelper foodBlobManagerHelper(final CommonProcessingConfig processingConfig) {

		return new BlobManagerHelper(processingConfig);
	}
*//*

	@Bean
	public DataExtractHelper foodDataExtractHelper(final DataExtractStatusHelper foodsExtractDataExtractStatusHelper,
										   final BlobAccountConfig blobAccountConfig, final DatabaseConfig databaseConfig,
										   final EventHubConfig eventHubConfig,
										   final BlobManagerHelper foodBlobManagerHelper) {
		return new DataExtractHelper(foodsExtractDataExtractStatusHelper, blobAccountConfig, databaseConfig, eventHubConfig, foodBlobManagerHelper);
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
	public DataExtractService foodsExtractDataExtractService(

			@Qualifier("foodsExtractDataExtractStatusHelper") final DataExtractStatusHelper foodsExtractDataExtractStatusHelper,
			final KubernetesPodService kubernetesPodService,
			final DataExtractHelper foodBlobManagerHelper, final KubernetesParameters kubernetesParameters) {
		return new DataExtractServiceImpl(foodsExtractDataExtractStatusHelper, kubernetesPodService, foodBlobManagerHelper,
				kubernetesParameters);
	}*/


}
