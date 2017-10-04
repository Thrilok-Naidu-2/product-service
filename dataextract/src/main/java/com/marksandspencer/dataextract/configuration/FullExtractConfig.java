package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.service.AsyncExtractor;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FullExtractConfig {

	private static final String TEMP_FILE_PREFIX = "products_";

	@Bean
	public DataExtractBlobContext fullExtractBlobContext(@Value("${storage.blob.resourceContext.fullExtract.blobName}") String blobName,
											  @Value("${storage.blob.resourceContext.fullExtract.storageAccessPolicyName}") String storageAccessPolicyName,
											  @Value("${storage.blob.resourceContext.fullExtract.containerName}") String containerName,
											  @Value("${storage.blob.resourceContext.fullExtract.extractInterval}") int extractInterval,
											  @Value("${storage.blob.resourceContext.fullExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
		return new DataExtractBlobContext(blobName, storageAccessPolicyName, containerName, extractInterval, estimatedTimeToCreateInSec);
	}

	@Bean
	public BlobManager fullExtractBlobManager(CloudBlobService cloudBlobService, BlobContext fullExtractBlobContext) {
		return new BlobManager(cloudBlobService, fullExtractBlobContext);
	}

	@Bean
	public DataExtractService fullExtractDataExtractService(
			DataExtractStatusHelper fullExtractDataExtractStatusHelper,
			AsyncExtractor fullExtractDataExtractorAsync) {
		return new DataExtractServiceImpl(fullExtractDataExtractStatusHelper, fullExtractDataExtractorAsync);
	}

	@Bean
	public ExtractTimeUtils extractTimeUtilsForFullExtract(
			@Value("${storage.blob.resourceContext.fullExtract.extractInterval}") int extractInterval,
			@Value("${storage.blob.resourceContext.fullExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
		return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
	}

	@Bean
	public ExtractUtility extractUtilityForFullExtract() {
		return new ExtractUtility(TEMP_FILE_PREFIX);
	}

	@Bean
	public ResponseBuilder fullExtractResponseBuilder(ExtractTimeUtils extractTimeUtilsForFullExtract, BlobManager fullExtractBlobManager) {
		return new ResponseBuilder(extractTimeUtilsForFullExtract, fullExtractBlobManager);
	}

}
