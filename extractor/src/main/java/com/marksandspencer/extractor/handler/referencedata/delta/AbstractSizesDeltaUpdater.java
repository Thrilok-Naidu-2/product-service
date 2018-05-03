package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.SizeCategory;
import com.marksandspencer.extractor.domain.referencedata.delta.SizesDelta;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.SizesDeltaExtractor;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractSizesDeltaUpdater<T extends SizeCategory> implements ReferenceDataDeltaUpdater<T> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final SizesDeltaExtractor deltaExtractor;

	private final Consumer<SizesDelta> productSizesUpdate;

	public AbstractSizesDeltaUpdater(final SizesDeltaExtractor deltaExtractor, final Consumer<SizesDelta> productSizesUpdate) {
		this.deltaExtractor = deltaExtractor;
		this.productSizesUpdate = productSizesUpdate;
	}

	@Override
	public void updateDelta(final List<T> currentReferenceData, final List<T> newReferenceData) {
		String traceMessage = "Updating products with sizes delta.";

		try {
			tracer.start(traceMessage);

			SizesDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

			//TODO: switching off the actual update until the minimum performance tests are finished, to enable review but to ensure bulk update does not cause too much load on prod db, if the code is deployed with other codes in the meantime
//			productSizesUpdate.accept(delta);

			tracer.end(traceMessage);

		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}
}
