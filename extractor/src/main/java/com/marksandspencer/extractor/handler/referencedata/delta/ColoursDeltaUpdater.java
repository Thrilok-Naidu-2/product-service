package com.marksandspencer.extractor.handler.referencedata.delta;

import com.marksandspencer.extractor.domain.persistence.referencedata.ColourGroup;
import com.marksandspencer.extractor.domain.referencedata.delta.ColoursDelta;
import com.marksandspencer.extractor.handler.referencedata.bulkupdate.ColoursBulkUpdater;
import com.marksandspencer.extractor.handler.referencedata.delta.extractor.ColoursDeltaExtractor;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ColoursDeltaUpdater implements ReferenceDataDeltaUpdater<ColourGroup> {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private final ColoursDeltaExtractor deltaExtractor;

	private final ColoursBulkUpdater bulkUpdater;

	@Autowired
	public ColoursDeltaUpdater(final ColoursDeltaExtractor deltaExtractor, final ColoursBulkUpdater bulkUpdater) {
		this.deltaExtractor = deltaExtractor;
		this.bulkUpdater = bulkUpdater;
	}

	@Override
	public void updateDelta(final List<ColourGroup> currentReferenceData, final List<ColourGroup> newReferenceData) {
		String traceMessage = "Updating colours delta.";

		try {
			tracer.start(traceMessage);

			ColoursDelta delta = deltaExtractor.getDelta(currentReferenceData, newReferenceData);

			bulkUpdater.update(delta);

			tracer.end(traceMessage);

		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}
}
