package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;

public class DataExtractBlobContext extends BlobContext {

	private final int extractInterval;

	private final int estimatedTimeToCreateInSec;

	public DataExtractBlobContext(String blobName, String storageAccessPolicyName, String containerName, int extractInterval, int estimatedTimeToCreateInSec) {
		super(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
		this.extractInterval = extractInterval;
		this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
	}

	private static int getAccessPolicyDuration(int extractInterval) {
		return extractInterval + 1;
	}

	public int getExtractInterval() {
		return extractInterval;
	}

	public int getEstimatedTimeToCreateInSec() {
		return estimatedTimeToCreateInSec;
	}
}
