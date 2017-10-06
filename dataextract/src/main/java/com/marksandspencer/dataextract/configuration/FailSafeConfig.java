package com.marksandspencer.dataextract.configuration;

public interface FailSafeConfig extends ProcessingConfig {

	int getMaxAttempts();

	int getWaitBetweenAttemptsMs();
}
