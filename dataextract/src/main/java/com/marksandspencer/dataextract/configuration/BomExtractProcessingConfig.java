package com.marksandspencer.dataextract.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "processing.bomExtract")
@Configuration
public class BomExtractProcessingConfig extends ChunkedProcessingConfig {

	private int maxHeartbeatAgeInSec;

	public int getMaxHeartbeatAgeInSec() {
		return maxHeartbeatAgeInSec;
	}

	public void setMaxHeartbeatAgeInSec(final int maxHeartbeatAgeInSec) {
		this.maxHeartbeatAgeInSec = maxHeartbeatAgeInSec;
	}
}
