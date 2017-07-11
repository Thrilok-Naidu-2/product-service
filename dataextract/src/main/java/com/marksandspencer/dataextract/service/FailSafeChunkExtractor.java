package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.FailSafeTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class FailSafeChunkExtractor {

	private final ChunkExtractor chunkExtractor;

	private final FailSafeProcessor failSafeProcessor;

	@Autowired
	public FailSafeChunkExtractor(ChunkExtractor chunkExtractor, FailSafeProcessor failSafeProcessor) {
		this.chunkExtractor = chunkExtractor;
		this.failSafeProcessor = failSafeProcessor;
	}

	public void extractChunkRetryIfFails(final Pageable chunkRequest, final ConcurrentHashMap<Pageable, String> chunksWithExtractFiles) {
		failSafeProcessor.execTaskRetryIfFails(new FailSafeTask() {
			@Override
			public void execute() {
				chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles);
			}

			@Override
			public String getWarnMessage() {
				return getFailureMessage(chunkRequest);
			}

			@Override
			public String getErrMessage() {
				return getFailureMessage(chunkRequest);
			}
		});
	}

	private String getFailureMessage(Pageable chunkRequest) {
		return "Extract failed for chunk [" + chunkRequest.getPageNumber() + "]";
	}

}
