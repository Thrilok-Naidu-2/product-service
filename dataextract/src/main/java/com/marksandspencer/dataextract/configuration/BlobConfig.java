package com.marksandspencer.dataextract.configuration;

public class BlobConfig {

	private String storageAccessPolicyName;

	private String containerName;

	private String blobName;

	private String blobNameZipped;

	private int  extractInterval;

	public String getStorageAccessPolicyName() {
		return storageAccessPolicyName;
	}

	public void setStorageAccessPolicyName(final String storageAccessPolicyName) {
		this.storageAccessPolicyName = storageAccessPolicyName;
	}

	public String getContainerName() {
		return containerName;
	}

	public void setContainerName(final String containerName) {
		this.containerName = containerName;
	}

	public String getBlobName() {
		return blobName;
	}

	public void setBlobName(final String blobName) {
		this.blobName = blobName;
	}

	public String getBlobNameZipped() {
		return blobNameZipped;
	}

	public void setBlobNameZipped(final String blobNameZipped) {
		this.blobNameZipped = blobNameZipped;
	}

	public int getExtractInterval() {
		return extractInterval;
	}

	public void setExtractInterval(final int extractInterval) {
		this.extractInterval = extractInterval;
	}

}
