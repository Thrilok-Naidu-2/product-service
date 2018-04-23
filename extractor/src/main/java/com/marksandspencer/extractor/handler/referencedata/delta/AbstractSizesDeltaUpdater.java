package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.SizesBulkUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public abstract class AbstractSizesDeltaUpdater<T extends SizeCategory> implements ReferenceDataDeltaUpdater<T> {

	protected final Logger logger = LoggerFactory.getLogger(this.getClass());

	protected final Tracer tracer = new Tracer(logger);

	private final SizesDeltaExtractor deltaExtractor;

	private final SizesBulkUpdater bulkUpdater;

	public AbstractSizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final SizesBulkUpdater bulkUpdater) {
		this.deltaExtractor = deltaExtractor;
		this.bulkUpdater = bulkUpdater;
	}

	@Override
	public void updateDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {
		String traceMessage = "Updating sizes delta.";

		try {
			tracer.start(traceMessage);

			SizesDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

			bulkUpdater.update(delta);

			tracer.end(traceMessage);

		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}
}
