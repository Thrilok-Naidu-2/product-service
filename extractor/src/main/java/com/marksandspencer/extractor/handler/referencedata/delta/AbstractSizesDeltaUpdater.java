package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.handler.referencedata.event.ReferenceDataDeltasEventHandler;
import com.marksandspencer.extractor.logging.Tracer;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractSizesDeltaUpdater<T extends SizeCategory> implements ReferenceDataDeltaUpdater<T> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final SizesDeltaExtractor deltaExtractor;

	private final Consumer<SizesDelta> productSizesUpdate;

	private final ReferenceDataDeltasEventHandler productSizeDeltasEventHandler;

	public AbstractSizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final Consumer<SizesDelta> productSizesUpdate, final ReferenceDataDeltasEventHandler referenceDataDeltasEventHandler) {
		this.deltaExtractor = deltaExtractor;
		this.productSizesUpdate = productSizesUpdate;
		this.productSizeDeltasEventHandler = referenceDataDeltasEventHandler;
	}

	@Override
	public void updateDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {
		String traceMessage = "Updating products with sizes delta.";

		try {
			tracer.start(traceMessage);

			SizesDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

			productSizesUpdate.accept(delta);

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