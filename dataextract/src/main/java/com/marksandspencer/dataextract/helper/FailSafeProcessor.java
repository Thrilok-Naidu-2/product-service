package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProcessingConfig;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FailSafeProcessor {

	private final Log logger = LogFactory.getLog(getClass());

	private final ProcessingConfig processingConfig;

	@Autowired
	public FailSafeProcessor(ProcessingConfig processingConfig) {
		this.processingConfig = processingConfig;
	}

	public void execTaskRetryIfFails(FailSafeTask failSafeTask) {
		int maxAttempts = processingConfig.getMaxAttempts();

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try {
				failSafeTask.execute();
				break;
			} catch (Throwable throwable) {
				if (attempt < maxAttempts) {
					logger.warn(failSafeTask.getWarnMessage() + "; Attempt: " + attempt, throwable);
					waitBetweenAttempts();
				} else {
					logger.error(failSafeTask.getErrMessage() + ";  Max attempts reached: " + maxAttempts, throwable);
					throw throwable;
				}
			}
		}
	}

	private void waitBetweenAttempts() {
		try {
			Thread.sleep(processingConfig.getWaitBetweenAttemptsMs());
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

}
