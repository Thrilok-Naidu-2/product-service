package com.marksandspencer.extractor.handler.referencedata.delta.processor;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.ReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.logging.Tracer;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public abstract class AbstractSizesDeltaProcessor<T extends SizeCategory> implements ReferenceDataDeltaProcessor<T> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final SizesDeltaExtractor deltaExtractor;

	private final ReferenceDataDeltasEventHandler productSizeDeltasEventHandler;

	public AbstractSizesDeltaProcessor(final SizesDeltaExtractor deltaExtractor, final ReferenceDataDeltasEventHandler referenceDataDeltasEventHandler) {
		this.deltaExtractor = deltaExtractor;
		this.productSizeDeltasEventHandler = referenceDataDeltasEventHandler;
	}

	@Override
	public void processDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {
		String traceMessage = "Processing sizes delta.";

		try {
			tracer.start(traceMessage);

			SizesDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

			if (shouldSendDeltaEvents(delta)) {
				productSizeDeltasEventHandler.process(delta);
			}

			tracer.end(traceMessage);

		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	private boolean shouldSendDeltaEvents(SizesDelta delta) {
		return MapUtils.isNotEmpty(delta.getSizesAdded()) || MapUtils.isNotEmpty(delta.getSizesRemoved()) || MapUtils.isNotEmpty(delta.getSizesChanged());
	}
}