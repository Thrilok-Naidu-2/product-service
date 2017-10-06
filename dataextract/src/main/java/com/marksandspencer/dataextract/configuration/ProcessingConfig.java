package com.marksandspencer.dataextract.configuration;

import javax.validation.constraints.NotNull;

public class ProcessingConfig {

	@NotNull
	private boolean chunked;

	private int chunkSize;

	private int queryThreadNo;

	private int maxAttempts;

	private int waitBetweenAttemptsMs;

	private boolean deleteTempFiles = false;

	private TestMode testMode = new TestMode();

	public boolean isChunked() {
		return chunked;
	}

	public void setChunked(final boolean chunked) {
		this.chunked = chunked;
	}

	public int getChunkSize() {
		return chunkSize;
	}

	public void setChunkSize(final int chunkSize) {
		this.chunkSize = chunkSize;
	}

	public int getQueryThreadNo() {
		return queryThreadNo;
	}

	public void setQueryThreadNo(final int queryThreadNo) {
		this.queryThreadNo = queryThreadNo;
	}

	public int getMaxAttempts() {
		return maxAttempts;
	}

	public void setMaxAttempts(final int maxAttempts) {
		this.maxAttempts = maxAttempts;
	}

	public int getWaitBetweenAttemptsMs() {
		return waitBetweenAttemptsMs;
	}

	public void setWaitBetweenAttemptsMs(final int waitBetweenAttemptsMs) {
		this.waitBetweenAttemptsMs = waitBetweenAttemptsMs;
	}

	public boolean isDeleteTempFiles() {
		return deleteTempFiles;
	}

	public void setDeleteTempFiles(final boolean deleteTempFiles) {
		this.deleteTempFiles = deleteTempFiles;
	}

	public TestMode getTestMode() {
		return testMode;
	}

	public void setTestMode(final TestMode testMode) {
		this.testMode = testMode;
	}

	public static class TestMode {

		private boolean enabled = false;

		private int firstChunkNo = 0;

		private int maxNumOfChunks = Integer.MAX_VALUE;

		public boolean isEnabled() {
			return enabled;
		}

		public void setEnabled(final boolean enabled) {
			this.enabled = enabled;
		}

		public int getFirstChunkNo() {
			return firstChunkNo;
		}

		public void setFirstChunkNo(final int firstChunkNo) {
			this.firstChunkNo = firstChunkNo;
		}

		public int getMaxNumOfChunks() {
			return maxNumOfChunks;
		}

		public void setMaxNumOfChunks(final int maxNumOfChunks) {
			this.maxNumOfChunks = maxNumOfChunks;
		}
	}

}
