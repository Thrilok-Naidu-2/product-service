package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FullExtractConfig {

	@Bean
	public BlobContext fullExtractBlobContext(@Value("${storage.blob.resourceContext.fullExtract.blobName}") final String blobName,
											  @Value("${storage.blob.resourceContext.fullExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
											  @Value("${storage.blob.resourceContext.fullExtract.containerName}") final String containerName,
											  @Value("${storage.blob.resourceContext.fullExtract.extractInterval}") final int extractInterval) {
		return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
	}

	//TODO: this is common logics. Ideally should be extracted out.
	private int getAccessPolicyDuration(int extractInterval) {
		//We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
		return extractInterval + 1;
	}

	@Bean
	public BlobManager fullExtractBlobManager(CloudBlobService cloudBlobService, BlobContext fullExtractBlobContext) {
		return new BlobManager(cloudBlobService, fullExtractBlobContext);
	}

}
