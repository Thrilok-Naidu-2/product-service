package com.marksandspencer.dataextract.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.validation.constraints.NotNull;
import java.util.HashMap;

@ConfigurationProperties(prefix = "processing.productExtract")
@Configuration
public class CommonProcessingConfig  {

	private int maxHeartbeatAgeInSec;

	/**
	 * The estimated time of creation of a new extract. Not an exact value just a best guess. It is set based on previous runs per environment. Depends on the used dataset and the machine/environment specification.
	 */
/*	@NotNull
	private int estimatedTimeToCreateInSec;*/

	@NotNull
	private HashMap<String, ProcessingConfig> processingConfigMap;

	public String getEstimatedTimeToCreateInSec(String extarctName) {
		return processingConfigMap.get(extarctName).getEstimatedTimeToCreateInSec();
	}

/*	public void setEstimatedTimeToCreateInSec(final int estimatedTimeToCreateInSec) {
		this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
	}*/

	public int getMaxHeartbeatAgeInSec() {
		return maxHeartbeatAgeInSec;
	}

	public void setMaxHeartbeatAgeInSec(final int maxHeartbeatAgeInSec) {
		this.maxHeartbeatAgeInSec = maxHeartbeatAgeInSec;
	}

	public HashMap<String, ProcessingConfig> getProcessingConfigMap() {
		return processingConfigMap;
	}

	public void setProcessingConfigMap(final HashMap<String, ProcessingConfig> processingConfigMap) {
		this.processingConfigMap = processingConfigMap;
	}
}
